package com.bank.ai.mask.service;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bank.ai.mask.entity.DesensitizeLog;
import com.bank.ai.mask.mapper.LogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
public class LogService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final LogMapper logMapper;

    public LogService(LogMapper logMapper) {
        this.logMapper = logMapper;
    }

    public IPage<DesensitizeLog> listPage(int page, int size, String startTime, String endTime) {
        Page<DesensitizeLog> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<DesensitizeLog> wrapper = new LambdaQueryWrapper<DesensitizeLog>()
                .orderByDesc(DesensitizeLog::getHandleTime);
        if (StrUtil.isNotBlank(startTime)) {
            wrapper.ge(DesensitizeLog::getHandleTime, LocalDateTime.parse(startTime, FMT));
        }
        if (StrUtil.isNotBlank(endTime)) {
            wrapper.le(DesensitizeLog::getHandleTime, LocalDateTime.parse(endTime, FMT));
        }
        return logMapper.selectPage(pageParam, wrapper);
    }

    public void exportCsv(HttpServletResponse response) throws IOException {
        List<DesensitizeLog> logs = logMapper.selectList(new LambdaQueryWrapper<DesensitizeLog>()
                .orderByDesc(DesensitizeLog::getHandleTime));
        response.setContentType("text/csv");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename=desensitize_log.csv");
        PrintWriter writer = response.getWriter();
        writer.write("\uFEFF");
        writer.println("ID,文件名,数据类型,脱敏策略,处理时间,耗时(ms),操作IP");
        for (DesensitizeLog l : logs) {
            writer.printf("%d,%s,%s,%s,%s,%d,%s%n",
                    l.getId(),
                    l.getFileName() != null ? l.getFileName() : "",
                    l.getDataType() != null ? l.getDataType() : "",
                    l.getHandleStrategy() != null ? l.getHandleStrategy() : "",
                    l.getHandleTime() != null ? l.getHandleTime().format(FMT) : "",
                    l.getCostTime() != null ? l.getCostTime() : 0,
                    l.getOperatorIp() != null ? l.getOperatorIp() : "");
        }
        writer.flush();
        IoUtil.close(writer);
    }
}
