package com.example.themeconverter.core.processor;

import com.example.themeconverter.core.model.GlobalTypeReplacement;

import java.util.List;
import java.util.Map;

/**
 * 全局类型替换处理器 — 递归遍历整个 JSON，替换所有 "type" 字段的值
 */
public class GlobalTypeFixProcessor implements ConversionProcessor {

    private final List<GlobalTypeReplacement> replacements;

    public GlobalTypeFixProcessor(List<GlobalTypeReplacement> replacements) {
        this.replacements = replacements;
    }

    @Override
    public void process(Map<String, Object> data) {
        if (replacements == null || replacements.isEmpty()) {
            return;
        }
        replaceTypeValues(data);
    }

    @SuppressWarnings("unchecked")
    private void replaceTypeValues(Object obj) {
        if (obj instanceof Map) {
            Map<String, Object> map = (Map<String, Object>) obj;
            // 检查 "type" 字段
            if (map.containsKey("type") && map.get("type") instanceof String) {
                String currentType = (String) map.get("type");
                for (GlobalTypeReplacement r : replacements) {
                    if (r.getSourceValue().equals(currentType)) {
                        map.put("type", r.getTargetValue());
                        break;
                    }
                }
            }
            // 递归遍历所有值
            for (Object value : map.values()) {
                replaceTypeValues(value);
            }
        } else if (obj instanceof List) {
            List<Object> list = (List<Object>) obj;
            for (Object item : list) {
                replaceTypeValues(item);
            }
        }
    }
}
