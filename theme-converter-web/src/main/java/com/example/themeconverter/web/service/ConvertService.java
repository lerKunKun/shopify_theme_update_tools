package com.example.themeconverter.web.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.themeconverter.core.ThemeConvertEngine;
import com.example.themeconverter.core.model.*;
import com.example.themeconverter.web.entity.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 核心转换服务 — 从 DB 加载规则，组装 ConversionConfig，调用 core 引擎
 */
@Service
public class ConvertService {

    @Autowired
    private GlobalTypeReplacementService globalTypeReplacementService;
    @Autowired
    private TypeMappingService typeMappingService;
    @Autowired
    private NestingRuleService nestingRuleService;
    @Autowired
    private BlockInjectionService blockInjectionService;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ThemeConvertEngine engine = new ThemeConvertEngine();

    /**
     * 执行转换
     */
    public String convert(Long versionMappingId, String inputJson) {
        ConversionConfig config = buildConfig(versionMappingId);
        return engine.convert(inputJson, config);
    }

    /**
     * 获取完整配置（调试用）
     */
    public ConversionConfig getFullConfig(Long versionMappingId) {
        return buildConfig(versionMappingId);
    }

    private ConversionConfig buildConfig(Long mappingId) {
        ConversionConfig config = new ConversionConfig();

        // 1. 全局类型替换
        List<GlobalTypeReplacementEntity> globalEntities = globalTypeReplacementService.listByMappingId(mappingId);
        config.setGlobalTypeReplacements(globalEntities.stream()
                .map(e -> new GlobalTypeReplacement(e.getSourceValue(), e.getTargetValue()))
                .collect(Collectors.toList()));

        // 2. Section block 类型映射
        List<TypeMappingEntity> typeMappingEntities = typeMappingService.listByMappingId(mappingId);
        config.setTypeMappings(typeMappingEntities.stream()
                .map(e -> new TypeMappingRule(e.getSectionName(), e.getSourceType(), e.getTargetType()))
                .collect(Collectors.toList()));

        // 3. 嵌套规则
        List<NestingRuleEntity> nestingEntities = nestingRuleService.listByMappingId(mappingId);
        List<NestingRule> nestingRules = new ArrayList<>();
        for (NestingRuleEntity ne : nestingEntities) {
            NestingRule rule = new NestingRule();
            rule.setSectionName(ne.getSectionName());
            rule.setWrapperBlockKey(ne.getWrapperBlockKey());
            rule.setWrapperBlockType(ne.getWrapperBlockType());
            rule.setStatic(Boolean.TRUE.equals(ne.getIsStatic()));
            rule.setSortOrder(ne.getSortOrder() != null ? ne.getSortOrder() : 0);
            rule.setReceivesOriginalBlocks(Boolean.TRUE.equals(ne.getReceivesOriginalBlocks()));
            rule.setSettings(parseJson(ne.getSettingsJson()));

            // 加载静态子 block
            List<WrapperStaticChildEntity> children = nestingRuleService.listStaticChildren(ne.getId());
            List<NestingWrapper> wrappers = children.stream()
                    .map(c -> new NestingWrapper(c.getBlockKey(), c.getBlockType(), parseJson(c.getSettingsJson()),
                            c.getSortOrder() != null ? c.getSortOrder() : 0))
                    .collect(Collectors.toList());
            rule.setStaticChildren(wrappers);

            nestingRules.add(rule);
        }
        config.setNestingRules(nestingRules);

        // 4. Block 注入
        List<BlockInjectionRuleEntity> injectionEntities = blockInjectionService.listByMappingId(mappingId);
        List<BlockInjectionRule> injectionRules = new ArrayList<>();
        for (BlockInjectionRuleEntity ie : injectionEntities) {
            BlockInjectionRule rule = new BlockInjectionRule();
            rule.setSectionName(ie.getSectionName());
            rule.setTriggerAfterBlockKey(ie.getTriggerAfterBlockKey());
            rule.setInjectBlockId(ie.getInjectBlockId());
            rule.setInjectBlockType(ie.getInjectBlockType());
            rule.setDisabled(Boolean.TRUE.equals(ie.getIsDisabled()));
            rule.setSortOrder(ie.getSortOrder() != null ? ie.getSortOrder() : 0);
            rule.setSettings(parseJson(ie.getSettingsJson()));
            injectionRules.add(rule);
        }
        config.setBlockInjections(injectionRules);

        return config;
    }

    private Map<String, Object> parseJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, new TypeReference<LinkedHashMap<String, Object>>() {
            });
        } catch (Exception e) {
            return null;
        }
    }
}
