package com.example.themeconverter.web.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.themeconverter.web.entity.BlockInjectionRuleEntity;
import com.example.themeconverter.web.mapper.BlockInjectionRuleMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BlockInjectionService extends ServiceImpl<BlockInjectionRuleMapper, BlockInjectionRuleEntity> {

    public List<BlockInjectionRuleEntity> listByMappingId(Long versionMappingId) {
        return this.list(new LambdaQueryWrapper<BlockInjectionRuleEntity>()
                .eq(BlockInjectionRuleEntity::getVersionMappingId, versionMappingId)
                .orderByAsc(BlockInjectionRuleEntity::getSortOrder));
    }
}
