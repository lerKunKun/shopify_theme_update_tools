package com.example.themeconverter.core.model;

/**
 * Section 内 block type 映射规则
 */
public class TypeMappingRule {
    private String sectionName; // NULL 表示所有 section
    private String sourceType;
    private String targetType;

    public TypeMappingRule() {
    }

    public TypeMappingRule(String sectionName, String sourceType, String targetType) {
        this.sectionName = sectionName;
        this.sourceType = sourceType;
        this.targetType = targetType;
    }

    public String getSectionName() {
        return sectionName;
    }

    public void setSectionName(String sectionName) {
        this.sectionName = sectionName;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }
}
