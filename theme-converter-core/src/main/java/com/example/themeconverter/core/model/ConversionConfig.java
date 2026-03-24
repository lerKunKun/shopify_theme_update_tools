package com.example.themeconverter.core.model;

import java.util.List;
import java.util.ArrayList;

public class ConversionConfig {
    private List<GlobalTypeReplacement> globalTypeReplacements = new ArrayList<>();
    private List<TypeMappingRule> typeMappings = new ArrayList<>();
    private List<NestingRule> nestingRules = new ArrayList<>();
    private List<BlockInjectionRule> blockInjections = new ArrayList<>();
    private String headerComment;

    public ConversionConfig() {
    }

    public List<GlobalTypeReplacement> getGlobalTypeReplacements() {
        return globalTypeReplacements;
    }

    public void setGlobalTypeReplacements(List<GlobalTypeReplacement> globalTypeReplacements) {
        this.globalTypeReplacements = globalTypeReplacements;
    }

    public List<TypeMappingRule> getTypeMappings() {
        return typeMappings;
    }

    public void setTypeMappings(List<TypeMappingRule> typeMappings) {
        this.typeMappings = typeMappings;
    }

    public List<NestingRule> getNestingRules() {
        return nestingRules;
    }

    public void setNestingRules(List<NestingRule> nestingRules) {
        this.nestingRules = nestingRules;
    }

    public List<BlockInjectionRule> getBlockInjections() {
        return blockInjections;
    }

    public void setBlockInjections(List<BlockInjectionRule> blockInjections) {
        this.blockInjections = blockInjections;
    }

    public String getHeaderComment() {
        return headerComment;
    }

    public void setHeaderComment(String headerComment) {
        this.headerComment = headerComment;
    }
}
