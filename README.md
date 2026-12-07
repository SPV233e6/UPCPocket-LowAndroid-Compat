<div align="center">

# UPC Pocket 低版本安卓兼容版

基于 [UPC Pocket](https://github.com/dlam12138/UPCPocket)，最低支持 **Android 9（API 28）**。

[**下载兼容版 APK**](https://github.com/SPV233e6/UPCPocket-LowAndroid-Compat/releases) · [2.2.0 兼容方案与验收](docs/releases/2.2.0/COMPAT.md) · [上游用户手册](https://github.com/dlam12138/UPCPocket/blob/v2.2.0/docs/USER-GUIDE.md) · [上游隐私说明](https://github.com/dlam12138/UPCPocket/blob/v2.2.0/docs/PRIVACY.md)

</div>

开发资料按版本归档，目录及共用文件说明见[开发文档索引](docs/README.md)。

当前源码基于上游 **2.2.0**，兼容版版本号为 `2.2.0-api28`（56）。校园网追加测试及 12-07 人工验收已收尾，保留下文列出的已知问题。详见[人工验收清单](docs/releases/2.2.0/MANUAL.md)及[追加验收](docs/releases/2.2.0/CAMPUS.md)；已公开发布的版本与下载附件以本仓库 Releases 为准。

## 2.2.0 更新

| 功能 | 变化 |
| --- | --- |
| 教务系统 | 服务页新增只读教务工作台，按需查询成绩明细、考试等级、学业方案、教务周历、选课进度、教室排课、学籍毕业及教务通知。需要本人学校账号和可访问学校服务的网络。选课、报名及申请仍在学校网页办理。 |
| 公开培养方案 | 免登录离线查看 2024–2026 级培养方案，按年级、学院、专业筛选，查询课程、建议学期、学分结构及培养要求。内置资料是版本快照，以学校正式文件为准。 |
| 校园通讯录 | 增加教师名录，可按学院和关键词查找公开资料；学校网页入口需要网络。 |
| 首页与外观 | 首页布局、校园卡和导航交互更新，增加“石油大学”风格、首页设置及独立校园卡背景。 |
| 课表与校园卡 | 课表优先显示本机缓存，需要更新时主动刷新。校园卡增加余额详情、历史与消费汇总。 |
| 既有功能 | 保留成绩与学分、卓越楼离线平面图、两校区地图、待办与个人日程、专注计时、校园服务和桌面组件。 |

上述功能来自上游，本仓库集中维护旧 Android 兼容性。校园网查询、数据对账、付款与实际预约的本轮验证范围见验收记录。

## 安装与升级

1. 打开本仓库 Releases，在 Assets 中下载兼容版 `.apk`，不要下载自动生成的源码 ZIP 来安装。
2. 已安装本仓库 2.0.9、2.1.0 或 2.1.1 兼容版时，可使用同一发行签名的新版 APK **覆盖安装**。无需先卸载；卸载会清除本机数据。本轮实际覆盖测试的起点为 2.1.1。
3. 首次使用可在设置中保存本人学校账号，在课表页主动刷新。已同步内容可离线查看；联网查询受学校网络、账号和服务状态影响。

兼容版包名保持 `com.upcpocket.next.api29`，名称为“UPC Pocket 兼容版”。包名中的 `api29` 是历史命名，实际最低系统为 API 28。与原版可并存，两者的数据及签名独立，不能互相覆盖升级。鸿蒙设备需要具有相应 Android 应用兼容能力；“鸿蒙 3”这一名称本身不能替代 API 等级检查。

本发行线采用**手动下载 APK 更新**。“关于 → 兼容版更新”打开本仓库发布页，不使用原版的自动更新清单。

## 旧系统适配

- Android 9–11 保留固定浅深配色和预设颜色；壁纸动态取色从 Android 12 起可用。
- 保留旧系统桌面组件的文字着色、待办点击及今明课表尺寸处理。
- 精确闹钟授权、定位、图片保存、系统栏和安装回调按系统能力调用。
- 2.2.0 补齐关闭动画时的底部弹层兼容接口，并隔离原版更新源。
- 教务及图书馆认证允许连接失败时尝试其他地址，发送 HTTP 后阻止自动重放；不关闭证书校验。

API 28/29 的验证不能代替所有机型验收。提醒是否准时还受系统通知权限及厂商后台管理影响；校园网未通过项和需要人工核验的项目单独列在[验收记录](docs/releases/2.2.0/COMPAT.md)。

最终 Release、模块边界和签名检查通过；1,933 项测试中 1,931 通过、2 项真实网络用例跳过。已在 API 28 模拟器及鸿蒙 3 / API 29 真机验证安装、离线缓存、主题、弹层、课表组件及 USB 供电解锁条件下自然跨午夜换日。人工续测确认唐岛湾预约/取消及记录、成绩对账、课表与组件、余额/电量、普通锁屏提醒、定位路线查询和大字体所测页面正常。

**已知未通过：** 超星东区预约验证页闪回、求是提交后退出登录、e站通在办加载失败，以及重启后锁屏提醒延迟至手动解锁（启动管理三项已开启）。另有求是外层余座跨日数字不变的显示疑点。流水/充值按维护者接口关闭反馈跳过，月度受阻；隔夜、锁屏跨午夜及现场签到跳过，其他实体机未覆盖。完整条件见[人工验收清单](docs/releases/2.2.0/MANUAL.md)，不代表所有校园服务通过。

## 构建

本轮使用 JDK 21、Android SDK 36、Gradle 8.13、AGP 8.13.2；Java/Kotlin 编译目标为 17。运行时依赖沿用上游 2.2.0 的版本，构建工具链保留已验证的兼容版组合。

在仓库根目录配置本机 `local.properties` 的 `sdk.dir`，然后执行：

```powershell
.\gradlew.bat checkModuleBoundaries :app:assembleDebug
.\gradlew.bat testDebugUnitTest :core:account-api:test :core:plugin-api:test :core:plugin-runtime:test
```

调试 APK 位于 `app/build/outputs/apk/debug/`。没有发行密钥时，调试签名不能覆盖用户的发行版，请使用独立测试设备或模拟器。

Release 需要仓库外长期签名密钥，以及本机忽略的 `keystore.properties`（`storeFile`、`storePassword`、`keyAlias`、`keyPassword`）。配置后运行 `.\gradlew.bat :app:assembleRelease`。密钥及密码不得提交。发布前应对同一份 APK 完成证书、版本、最低系统及真机验收。

## 许可与致谢

基于 [UPC Pocket](https://github.com/dlam12138/UPCPocket) 和 [ZZUPocket](https://github.com/3beuml/ZZUPocket) 演进，保留上游版权与 [MIT 许可证](LICENSE)。兼容版由 SPV233e6 独立维护与分发。

校园地图及派生路网使用 © OpenStreetMap contributors 数据，按 ODbL 1.0 分发。[地图数据来源与许可](https://github.com/dlam12138/UPCPocket/blob/v2.2.0/docs/adr/007-offline-campus-navigation.md)

感谢上游作者、贡献者以及参与反馈和真机调试的使用者。[上游贡献者记录](https://github.com/dlam12138/UPCPocket/blob/v2.2.0/docs/CONTRIBUTORS.md)
