-- ========================================
-- Shopify Theme Converter Database Schema
-- ========================================

CREATE DATABASE IF NOT EXISTS theme_converter DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE theme_converter;

-- 主题版本
CREATE TABLE IF NOT EXISTS theme_version (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    version_code VARCHAR(50) NOT NULL UNIQUE COMMENT '版本编码，如 v1.0、v2.0',
    version_name VARCHAR(100) NOT NULL COMMENT '版本名称',
    description TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='主题版本表';

-- 版本映射（哪个版本可以转换到哪个版本）
CREATE TABLE IF NOT EXISTS version_mapping (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    source_version_id BIGINT NOT NULL,
    target_version_id BIGINT NOT NULL,
    description TEXT,
    enabled TINYINT(1) DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (source_version_id) REFERENCES theme_version(id),
    FOREIGN KEY (target_version_id) REFERENCES theme_version(id),
    UNIQUE KEY uk_source_target (source_version_id, target_version_id)
) COMMENT='版本映射表';

-- 类型映射（section 内 block type 映射）
CREATE TABLE IF NOT EXISTS type_mapping (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    version_mapping_id BIGINT NOT NULL,
    section_name VARCHAR(100) DEFAULT NULL COMMENT '作用的 section 名称，NULL 表示所有 section',
    source_type VARCHAR(200) NOT NULL COMMENT '旧类型',
    target_type VARCHAR(200) NOT NULL COMMENT '新类型',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (version_mapping_id) REFERENCES version_mapping(id) ON DELETE CASCADE
) COMMENT='Block 类型映射表';

-- 全局类型替换（整个 JSON 中搜索替换 type 值）
CREATE TABLE IF NOT EXISTS global_type_replacement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    version_mapping_id BIGINT NOT NULL,
    source_value VARCHAR(200) NOT NULL COMMENT '原始值',
    target_value VARCHAR(200) NOT NULL COMMENT '替换值',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (version_mapping_id) REFERENCES version_mapping(id) ON DELETE CASCADE
) COMMENT='全局类型替换表';

-- Block 嵌套规则
CREATE TABLE IF NOT EXISTS nesting_rule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    version_mapping_id BIGINT NOT NULL,
    section_name VARCHAR(100) NOT NULL COMMENT '应用于哪个 section',
    wrapper_block_key VARCHAR(100) NOT NULL COMMENT '包装 block 的 key',
    wrapper_block_type VARCHAR(200) NOT NULL COMMENT '包装 block 的 type',
    is_static TINYINT(1) DEFAULT 0 COMMENT '是否 static',
    settings_json JSON COMMENT '包装 block 的 settings',
    sort_order INT DEFAULT 0 COMMENT '排序',
    receives_original_blocks TINYINT(1) DEFAULT 0 COMMENT '是否接收原 section 的 blocks',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (version_mapping_id) REFERENCES version_mapping(id) ON DELETE CASCADE
) COMMENT='Block 嵌套规则表';

-- 包装 Block 的静态子 Block
CREATE TABLE IF NOT EXISTS wrapper_static_child (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nesting_rule_id BIGINT NOT NULL,
    block_key VARCHAR(100) NOT NULL,
    block_type VARCHAR(200) NOT NULL,
    settings_json JSON,
    sort_order INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (nesting_rule_id) REFERENCES nesting_rule(id) ON DELETE CASCADE
) COMMENT='包装 Block 静态子元素表';

-- Block 注入规则
CREATE TABLE IF NOT EXISTS block_injection_rule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    version_mapping_id BIGINT NOT NULL,
    section_name VARCHAR(100) NOT NULL COMMENT '注入到哪个 section',
    trigger_after_block_key VARCHAR(100) COMMENT '在哪个 block key 之后注入',
    inject_block_id VARCHAR(100) NOT NULL COMMENT '注入 block 的 ID/key',
    inject_block_type VARCHAR(200) NOT NULL COMMENT '注入 block 的 type',
    is_disabled TINYINT(1) DEFAULT 0 COMMENT '注入的 block 是否默认 disabled',
    settings_json JSON COMMENT '注入 block 的 settings',
    sort_order INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (version_mapping_id) REFERENCES version_mapping(id) ON DELETE CASCADE
) COMMENT='Block 注入规则表';
