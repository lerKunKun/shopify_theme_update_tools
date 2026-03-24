package com.example.themeconverter.web.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.themeconverter.web.entity.GlobalTypeReplacementEntity;
import com.example.themeconverter.web.mapper.GlobalTypeReplacementMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GlobalTypeReplacementService
        extends ServiceImpl<GlobalTypeReplacementMapper, GlobalTypeReplacementEntity> {

    public List<GlobalTypeReplacementEntity> listByMappingId(Long versionMappingId) {
        return this.list(new LambdaQueryWrapper<GlobalTypeReplacementEntity>()
                .eq(GlobalTypeReplacementEntity::getVersionMappingId, versionMappingId));
    }
}
