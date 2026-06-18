# 亲子活动记录系统 — 适度重构实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 修复 8 个已知问题并加强代码结构，保持 Spring Boot 2.7 + Thymeleaf + 原生 JS 技术栈不变

**Architecture:** 分层加固策略 — Controller 层加 `@Valid` 校验和统一异常处理，Service 层加业务校验和数据修复，Repository 层加备份机制和配置化路径，Model 层加注解规范化

**Tech Stack:** Java 8, Spring Boot 2.7.18, Thymeleaf, Jackson, ECharts, Bootstrap 5

## Global Constraints

- Java 8 兼容（不能使用 Java 9+ 语法如 `var`, `record`, `List.of`）
- 所有 JSON 数据存储在 `D:/code/DB/` 目录
- REST API 端点不变
- 前端 Thymeleaf 模板 HTML 不变（仅改 CSS）
- 必须能在现有 `start.bat` 下正常启动

---

### Task 1: 添加 Bean Validation 依赖

**Files:**
- Modify: `pom.xml:27-45`

**Interfaces:**
- Produces: `spring-boot-starter-validation` 在 classpath 中可用

- [ ] **Step 1: 在 pom.xml 的 dependencies 块中添加依赖**

在 `spring-boot-starter-web` 之后添加：

```xml
<!-- Bean Validation -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

- [ ] **Step 2: 运行 Maven 下载依赖**

```bash
cd D:/code/AICOD && mvn dependency:resolve -q
```

Expected: BUILD SUCCESS，无错误

- [ ] **Step 3: Commit**

```bash
git add pom.xml
git commit -m "chore: add spring-boot-starter-validation dependency"
```

---

### Task 2: 添加数据目录配置

**Files:**
- Modify: `src/main/resources/application.yml:16-21`

**Interfaces:**
- Produces: `app.data-dir` 属性可在 Spring Bean 中通过 `@Value` 注入

- [ ] **Step 1: 在 application.yml 末尾添加 app 配置**

在 `application.yml` 的 `logging:` 块之后添加：

```yaml
# 应用自定义配置
app:
  data-dir: D:/code/DB
```

- [ ] **Step 2: Commit**

```bash
git add src/main/resources/application.yml
git commit -m "chore: add app.data-dir configuration"
```

---

### Task 3: Model 层 — ActivityRecord 添加校验注解

**Files:**
- Modify: `src/main/java/com/parenting/model/ActivityRecord.java`

**Interfaces:**
- Produces: `ActivityRecord` 字段携带 `@NotNull` / `@NotBlank`，Spring Validation 可自动校验

- [ ] **Step 1: 添加 import 语句**

在文件头部的 import 块后面添加：

```java
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
```

- [ ] **Step 2: 给关键字段添加校验注解**

修改字段声明：

```java
@NotBlank(message = "ID 不能为空")
private String id;

@NotNull(message = "活动类型不能为空")
private ActivityType type;

@NotNull(message = "活动分类不能为空")
private ActivityCategory category;

@NotBlank(message = "孩子名字不能为空")
private String childName;
```

完整修改后的字段区域（只改有注解的行，其余不变）：

```java
public class ActivityRecord {
    @NotBlank(message = "ID 不能为空")
    private String id;
    
    @NotNull(message = "活动类型不能为空")
    private ActivityType type;
    
    @NotNull(message = "活动分类不能为空")
    private ActivityCategory category;
    
    private String description;
    private String location;
    private int durationMinutes;
    
    @NotBlank(message = "孩子名字不能为空")
    private String childName;
    
    private String mood;
    // ... 其余字段不变
```

- [ ] **Step 3: Commit**

```bash
git add src/main/java/com/parenting/model/ActivityRecord.java
git commit -m "feat: add validation annotations to ActivityRecord"
```

---

### Task 4: Model 层 — 其余 5 个 Record 添加校验注解

**Files:**
- Modify: `src/main/java/com/parenting/model/DietRecord.java`
- Modify: `src/main/java/com/parenting/model/MilkTeaRecord.java`
- Modify: `src/main/java/com/parenting/model/SleepRecord.java`
- Modify: `src/main/java/com/parenting/model/GrowthRecord.java`
- Modify: `src/main/java/com/parenting/model/MilestoneRecord.java`

**Interfaces:**
- Consumes: (无依赖其他任务)
- Produces: 5 个 Model 的关键字段可被 Spring Validation 校验

- [ ] **Step 1: DietRecord — 添加 import 和注解**

添加 import：

```java
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
```

修改字段：

```java
@NotBlank(message = "ID 不能为空")
private String id;

@NotNull(message = "饮食类型不能为空")
private DietType type;

@NotBlank(message = "孩子名字不能为空")
private String childName;
```

- [ ] **Step 2: MilkTeaRecord — 添加 import 和注解**

添加 import：

```java
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
```

修改字段：

```java
@NotBlank(message = "ID 不能为空")
private String id;

@NotNull(message = "奶茶类型不能为空")
private MilkTeaType type;

@NotBlank(message = "奶茶名称不能为空")
private String teaName;
```

- [ ] **Step 3: SleepRecord — 添加 import 和注解**

添加 import：

```java
import com.fasterxml.jackson.annotation.JsonIgnore;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
```

修改字段：

```java
@NotBlank(message = "ID 不能为空")
private String id;

@NotBlank(message = "孩子名字不能为空")
private String childName;

@NotNull(message = "睡眠质量不能为空")
private SleepQuality quality;
```

给 `getDurationMinutes()` 方法添加 `@JsonIgnore`：

```java
@JsonIgnore
public int getDurationMinutes() {
    if (sleepTime != null && wakeTime != null) {
        return (int) java.time.Duration.between(sleepTime, wakeTime).toMinutes();
    }
    return 0;
}
```

- [ ] **Step 4: GrowthRecord — 添加 import 和注解**

添加 import：

```java
import javax.validation.constraints.NotBlank;
```

修改字段：

```java
@NotBlank(message = "ID 不能为空")
private String id;

@NotBlank(message = "孩子名字不能为空")
private String childName;
```

- [ ] **Step 5: MilestoneRecord — 添加 import 和注解**

添加 import：

```java
import javax.validation.constraints.NotBlank;
```

修改字段：

```java
@NotBlank(message = "ID 不能为空")
private String id;

@NotBlank(message = "孩子名字不能为空")
private String childName;

@NotBlank(message = "里程碑标题不能为空")
private String title;
```

- [ ] **Step 6: Commit**

```bash
git add src/main/java/com/parenting/model/DietRecord.java src/main/java/com/parenting/model/MilkTeaRecord.java src/main/java/com/parenting/model/SleepRecord.java src/main/java/com/parenting/model/GrowthRecord.java src/main/java/com/parenting/model/MilestoneRecord.java
git commit -m "feat: add validation annotations to all model classes, @JsonIgnore on SleepRecord.durationMinutes"
```

---

### Task 5: JsonFileRepository — 添加备份机制

**Files:**
- Modify: `src/main/java/com/parenting/repository/JsonFileRepository.java:55-63`

**Interfaces:**
- Produces: `save()` 方法在写入前自动备份旧文件为 `.bak`

- [ ] **Step 1: 修改 save() 方法，写前备份**

将原来的 `save()` 方法：

```java
public synchronized void save() {
    try {
        dataFile.getParentFile().mkdirs();
        mapper.writerWithDefaultPrettyPrinter().writeValue(dataFile, data);
    } catch (IOException e) {
        log.error("保存数据文件失败: {}", dataFile.getAbsolutePath(), e);
    }
}
```

替换为：

```java
public synchronized void save() {
    try {
        dataFile.getParentFile().mkdirs();
        // 写入前备份旧文件
        if (dataFile.exists() && dataFile.length() > 0) {
            File backup = new File(dataFile.getAbsolutePath() + ".bak");
            java.nio.file.Files.copy(
                dataFile.toPath(), backup.toPath(),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING
            );
        }
        mapper.writerWithDefaultPrettyPrinter().writeValue(dataFile, data);
    } catch (IOException e) {
        log.error("保存数据文件失败: {}", dataFile.getAbsolutePath(), e);
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add src/main/java/com/parenting/repository/JsonFileRepository.java
git commit -m "feat: add backup before save in JsonFileRepository"
```

---

### Task 6: TrackingService — 注入配置 + 业务校验 + 数据修复

**Files:**
- Modify: `src/main/java/com/parenting/service/TrackingService.java`

**Interfaces:**
- Consumes: `app.data-dir` 配置属性（Task 2）, 带校验的 Model（Task 3-4）
- Produces: `addActivity`/`updateActivity` 自动校验 type-category 一致性; `repairData()` 修复历史脏数据
- Type signatures:
  - `TrackingService(@Value("${app.data-dir}") String dbPath)` — 构造函数注入
  - `private void validateActivityTypeCategory(ActivityRecord a)` — 校验方法
  - `public void repairData()` — 启动时数据修复

- [ ] **Step 1: 修改构造函数，注入配置路径并添加数据修复调用**

添加 import：

```java
import org.springframework.beans.factory.annotation.Value;
```

修改构造函数，用注入的 `dbPath` 替代硬编码：

```java
private final String dbPath;

public TrackingService(@Value("${app.data-dir}") String dbPath) {
    this.dbPath = dbPath;
    
    IdGetter<ActivityRecord>  activityId  = ActivityRecord::getId;
    IdSetter<ActivityRecord>  activitySet = (a, id) -> a.setId(id);
    IdGetter<DietRecord>      dietId      = DietRecord::getId;
    IdSetter<DietRecord>      dietSet     = (d, id) -> d.setId(id);
    IdGetter<MilkTeaRecord>   teaId       = MilkTeaRecord::getId;
    IdSetter<MilkTeaRecord>   teaSet      = (t, id) -> t.setId(id);
    IdGetter<SleepRecord>     sleepId     = SleepRecord::getId;
    IdSetter<SleepRecord>     sleepSet    = (s, id) -> s.setId(id);
    IdGetter<GrowthRecord>    growthId    = GrowthRecord::getId;
    IdSetter<GrowthRecord>    growthSet   = (g, id) -> g.setId(id);
    IdGetter<MilestoneRecord> milestoneId = MilestoneRecord::getId;
    IdSetter<MilestoneRecord> milestoneSet= (m, id) -> m.setId(id);

    this.activityRepo  = new JsonFileRepository<>(dbPath + "/activities.json",
        new TypeReference<List<ActivityRecord>>(){});
    this.dietRepo      = new JsonFileRepository<>(dbPath + "/diets.json",
        new TypeReference<List<DietRecord>>(){});
    this.milkTeaRepo   = new JsonFileRepository<>(dbPath + "/milkteas.json",
        new TypeReference<List<MilkTeaRecord>>(){});
    this.sleepRepo     = new JsonFileRepository<>(dbPath + "/sleeps.json",
        new TypeReference<List<SleepRecord>>(){});
    this.growthRepo    = new JsonFileRepository<>(dbPath + "/growths.json",
        new TypeReference<List<GrowthRecord>>(){});
    this.milestoneRepo = new JsonFileRepository<>(dbPath + "/milestones.json",
        new TypeReference<List<MilestoneRecord>>(){});
    
    // 启动时修复历史脏数据
    repairData();
}
```

删除原有的 `private static final String DB_PATH = "D:/code/DB";` 行。

- [ ] **Step 2: 添加 type-category 一致性校验方法**

在类末尾（最后一个 `}` 之前）添加：

```java
/**
 * 校验活动类型与分类的一致性：INDOOR 类型只能用 INDOOR_* 分类，OUTDOOR 同理
 */
private void validateActivityTypeCategory(ActivityRecord a) {
    if (a.getType() == null || a.getCategory() == null) return;
    String catName = a.getCategory().name();
    if (a.getType() == ActivityRecord.ActivityType.INDOOR) {
        if (!catName.startsWith("INDOOR_")) {
            throw new IllegalArgumentException(
                "室内活动不能选择户外分类：「" + a.getCategory().getLabel() + "」");
        }
    } else if (a.getType() == ActivityRecord.ActivityType.OUTDOOR) {
        if (!catName.startsWith("OUTDOOR_")) {
            throw new IllegalArgumentException(
                "户外活动不能选择室内分类：「" + a.getCategory().getLabel() + "」");
        }
    }
}
```

- [ ] **Step 3: 在 addActivity 和 updateActivity 中调用校验**

修改 `addActivity` 方法：

```java
public ActivityRecord addActivity(ActivityRecord a) {
    validateActivityTypeCategory(a);
    return activityRepo.add(a, ActivityRecord::setId);
}
```

修改 `updateActivity` 方法：

```java
public ActivityRecord updateActivity(String id, ActivityRecord a) {
    validateActivityTypeCategory(a);
    return activityRepo.update(id, a, ActivityRecord::getId);
}
```

- [ ] **Step 4: 添加数据修复方法**

在类末尾添加：

```java
/**
 * 启动时修复历史脏数据：
 * 1. 为 id=null 的记录补发 ID
 * 2. 修复 type-category 不匹配的记录（根据分类修正类型）
 */
public void repairData() {
    boolean repaired = false;
    
    for (ActivityRecord a : activityRepo.findAll()) {
        if (a.getId() == null || a.getId().isEmpty()) {
            String newId = java.util.UUID.randomUUID().toString().substring(0, 8);
            a.setId(newId);
            repaired = true;
        }
        // 修复 type-category 不匹配
        if (a.getType() != null && a.getCategory() != null) {
            String catName = a.getCategory().name();
            if (a.getType() == ActivityRecord.ActivityType.INDOOR && !catName.startsWith("INDOOR_")) {
                a.setType(ActivityRecord.ActivityType.INDOOR);
                repaired = true;
            } else if (a.getType() == ActivityRecord.ActivityType.OUTDOOR && !catName.startsWith("OUTDOOR_")) {
                a.setType(ActivityRecord.ActivityType.OUTDOOR);
                repaired = true;
            }
        }
    }
    
    if (repaired) {
        activityRepo.save();
    }
}
```

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/parenting/service/TrackingService.java
git commit -m "feat: inject dbPath config, add type-category validation, add data repair on startup"
```

---

### Task 7: ApiController — 添加 @Valid 校验

**Files:**
- Modify: `src/main/java/com/parenting/controller/ApiController.java`

**Interfaces:**
- Consumes: 带校验注解的 Model（Task 3-4）

- [ ] **Step 1: 添加 import**

```java
import javax.validation.Valid;
import org.springframework.web.bind.MethodArgumentNotValidException;
```

- [ ] **Step 2: 所有 @RequestBody 参数添加 @Valid**

修改以下方法签名：

```java
// 活动
@PostMapping("/activities")
public ActivityRecord addActivity(@Valid @RequestBody ActivityRecord a) { ... }

@PutMapping("/activities/{id}")
public ActivityRecord updateActivity(@PathVariable String id, @Valid @RequestBody ActivityRecord a) { ... }

// 饮食
@PostMapping("/diets")
public DietRecord addDiet(@Valid @RequestBody DietRecord d) { ... }

@PutMapping("/diets/{id}")
public DietRecord updateDiet(@PathVariable String id, @Valid @RequestBody DietRecord d) { ... }

// 奶茶
@PostMapping("/milkteas")
public MilkTeaRecord addMilkTea(@Valid @RequestBody MilkTeaRecord m) { ... }

@PutMapping("/milkteas/{id}")
public MilkTeaRecord updateMilkTea(@PathVariable String id, @Valid @RequestBody MilkTeaRecord m) { ... }

// 睡眠
@PostMapping("/sleeps")
public SleepRecord addSleep(@Valid @RequestBody SleepRecord s) { ... }

@PutMapping("/sleeps/{id}")
public SleepRecord updateSleep(@PathVariable String id, @Valid @RequestBody SleepRecord s) { ... }

// 成长
@PostMapping("/growths")
public GrowthRecord addGrowth(@Valid @RequestBody GrowthRecord g) { ... }

@PutMapping("/growths/{id}")
public GrowthRecord updateGrowth(@PathVariable String id, @Valid @RequestBody GrowthRecord g) { ... }

// 里程碑
@PostMapping("/milestones")
public MilestoneRecord addMilestone(@Valid @RequestBody MilestoneRecord m) { ... }

@PutMapping("/milestones/{id}")
public MilestoneRecord updateMilestone(@PathVariable String id, @Valid @RequestBody MilestoneRecord m) { ... }
```

共 12 个方法，每个 `@RequestBody` 前加 `@Valid`。

- [ ] **Step 3: Commit**

```bash
git add src/main/java/com/parenting/controller/ApiController.java
git commit -m "feat: add @Valid validation to all API endpoints"
```

---

### Task 8: 创建 GlobalExceptionHandler 统一异常处理

**Files:**
- Create: `src/main/java/com/parenting/controller/GlobalExceptionHandler.java`

**Interfaces:**
- Consumes: Spring MVC 异常机制
- Produces: 统一 JSON 错误响应格式 `{"error": "...", "message": "..."}`

- [ ] **Step 1: 创建文件**

新建 `src/main/java/com/parenting/controller/GlobalExceptionHandler.java`：

```java
package com.parenting.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 统一异常处理 — 将所有异常转换为友好的 JSON 响应
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 处理 @Valid 校验失败 */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleValidation(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .collect(Collectors.joining("; "));
        Map<String, String> body = new LinkedHashMap<>();
        body.put("error", "validation_failed");
        body.put("message", msg);
        return body;
    }

    /** 处理 JSON 格式错误 / 枚举反序列化失败 */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleBadJson(HttpMessageNotReadableException e) {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("error", "bad_request");
        body.put("message", "请求数据格式错误，请检查 JSON 格式和枚举值是否正确");
        log.warn("JSON parse error: {}", e.getMessage());
        return body;
    }

    /** 处理业务校验异常（如 type-category 不匹配） */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleIllegalArgument(IllegalArgumentException e) {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("error", "bad_request");
        body.put("message", e.getMessage());
        return body;
    }

    /** 兜底处理其他异常 */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, String> handleOther(Exception e) {
        log.error("Unexpected error", e);
        Map<String, String> body = new LinkedHashMap<>();
        body.put("error", "internal_error");
        body.put("message", "服务器内部错误，请稍后重试");
        return body;
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add src/main/java/com/parenting/controller/GlobalExceptionHandler.java
git commit -m "feat: add GlobalExceptionHandler for unified error responses"
```

---

### Task 9: CSS — 修复 FAB 按钮位置

**Files:**
- Modify: `src/main/resources/static/css/app.css`

**Interfaces:**
- Produces: FAB 在桌面端位于右下角 `bottom:28px`，移动端位于 `bottom:80px`（底部导航栏上方）

- [ ] **Step 1: 修改桌面端 FAB 位置**

找到 `.fab` 规则（约第 79 行），将 `top:72px` 改为 `bottom:28px`：

```css
.fab{position:fixed;bottom:28px;right:28px;width:56px;height:56px;border-radius:50%;background:var(--pink);color:#fff;border:none;font-size:1.5rem;box-shadow:0 4px 20px rgba(255,139,167,.4);cursor:pointer;transition:var(--transition);z-index:999;display:flex;align-items:center;justify-content:center}
```

改动：`top:72px` → `bottom:28px`

- [ ] **Step 2: 修改移动端 FAB 位置**

在 `@media(max-width:768px)` 块中，找到 `.fab` 规则，改为：

```css
.fab{width:48px;height:48px;bottom:80px!important;top:auto!important;right:16px;font-size:1.3rem;z-index:1001!important}
```

改动：`top:68px!important;bottom:auto!important` → `bottom:80px!important;top:auto!important`

- [ ] **Step 3: Commit**

```bash
git add src/main/resources/static/css/app.css
git commit -m "fix: move FAB to bottom-right, avoid mobile nav overlap"
```

---

### Task 10: Application.java — 更新启动日志

**Files:**
- Modify: `src/main/java/com/parenting/Application.java:20-22`

**Interfaces:**
- Consumes: `app.data-dir` 配置（Task 2）

- [ ] **Step 1: 修改启动日志以读取配置值**

添加 import：

```java
import org.springframework.core.env.Environment;
```

注入 Environment 并修改 `main()` 方法的启动日志：

```java
@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        ConfigurableApplicationContext ctx = SpringApplication.run(Application.class, args);
        String dbPath = ctx.getEnvironment().getProperty("app.data-dir", "D:/code/DB");
        String localIp = getLocalIp();
        System.out.println("\n========================================");
        System.out.println("  亲子活动记录系统 启动成功！");
        System.out.println("  本机访问: http://localhost:8080");
        if (localIp != null) {
            System.out.println("  手机访问: http://" + localIp + ":8080");
        }
        System.out.println("  数据目录: " + dbPath);
        System.out.println("========================================\n");
    }
    // ... getLocalIp() 不变
}
```

需要添加的 import：

```java
import org.springframework.context.ConfigurableApplicationContext;
```

- [ ] **Step 2: Commit**

```bash
git add src/main/java/com/parenting/Application.java
git commit -m "refactor: read data-dir from config in startup log"
```

---

### Task 11: 清除 activities.json 中的冗余 durationMinutes

**Files:**
- 直接编辑: `D:/code/DB/activities.json`（无需改 Java 代码）

- [ ] **Step 1: 备份后手动清理**

实际上这一步已由 Task 5 的 `repairData()` 方法在启动时**自动完成**（修复 `id: null` 和 type-category 不匹配）。而 `sleeps.json` 中的 `durationMinutes` 冗余字段由 Task 4 的 `@JsonIgnore` 解决—下次保存时不再写入。

**不需要手动编辑 JSON 文件**。应用重启后自动修复。

- [ ] **Step 2: Commit**（无代码改动，跳过）

---

### Task 12: 编译构建与验证

**Files:**
- 无修改

- [ ] **Step 1: 完整编译**

```bash
cd D:/code/AICOD && mvn clean package -DskipTests -q
```

Expected: `BUILD SUCCESS`，生成 `target/parenting-tracker-1.0.0.jar`

- [ ] **Step 2: 启动应用验证**

```bash
java -jar target/parenting-tracker-1.0.0.jar
```

检查启动日志输出：
- "数据目录: D:/code/DB" 正确显示
- 无 ERROR 日志
- `activities.json` 中 `id: null` 记录被自动修复

- [ ] **Step 3: 功能验证**

打开浏览器访问 `http://localhost:8080`，依次测试：

| 验证项 | 操作 | 预期 |
|--------|------|------|
| 首页加载 | 访问 `/` | 仪表盘正常显示 |
| 新增活动（正常） | 点击 + 按钮，填写必填项，保存 | 保存成功 |
| 新增活动（无孩子名） | 留空孩子名字，保存 | 返回 400 错误提示 |
| 类型校验 | 选户外 + 室内分类 | 返回错误提示 |
| 睡眠记录 | 新增一条睡眠 | `sleeps.json` 中无 `durationMinutes` 字段 |
| FAB 位置 | 移动端视角查看 | 按钮在右下角，不被导航栏遮挡 |
| 备份文件 | 修改数据后 | 存在 `.bak` 备份文件 |

- [ ] **Step 4: Commit（如有微调）**

```bash
git add -A && git commit -m "chore: final verification adjustments"
```
