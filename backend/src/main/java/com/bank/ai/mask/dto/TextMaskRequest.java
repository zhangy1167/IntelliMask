package com.bank.ai.mask.dto;

import lombok.Data;

@Data
public class TextMaskRequest {

    private String text;

    private String strategy;
}
