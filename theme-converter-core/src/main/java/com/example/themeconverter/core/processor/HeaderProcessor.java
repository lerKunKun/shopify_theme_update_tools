package com.example.themeconverter.core.processor;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Shopify 注释头处理器
 * 负责去除和添加 JSON 文件顶部的注释行
 */
public class HeaderProcessor {

    // 匹配 Shopify 多行注释头（以 /* 开头，*/ 结尾）
    private static final Pattern HEADER_PATTERN = Pattern.compile(
            "^\\s*/\\*[\\s\\S]*?\\*/\\s*", Pattern.MULTILINE);

    // 匹配行注释（以 // 或 # 开头的行）
    private static final Pattern LINE_COMMENT_PATTERN = Pattern.compile(
            "^\\s*(//|#).*$", Pattern.MULTILINE);

    /**
     * 去除 JSON 顶部的注释头
     */
    public static String stripHeader(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        String result = input.trim();

        // 去除块注释
        Matcher blockMatcher = HEADER_PATTERN.matcher(result);
        if (blockMatcher.find() && blockMatcher.start() == 0) {
            result = result.substring(blockMatcher.end()).trim();
        }

        // 去除行首的行注释
        while (true) {
            Matcher lineMatcher = LINE_COMMENT_PATTERN.matcher(result);
            if (lineMatcher.find() && lineMatcher.start() == 0) {
                result = result.substring(lineMatcher.end()).trim();
            } else {
                break;
            }
        }

        return result;
    }

    /**
     * 在 JSON 顶部添加注释头
     */
    public static String addHeader(String json, String headerComment) {
        if (headerComment == null || headerComment.isEmpty()) {
            return json;
        }
        return headerComment + "\n" + json;
    }
}
