package com.example.themeconverter.web.controller;

import com.example.themeconverter.web.common.R;
import com.example.themeconverter.web.service.ConvertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/convert")
public class ConvertController {

    @Autowired
    private ConvertService convertService;

    @PostMapping
    public R<Map<String, String>> convert(@RequestBody Map<String, Object> request) {
        try {
            Long versionMappingId = Long.valueOf(request.get("versionMappingId").toString());
            String inputJson = (String) request.get("inputJson");

            String outputJson = convertService.convert(versionMappingId, inputJson);
            return R.ok(Map.of("outputJson", outputJson));
        } catch (Exception e) {
            return R.fail("转换失败: " + e.getMessage());
        }
    }
}
