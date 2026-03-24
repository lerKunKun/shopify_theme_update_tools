package com.example.themeconverter.core.processor;

import com.example.themeconverter.core.model.NestingRule;
import com.example.themeconverter.core.model.NestingWrapper;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Block 嵌套重组处理器
 * 根据 NestingRule 对 section 的 blocks 进行包装嵌套重组
 */
public class SectionNestingProcessor implements ConversionProcessor {

    private final List<NestingRule> nestingRules;

    public SectionNestingProcessor(List<NestingRule> nestingRules) {
        this.nestingRules = nestingRules;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void process(Map<String, Object> data) {
        if (nestingRules == null || nestingRules.isEmpty()) {
            return;
        }

        Map<String, Object> sections = (Map<String, Object>) data.get("sections");
        if (sections == null)
            return;

        // 按 sectionName 分组
        Map<String, List<NestingRule>> rulesBySection = nestingRules.stream()
                .collect(Collectors.groupingBy(NestingRule::getSectionName));

        for (Map.Entry<String, Object> sectionEntry : sections.entrySet()) {
            if (!(sectionEntry.getValue() instanceof Map))
                continue;
            Map<String, Object> section = (Map<String, Object>) sectionEntry.getValue();
            String sectionType = (String) section.get("type");

            // 尝试用 section key 或 section type 匹配
            List<NestingRule> rules = rulesBySection.get(sectionEntry.getKey());
            if (rules == null && sectionType != null) {
                rules = rulesBySection.get(sectionType);
            }
            if (rules == null)
                continue;

            // 排序
            rules.sort(Comparator.comparingInt(NestingRule::getSortOrder));

            applyNesting(section, rules);
        }
    }

    @SuppressWarnings("unchecked")
    private void applyNesting(Map<String, Object> section, List<NestingRule> rules) {
        Map<String, Object> originalBlocks = (Map<String, Object>) section.get("blocks");
        List<String> originalBlockOrder = (List<String>) section.get("block_order");

        if (originalBlocks == null) {
            originalBlocks = new LinkedHashMap<>();
        }
        if (originalBlockOrder == null) {
            originalBlockOrder = new ArrayList<>(originalBlocks.keySet());
        }

        Map<String, Object> newBlocks = new LinkedHashMap<>();
        List<String> newBlockOrder = new ArrayList<>();

        // 找到接收原始 blocks 的包装器
        NestingRule receiverRule = null;
        for (NestingRule rule : rules) {
            if (rule.isReceivesOriginalBlocks()) {
                receiverRule = rule;
                break;
            }
        }

        for (NestingRule rule : rules) {
            // 创建 wrapper block
            Map<String, Object> wrapperBlock = new LinkedHashMap<>();
            wrapperBlock.put("type", rule.getWrapperBlockType());

            if (rule.isStatic()) {
                wrapperBlock.put("static", true);
            }

            if (rule.getSettings() != null && !rule.getSettings().isEmpty()) {
                wrapperBlock.put("settings", new LinkedHashMap<>(rule.getSettings()));
            }

            // 处理 wrapper 的子 blocks
            Map<String, Object> wrapperChildren = new LinkedHashMap<>();
            List<String> wrapperChildOrder = new ArrayList<>();

            // 添加静态子 block
            if (rule.getStaticChildren() != null) {
                rule.getStaticChildren().sort(Comparator.comparingInt(NestingWrapper::getSortOrder));
                for (NestingWrapper child : rule.getStaticChildren()) {
                    Map<String, Object> childBlock = new LinkedHashMap<>();
                    childBlock.put("type", child.getBlockType());
                    if (child.getSettings() != null && !child.getSettings().isEmpty()) {
                        childBlock.put("settings", new LinkedHashMap<>(child.getSettings()));
                    }
                    wrapperChildren.put(child.getBlockKey(), childBlock);
                    wrapperChildOrder.add(child.getBlockKey());
                }
            }

            // 如果这个 wrapper 接收原始 blocks
            if (rule.isReceivesOriginalBlocks()) {
                for (String key : originalBlockOrder) {
                    Object block = originalBlocks.get(key);
                    if (block != null) {
                        wrapperChildren.put(key, block);
                        wrapperChildOrder.add(key);
                    }
                }
            }

            if (!wrapperChildren.isEmpty()) {
                wrapperBlock.put("blocks", wrapperChildren);
                wrapperBlock.put("block_order", wrapperChildOrder);
            }

            newBlocks.put(rule.getWrapperBlockKey(), wrapperBlock);
            newBlockOrder.add(rule.getWrapperBlockKey());
        }

        section.put("blocks", newBlocks);
        section.put("block_order", newBlockOrder);
    }
}
