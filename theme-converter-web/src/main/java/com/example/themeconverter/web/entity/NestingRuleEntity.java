package com.example.themeconverter.web.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

@TableName("nesting_rule")
public class NestingRuleEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long versionMappingId;
    private String sectionName;
    private String wrapperBlockKey;
    private String wrapperBlockType;
    private Boolean isStatic;
    private String settingsJson;
    private Integer sortOrder;
    private Boolean receivesOriginalBlocks;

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

    public String getSectionName() {
        return sectionName;
    }

    public void setSectionName(String sectionName) {
        this.sectionName = sectionName;
    }

    public String getWrapperBlockKey() {
        return wrapperBlockKey;
    }

    public void setWrapperBlockKey(String wrapperBlockKey) {
        this.wrapperBlockKey = wrapperBlockKey;
    }

    public String getWrapperBlockType() {
        return wrapperBlockType;
    }

    public void setWrapperBlockType(String wrapperBlockType) {
        this.wrapperBlockType = wrapperBlockType;
    }

    public Boolean getIsStatic() {
        return isStatic;
    }

    public void setIsStatic(Boolean isStatic) {
        this.isStatic = isStatic;
    }

    public String getSettingsJson() {
        return settingsJson;
    }

    public void setSettingsJson(String settingsJson) {
        this.settingsJson = settingsJson;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Boolean getReceivesOriginalBlocks() {
        return receivesOriginalBlocks;
    }

    public void setReceivesOriginalBlocks(Boolean receivesOriginalBlocks) {
        this.receivesOriginalBlocks = receivesOriginalBlocks;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
