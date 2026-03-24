package com.example.themeconverter.web.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.themeconverter.web.entity.NestingRuleEntity;
import com.example.themeconverter.web.entity.WrapperStaticChildEntity;
import com.example.themeconverter.web.mapper.NestingRuleMapper;
import com.example.themeconverter.web.mapper.WrapperStaticChildMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NestingRuleService extends ServiceImpl<NestingRuleMapper, NestingRuleEntity> {

    @Autowired
    private WrapperStaticChildMapper staticChildMapper;

    public List<NestingRuleEntity> listByMappingId(Long versionMappingId) {
        return this.list(new LambdaQueryWrapper<NestingRuleEntity>()
                .eq(NestingRuleEntity::getVersionMappingId, versionMappingId)
                .orderByAsc(NestingRuleEntity::getSortOrder));
    }

    public List<WrapperStaticChildEntity> listStaticChildren(Long nestingRuleId) {
        return staticChildMapper.selectList(new LambdaQueryWrapper<WrapperStaticChildEntity>()
                .eq(WrapperStaticChildEntity::getNestingRuleId, nestingRuleId)
                .orderByAsc(WrapperStaticChildEntity::getSortOrder));
    }

    public WrapperStaticChildEntity saveStaticChild(WrapperStaticChildEntity entity) {
        staticChildMapper.insert(entity);
        return entity;
    }

    public boolean updateStaticChild(WrapperStaticChildEntity entity) {
        return staticChildMapper.updateById(entity) > 0;
    }

    public boolean deleteStaticChild(Long id) {
        return staticChildMapper.deleteById(id) > 0;
    }

    @Override
    @Transactional
    public boolean removeById(java.io.Serializable id) {
        // 级联删除静态子 block
        staticChildMapper.delete(new LambdaQueryWrapper<WrapperStaticChildEntity>()
                .eq(WrapperStaticChildEntity::getNestingRuleId, id));
        return super.removeById(id);
    }
}
