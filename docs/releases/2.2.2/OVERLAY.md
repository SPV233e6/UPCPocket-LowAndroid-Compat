# 2.2.2 本地实现和待补接口

上游 [v2.2.2](https://github.com/dlam12138/UPCPocket/tree/v2.2.2) 把校内接口和部分资源放在公开仓库之外。本地可复用的是兼容版 2.2.1、上游拆分前已经公开的实现与资源，无法确认与官方私有版本的内部差异。兼容版在 `compatFull` 中继续使用这些文件，并将上游公开版、外部叠加层入口分别留在 `publicOss`、`privateFull`。

## 文件位置

下表以仓库根为起点。各模块的本地实现位于 `src/compatFull`，共有部分在 `src/main`。模块名省略前缀时均指 `feature/` 下的同名目录。

| 模块 | 本地来源与用途 |
| --- | --- |
| app、core/upc-auth | 沿用旧版登录、会话保护、网络策略、页面入口与组件数据装配。小石子在拆分前公开版本基础上适配本地能力。 |
| campusmap、floorplan | 保留两校区离线地图、路网及楼层资源，沿用已有署名及许可。 |
| card、power、classroom | 保留校园卡、宿舍电量和空闲教室的本地接入。界面随新版更新。 |
| timetable、grades、jwxt | 沿用学校课表、成绩及教务查询。课表组件可独立读取本机待办和日程。 |
| library、service-portal、shiguang、weizhen | 延续图书馆、e站通、石光、惟真业务。旧系统保留惟真隔离进程。 |
| campus-assistant | 适配本地只读查询范围、提示语、来源与不可用状态。 |

## 小石子

- 离线公开查询包括校历、培养方案、洗衣说明和通讯录。对话生成仍需用户所选的模型服务。
- [CampusAssistantAssembly.kt](../../../app/src/compatFull/java/com/upcpocket/app/core/CampusAssistantAssembly.kt) 装配教室、课表、校园卡、电量、图书馆余量与本人预约查询。联网服务是否可用仍取决于账号、校园网和学校系统。
- [GradesAssistantPlaceholder.kt](../../../app/src/compatFull/java/com/upcpocket/app/core/GradesAssistantPlaceholder.kt) 是缺少的 `grades.read` 实现的占位文件，固定返回不可用。[AssistantEditionPolicy.kt](../../../feature/campus-assistant/src/compatFull/kotlin/com/upcpocket/app/campusassistant/AssistantEditionPolicy.kt) 将用户引导到原成绩页面。补齐时需同时核对工具参数、账号切换及授权、敏感字段、会话清理和模型回传范围，再更新这两处。
- 没有本地官方叠加层。后续拿到授权文件后先按上游接口单独验证 `privateFull`，本地兼容版还须检查旧系统、包名和签名。勿将签名目录用作源码目录。
