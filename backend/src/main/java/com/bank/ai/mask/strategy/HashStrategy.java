package com.bank.ai.mask.strategy;

import cn.hutool.crypto.SecureUtil;
import org.springframework.stereotype.Component;

@Component
public class HashStrategy implements MaskStrategy {

    @Override
    public String getType() {
        return "HASH";
    }

    @Override
    public String mask(String input, String ruleName) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        return SecureUtil.sha256(input);
    }
}
