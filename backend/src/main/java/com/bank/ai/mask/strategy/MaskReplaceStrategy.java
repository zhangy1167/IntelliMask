package com.bank.ai.mask.strategy;

import cn.hutool.core.util.StrUtil;
import org.springframework.stereotype.Component;

@Component
public class MaskReplaceStrategy implements MaskStrategy {

    @Override
    public String getType() {
        return "MASK";
    }

    @Override
    public String mask(String input, String ruleName) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        int len = input.length();
        switch (ruleName) {
            case "\u624b\u673a\u53f7":
                if (len >= 7) {
                    return input.substring(0, 3) + "****" + input.substring(len - 4);
                }
                break;
            case "\u8eab\u4efd\u8bc1\u53f7":
                if (len >= 8) {
                    return input.substring(0, 4) + "**********" + input.substring(len - 4);
                }
                break;
            case "\u94f6\u884c\u5361\u53f7":
                if (len >= 8) {
                    return input.substring(0, 4) + " **** **** " + input.substring(len - 4);
                }
                break;
            case "\u4e2d\u6587\u59d3\u540d":
                if (len == 2) {
                    return input.charAt(0) + "*";
                } else if (len >= 3) {
                    return input.charAt(0) + "*" + input.substring(len - 1);
                }
                break;
            case "\u90ae\u7bb1\u5730\u5740":
                int atIndex = input.indexOf('@');
                if (atIndex > 1) {
                    return input.charAt(0) + "***" + input.substring(atIndex);
                }
                break;
            case "\u7701\u5e02\u533a\u5730\u5740":
                if (len >= 3) {
                    return input.substring(0, 2) + "**";
                }
                break;
            case "\u7edf\u4e00\u793e\u4f1a\u4fe1\u7528\u4ee3\u7801":
                if (len >= 8) {
                    return input.substring(0, 4) + "**********" + input.substring(len - 4);
                }
                break;
            default:
                if (len <= 2) {
                    return "*";
                } else if (len <= 5) {
                    return input.charAt(0) + "**";
                } else {
                    int keep = Math.max(1, len / 4);
                    return input.substring(0, keep) + "****" + input.substring(len - keep);
                }
        }
        return defaultMask(input);
    }

    private String defaultMask(String input) {
        int len = input.length();
        if (len <= 1) {
            return "*";
        }
        if (len <= 3) {
            return input.charAt(0) + StrUtil.repeat('*', len - 1);
        }
        int keep = Math.max(1, len / 4);
        return input.substring(0, keep) + StrUtil.repeat('*', len - 2 * keep) + input.substring(len - keep);
    }
}
