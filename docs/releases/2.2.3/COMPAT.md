# 2.2.3 兼容方案

本版从兼容版 [2.2.2 定稿](https://github.com/SPV233e6/UPCPocket-LowAndroid-Compat/commit/350f0e155ea388a3b1c31fc98b5662cba7da50a5) 迁移。原版 [v2.2.2](https://github.com/dlam12138/UPCPocket/tree/74a4a34bdee8dd7a87762ed3a7f4ec3853cfe390) 与 [v2.2.3](https://github.com/dlam12138/UPCPocket/tree/2a8eb139551641d7f9e983a507d762192d480b04) 的[公开源码差异](https://github.com/dlam12138/UPCPocket/compare/v2.2.2...v2.2.3)共 29 个提交，新增 45 个文件，修改 99 个，没有删除或重命名。比较范围包括资源、测试、依赖、构建脚本和开发资料。

## 原版变化与兼容处理

| 范围 | 本版行为 |
| --- | --- |
| 课表 | 可以在未登录时按随包校历添加课程。自建课以 `timetable-custom-courses-v1.json` 独立保存，学校课表、配色与会话沿用原有文件。切换账号或刷新学校课表会保留自建课。检测到与学校课程重复或时间重叠时，可保留两门、仅移除自建课的冲突周或删除自建课。 |
| 首页与桌面 | 首页时间轴、今日、今明及本周课表接入自建课。本机课程不会伪造学校同步时间。「仅自建」表示当周只有本机课程，展示选项仍是「全部」和「仅看课程」，与[正式标签实现](https://github.com/dlam12138/UPCPocket/blob/v2.2.3/feature/timetable/src/main/kotlin/com/upcpocket/app/timetable/TimetableScreen.kt)一致。 |
| 学分与培养方案 | 在培养方案进度中手动归类待核课程，可调整或恢复。按年级、学院、专业、方向和课程标识保存，只参与本机估算。新增 2025 级材料科学与工程学院电子信息材料专业的目录、方案和来源信息。 |
| 座位、石光与 e站通 | 同步座位网格和筛选、数量和空态提示、石光活动详情格式与已结束活动过滤、石光「我的」未核验会话处理、e站通页面层次。没有把界面变化视为预约或在办事项解析修复。 |
| 专注、小石子与其他界面 | 专注记录删除后可撤销，未改变数据库结构。同步小石子运行状态动效、加载骨架、卡片和数字排版、夜间横幅、横向滚动提示及操作反馈。 |
| 校内服务与平面图 | 石光与教务在既有本地实现上按原版公开说明适配。更名为「古镇口教学楼平面图」，沿用卓越楼 A、B 栋。惟实楼 C2 没有公开图纸，入口会说明暂不可用。详见[本地实现和限制](OVERLAY.md)。 |

应用内周网格为「自建」标记单独排一行，避免在窄列上盖住课名。课表在应用内按原版并排展示重叠时段，桌面沿用兼容版[逐节课表](../2.2.2/UI-FIX.md)。原版本次对周组件渲染器的改动是补充仅有自建课时的提示，未提供新的逐节布局。旧系统的磨砂外观、尺寸选择、深浅色重绘、系统栏、玻璃材质与底栏交互、定位、文件保存、精确提醒和惟真隔离路径继续沿用。

## 构建与升级

- 正式包使用 `com.upcpocket.next.api29`、`2.2.3-api28` 和原版正式版的 versionCode 89，高于兼容版 2.2.2 的 80。最低 API 28，编译和目标 API 36。原长期签名覆盖升级，请勿先卸载。关于页继续从兼容版发布页手动更新。
- Gradle 8.13、Android Gradle Plugin 8.13.2、Kotlin 2.3.10，构建 JDK 21，Java/Kotlin 目标 17。两个原版标签之间没有运行库或版本目录升级。原版新增的电量模块调试依赖只用于展示截图，兼容版未引入该预览及其依赖。
- `compatFull` 使用 UPCPocketCore 0.4.0 并沿用本地接口。`publicOss` 与外部 `privateFull` 保留原版公开协议和 Core 0.4.1。外部私有发行构建增加 `c2.json` 完整性检查。三个构建必须分别调用，不能共用私有叠加层与签名目录。
- 上游截图预览、宣传素材、独立后端和外部资料生成脚本未引入兼容客户端。新增课表测试放在共用测试目录，同时覆盖本地与公开构建。

从仓库根目录运行，发行构建需自行配置本机长期签名。完整的测试范围见[测试记录](TESTING.md)。

```powershell
.\gradlew.bat checkModuleBoundaries :app:assembleCompatFullDebug
.\gradlew.bat :app:assembleCompatFullRelease
.\gradlew.bat testCompatFullDebugUnitTest :core:account-api:test :core:plugin-api:test :core:plugin-runtime:test :core:mcp-mobile:test :core:account:testDebugUnitTest :core:designsystem:testDebugUnitTest :core:platform:testDebugUnitTest :core:plugin-ui:testDebugUnitTest :feature:curriculum:testDebugUnitTest :feature:directory:testDebugUnitTest :feature:focus:testDebugUnitTest :feature:learning-platforms:testDebugUnitTest :feature:todo:testDebugUnitTest
.\gradlew.bat :app:assemblePublicOssDebug
```
