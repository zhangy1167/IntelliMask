package com.bank.ai.mask.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("desensitize_rule")
public class DesensitizeRule {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String ruleName;

    private String regexPattern;

    private String maskStrategy;

    private Integer isEnable;

    private Integer sortNum;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
