package com.bank.ai.mask.controller;

import com.bank.ai.mask.dto.R;
import com.bank.ai.mask.dto.RuleSaveRequest;
import com.bank.ai.mask.entity.DesensitizeRule;
import com.bank.ai.mask.service.RuleService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rule")
public class RuleController {

    private final RuleService ruleService;

    public RuleController(RuleService ruleService) {
        this.ruleService = ruleService;
    }

    @GetMapping("/list")
    public R<List<DesensitizeRule>> list() {
        return R.ok(ruleService.listAll());
    }

    @PostMapping("/save")
    public R<Void> save(@RequestBody RuleSaveRequest request) {
        ruleService.save(request);
        return R.ok();
    }

    @PutMapping("/status")
    public R<Void> updateStatus(@RequestParam Long id, @RequestParam Integer isEnable) {
        ruleService.updateStatus(id, isEnable);
        return R.ok();
    }

    @DeleteMapping("/delete")
    public R<Void> delete(@RequestParam Long id) {
        ruleService.delete(id);
        return R.ok();
    }
}
