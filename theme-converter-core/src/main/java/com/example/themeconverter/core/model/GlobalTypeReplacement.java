package com.example.themeconverter.core.model;

/**
 * 全局类型替换规则 — 在整个 JSON 中搜索替换 type 值
 */
public class GlobalTypeReplacement {
    private String sourceValue;
    private String targetValue;

    public GlobalTypeReplacement() {
    }

    public GlobalTypeReplacement(String sourceValue, String targetValue) {
        this.sourceValue = sourceValue;
        this.targetValue = targetValue;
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
}
