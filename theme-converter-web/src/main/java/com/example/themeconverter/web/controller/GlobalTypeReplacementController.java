package com.example.themeconverter.web.controller;

import com.example.themeconverter.web.common.R;
import com.example.themeconverter.web.entity.GlobalTypeReplacementEntity;
import com.example.themeconverter.web.service.GlobalTypeReplacementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/global-type-replacements")
public class GlobalTypeReplacementController {

    @Autowired
    private GlobalTypeReplacementService service;

    @GetMapping
    public R<List<GlobalTypeReplacementEntity>> list(@RequestParam(required = false) Long versionMappingId) {
        if (versionMappingId != null) {
            return R.ok(service.listByMappingId(versionMappingId));
        }
        return R.ok(service.list());
    }

    @GetMapping("/{id}")
    public R<GlobalTypeReplacementEntity> getById(@PathVariable Long id) {
        return R.ok(service.getById(id));
    }

    @PostMapping
    public R<GlobalTypeReplacementEntity> create(@RequestBody GlobalTypeReplacementEntity entity) {
        service.save(entity);
        return R.ok(entity);
    }

    @PutMapping("/{id}")
    public R<GlobalTypeReplacementEntity> update(@PathVariable Long id,
            @RequestBody GlobalTypeReplacementEntity entity) {
        entity.setId(id);
        service.updateById(entity);
        return R.ok(entity);
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        service.removeById(id);
        return R.ok();
    }
}
