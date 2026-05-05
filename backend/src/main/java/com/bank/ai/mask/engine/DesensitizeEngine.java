package com.bank.ai.mask.engine;

import com.bank.ai.mask.entity.DesensitizeRule;
import com.bank.ai.mask.strategy.MaskStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Component
public class DesensitizeEngine {

    private final Map<String, MaskStrategy> strategyMap;

    public DesensitizeEngine(List<MaskStrategy> strategies) {
        this.strategyMap = strategies.stream()
                .collect(Collectors.toMap(MaskStrategy::getType, s -> s));
    }

    public String process(String text, List<DesensitizeRule> rules, String overrideStrategy) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        String result = text;
        List<DesensitizeRule> enabledRules = rules.stream()
                .filter(r -> r.getIsEnable() != null && r.getIsEnable() == 1)
                .sorted((a, b) -> Integer.compare(a.getSortNum() != null ? a.getSortNum() : 0,
                        b.getSortNum() != null ? b.getSortNum() : 0))
                .collect(Collectors.toList());

        for (DesensitizeRule rule : enabledRules) {
            try {
                Pattern pattern = Pattern.compile(rule.getRegexPattern());
                Matcher matcher = pattern.matcher(result);
                StringBuffer sb = new StringBuffer();
                while (matcher.find()) {
                    String matched = matcher.group();
                    String strategyType = (overrideStrategy != null && !overrideStrategy.isEmpty())
                            ? overrideStrategy : rule.getMaskStrategy();
                    String masked = applyStrategy(matched, rule.getRuleName(), strategyType);
                    matcher.appendReplacement(sb, Matcher.quoteReplacement(masked));
                }
                matcher.appendTail(sb);
                result = sb.toString();
            } catch (Exception e) {
                log.warn("规则[{}]处理异常: {}", rule.getRuleName(), e.getMessage());
            }
        }
        return result;
    }

    private String applyStrategy(String input, String ruleName, String strategyType) {
        MaskStrategy strategy = strategyMap.get(strategyType);
        if (strategy == null) {
            strategy = strategyMap.get("MASK");
        }
        return strategy.mask(input, ruleName);
    }
}
