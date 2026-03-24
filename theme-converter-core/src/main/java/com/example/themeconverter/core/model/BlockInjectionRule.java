package com.example.themeconverter.core.model;

import java.util.Map;

/**
 * Block 注入规则 — 转换时自动插入新 block
 */
public class BlockInjectionRule {
    private String sectionName;
    private String triggerAfterBlockKey; // null = 插入到最前面
    private String injectBlockId;
    private String injectBlockType;
    private boolean isDisabled;
    private Map<String, Object> settings;
    private int sortOrder;

    public BlockInjectionRule() {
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

    public boolean isDisabled() {
        return isDisabled;
    }

    public void setDisabled(boolean disabled) {
        isDisabled = disabled;
    }

    public Map<String, Object> getSettings() {
        return settings;
    }

    public void setSettings(Map<String, Object> settings) {
        this.settings = settings;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }
}
