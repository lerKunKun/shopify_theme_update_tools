package com.example.themeconverter.web.controller;

import com.example.themeconverter.web.common.R;
import com.example.themeconverter.web.entity.TypeMappingEntity;
import com.example.themeconverter.web.service.TypeMappingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/type-mappings")
public class TypeMappingController {

    @Autowired
    private TypeMappingService typeMappingService;

    @GetMapping
    public R<List<TypeMappingEntity>> list(@RequestParam(required = false) Long versionMappingId) {
        if (versionMappingId != null) {
            return R.ok(typeMappingService.listByMappingId(versionMappingId));
        }
        return R.ok(typeMappingService.list());
    }

    @GetMapping("/{id}")
    public R<TypeMappingEntity> getById(@PathVariable Long id) {
        return R.ok(typeMappingService.getById(id));
    }

    @PostMapping
    public R<TypeMappingEntity> create(@RequestBody TypeMappingEntity entity) {
        typeMappingService.save(entity);
        return R.ok(entity);
    }

    @PutMapping("/{id}")
    public R<TypeMappingEntity> update(@PathVariable Long id, @RequestBody TypeMappingEntity entity) {
        entity.setId(id);
        typeMappingService.updateById(entity);
        return R.ok(entity);
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        typeMappingService.removeById(id);
        return R.ok();
    }
}
