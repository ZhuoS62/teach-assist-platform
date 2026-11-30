package com.example.demo.constant;

public final class Constants {

    private Constants() {
    }

    public static final String TOKEN_HEADER = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";

    public static final String REQUEST_USER_ID = "userId";
    public static final String REQUEST_USER_ROLE = "role";

    public static final String ROLE_TEACHER = "TEACHER";
    public static final String ROLE_STUDENT = "STUDENT";

    public static final long MAX_FILE_SIZE = 100 * 1024 * 1024L; // 100MB
    public static final String UPLOAD_DIR = "uploads/";
}
