package com.example.themeconverter.web.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.themeconverter.web.entity.ThemeVersionEntity;
import com.example.themeconverter.web.mapper.ThemeVersionMapper;
import org.springframework.stereotype.Service;

@Service
public class VersionService extends ServiceImpl<ThemeVersionMapper, ThemeVersionEntity> {
}
