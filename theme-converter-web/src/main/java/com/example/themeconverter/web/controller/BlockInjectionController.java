package com.example.themeconverter.web.controller;

import com.example.themeconverter.web.common.R;
import com.example.themeconverter.web.entity.BlockInjectionRuleEntity;
import com.example.themeconverter.web.service.BlockInjectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/block-injections")
public class BlockInjectionController {

    @Autowired
    private BlockInjectionService blockInjectionService;

    @GetMapping
    public R<List<BlockInjectionRuleEntity>> list(@RequestParam(required = false) Long versionMappingId) {
        if (versionMappingId != null) {
            return R.ok(blockInjectionService.listByMappingId(versionMappingId));
        }
        return R.ok(blockInjectionService.list());
    }

    @GetMapping("/{id}")
    public R<BlockInjectionRuleEntity> getById(@PathVariable Long id) {
        return R.ok(blockInjectionService.getById(id));
    }

    @PostMapping
    public R<BlockInjectionRuleEntity> create(@RequestBody BlockInjectionRuleEntity entity) {
        blockInjectionService.save(entity);
        return R.ok(entity);
    }

    @PutMapping("/{id}")
    public R<BlockInjectionRuleEntity> update(@PathVariable Long id, @RequestBody BlockInjectionRuleEntity entity) {
        entity.setId(id);
        blockInjectionService.updateById(entity);
        return R.ok(entity);
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        blockInjectionService.removeById(id);
        return R.ok();
    }
}
