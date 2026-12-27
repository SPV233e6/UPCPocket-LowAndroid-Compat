# 本地校内服务与缺失资源

原版从 2.2.2 开始将部分联网实现和地图资料移出公开仓库，见[原版说明](https://github.com/dlam12138/UPCPocket/blob/v2.2.3/docs/adr/011-public-source-closed-interfaces.md)。兼容版继续使用 2.2.2 已有的代码与资源。原版私有源码无法直接比较，不能据此保证所有在线结果相同。

## 发行版使用哪些实现

下表中的模块位于仓库根目录或 `feature/` 下。已有的本地代码与资源主要在 `src/compatFull`，共用界面和逻辑在 `src/main`，另两种构建共用的版本差异在 `src/upstream/kotlin`。

| 模块 | 复用范围 | 本版变化 |
| --- | --- | --- |
| app、core/account、core/upc-auth | 学校账号、身份认证、会话边界、网络策略、页面和桌面组件装配 | 为课表注入校历和变更通知，保存学分归类。按原版公开说明适配石光、教务。 |
| timetable | 学校课表、登录窗口、配色与分周缓存、日程待办、三类桌面课表 | 接入本机自建课及冲突处理。已同步的学校课程仍为只读。 |
| grades、jwxt、curriculum | 普通成绩、教务只读查询、本机成绩与公开培养方案联动 | 接入手动归类和新方案，保留窄屏教务状态布局。 |
| card、power、classroom | 校园卡余额、历史和充值入口，宿舍电表、历史、教室与全天排课 | 同步界面变化。校园卡本月支出未恢复。 |
| library | 唐岛湾和超星馆区、登录、座位查询和预约记录 | 迁入网格、状态和筛选。未改预约提交流程。 |
| shiguang、service-portal | 石光活动与个人记录、e站通事项及在办查询 | 更新石光登录与活动展示、e站通界面。在办解析仍待核。 |
| weizhen | 惟真登录、进度同步、专用进程、独立目录与清理 | 沿用原实现。 |
| campusmap、floorplan | 两校区离线地图、路网、卓越楼 A/B 和联图 | 更新教学楼入口名称。卓越楼绘制、检索和缩放保持原样。 |
| campus-assistant、app | 小石子对话、校历、培养方案、通讯录及已有校内只读工具 | 更新对话及状态反馈，个人成绩仍不可用。 |

## 按公开行为适配的认证逻辑

依据原版[认证问题排查记录](https://github.com/dlam12138/UPCPocket/blob/v2.2.3/docs/design/2026-12-23-shiguang-login-diagnostics-triage.md)，在已有实现上处理以下情形。自动测试使用合成响应与本地回环服务。另在校园网下用正式签名包验证了石光活动、个人页和教务身份核验。特殊跳转、临时入口和异常身份分支的实测范围见[验收记录](TESTING.md)。

- **石光**　上游公开的 `ShiguangService` 在打开「我的」前处理身份未核实的缓存会话，仍未核实就提示前往验证。兼容版在 [UpcShiguangAuthenticator.kt](../../../core/upc-auth/src/compatFull/kotlin/com/upcpocket/app/upcauth/UpcShiguangAuthenticator.kt) 适配两种已知跳转形式。限定业务和学校认证地址，所有实际请求均走 HTTPS。仅在本次原生登录会话中尝试获取新票据，最多恢复三次，不重发密码。学时列表确认为空时还需本次中转页身份与当前账号相符。会话失效、身份缺失或不符不能作为核验成功。
- **教务**　[UpcJwxtAuthenticator.kt](../../../core/upc-auth/src/compatFull/kotlin/com/upcpocket/app/upcauth/UpcJwxtAuthenticator.kt) 保留原有连接阶段切换地址和发送后禁止重放的保护。初始只读请求最多 20 秒，并保留更短的调用限制，可记录不含地址和凭据的连接阶段信息。选课季识别临时入口后只访问固定的只读首页，不跟随页面中的选课链接。仍需原有会话及身份核验。

## 占位与实际影响

| 文件 | 状态 | 用户能做什么 |
| --- | --- | --- |
| [WeishiC2Placeholder.kt](../../../feature/floorplan/src/compatFull/kotlin/com/upcpocket/app/floorplan/WeishiC2Placeholder.kt) | 2.2.3 新增。原版完整构建的 `c2.json` 未公开，本地未收录。 | 点「惟实楼 C2」可查看暂不可用提示。不能查看一至七层或查询该楼房号。现有卓越楼图纸仍可使用。 |
| [GradesAssistantPlaceholder.kt](../../../app/src/compatFull/java/com/upcpocket/app/core/GradesAssistantPlaceholder.kt) | 2.2.2 已有。个人成绩工具 `grades.read` 拒绝访问，不触发成绩读取或同步。 | 通过「成绩与学分」查看，培养方案进度可使用已经同步的本机成绩。小石子不能代查、分析个人成绩。 |

取得可用且允许随包分发的 C2 数据后，需单独核对图层、描边、房号、楼层与初始视口，再接入目录与搜索。当前没有空图纸或模拟房间数据。小石子的实时洗衣机查询和校方模型仍沿用原版预留状态。公开变体的关闭实现不用于兼容发行包。
