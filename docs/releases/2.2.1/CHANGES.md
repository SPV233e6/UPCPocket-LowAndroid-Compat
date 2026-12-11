# 2.2.1 逐文件迁移清单

> 最终收尾更新（2026-12-11）：真机修复、WebView 独立进程回退、用户接受的读取限制及最终测试状态以 [FINAL.md](FINAL.md) 为准。下文为初轮迁移/模拟器报告，保留其历史结论。

以旧兼容提交 `7f0b89f` 为基础合并上游 `9e584bc`，不是用原版覆盖后仅修改 minSdk。审计范围为产品源码、构建配置与许可证；完整机器清单及内容摘要见 [source-audit.json](evidence/source-audit.json)。

## 新增适配与冲突处理

| 位置 | 最终处理 |
| --- | --- |
| CompatDockGesture、AppNav、LodyBottomDock | 静态玻璃底栏仍支持拖动、越槽触感回调、松手切页、取消和 RTL；点击交给子项处理 |
| CommaGlassMaterial | RuntimeShader 的构造、Compose 缓存类型转换和绘制完整隔离到 API 33 专用函数，修复 API 28 Release 实测崩溃 |
| Theme、AppearanceScreen、GlassWindows、TodoScreen | 合并新主题、保留旧系统动态色保护和无动画弹层路径 |
| UpdateSection、CompatReleaseLinks、UpdateControllerFactory | 兼容仓库发布页、当前版本下载/复制/校验链接；生产不启用原版 OTA |
| UpdateInstallation、UpdateInstaller | API 28 不读取 isCommitted、不自动放弃未知会话；保留显式取消及结果校验，PendingIntent 按版本处理 |
| CommunitySupportSection | 保留 API 28 图片保存，合并 QQ 入口和上游资源优化 |
| app/build.gradle.kts、集中构建配置 | minSdk 28、67 / 2.2.1-api28、长期发行身份；Debug 独立包；新增模块纳入边界检查 |
| gradle.properties、libs.versions.toml | 保持 AGP 8.13.2 工具链，迁入兼容的资源优化配置及新依赖 |
| 自动测试 | 新增旧系统手势、链接、安装会话保护和主题回归；宿主插件数量由 15 校正为实际上游的 17 |

新增惟真、三平台离线作业、双校区电量及历史、空闲教室、课表、校园卡诊断、宽屏布局、诗句与上游优化均按上游迁移。完整保留源码不等同于所有真实账号/在线服务均已验收，边界见 [TESTING.md](TESTING.md)。根 LICENSE 同步上游 AGPL-3.0，保留第三方声明。

## 与上游不同的文件

审计计数：924 个文件与上游一致，27 个继承旧兼容内容，15 个合并适配，10 个新增兼容改动，7 个 Agent 指引沿用兼容仓库不纳入的策略。分类反映三方内容比较，不代表新建文件数量。未列出的上游一致文件可通过源码归档与交接补丁复核。

| 文件 | 分类 |
| --- | --- |
| `app/AGENTS.md` | 未迁入 Agent 指引 |
| [app/build.gradle.kts](../../../app/build.gradle.kts) | 合并适配 |
| [app/src/main/java/com/upcpocket/app/ui/about/CommunitySupportSection.kt](../../../app/src/main/java/com/upcpocket/app/ui/about/CommunitySupportSection.kt) | 合并适配 |
| [app/src/main/java/com/upcpocket/app/ui/about/UpdateSection.kt](../../../app/src/main/java/com/upcpocket/app/ui/about/UpdateSection.kt) | 合并适配 |
| [app/src/main/java/com/upcpocket/app/ui/nav/AppNav.kt](../../../app/src/main/java/com/upcpocket/app/ui/nav/AppNav.kt) | 新增兼容改动 |
| [app/src/main/java/com/upcpocket/app/ui/nav/CompatDockGesture.kt](../../../app/src/main/java/com/upcpocket/app/ui/nav/CompatDockGesture.kt) | 新增兼容改动 |
| [app/src/main/java/com/upcpocket/app/ui/nav/LodyBottomDock.kt](../../../app/src/main/java/com/upcpocket/app/ui/nav/LodyBottomDock.kt) | 新增兼容改动 |
| [app/src/main/java/com/upcpocket/app/ui/settings/AppearanceScreen.kt](../../../app/src/main/java/com/upcpocket/app/ui/settings/AppearanceScreen.kt) | 合并适配 |
| [app/src/main/java/com/upcpocket/app/update/CompatReleaseLinks.kt](../../../app/src/main/java/com/upcpocket/app/update/CompatReleaseLinks.kt) | 新增兼容改动 |
| [app/src/main/java/com/upcpocket/app/update/UpdateControllerFactory.kt](../../../app/src/main/java/com/upcpocket/app/update/UpdateControllerFactory.kt) | 合并适配 |
| [app/src/main/java/com/upcpocket/app/update/UpdateInstallation.kt](../../../app/src/main/java/com/upcpocket/app/update/UpdateInstallation.kt) | 新增兼容改动 |
| [app/src/main/java/com/upcpocket/app/update/UpdateInstaller.kt](../../../app/src/main/java/com/upcpocket/app/update/UpdateInstaller.kt) | 合并适配 |
| [app/src/main/java/com/upcpocket/app/widget/TodoWidgetCompleteReceiver.kt](../../../app/src/main/java/com/upcpocket/app/widget/TodoWidgetCompleteReceiver.kt) | 继承旧兼容 |
| [app/src/main/java/com/upcpocket/app/widget/WidgetIntents.kt](../../../app/src/main/java/com/upcpocket/app/widget/WidgetIntents.kt) | 继承旧兼容 |
| [app/src/main/java/com/upcpocket/app/widget/WidgetUpdates.kt](../../../app/src/main/java/com/upcpocket/app/widget/WidgetUpdates.kt) | 继承旧兼容 |
| [app/src/main/res/values/strings.xml](../../../app/src/main/res/values/strings.xml) | 继承旧兼容 |
| [app/src/test/java/com/upcpocket/app/core/HostPluginFaultIsolationTest.kt](../../../app/src/test/java/com/upcpocket/app/core/HostPluginFaultIsolationTest.kt) | 新增兼容改动 |
| [app/src/test/java/com/upcpocket/app/ui/about/CompatUpdateSectionTest.kt](../../../app/src/test/java/com/upcpocket/app/ui/about/CompatUpdateSectionTest.kt) | 合并适配 |
| [app/src/test/java/com/upcpocket/app/ui/nav/AppNavFadeTest.kt](../../../app/src/test/java/com/upcpocket/app/ui/nav/AppNavFadeTest.kt) | 合并适配 |
| [app/src/test/java/com/upcpocket/app/ui/nav/CompatDockGestureTest.kt](../../../app/src/test/java/com/upcpocket/app/ui/nav/CompatDockGestureTest.kt) | 新增兼容改动 |
| [app/src/test/java/com/upcpocket/app/update/CompatInstallationTest.kt](../../../app/src/test/java/com/upcpocket/app/update/CompatInstallationTest.kt) | 新增兼容改动 |
| [app/src/test/java/com/upcpocket/app/update/UpdateManifestParserTest.kt](../../../app/src/test/java/com/upcpocket/app/update/UpdateManifestParserTest.kt) | 合并适配 |
| [app/src/test/java/com/upcpocket/app/widget/WidgetSizeTest.kt](../../../app/src/test/java/com/upcpocket/app/widget/WidgetSizeTest.kt) | 继承旧兼容 |
| [build.gradle.kts](../../../build.gradle.kts) | 继承旧兼容 |
| `core/AGENTS.md` | 未迁入 Agent 指引 |
| [core/designsystem/build.gradle.kts](../../../core/designsystem/build.gradle.kts) | 继承旧兼容 |
| [core/designsystem/src/main/kotlin/com/upcpocket/app/designsystem/WidgetRenderSupport.kt](../../../core/designsystem/src/main/kotlin/com/upcpocket/app/designsystem/WidgetRenderSupport.kt) | 继承旧兼容 |
| [core/designsystem/src/main/kotlin/com/upcpocket/app/ui/components/CommaGlassMaterial.kt](../../../core/designsystem/src/main/kotlin/com/upcpocket/app/ui/components/CommaGlassMaterial.kt) | 新增兼容改动 |
| [core/designsystem/src/main/kotlin/com/upcpocket/app/ui/components/GlassWindows.kt](../../../core/designsystem/src/main/kotlin/com/upcpocket/app/ui/components/GlassWindows.kt) | 合并适配 |
| [core/designsystem/src/main/kotlin/com/upcpocket/app/ui/theme/Theme.kt](../../../core/designsystem/src/main/kotlin/com/upcpocket/app/ui/theme/Theme.kt) | 合并适配 |
| [core/designsystem/src/test/kotlin/com/upcpocket/app/ui/components/CampusMotionTest.kt](../../../core/designsystem/src/test/kotlin/com/upcpocket/app/ui/components/CampusMotionTest.kt) | 合并适配 |
| [core/designsystem/src/test/kotlin/com/upcpocket/app/ui/theme/ThemeStyleCompositionTest.kt](../../../core/designsystem/src/test/kotlin/com/upcpocket/app/ui/theme/ThemeStyleCompositionTest.kt) | 新增兼容改动 |
| [core/upc-auth/src/main/kotlin/com/upcpocket/app/upcauth/SingleRequestConnectionRecovery.kt](../../../core/upc-auth/src/main/kotlin/com/upcpocket/app/upcauth/SingleRequestConnectionRecovery.kt) | 继承旧兼容 |
| [core/upc-auth/src/main/kotlin/com/upcpocket/app/upcauth/UpcAuthTransport.kt](../../../core/upc-auth/src/main/kotlin/com/upcpocket/app/upcauth/UpcAuthTransport.kt) | 继承旧兼容 |
| [core/upc-auth/src/main/kotlin/com/upcpocket/app/upcauth/UpcChaoxingAuthenticator.kt](../../../core/upc-auth/src/main/kotlin/com/upcpocket/app/upcauth/UpcChaoxingAuthenticator.kt) | 继承旧兼容 |
| [core/upc-auth/src/main/kotlin/com/upcpocket/app/upcauth/UpcJwxtAuthenticator.kt](../../../core/upc-auth/src/main/kotlin/com/upcpocket/app/upcauth/UpcJwxtAuthenticator.kt) | 继承旧兼容 |
| [core/upc-auth/src/main/kotlin/com/upcpocket/app/upcauth/UpcLibraryAuthenticator.kt](../../../core/upc-auth/src/main/kotlin/com/upcpocket/app/upcauth/UpcLibraryAuthenticator.kt) | 继承旧兼容 |
| [core/upc-auth/src/test/kotlin/com/upcpocket/app/upcauth/UpcAuthTransportTest.kt](../../../core/upc-auth/src/test/kotlin/com/upcpocket/app/upcauth/UpcAuthTransportTest.kt) | 继承旧兼容 |
| `feature/AGENTS.md` | 未迁入 Agent 指引 |
| [feature/campusmap/src/main/kotlin/com/upcpocket/app/campusmap/CampusMapLocation.kt](../../../feature/campusmap/src/main/kotlin/com/upcpocket/app/campusmap/CampusMapLocation.kt) | 继承旧兼容 |
| `feature/card/AGENTS.md` | 未迁入 Agent 指引 |
| [feature/card/src/main/kotlin/com/upcpocket/app/widget/CardWidgetRenderer.kt](../../../feature/card/src/main/kotlin/com/upcpocket/app/widget/CardWidgetRenderer.kt) | 继承旧兼容 |
| [feature/jwxt/src/main/kotlin/com/upcpocket/app/jwxt/data/JwxtHttpClient.kt](../../../feature/jwxt/src/main/kotlin/com/upcpocket/app/jwxt/data/JwxtHttpClient.kt) | 继承旧兼容 |
| `feature/library/AGENTS.md` | 未迁入 Agent 指引 |
| [feature/library/src/main/kotlin/com/upcpocket/app/ui/library/ChaoxingSeatScreen.kt](../../../feature/library/src/main/kotlin/com/upcpocket/app/ui/library/ChaoxingSeatScreen.kt) | 继承旧兼容 |
| [feature/power/src/main/kotlin/com/upcpocket/app/widget/PowerWidgetRenderer.kt](../../../feature/power/src/main/kotlin/com/upcpocket/app/widget/PowerWidgetRenderer.kt) | 继承旧兼容 |
| `feature/timetable/AGENTS.md` | 未迁入 Agent 指引 |
| `feature/todo/AGENTS.md` | 未迁入 Agent 指引 |
| [feature/todo/src/main/kotlin/com/upcpocket/app/todo/TodoWidgetRenderer.kt](../../../feature/todo/src/main/kotlin/com/upcpocket/app/todo/TodoWidgetRenderer.kt) | 继承旧兼容 |
| [feature/todo/src/main/kotlin/com/upcpocket/app/todo/reminder/TodoAlarmScheduler.kt](../../../feature/todo/src/main/kotlin/com/upcpocket/app/todo/reminder/TodoAlarmScheduler.kt) | 继承旧兼容 |
| [feature/todo/src/main/kotlin/com/upcpocket/app/todo/reminder/TodoReminderAccess.kt](../../../feature/todo/src/main/kotlin/com/upcpocket/app/todo/reminder/TodoReminderAccess.kt) | 继承旧兼容 |
| [feature/todo/src/main/kotlin/com/upcpocket/app/ui/todo/TodoScreen.kt](../../../feature/todo/src/main/kotlin/com/upcpocket/app/ui/todo/TodoScreen.kt) | 合并适配 |
| [feature/todo/src/main/res/layout-v31/widget_todo_completion_control.xml](../../../feature/todo/src/main/res/layout-v31/widget_todo_completion_control.xml) | 继承旧兼容 |
| [feature/todo/src/main/res/layout/widget_todo.xml](../../../feature/todo/src/main/res/layout/widget_todo.xml) | 继承旧兼容 |
| [feature/todo/src/main/res/layout/widget_todo_completion_control.xml](../../../feature/todo/src/main/res/layout/widget_todo_completion_control.xml) | 继承旧兼容 |
| [feature/todo/src/test/kotlin/com/upcpocket/app/todo/TodoWidgetRendererTest.kt](../../../feature/todo/src/test/kotlin/com/upcpocket/app/todo/TodoWidgetRendererTest.kt) | 继承旧兼容 |
| [gradle.properties](../../../gradle.properties) | 合并适配 |
| [gradle/libs.versions.toml](../../../gradle/libs.versions.toml) | 合并适配 |
| [gradle/wrapper/gradle-wrapper.properties](../../../gradle/wrapper/gradle-wrapper.properties) | 继承旧兼容 |
