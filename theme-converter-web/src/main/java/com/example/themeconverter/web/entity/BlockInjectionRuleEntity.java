package com.example.themeconverter.web.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

@TableName("block_injection_rule")
public class BlockInjectionRuleEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long versionMappingId;
    private String sectionName;
    private String triggerAfterBlockKey;
    private String injectBlockId;
    private String injectBlockType;
    private Boolean isDisabled;
    private String settingsJson;
    private Integer sortOrder;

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

    public String getTriggerAfterBlockKey() {
        return triggerAfterBlockKey;
    }

    public void setTriggerAfterBlockKey(String triggerAfterBlockKey) {
        this.triggerAfterBlockKey = triggerAfterBlockKey;
    }

    public String getInjectBlockId() {
        return injectBlockId;
    }

    public void setInjectBlockId(String injectBlockId) {
        this.injectBlockId = injectBlockId;
    }

    public String getInjectBlockType() {
        return injectBlockType;
    }

    public void setInjectBlockType(String injectBlockType) {
        this.injectBlockType = injectBlockType;
    }

    public Boolean getIsDisabled() {
        return isDisabled;
    }

    public void setIsDisabled(Boolean isDisabled) {
        this.isDisabled = isDisabled;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
