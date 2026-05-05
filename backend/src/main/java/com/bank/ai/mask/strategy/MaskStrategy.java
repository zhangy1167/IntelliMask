package com.bank.ai.mask.strategy;

public interface MaskStrategy {

    String getType();

    String mask(String input, String ruleName);
}
