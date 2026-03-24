package com.example.themeconverter.core.processor;

import com.example.themeconverter.core.model.BlockInjectionRule;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Block 注入处理器 — 在转换时自动插入新 block
 */
public class BlockInjectionProcessor implements ConversionProcessor {

    private final List<BlockInjectionRule> injectionRules;

    public BlockInjectionProcessor(List<BlockInjectionRule> injectionRules) {
        this.injectionRules = injectionRules;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void process(Map<String, Object> data) {
        if (injectionRules == null || injectionRules.isEmpty()) {
            return;
        }

        Map<String, Object> sections = (Map<String, Object>) data.get("sections");
        if (sections == null)
            return;

        // 按 sectionName 分组
        Map<String, List<BlockInjectionRule>> rulesBySection = injectionRules.stream()
                .collect(Collectors.groupingBy(BlockInjectionRule::getSectionName));

        for (Map.Entry<String, Object> sectionEntry : sections.entrySet()) {
            if (!(sectionEntry.getValue() instanceof Map))
                continue;
            Map<String, Object> section = (Map<String, Object>) sectionEntry.getValue();
            String sectionType = (String) section.get("type");

            List<BlockInjectionRule> rules = rulesBySection.get(sectionEntry.getKey());
            if (rules == null && sectionType != null) {
                rules = rulesBySection.get(sectionType);
            }
            if (rules == null)
                continue;

            // 排序
            rules.sort(Comparator.comparingInt(BlockInjectionRule::getSortOrder));

            applyInjection(section, rules);
        }
    }

    @SuppressWarnings("unchecked")
    private void applyInjection(Map<String, Object> section, List<BlockInjectionRule> rules) {
        Map<String, Object> blocks = (Map<String, Object>) section.get("blocks");
        List<String> blockOrder = (List<String>) section.get("block_order");

        if (blocks == null) {
            blocks = new LinkedHashMap<>();
            section.put("blocks", blocks);
        }
        if (blockOrder == null) {
            blockOrder = new ArrayList<>(blocks.keySet());
            section.put("block_order", blockOrder);
        }

        for (BlockInjectionRule rule : rules) {
            // 构造注入的 block
            Map<String, Object> newBlock = new LinkedHashMap<>();
            newBlock.put("type", rule.getInjectBlockType());

            if (rule.isDisabled()) {
                newBlock.put("disabled", true);
            }

            if (rule.getSettings() != null && !rule.getSettings().isEmpty()) {
                newBlock.put("settings", new LinkedHashMap<>(rule.getSettings()));
            }

            // 放入 blocks
            blocks.put(rule.getInjectBlockId(), newBlock);

            // 确定插入位置
            if (rule.getTriggerAfterBlockKey() == null || rule.getTriggerAfterBlockKey().isEmpty()) {
                // 插入到最前面
                blockOrder.add(0, rule.getInjectBlockId());
            } else {
                int idx = blockOrder.indexOf(rule.getTriggerAfterBlockKey());
                if (idx >= 0) {
                    blockOrder.add(idx + 1, rule.getInjectBlockId());
                } else {
                    // 找不到 trigger，插入到末尾
                    blockOrder.add(rule.getInjectBlockId());
                }
            }
        }
    }
}
