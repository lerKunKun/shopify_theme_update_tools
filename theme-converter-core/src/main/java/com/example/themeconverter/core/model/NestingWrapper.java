package com.example.themeconverter.core.model;

import java.util.Map;

/**
 * 包装 Block 的静态子 Block（如 Gallery 下的 media-gallery）
 */
public class NestingWrapper {
    private String blockKey;
    private String blockType;
    private Map<String, Object> settings;
    private int sortOrder;

    public NestingWrapper() {
    }

    public NestingWrapper(String blockKey, String blockType, Map<String, Object> settings, int sortOrder) {
        this.blockKey = blockKey;
        this.blockType = blockType;
        this.settings = settings;
        this.sortOrder = sortOrder;
    }

    public String getBlockKey() {
        return blockKey;
    }

    public void setBlockKey(String blockKey) {
        this.blockKey = blockKey;
    }

    public String getBlockType() {
        return blockType;
    }

    public void setBlockType(String blockType) {
        this.blockType = blockType;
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
