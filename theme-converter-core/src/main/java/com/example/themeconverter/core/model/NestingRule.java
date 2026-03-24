package com.example.themeconverter.core.model;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;

/**
 * Block 嵌套规则 — 定义 section 结构重组的包装层
 */
public class NestingRule {
    private String sectionName;
    private String wrapperBlockKey;
    private String wrapperBlockType;
    private boolean isStatic;
    private Map<String, Object> settings;
    private int sortOrder;
    private boolean receivesOriginalBlocks;
    private List<NestingWrapper> staticChildren = new ArrayList<>();

    public NestingRule() {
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

    public boolean isStatic() {
        return isStatic;
    }

    public void setStatic(boolean aStatic) {
        isStatic = aStatic;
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

    public boolean isReceivesOriginalBlocks() {
        return receivesOriginalBlocks;
    }

    public void setReceivesOriginalBlocks(boolean receivesOriginalBlocks) {
        this.receivesOriginalBlocks = receivesOriginalBlocks;
    }

    public List<NestingWrapper> getStaticChildren() {
        return staticChildren;
    }

    public void setStaticChildren(List<NestingWrapper> staticChildren) {
        this.staticChildren = staticChildren;
    }
}
