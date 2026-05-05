package com.bank.ai.mask.init;

import com.bank.ai.mask.entity.DesensitizeRule;
import com.bank.ai.mask.mapper.RuleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
public class DataInitializer implements ApplicationRunner {

    private final RuleMapper ruleMapper;

    public DataInitializer(RuleMapper ruleMapper) {
        this.ruleMapper = ruleMapper;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (ruleMapper.selectCount(null) > 0) {
            log.info("脱敏规则已存在，跳过初始化");
            return;
        }
        List<DesensitizeRule> rules = Arrays.asList(
                createRule("\u624b\u673a\u53f7", "1[3-9]\\d{9}", "MASK", 1, 1),
                createRule("\u8eab\u4efd\u8bc1\u53f7", "[1-9]\\d{5}(19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx]", "MASK", 1, 2),
                createRule("\u94f6\u884c\u5361\u53f7", "6\\d{15,18}", "MASK", 1, 3),
                createRule("\u4e2d\u6587\u59d3\u540d", "[\\u4e00-\\u9fa5]{2,4}", "MASK", 1, 4),
                createRule("\u90ae\u7bb1\u5730\u5740", "[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}", "MASK", 1, 5),
                createRule("\u7701\u5e02\u533a\u5730\u5740", "[\\u4e00-\\u9fa5]{2,}(\u7701|\u5e02|\u533a|\u53bf)", "MASK", 1, 6),
                createRule("\u7edf\u4e00\u793e\u4f1a\u4fe1\u7528\u4ee3\u7801", "[0-9A-HJ-NP-RT-UW-Y]{2}\\d{6}[0-9A-HJ-NP-RT-UW-Y]{10}", "MASK", 1, 7)
        );
        for (DesensitizeRule rule : rules) {
            ruleMapper.insert(rule);
        }
        log.info("内置脱敏规则初始化完成，共{}条", rules.size());
    }

    private DesensitizeRule createRule(String name, String regex, String strategy, int enable, int sort) {
        DesensitizeRule rule = new DesensitizeRule();
        rule.setRuleName(name);
        rule.setRegexPattern(regex);
        rule.setMaskStrategy(strategy);
        rule.setIsEnable(enable);
        rule.setSortNum(sort);
        rule.setCreateTime(LocalDateTime.now());
        rule.setUpdateTime(LocalDateTime.now());
        return rule;
    }
}
