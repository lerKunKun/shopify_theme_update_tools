package com.example.themeconverter.web.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.themeconverter.web.entity.TypeMappingEntity;
import com.example.themeconverter.web.mapper.TypeMappingMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TypeMappingService extends ServiceImpl<TypeMappingMapper, TypeMappingEntity> {

    public List<TypeMappingEntity> listByMappingId(Long versionMappingId) {
        return this.list(new LambdaQueryWrapper<TypeMappingEntity>()
                .eq(TypeMappingEntity::getVersionMappingId, versionMappingId));
    }
}
