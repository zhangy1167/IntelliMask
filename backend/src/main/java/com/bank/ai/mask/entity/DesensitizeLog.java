package com.bank.ai.mask.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("desensitize_log")
public class DesensitizeLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String fileName;

    private String dataType;

    private String handleStrategy;

    private LocalDateTime handleTime;

    private Integer costTime;

    private String operatorIp;
}
