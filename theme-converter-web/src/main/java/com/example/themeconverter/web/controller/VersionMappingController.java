package com.example.themeconverter.web.controller;

import com.example.themeconverter.core.model.ConversionConfig;
import com.example.themeconverter.web.common.R;
import com.example.themeconverter.web.entity.VersionMappingEntity;
import com.example.themeconverter.web.service.ConvertService;
import com.example.themeconverter.web.service.VersionMappingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/version-mappings")
public class VersionMappingController {

    @Autowired
    private VersionMappingService versionMappingService;

    @Autowired
    private ConvertService convertService;

    @GetMapping
    public R<List<VersionMappingEntity>> list() {
        return R.ok(versionMappingService.listWithVersionNames());
    }

    @GetMapping("/enabled")
    public R<List<VersionMappingEntity>> listEnabled() {
        return R.ok(versionMappingService.listEnabled());
    }

    @GetMapping("/{id}")
    public R<VersionMappingEntity> getById(@PathVariable Long id) {
        return R.ok(versionMappingService.getById(id));
    }

    @PostMapping
    public R<VersionMappingEntity> create(@RequestBody VersionMappingEntity entity) {
        versionMappingService.save(entity);
        return R.ok(entity);
    }

    @PutMapping("/{id}")
    public R<VersionMappingEntity> update(@PathVariable Long id, @RequestBody VersionMappingEntity entity) {
        entity.setId(id);
        versionMappingService.updateById(entity);
        return R.ok(entity);
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        versionMappingService.removeById(id);
        return R.ok();
    }

    /**
     * 获取完整配置（调试用）
     */
    @GetMapping("/{id}/full-config")
    public R<ConversionConfig> getFullConfig(@PathVariable Long id) {
        return R.ok(convertService.getFullConfig(id));
    }
}
