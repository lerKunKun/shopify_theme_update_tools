package com.example.themeconverter.web.controller;

import com.example.themeconverter.web.common.R;
import com.example.themeconverter.web.entity.ThemeVersionEntity;
import com.example.themeconverter.web.service.VersionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/versions")
public class VersionController {

    @Autowired
    private VersionService versionService;

    @GetMapping
    public R<List<ThemeVersionEntity>> list() {
        return R.ok(versionService.list());
    }

    @GetMapping("/{id}")
    public R<ThemeVersionEntity> getById(@PathVariable Long id) {
        return R.ok(versionService.getById(id));
    }

    @PostMapping
    public R<ThemeVersionEntity> create(@RequestBody ThemeVersionEntity entity) {
        versionService.save(entity);
        return R.ok(entity);
    }

    @PutMapping("/{id}")
    public R<ThemeVersionEntity> update(@PathVariable Long id, @RequestBody ThemeVersionEntity entity) {
        entity.setId(id);
        versionService.updateById(entity);
        return R.ok(entity);
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        versionService.removeById(id);
        return R.ok();
    }
}
