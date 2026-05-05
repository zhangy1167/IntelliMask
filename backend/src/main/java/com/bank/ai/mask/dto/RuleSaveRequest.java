package com.bank.ai.mask.dto;

import lombok.Data;

@Data
public class RuleSaveRequest {

    private Long id;

    private String ruleName;

    private String regexPattern;

    private String maskStrategy;

    private Integer isEnable;

    private Integer sortNum;
}
