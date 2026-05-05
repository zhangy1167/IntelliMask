package com.bank.ai.mask.strategy;

import cn.hutool.core.util.RandomUtil;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

@Component
public class RandomSimStrategy implements MaskStrategy {

    private static final String[] SURNAMES = {
            "\u8d75", "\u94b1", "\u5b59", "\u674e", "\u5468", "\u5434", "\u90d1", "\u738b", "\u51af", "\u9648",
            "\u891a", "\u536b", "\u848b", "\u6c88", "\u97e9", "\u6768", "\u6731", "\u79e6", "\u5c24", "\u8bb8",
            "\u4f55", "\u5415", "\u65bd", "\u5f20", "\u5b54", "\u66f9", "\u4e25", "\u534e", "\u91d1", "\u9b4f",
            "\u9676", "\u59dc", "\u621a", "\u8c22", "\u90b9", "\u55bb", "\u67cf", "\u6c34", "\u7aa6", "\u7ae0",
            "\u5218", "\u9a6c", "\u82d7", "\u51e4", "\u82b1", "\u65b9", "\u4fe1", "\u4efb", "\u8881", "\u67f3"
    };

    private static final String[] GIVEN_NAMES = {
            "\u4f1f", "\u82b3", "\u5a1c", "\u79c0\u82f1", "\u654f", "\u9759", "\u4e3d", "\u5f3a", "\u78ca", "\u519b",
            "\u6d0b", "\u52c7", "\u8273", "\u6770", "\u5a1f", "\u6d9b", "\u660e", "\u8d85", "\u79c0\u5170", "\u971e",
            "\u5e73", "\u521a", "\u6842\u82f1", "\u6587", "\u4e91", "\u534e", "\u6167", "\u5efa\u534e", "\u73b2", "\u5efa\u56fd"
    };

    private static final String[] PROVINCES = {
            "\u5317\u4eac\u5e02", "\u4e0a\u6d77\u5e02", "\u5e7f\u4e1c\u7701", "\u6c5f\u82cf\u7701", "\u6d59\u6c5f\u7701", "\u5c71\u4e1c\u7701",
            "\u6cb3\u5357\u7701", "\u56db\u5ddd\u7701", "\u6e56\u5317\u7701", "\u6e56\u5357\u7701", "\u798f\u5efa\u7701", "\u5b89\u5fbd\u7701",
            "\u8fbd\u5b81\u7701", "\u9655\u897f\u7701", "\u6cb3\u5317\u7701", "\u5c71\u897f\u7701", "\u6c5f\u897f\u7701", "\u91cd\u5e86\u5e02"
    };

    private static final String[] CITIES = {
            "\u671d\u9633\u533a", "\u6d77\u6dc0\u533a", "\u6d66\u4e1c\u65b0\u533a", "\u5929\u6cb3\u533a", "\u5357\u5c71\u533a",
            "\u9f13\u697c\u533a", "\u897f\u6e56\u533a", "\u5386\u4e0b\u533a", "\u9526\u6c5f\u533a", "\u6b66\u660c\u533a"
    };

    private static final String[] DOMAINS = {
            "example.com", "test.cn", "demo.net", "sample.org", "mock.com.cn"
    };

    @Override
    public String getType() {
        return "RANDOM_SIM";
    }

    @Override
    public String mask(String input, String ruleName) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        switch (ruleName) {
            case "\u624b\u673a\u53f7":
                return generatePhone();
            case "\u8eab\u4efd\u8bc1\u53f7":
                return generateIdCard();
            case "\u94f6\u884c\u5361\u53f7":
                return generateBankCard();
            case "\u4e2d\u6587\u59d3\u540d":
                return generateName();
            case "\u90ae\u7bb1\u5730\u5740":
                return generateEmail();
            case "\u7701\u5e02\u533a\u5730\u5740":
                return generateAddress();
            case "\u7edf\u4e00\u793e\u4f1a\u4fe1\u7528\u4ee3\u7801":
                return generateUSCC();
            default:
                return generateRandomString(input.length());
        }
    }

    private String generatePhone() {
        String[] prefixes = {"13", "14", "15", "16", "17", "18", "19"};
        return RandomUtil.randomEle(prefixes) + RandomUtil.randomNumbers(9);
    }

    private String generateIdCard() {
        String areaCode = RandomUtil.randomNumbers(6);
        String year = String.valueOf(ThreadLocalRandom.current().nextInt(1960, 2005));
        String month = String.format("%02d", ThreadLocalRandom.current().nextInt(1, 13));
        String day = String.format("%02d", ThreadLocalRandom.current().nextInt(1, 29));
        String seq = String.format("%03d", ThreadLocalRandom.current().nextInt(1, 1000));
        String base = areaCode + year + month + day + seq;
        char[] checkCodes = "0123456789X".toCharArray();
        return base + checkCodes[ThreadLocalRandom.current().nextInt(checkCodes.length)];
    }

    private String generateBankCard() {
        return "6" + RandomUtil.randomNumbers(15 + ThreadLocalRandom.current().nextInt(0, 4));
    }

    private String generateName() {
        String surname = RandomUtil.randomEle(SURNAMES);
        String given = RandomUtil.randomEle(GIVEN_NAMES);
        return surname + given;
    }

    private String generateEmail() {
        return "user" + RandomUtil.randomNumbers(6) + "@" + RandomUtil.randomEle(DOMAINS);
    }

    private String generateAddress() {
        return RandomUtil.randomEle(PROVINCES) + RandomUtil.randomEle(CITIES);
    }

    private String generateUSCC() {
        String chars = "0123456789ABCDEFGHJKLMNPQRTUWXY";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 18; i++) {
            sb.append(chars.charAt(ThreadLocalRandom.current().nextInt(chars.length())));
        }
        return sb.toString();
    }

    private String generateRandomString(int length) {
        return RandomUtil.randomString(length);
    }
}
