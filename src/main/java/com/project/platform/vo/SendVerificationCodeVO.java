package com.project.platform.vo;

import lombok.Data;

@Data
public class SendVerificationCodeVO {
    private Integer expireSeconds;
    private Integer cooldownSeconds;
    private Boolean mockMode;
    private String debugCode;
}
