package com.example.themeconverter.web.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

@TableName("global_type_replacement")
public class GlobalTypeReplacementEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long versionMappingId;
    private String sourceValue;
    private String targetValue;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getVersionMappingId() {
        return versionMappingId;
    }

    public void setVersionMappingId(Long versionMappingId) {
        this.versionMappingId = versionMappingId;
    }

    public String getSourceValue() {
        return sourceValue;
    }

    public void setSourceValue(String sourceValue) {
        this.sourceValue = sourceValue;
    }

    public String getTargetValue() {
        return targetValue;
    }

    public void setTargetValue(String targetValue) {
        this.targetValue = targetValue;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
