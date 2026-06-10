package com.project.platform.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class UserTopUpOrder {
    private Integer id;
    private String orderNo;
    private Integer userId;
    private BigDecimal amount;
    private String provider;
    private String providerTradeNo;
    private String qrContent;
    private String status;
    private LocalDateTime expireTime;
    private LocalDateTime paidTime;
    private LocalDateTime createTime;
}
