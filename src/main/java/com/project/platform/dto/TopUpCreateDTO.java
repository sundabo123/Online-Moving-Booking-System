package com.project.platform.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class TopUpCreateDTO {
    private BigDecimal amount;
}
