package com.example.themeconverter.core;

import com.example.themeconverter.core.model.ConversionConfig;
import com.example.themeconverter.core.processor.*;

import java.util.Map;

/**
 * 主题转换引擎 — 主入口
 * 接收 ConversionConfig + 原始 JSON → 输出转换后的 JSON
 */
public class ThemeConvertEngine {

    /**
     * 执行转换
     * 
     * @param inputJson 输入的 JSON 字符串（可能包含注释头）
     * @param config    转换配置
     * @return 转换后的 JSON 字符串
     */
    public String convert(String inputJson, ConversionConfig config) {
        // 1. 去掉旧的注释头
        String cleaned = HeaderProcessor.stripHeader(inputJson);

        // 2. 解析 JSON
        Map<String, Object> data = JsonUtil.parse(cleaned);

        // 3. 执行处理器链
        new GlobalTypeFixProcessor(config.getGlobalTypeReplacements()).process(data);
        new SectionTypeMapProcessor(config.getTypeMappings()).process(data);
        new SectionNestingProcessor(config.getNestingRules()).process(data);
        new BlockInjectionProcessor(config.getBlockInjections()).process(data);

        // 4. 序列化
        String output = JsonUtil.toJson(data);

        // 5. 添加新注释头
        return HeaderProcessor.addHeader(output, config.getHeaderComment());
    }
}
