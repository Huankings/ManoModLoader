# HarpyModLoader 开发说明

## 当前工程与依赖

- 当前工程位于 `D:\哈比快车最新源码\harpymodloader\HarpyModLoader1`，使用 Minecraft 1.21.1、Yarn 映射和 Java 21。
- Wathe 工程位于 `D:\哈比快车最新源码\wathe\Wathe - 副本1`。开发前读取本项目 README、Wathe AGENTS 和相关 API 源码。
- Wathe 本地依赖由 `tmm_version` 决定，当前固定文件为 `libs/wathe-1.3.4-1.21.1.jar`。

## 职责位置

- `client/instinct/HarpyInstinctHandlers` 聚合本能注册，观察者规则放在 `client/instinct/observer`，杀手中立规则放在 killer 包。
- `client/role_name/HarpyRoleNameHudHandlers` 聚合准心注册，具体职业详情、阵营、尸体和同伙逻辑放在各自 handler。
- `api/neutral/NeutralRoleCategoryApi` 公开中立细分类，注册顺序遵循 id、priority 和 PASS 语义。
- 分配规则与词条初始化继续使用现有 assignment API 及 bootstrap 职责划分。

## 观察者显示身份

- 观察者资格统一使用 Wathe `GameFunctions.isPlayerSpectatingOrCreative`。特殊存活旁观继续使用存活视角。
- `ObserverRoleColorInstinctHandler` 在观察者最高级本能规则中调用 Wathe `ObserverRoleDisplayApi.resolvePlayerDisplay`。显示身份覆盖在 Wathe 独立注册表内按 priority 执行。
- `ObserverRoleDetailsHudHandler` 使用 `TargetLineContext.targetRole()` 与 `detailsSourceUuid()` 读取显示职业和对应身体词条。组合格式为 `职业[词条][词条]`，每个词条及其中括号使用自身颜色。
- `NeutralAffiliationHudHandler` 使用同一上下文中的显示职业解析阵营。Wathe 保留 `TargetLineContext` 的旧三参数构造入口。
- 关系信息使用 `RoleNameHudApi.registerAdditionalLine` 返回文字、颜色、缩放和 Placement，由 Wathe 动态排版。
- 尸体验尸职业和词条读取尸体生成时快照。灵媒的召唤前尸体透视色通过 Wathe 的独立尸体颜色接口处理。

## 注释、文档与构建

修改和关键接入位置使用中文注释，新增数值常量逐项说明。API 调整同步更新本项目 README、AGENTS 与受影响项目文档。

按 Wathe、HarpyModLoader、NoellesRoles 的顺序构建并传递最新非 sources jar。Harpy 使用工程根目录的 `./gradlew.bat build`。回归关注非存活观察者、特殊存活旁观、词条来源及旧构造入口兼容性。
