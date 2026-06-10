package com.project.platform.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TopUpOrderVO {
    private String orderNo;
    private BigDecimal amount;
    private String provider;
    private String status;
    private String qrCodeBase64;
    private LocalDateTime expireTime;
    private Boolean mockMode;
    private String mockConfirmUrl;
}
