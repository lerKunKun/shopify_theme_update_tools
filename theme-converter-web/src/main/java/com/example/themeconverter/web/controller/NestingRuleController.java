package com.example.themeconverter.web.controller;

import com.example.themeconverter.web.common.R;
import com.example.themeconverter.web.entity.NestingRuleEntity;
import com.example.themeconverter.web.entity.WrapperStaticChildEntity;
import com.example.themeconverter.web.service.NestingRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/nesting-rules")
public class NestingRuleController {

    @Autowired
    private NestingRuleService nestingRuleService;

    @GetMapping
    public R<List<NestingRuleEntity>> list(@RequestParam(required = false) Long versionMappingId) {
        if (versionMappingId != null) {
            return R.ok(nestingRuleService.listByMappingId(versionMappingId));
        }
        return R.ok(nestingRuleService.list());
    }

    @GetMapping("/{id}")
    public R<NestingRuleEntity> getById(@PathVariable Long id) {
        return R.ok(nestingRuleService.getById(id));
    }

    @PostMapping
    public R<NestingRuleEntity> create(@RequestBody NestingRuleEntity entity) {
        nestingRuleService.save(entity);
        return R.ok(entity);
    }

    @PutMapping("/{id}")
    public R<NestingRuleEntity> update(@PathVariable Long id, @RequestBody NestingRuleEntity entity) {
        entity.setId(id);
        nestingRuleService.updateById(entity);
        return R.ok(entity);
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        nestingRuleService.removeById(id);
        return R.ok();
    }

    // === 静态子 Block 子 CRUD ===

    @GetMapping("/{nestingRuleId}/static-children")
    public R<List<WrapperStaticChildEntity>> listStaticChildren(@PathVariable Long nestingRuleId) {
        return R.ok(nestingRuleService.listStaticChildren(nestingRuleId));
    }

    @PostMapping("/{nestingRuleId}/static-children")
    public R<WrapperStaticChildEntity> createStaticChild(@PathVariable Long nestingRuleId,
            @RequestBody WrapperStaticChildEntity entity) {
        entity.setNestingRuleId(nestingRuleId);
        return R.ok(nestingRuleService.saveStaticChild(entity));
    }

    @PutMapping("/static-children/{id}")
    public R<Void> updateStaticChild(@PathVariable Long id, @RequestBody WrapperStaticChildEntity entity) {
        entity.setId(id);
        nestingRuleService.updateStaticChild(entity);
        return R.ok();
    }

    @DeleteMapping("/static-children/{id}")
    public R<Void> deleteStaticChild(@PathVariable Long id) {
        nestingRuleService.deleteStaticChild(id);
        return R.ok();
    }
}
