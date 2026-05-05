package com.bank.ai.mask.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.bank.ai.mask.dto.R;
import com.bank.ai.mask.entity.DesensitizeLog;
import com.bank.ai.mask.service.LogService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@RestController
@RequestMapping("/api/log")
public class LogController {

    private final LogService logService;

    public LogController(LogService logService) {
        this.logService = logService;
    }

    @GetMapping("/list")
    public R<IPage<DesensitizeLog>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        return R.ok(logService.listPage(page, size, startTime, endTime));
    }

    @GetMapping("/export")
    public void export(HttpServletResponse response) throws IOException {
        logService.exportCsv(response);
    }
}
