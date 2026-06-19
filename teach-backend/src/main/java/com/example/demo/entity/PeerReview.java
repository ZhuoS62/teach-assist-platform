package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_peer_review")
public class PeerReview {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long homeworkId;

    private Long reviewerId;

    private Long revieweeId;

    private Long submissionId;

    private Integer score;

    private String comment;

    private LocalDateTime reviewTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
