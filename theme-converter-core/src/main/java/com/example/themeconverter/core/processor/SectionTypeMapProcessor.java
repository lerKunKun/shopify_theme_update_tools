package com.example.themeconverter.core.processor;

import com.example.themeconverter.core.model.TypeMappingRule;

import java.util.List;
import java.util.Map;

/**
 * Section 内 block type 映射处理器
 * 遍历所有 sections，根据映射规则替换 blocks 中的 type 值
 */
public class SectionTypeMapProcessor implements ConversionProcessor {

    private final List<TypeMappingRule> typeMappings;

    public SectionTypeMapProcessor(List<TypeMappingRule> typeMappings) {
        this.typeMappings = typeMappings;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void process(Map<String, Object> data) {
        if (typeMappings == null || typeMappings.isEmpty()) {
            return;
        }

        Map<String, Object> sections = (Map<String, Object>) data.get("sections");
        if (sections == null) {
            return;
        }

        for (Map.Entry<String, Object> sectionEntry : sections.entrySet()) {
            String sectionKey = sectionEntry.getKey();
            if (!(sectionEntry.getValue() instanceof Map))
                continue;

            Map<String, Object> section = (Map<String, Object>) sectionEntry.getValue();
            Map<String, Object> blocks = (Map<String, Object>) section.get("blocks");
            if (blocks == null)
                continue;

            for (Map.Entry<String, Object> blockEntry : blocks.entrySet()) {
                if (!(blockEntry.getValue() instanceof Map))
                    continue;
                Map<String, Object> block = (Map<String, Object>) blockEntry.getValue();

                if (block.containsKey("type") && block.get("type") instanceof String) {
                    String currentType = (String) block.get("type");

                    for (TypeMappingRule rule : typeMappings) {
                        // 匹配 sectionName（null 表示所有 section）
                        if (rule.getSectionName() != null && !rule.getSectionName().equals(sectionKey)) {
                            // 也检查 section 的 type
                            String sectionType = (String) section.get("type");
                            if (sectionType == null || !rule.getSectionName().equals(sectionType)) {
                                continue;
                            }
                        }

                        if (rule.getSourceType().equals(currentType)) {
                            block.put("type", rule.getTargetType());
                            break;
                        }
                    }
                }
            }
        }
    }
}
