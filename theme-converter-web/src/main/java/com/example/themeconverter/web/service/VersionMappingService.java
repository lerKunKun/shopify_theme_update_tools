package com.example.themeconverter.web.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.themeconverter.web.entity.ThemeVersionEntity;
import com.example.themeconverter.web.entity.VersionMappingEntity;
import com.example.themeconverter.web.mapper.VersionMappingMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VersionMappingService extends ServiceImpl<VersionMappingMapper, VersionMappingEntity> {

    @Autowired
    private VersionService versionService;

    /**
     * 获取所有版本映射，并填充版本名称
     */
    public List<VersionMappingEntity> listWithVersionNames() {
        List<VersionMappingEntity> list = this.list();
        for (VersionMappingEntity mapping : list) {
            ThemeVersionEntity source = versionService.getById(mapping.getSourceVersionId());
            ThemeVersionEntity target = versionService.getById(mapping.getTargetVersionId());
            if (source != null) {
                mapping.setSourceVersionName(source.getVersionName() + " (" + source.getVersionCode() + ")");
            }
            if (target != null) {
                mapping.setTargetVersionName(target.getVersionName() + " (" + target.getVersionCode() + ")");
            }
        }
        return list;
    }

    /**
     * 获取已启用的版本映射
     */
    public List<VersionMappingEntity> listEnabled() {
        return this.list(new LambdaQueryWrapper<VersionMappingEntity>()
                .eq(VersionMappingEntity::getEnabled, true));
    }
}
