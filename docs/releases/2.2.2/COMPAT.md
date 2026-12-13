# 2.2.2 兼容版开发说明

基于 [上游 v2.2.2](https://github.com/dlam12138/UPCPocket/tree/74a4a34bdee8dd7a87762ed3a7f4ec3853cfe390) 和兼容版 2.2.1 的 `233f352` 开发。版本为 `2.2.2-api28`，versionCode 80，最低 API 28，目标 API 36。包名和原兼容版长期签名不变，升级时请保留应用数据。

## 源码与构建

上游于本轮开发中将部分校内接口与地图移出公开源码，见 [ADR 011](https://github.com/dlam12138/UPCPocket/blob/v2.2.2/docs/adr/011-public-source-closed-interfaces.md)。根据两个正式标签的文件差异迁入功能，并参考拆分前的 [52a145c](https://github.com/dlam12138/UPCPocket/tree/52a145c) 和分层后的 [3c63b27](https://github.com/dlam12138/UPCPocket/tree/3c63b27) 区分业务变更和接口迁移。未使用官方私有源码。

| 构建 | 目的和来源 |
| --- | --- |
| `compatFull` | 兼容版实际发行构建，包名 `com.upcpocket.next.api29`。保留兼容版 2.2.1 原有学校业务、登录、地图、楼层图和连接保护，复用拆分前的只读助手工具。继续使用与这些实现匹配的 UPCPocketCore 0.4.0。 |
| `publicOss` | 上游公开接口与离线资源，Core 0.4.1。额外使用 `.oss` 标识区分安装，避免覆盖原有联网版。 |
| `privateFull` | 上游外部叠加层入口。保留独立任务、配置及完整性检查，无授权叠加层时不可构建。 |

共用代码在各模块 `src/main`，本地继承实现与测试分别在 `src/compatFull`、`src/testCompatFull`。上游拆分后公开和私有构建共用的差异代码放在 `src/upstream/kotlin`，独立公开实现与测试按上游放在 `src/publicOss`、`src/testPublicOss`。不要用旧接口或本地占位文件冒充官方完整叠加层。各构建分开执行，使用完整任务名，避免混用 Core。保留 JDK 21、Gradle 8.13、AGP 8.13.2、Kotlin 2.3.10 和 JVM 17。

```powershell
.\gradlew.bat checkModuleBoundaries :app:assembleCompatFullDebug
.\gradlew.bat testCompatFullDebugUnitTest :core:mcp-mobile:test :feature:curriculum:testDebugUnitTest
.\gradlew.bat :app:assembleCompatFullRelease
.\gradlew.bat :app:assemblePublicOssDebug
```

发行构建需要本机签名配置，配置与私钥均不进入源码。调试和基准构建使用独立安装身份。应用内继续提供兼容仓库手动下载、复制及校验入口。发布时应同时上传 APK 和 SHA256SUMS.txt。

## 产品变化与限制

- 接入小石子的对话、模型配置、会话历史、工具调用、校历和培养方案查询，保留历史版校园只读能力。模型请求需自行配置服务商与 API Key。对话会发给所选服务商，开启「仅本机个人数据」可避免把个人工具结果回传给模型。不要输入学校密码、验证码或 API Key 到对话中。
- 官方私有的 `grades.read` 对接代码在本地缺失。兼容构建在 [GradesAssistantPlaceholder.kt](../../../app/src/compatFull/java/com/upcpocket/app/core/GradesAssistantPlaceholder.kt) 明确返回不可用，既不访问账号，也不发起成绩同步。原「成绩与学分」页面和培养方案进度继续可用。以后接入需验证当前账号绑定、仅读本机已同步快照、筛选、敏感字段过滤、隐私开关与切号清理。
- 迁入 2026–2027 学年离线月历、教学周卡片、2023 级培养方案和目标进度联动、东营筛选及值班电话。同步教室四列网格、古镇口电量界面、首页概览缓存修复、纪念日字号、诗句与蓝白预设。备案公示明确标注原版来源。
- 今日、今明和本周课表组件接入个人日程和有日期的未完成待办，桌面可能显示标题。新增磨砂样式和周切换。API 28–30 使用独立布局资源 ID、圆角颜色资源和旧版文字着色，系统深浅色变化时触发本地重绘。API 31 以上保留上游宿主解析路径。今明课表保留旧系统横竖屏尺寸处理。
- 惟真按登录窗口和课程窗口区分资源来源。原生 profile 和低版本专用进程都对 Service Worker 应用限制。保持账号检查、进程退出后持锁清理、资源数 1..2000 和单门 11 秒总时限。未获有效结果仍跳过，零资源不算完成。

验收详见 [本版测试说明](TESTING.md)。原版私有实现无法逐行比对，不能据此断言联网行为与原版发行 APK 完全一致。
