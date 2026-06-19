#!/usr/bin/env bash
# 高校教辅平台 - 一键启动脚本
# 用法:
#   ./run.sh           # 等同于 start
#   ./run.sh start     # 启动后端 + 前端
#   ./run.sh stop      # 停止由本脚本启动的进程
#   ./run.sh status    # 查看服务状态
#   ./run.sh logs      # 跟踪后端 + 前端日志
#   ./run.sh restart   # 重启

set -u

# ---------- 路径定义 ----------
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BACKEND_DIR="$ROOT_DIR/teach-backend"
FRONTEND_DIR="$ROOT_DIR/teach-frontend"
BACKEND_JAR="$BACKEND_DIR/target/demo-springboot-1.0.0-SNAPSHOT.jar"
LOG_DIR="$ROOT_DIR/logs"
BACKEND_LOG="$LOG_DIR/backend.log"
FRONTEND_LOG="$LOG_DIR/frontend.log"
BACKEND_PID_FILE="$LOG_DIR/backend.pid"
FRONTEND_PID_FILE="$LOG_DIR/frontend.pid"

BACKEND_PORT=8080
FRONTEND_PORT=5173
SPRING_PROFILE="${SPRING_PROFILE:-dev}"

# ---------- 颜色输出 ----------
if [ -t 1 ]; then
  C_RESET=$'\033[0m'; C_GREEN=$'\033[32m'; C_YELLOW=$'\033[33m'
  C_RED=$'\033[31m'; C_BLUE=$'\033[34m'; C_BOLD=$'\033[1m'
else
  C_RESET=""; C_GREEN=""; C_YELLOW=""; C_RED=""; C_BLUE=""; C_BOLD=""
fi

info()  { echo "${C_BLUE}[INFO]${C_RESET}  $*"; }
ok()    { echo "${C_GREEN}[ OK ]${C_RESET}  $*"; }
warn()  { echo "${C_YELLOW}[WARN]${C_RESET}  $*"; }
err()   { echo "${C_RED}[ERR ]${C_RESET}  $*" >&2; }

mkdir -p "$LOG_DIR"

# ---------- 工具函数 ----------
port_pid() {
  # 输出监听指定端口的 PID（若有）
  lsof -nP -iTCP:"$1" -sTCP:LISTEN -t 2>/dev/null | head -1
}

is_running() {
  # 判断 PID 文件中的进程是否还在
  local f="$1"
  [ -f "$f" ] || return 1
  local pid
  pid="$(cat "$f" 2>/dev/null)"
  [ -n "$pid" ] && kill -0 "$pid" 2>/dev/null
}

require_cmd() {
  command -v "$1" >/dev/null 2>&1 || { err "缺少命令: $1"; return 1; }
}

# ---------- 环境检查 ----------
check_env() {
  info "检查运行环境..."
  local failed=0
  require_cmd java || failed=1
  require_cmd node || failed=1
  require_cmd npm  || failed=1
  require_cmd lsof || failed=1

  if [ ! -f "$BACKEND_JAR" ]; then
    err "后端 jar 不存在: $BACKEND_JAR"
    err "请先用 IDE 或 Maven 构建 teach-web 模块"
    failed=1
  fi

  if [ ! -d "$FRONTEND_DIR/node_modules" ]; then
    warn "前端依赖未安装，正在执行 npm install ..."
    ( cd "$FRONTEND_DIR" && npm install ) || { err "npm install 失败"; failed=1; }
  fi

  # MySQL 仅做提示性检查（不强制使用本机 MySQL 客户端）
  if ! pgrep -f mysqld >/dev/null 2>&1; then
    warn "未检测到本机 mysqld 进程；若使用远程/Docker MySQL 请忽略"
  fi

  [ "$failed" -eq 0 ] || { err "环境检查未通过，已中止"; exit 1; }
  ok "环境检查通过 (profile=$SPRING_PROFILE)"
}

# ---------- 启动后端 ----------
start_backend() {
  local existing_pid
  existing_pid="$(port_pid "$BACKEND_PORT")"

  if [ -n "$existing_pid" ]; then
    if is_running "$BACKEND_PID_FILE" && [ "$(cat "$BACKEND_PID_FILE")" = "$existing_pid" ]; then
      ok "后端已在运行 (PID=$existing_pid, 由本脚本启动)"
    else
      warn "端口 $BACKEND_PORT 已被外部进程占用 (PID=$existing_pid)，复用之"
      # 把这个 PID 记下来，便于 status 显示，但 stop 不会杀它（见 stop_backend）
      echo "$existing_pid" > "$BACKEND_PID_FILE.external"
    fi
    return 0
  fi

  info "启动后端 jar (profile=$SPRING_PROFILE) ..."
  ( cd "$BACKEND_DIR" \
    && nohup java -jar -Dspring.profiles.active="$SPRING_PROFILE" \
       "$BACKEND_JAR" >"$BACKEND_LOG" 2>&1 & echo $! >"$BACKEND_PID_FILE"
  )

  # 等待端口起来
  local pid; pid="$(cat "$BACKEND_PID_FILE")"
  local i=0
  while [ $i -lt 60 ]; do
    if ! kill -0 "$pid" 2>/dev/null; then
      err "后端进程异常退出，请查看日志: $BACKEND_LOG"
      tail -30 "$BACKEND_LOG"
      return 1
    fi
    if [ -n "$(port_pid "$BACKEND_PORT")" ]; then
      ok "后端启动成功 (PID=$pid, http://localhost:$BACKEND_PORT)"
      return 0
    fi
    sleep 1; i=$((i+1))
  done
  err "后端启动超时（60s），请查看日志: $BACKEND_LOG"
  return 1
}

# ---------- 启动前端 ----------
start_frontend() {
  local existing_pid
  existing_pid="$(port_pid "$FRONTEND_PORT")"
  if [ -n "$existing_pid" ]; then
    warn "前端端口 $FRONTEND_PORT 已被占用 (PID=$existing_pid)，跳过启动"
    return 0
  fi

  info "启动前端 Vite 开发服务器 ..."
  ( cd "$FRONTEND_DIR" \
    && nohup npm run dev >"$FRONTEND_LOG" 2>&1 & echo $! >"$FRONTEND_PID_FILE"
  )

  local pid; pid="$(cat "$FRONTEND_PID_FILE")"
  local i=0
  while [ $i -lt 30 ]; do
    if ! kill -0 "$pid" 2>/dev/null; then
      err "前端进程异常退出，请查看日志: $FRONTEND_LOG"
      tail -30 "$FRONTEND_LOG"
      return 1
    fi
    if [ -n "$(port_pid "$FRONTEND_PORT")" ]; then
      ok "前端启动成功 (PID=$pid, http://localhost:$FRONTEND_PORT)"
      return 0
    fi
    sleep 1; i=$((i+1))
  done
  err "前端启动超时（30s），请查看日志: $FRONTEND_LOG"
  return 1
}

# ---------- 停止 ----------
stop_one() {
  local name="$1" pid_file="$2"
  if [ -f "$pid_file" ]; then
    local pid; pid="$(cat "$pid_file")"
    if kill -0 "$pid" 2>/dev/null; then
      info "停止 $name (PID=$pid) ..."
      kill "$pid" 2>/dev/null
      # 给 5 秒优雅关闭
      local i=0
      while kill -0 "$pid" 2>/dev/null && [ $i -lt 5 ]; do sleep 1; i=$((i+1)); done
      if kill -0 "$pid" 2>/dev/null; then
        warn "$name 未在 5s 内退出，发送 SIGKILL"
        kill -9 "$pid" 2>/dev/null || true
      fi
      ok "$name 已停止"
    else
      info "$name 进程已不存在 (PID=$pid)"
    fi
    rm -f "$pid_file"
  else
    info "$name 未由本脚本启动，跳过"
  fi

  # 若外部 PID 文件存在，仅提示
  if [ -f "$pid_file.external" ]; then
    local epid; epid="$(cat "$pid_file.external")"
    warn "$name 端口曾被外部进程占用 (PID=$epid)，未停止；如需停止请手动 kill $epid"
    rm -f "$pid_file.external"
  fi
}

# ---------- 状态 ----------
print_status() {
  echo "${C_BOLD}== 服务状态 ==${C_RESET}"
  local bp fp
  bp="$(port_pid "$BACKEND_PORT")"
  fp="$(port_pid "$FRONTEND_PORT")"
  if [ -n "$bp" ]; then
    ok  "后端  : 监听 :$BACKEND_PORT (PID=$bp)  -> http://localhost:$BACKEND_PORT"
  else
    warn "后端  : 未运行 (端口 $BACKEND_PORT 空闲)"
  fi
  if [ -n "$fp" ]; then
    ok  "前端  : 监听 :$FRONTEND_PORT (PID=$fp)  -> http://localhost:$FRONTEND_PORT"
  else
    warn "前端  : 未运行 (端口 $FRONTEND_PORT 空闲)"
  fi
  if pgrep -f mysqld >/dev/null 2>&1; then
    ok  "MySQL : 运行中"
  else
    warn "MySQL : 未检测到本机 mysqld"
  fi
}

# ---------- 命令分发 ----------
cmd="${1:-start}"
case "$cmd" in
  start)
    check_env
    start_backend && start_frontend
    echo
    print_status
    echo
    info "日志: $BACKEND_LOG  /  $FRONTEND_LOG"
    info "停止: ./run.sh stop"
    ;;
  stop)
    stop_one "前端" "$FRONTEND_PID_FILE"
    stop_one "后端" "$BACKEND_PID_FILE"
    ;;
  restart)
    "$0" stop
    "$0" start
    ;;
  status)
    print_status
    ;;
  logs)
    info "按 Ctrl+C 退出"
    touch "$BACKEND_LOG" "$FRONTEND_LOG"
    tail -n 50 -f "$BACKEND_LOG" "$FRONTEND_LOG"
    ;;
  *)
    echo "用法: $0 {start|stop|restart|status|logs}"
    exit 1
    ;;
esac
