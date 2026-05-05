package com.bank.ai.mask.strategy;

import org.springframework.stereotype.Component;

@Component
public class FullReplaceStrategy implements MaskStrategy {

    @Override
    public String getType() {
        return "FULL_REPLACE";
    }

    @Override
    public String mask(String input, String ruleName) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        return "****";
    }
}
