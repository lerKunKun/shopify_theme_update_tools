package com.example.themeconverter.core.processor;

import java.util.Map;

/**
 * 转换处理器接口
 */
public interface ConversionProcessor {
    /**
     * 处理 JSON 数据
     * 
     * @param data 解析后的 JSON Map
     */
    void process(Map<String, Object> data);
}
