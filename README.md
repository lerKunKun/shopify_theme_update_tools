# Shopify Theme JSON 结构升级工具

将 Shopify 模板 JSON 转换逻辑从硬编码重构为**数据库驱动的动态版本转换系统**。支持版本间互相转换，映射规则通过后台管理手动配置，核心转换引擎解耦为独立 JAR 可被其他系统集成。

🎉 **最新更新**：
- **自带经典映射规则**：数据库已预置并完整实现了旧版 `v1.0` 到新版 `v2.0` (如重构 main 下的 blocks、生成 `Gallery`/ `Details` 包装器结构、自动插入 `rating-stars` 组件等) 的业务转换逻辑！开箱即用。
- **完善的提示说明**：前端界面各个抽象的配置字段已全部加入详情 Tooltip (?) 帮助说明，极大降低了使用门槛。

## 项目结构

```
theme-version-update-tools/
├── pom.xml                          # 父 POM (Java 17 + Spring Boot 2.7.18)
├── theme-converter-core/            # 核心 SDK（纯 Java，无 Spring 依赖）
├── theme-converter-web/             # Web 层（Spring Boot + MyBatis-Plus）
└── theme-converter-ui/              # 前端（Vue 3 + Ant Design Vue + Vite）
```

---

## 快速启动

### 1. 创建数据库

```bash
mysql -u root -p < theme-converter-web/src/main/resources/schema.sql
```
> **提示**：目前系统已成功接入旧版 HTML 工具的全面映射规则，执行过上述脚本或项目启动后即可在数据库中或在 Web 界面查看自动创建的 `v1.0` -> `v2.0` 配置项。

### 2. 修改数据库配置

编辑 `theme-converter-web/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/theme_converter?...
    username: root
    password: 123456  # 改为你的密码
```

### 3. 启动后端

```bash
mvn spring-boot:run -pl theme-converter-web
```

后端运行在 http://localhost:8080

### 4. 启动前端

```bash
cd theme-converter-ui
npm install
npm run dev
```

前端运行在 http://localhost:5173

---

## 功能页面 (带详细字段 Tooltip)

| 页面 | 路径 | 说明 |
|------|------|------|
| 模板转换 | `/convert` | 选择预置映射（如 v1.0->v2.0），粘贴 JSON 执行升级 |
| 版本管理 | `/versions` | 管理主题版本体系（如 v1.0、v2.0、dawn-13.0 等） |
| 版本映射 | `/version-mappings` | 配置哪两个版本之间允许进行关联和数据转换 |
| 类型映射 | `/type-mappings` | 针对特定 section（如 `main`）内旧 block type 到新 type 的映射 |
| 全局类型替换 | `/global-type-replacements` | 整个 JSON 递归级搜索替换某个 type 值 (如 `collapsible_row` -> `collapsible-row`) |
| 嵌套规则 | `/nesting-rules` | 处理复杂的 block 数组套卷逻辑，支持创建多级 Wrapper (如将旧组件移至 `Details` 内部) |
| Block 注入 | `/block-injections` | 在固定锚点（如 `title` 之后）精准插入自定义属性的新 block (如 `rating-stars`) |

---

## 使用示例

### Step 1: 创建版本

在「版本管理」页面添加两个版本：

| 版本编码 | 版本名称 | 说明 |
|----------|----------|------|
| `v1.0` | Theme Classic | 旧版主题 |
| `v2.0` | Theme Modern | 新版主题 |

### Step 2: 创建版本映射

在「版本映射」页面添加映射关系：

- 源版本: `Theme Classic (v1.0)` → 目标版本: `Theme Modern (v2.0)`

### Step 3: 配置转换规则

#### 3a. 全局类型替换

将所有 `"type": "old-banner"` 替换为 `"type": "new-hero"`：

| 源值 | 替换值 |
|------|--------|
| `old-banner` | `new-hero` |

#### 3b. 类型映射

将 `main` section 下的 block type 映射：

| Section | 源类型 | 目标类型 |
|---------|--------|----------|
| `main` | `@app/old-gallery` | `shopify://apps/new-gallery` |
| *(空=全部)* | `text-block` | `rich-text` |

#### 3c. Block 注入

在 `main` section 自动插入一个新 block：

| Section | 触发位置 | 注入 ID | 注入 Type | 默认禁用 |
|---------|----------|---------|-----------|----------|
| `main` | *(空=最前)* | `announcement` | `shopify://apps/announcement-bar` | 是 |

### Step 4: 执行转换

在「模板转换」页面：
1. 选择映射 `Theme Classic → Theme Modern`
2. 左侧粘贴原始 JSON
3. 点击「执行转换」
4. 右侧查看结果并「复制结果」

**输入示例：**

```json
{
  "sections": {
    "main": {
      "type": "main-product",
      "blocks": {
        "block_1": {
          "type": "old-banner",
          "settings": { "title": "Hello" }
        },
        "block_2": {
          "type": "@app/old-gallery",
          "settings": {}
        },
        "block_3": {
          "type": "text-block",
          "settings": { "content": "Description" }
        }
      },
      "block_order": ["block_1", "block_2", "block_3"]
    }
  },
  "order": ["main"]
}
```

**转换后输出：**

```json
{
  "sections": {
    "main": {
      "type": "main-product",
      "blocks": {
        "announcement": {
          "type": "shopify://apps/announcement-bar",
          "disabled": true
        },
        "block_1": {
          "type": "new-hero",
          "settings": { "title": "Hello" }
        },
        "block_2": {
          "type": "shopify://apps/new-gallery",
          "settings": {}
        },
        "block_3": {
          "type": "rich-text",
          "settings": { "content": "Description" }
        }
      },
      "block_order": ["announcement", "block_1", "block_2", "block_3"]
    }
  },
  "order": ["main"]
}
```

---

## 转换引擎处理链

```
输入 JSON
  → HeaderProcessor.stripHeader()       去掉旧注释头
  → JSON.parse()
  → GlobalTypeFixProcessor              全局 type 值替换
  → SectionTypeMapProcessor             section 内 block type 映射
  → SectionNestingProcessor             block 嵌套重组（wrapper 包装）
  → BlockInjectionProcessor             注入新 block
  → JSON.stringify()
  → HeaderProcessor.addHeader()         添加新注释头
  → 输出 JSON
```

---

## API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| `POST` | `/api/v1/convert` | 执行转换 `{versionMappingId, inputJson}` → `{outputJson}` |
| `GET/POST/PUT/DELETE` | `/api/v1/versions` | 版本 CRUD |
| `GET/POST/PUT/DELETE` | `/api/v1/version-mappings` | 版本映射 CRUD |
| `GET/POST/PUT/DELETE` | `/api/v1/type-mappings` | 类型映射 CRUD |
| `GET/POST/PUT/DELETE` | `/api/v1/global-type-replacements` | 全局类型替换 CRUD |
| `GET/POST/PUT/DELETE` | `/api/v1/nesting-rules` | 嵌套规则 CRUD |
| `GET/POST/PUT/DELETE` | `/api/v1/block-injections` | Block 注入规则 CRUD |
| `GET` | `/api/v1/version-mappings/{id}/full-config` | 获取完整配置（调试用） |

---

## 技术栈

**后端**
- Java 17 + Spring Boot 2.7.18
- MyBatis-Plus 3.5.5
- MySQL 8.0 + Jackson

**前端**
- Vue 3 + TypeScript + Vite
- Ant Design Vue 4
- Axios + Vue Router 4
