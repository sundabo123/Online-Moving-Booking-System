package com.project.platform.dto;

import lombok.Data;

@Data
public class SendVerificationCodeDTO {
    private String type;
    private String tel;
    private String scene;
}
