package com.bank.ai.mask.service;

import com.bank.ai.mask.engine.DesensitizeEngine;
import com.bank.ai.mask.entity.DesensitizeLog;
import com.bank.ai.mask.entity.DesensitizeRule;
import com.bank.ai.mask.mapper.LogMapper;
import com.bank.ai.mask.mapper.RuleMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class MaskService {

    private final RuleMapper ruleMapper;
    private final LogMapper logMapper;
    private final DesensitizeEngine engine;

    public MaskService(RuleMapper ruleMapper, LogMapper logMapper, DesensitizeEngine engine) {
        this.ruleMapper = ruleMapper;
        this.logMapper = logMapper;
        this.engine = engine;
    }

    public String maskText(String text, String strategy, HttpServletRequest request) {
        long start = System.currentTimeMillis();
        List<DesensitizeRule> rules = ruleMapper.selectList(new LambdaQueryWrapper<DesensitizeRule>()
                .orderByAsc(DesensitizeRule::getSortNum));
        String result = engine.process(text, rules, strategy);
        long cost = System.currentTimeMillis() - start;
        saveLog("在线文本", "text", strategy, cost, request);
        return result;
    }

    public byte[] maskFile(MultipartFile file, String strategy, HttpServletRequest request) throws IOException {
        long start = System.currentTimeMillis();
        String originalName = file.getOriginalFilename();
        String fileType = detectType(originalName);
        List<DesensitizeRule> rules = ruleMapper.selectList(new LambdaQueryWrapper<DesensitizeRule>()
                .orderByAsc(DesensitizeRule::getSortNum));

        byte[] result;
        if ("xlsx".equals(fileType) || "xls".equals(fileType)) {
            result = maskExcel(file.getBytes(), fileType, rules, strategy);
        } else {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            String masked = engine.process(content, rules, strategy);
            result = masked.getBytes(StandardCharsets.UTF_8);
        }

        long cost = System.currentTimeMillis() - start;
        saveLog(originalName, fileType, strategy, cost, request);
        return result;
    }

    private byte[] maskExcel(byte[] data, String fileType, List<DesensitizeRule> rules, String strategy) throws IOException {
        Workbook workbook;
        if ("xls".equals(fileType)) {
            workbook = new HSSFWorkbook(new ByteArrayInputStream(data));
        } else {
            workbook = new XSSFWorkbook(new ByteArrayInputStream(data));
        }

        DataFormatter formatter = new DataFormatter();
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            Sheet sheet = workbook.getSheetAt(i);
            for (Row row : sheet) {
                for (Cell cell : row) {
                    CellType type = cell.getCellType();
                    if (type == CellType.STRING) {
                        String original = cell.getStringCellValue();
                        if (original != null && !original.isEmpty()) {
                            String masked = engine.process(original, rules, strategy);
                            cell.setCellValue(masked);
                        }
                    } else if (type == CellType.NUMERIC) {
                        String original = formatter.formatCellValue(cell);
                        if (original != null && !original.isEmpty()) {
                            String masked = engine.process(original, rules, strategy);
                            if (!masked.equals(original)) {
                                cell.setCellValue(masked);
                            }
                        }
                    }
                }
            }
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        workbook.write(baos);
        workbook.close();
        return baos.toByteArray();
    }

    private String detectType(String fileName) {
        if (fileName == null) {
            return "txt";
        }
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".xlsx")) {
            return "xlsx";
        } else if (lower.endsWith(".xls")) {
            return "xls";
        } else if (lower.endsWith(".json")) {
            return "json";
        } else if (lower.endsWith(".csv")) {
            return "csv";
        }
        return "txt";
    }

    private void saveLog(String fileName, String dataType, String strategy, long costTime, HttpServletRequest request) {
        DesensitizeLog logEntry = new DesensitizeLog();
        logEntry.setFileName(fileName);
        logEntry.setDataType(dataType);
        logEntry.setHandleStrategy(strategy != null ? strategy : "DEFAULT");
        logEntry.setHandleTime(LocalDateTime.now());
        logEntry.setCostTime((int) costTime);
        logEntry.setOperatorIp(getClientIp(request));
        logMapper.insert(logEntry);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
