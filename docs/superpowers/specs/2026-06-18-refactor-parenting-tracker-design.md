# 亲子活动记录系统 — 适度重构设计文档

**日期**: 2026-06-18  
**状态**: 已确认  
**范围**: 适度重构 — 修复 bug + 改进代码结构，保持 Spring Boot + Thymeleaf 技术栈

---

## 一、背景

"亲子活动记录系统" 是一个单用户家庭活动追踪工具，包含活动、饮食、奶茶、睡眠、成长、里程碑 6 大模块，数据以 JSON 文件形式存储在 `D:/code/DB/` 下。

现有代码功能基本可用，但存在以下问题需要修复和改进。

## 二、发现的问题

### 2.1 数据层问题
| # | 问题 | 严重程度 |
|---|------|---------|
| 1 | `activities.json` 中有 2 条记录 `id: null`，ID 未正确生成 | 中 |
| 2 | 记录 `683ce344` 的 `type=OUTDOOR` 但 `category=INDOOR_PLAYGROUND`，数据不一致 | 中 |
| 3 | `SleepRecord.getDurationMinutes()` 计算属性被 Jackson 序列化进 JSON，产生冗余字段 | 低 |

### 2.2 代码层问题
| # | 问题 | 严重程度 |
|---|------|---------|
| 4 | DB 路径 `D:/code/DB` 硬编码在 `TrackingService.java` | 中 |
| 5 | 后端 API 对输入数据没有校验（必填字段、枚举值、类型-分类一致性） | 高 |
| 6 | JSON 文件加载失败时静默返回空列表，可能丢失数据 | 中 |
| 7 | 没有统一异常处理，API 错误返回格式不友好 | 低 |
| 8 | 列表页 FAB 新增按钮在移动端被底部导航栏遮挡，且位置不合理（顶部） | 中 |

## 三、重构方案

### 3.1 总体策略

采用「分层加固」策略，逐层增强而不改变核心架构：

```
前端 (不变)
  ↓ REST API
Controller 层 → + @Valid 校验, + @ControllerAdvice 统一异常处理
  ↓
Service 层   → + 业务校验（类型-分类一致性）, + 数据修复逻辑
  ↓
Repository 层 → + 配置化 DB 路径, + 启动数据修复, + 保存前备份
  ↓
JSON 文件 (D:/code/DB/)
```

### 3.2 具体改动

#### 改动 1: 添加 Spring Boot Validation 依赖
- `pom.xml`: 添加 `spring-boot-starter-validation`

#### 改动 2: Model 层增强
- 所有 6 个 Model 的关键字段添加 `@NotBlank` / `@NotNull` 注解
- `SleepRecord.getDurationMinutes()` 添加 `@JsonIgnore` 防止序列化
- 保留 Java 8 兼容性（不使用 record）

#### 改动 3: Controller 层增强
- `ApiController`: 所有 `@RequestBody` 参数添加 `@Valid`
- 在 `addActivity`/`updateActivity` 中校验 type 与 category 的一致性
- 新增 `GlobalExceptionHandler` (`@ControllerAdvice`) 处理:
  - `MethodArgumentNotValidException` → 400 + 友好提示
  - `HttpMessageNotReadableException` → 400 (JSON 格式错误, 枚举反序列化失败)
  - `Exception` → 500 兜底

#### 改动 4: Service 层增强
- `TrackingService`:
  - 通过 `@Value("${app.data-dir}")` 注入 DB 路径
  - `addActivity`/`updateActivity` 方法中增加 type-category 一致性校验
  - 新增 `repairData()` 方法: 启动时自动修复 `id=null` 和不匹配记录

#### 改动 5: Repository 层增强
- `JsonFileRepository`:
  - `save()` 操作前，将旧文件重命名为 `.bak` 备份
  - 加载失败时记录 ERROR 日志但不丢弃已有内存数据

#### 改动 6: 配置化
- `application.yml`: 添加 `app.data-dir: D:/code/DB`
- `Application.java`: 启动日志引用配置值

#### 改动 7: FAB 按钮位置修复
- `app.css`: 移动端 FAB 从顶部移到右下角（bottom: 80px），避免被底部导航栏遮挡
- 桌面端也调整到右下角（bottom: 28px），符合 Material Design FAB 惯例
- 确保 `z-index: 1001` 始终高于底部导航栏（z-index: 999）

#### 改动 8: 历史数据修复
- 修复 `activities.json` 中 2 条 `id: null` 记录，自动生成 ID
- 修复 1 条 type/category 不匹配记录

### 3.3 不变的部分
- 前端 Thymeleaf 模板 JS 代码逻辑**不做改动**
- REST API 端点不变
- 页面路由不变
- 数据 JSON 格式保持兼容

## 四、影响范围

### 修改的文件
| 文件 | 改动类型 |
|------|---------|
| `pom.xml` | 添加 1 个依赖 |
| `application.yml` | 添加 1 行配置 |
| `Application.java` | 修改启动日志 |
| 6 个 Model 类 | 添加校验注解 + `@JsonIgnore` |
| `ApiController.java` | 添加 `@Valid` + 业务校验 |
| `TrackingService.java` | 注入配置 + 校验 + 数据修复 |
| `JsonFileRepository.java` | 配置化 + 备份 + 修复 |
| `GlobalExceptionHandler.java` | **新增文件** |
| `app.css` | FAB 位置修复 |

### 不受影响的文件
- 所有 `src/main/resources/templates/*.html`
- `src/main/resources/static/**`
- `WebController.java`
- `StatisticsService.java`
- `start.bat`

## 五、风险与回滚

- **风险**: 重构引入新 bug 导致数据损坏
- **缓解**: Repository 的 `save()` 操作前自动备份旧文件为 `.bak`，可随时恢复
- **回滚**: 重新编译旧的代码即可，JSON 数据文件格式保持兼容

## 六、验收标准

1. 应用正常启动，访问 `http://localhost:8080` 正常
2. 6 个模块的增删改查均正常工作
3. 提交不合法数据（空 childName 等）时返回 400 错误提示
4. 提交 type=OUTDOOR + category=INDOOR_PLAYGROUND 时被后端拒绝
5. `sleeps.json` 中不再出现 `durationMinutes` 字段
6. `activities.json` 中不再有 `id: null` 的记录
7. 数据目录下存在 `.bak` 备份文件
8. 移动端 FAB 按钮位于右下角，不被底部导航栏遮挡
