package com.bank.ai.mask.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bank.ai.mask.dto.RuleSaveRequest;
import com.bank.ai.mask.entity.DesensitizeRule;
import com.bank.ai.mask.mapper.RuleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class RuleService {

    private final RuleMapper ruleMapper;

    public RuleService(RuleMapper ruleMapper) {
        this.ruleMapper = ruleMapper;
    }

    public List<DesensitizeRule> listAll() {
        return ruleMapper.selectList(new LambdaQueryWrapper<DesensitizeRule>()
                .orderByAsc(DesensitizeRule::getSortNum));
    }

    public void save(RuleSaveRequest request) {
        DesensitizeRule rule;
        if (request.getId() != null) {
            rule = ruleMapper.selectById(request.getId());
            if (rule == null) {
                throw new IllegalArgumentException("规则不存在");
            }
        } else {
            rule = new DesensitizeRule();
            rule.setCreateTime(LocalDateTime.now());
        }
        rule.setRuleName(request.getRuleName());
        rule.setRegexPattern(request.getRegexPattern());
        rule.setMaskStrategy(request.getMaskStrategy());
        rule.setIsEnable(request.getIsEnable() != null ? request.getIsEnable() : 1);
        rule.setSortNum(request.getSortNum() != null ? request.getSortNum() : 0);
        rule.setUpdateTime(LocalDateTime.now());
        if (request.getId() != null) {
            ruleMapper.updateById(rule);
        } else {
            ruleMapper.insert(rule);
        }
    }

    public void updateStatus(Long id, Integer isEnable) {
        DesensitizeRule rule = ruleMapper.selectById(id);
        if (rule == null) {
            throw new IllegalArgumentException("规则不存在");
        }
        rule.setIsEnable(isEnable);
        rule.setUpdateTime(LocalDateTime.now());
        ruleMapper.updateById(rule);
    }

    public void delete(Long id) {
        ruleMapper.deleteById(id);
    }
}
