<div align="center">

# UPC Pocket 低版本安卓兼容版

基于 [UPC Pocket](https://github.com/dlam12138/UPCPocket) 适配低版本安卓。当前版本 2.1.1 最低支持 Android 9（API 28）。

[**下载兼容版 APK**](https://github.com/SPV233e6/UPCPocket-LowAndroid-Compat/releases/latest) · [用户手册](https://github.com/SPV233e6/UPCPocket-LowAndroid-Compat/blob/f34f0640d4ce72634e614510622db0bb99956144/docs/USER-GUIDE.md) · [隐私说明](https://github.com/SPV233e6/UPCPocket-LowAndroid-Compat/blob/f34f0640d4ce72634e614510622db0bb99956144/docs/PRIVACY.md)

</div>

## 主要功能

| 功能 | 可以做什么 |
| --- | --- |
| 课表与学习 | 在首页看今日课程，在课表页看一周。已同步的课表可离线查看。服务页集中提供学习平台和教务网页入口。 |
| 地图与通讯录 | 在唐岛湾和古镇口搜索地点，预览步行、骑行路线。骑行接步行时会标出下车点。前台导航需定位，古镇口西区路网待补。通讯录可查公开电话及地址。 |
| 校园生活 | 查校园卡余额和本人流水、微信充值、查宿舍电量、找空闲教室和图书馆座位。古镇口电量通过学校网页查询。场馆预约在学校公众号办理。 |
| 校园办事 | 石光可查活动、学分学时与参与记录。e站通可查办事指南和本人事项。 |
| 待办与专注 | 本机待办支持截止时间与一次性提醒，可从课表页移到专注页。专注页提供番茄钟、记录与统计。 |
| 桌面组件 | 今日课表、校园卡、电量、待办和 4×4「本周课表」。 |

> 2.1.1 新增功能。「服务 → 学习与空间 → 卓越楼平面图」可离线查看古镇口卓越教学楼 A、B 区，切换楼层、缩放图面并查找房号。同一分类下的「成绩与学分」可在应用内同步本人教务成绩，查看已同步学期的绩点、学分总览和课程明细，也可固定到首页。可在「设置 → 应用 → 首页纪念日」设置正计时或倒计时，在首页日期下方查看。可从课表或日程待办添加带起止时间的本机个人日程，首页「今日安排」同时显示当天的课程和个人日程。「设置 → 桌面组件」新增「今明课表」，可在桌面并排查看已同步的今明课程。课表和专注的日程待办可在原行勾选或取消完成。「全部待办」可按日期、重要程度或手动排序，日程待办沿用所选模式。外观支持自定义背景图与取色卡。开启「设置 → 应用 → 允许拖动卡片」后，可长按调整首页和课表的卡片顺序。该开关默认关闭。课表页顶部还可在「全部 / 仅看课程」间切换，选择按本机记住。 [2.1.1 更新计划](https://github.com/SPV233e6/UPCPocket-LowAndroid-Compat/blob/f34f0640d4ce72634e614510622db0bb99956144/docs/design/2.1.1-update-plan.md)

## 开始使用

1. **安装。** 在本仓库的 Releases 页面展开 Assets，下载 APK 并按系统提示安装。已安装 2.1.0 兼容版的用户可以覆盖升级。
2. **同步课表。** 在「首页 → 设置 → 学校账号」保存本人账号和密码，再回到课表页点右上角刷新。账密加密保存在本机，校园查询直连对应学校服务。
3. **按需设置。** 在「首页 → 设置 → 校园」选常用校区，长按桌面空白处添加小组件。课表组件使用已同步的课程。

## 开发

使用 JDK 17 或以上版本及 Android SDK 36。在 Windows 仓库根目录运行 `./gradlew.bat :app:assembleDebug` 构建调试 APK。

## 许可与致谢

项目基于 ZZUPocket 演进，保留上游版权与 MIT 许可证。 [ZZUPocket](https://github.com/3beuml/ZZUPocket) · [MIT 许可证](LICENSE)

校园地图及派生路网使用 © OpenStreetMap contributors 数据，按 ODbL 1.0 分发。 [地图数据来源与许可](https://github.com/SPV233e6/UPCPocket-LowAndroid-Compat/blob/f34f0640d4ce72634e614510622db0bb99956144/docs/adr/007-offline-campus-navigation.md)

感谢 @kujochisaki3378 提出时间优先筛选和个人隐藏的建议，感谢 PR #5 作者贡献校园卡原生微信充值，感谢 Lycoris 贡献网页设计与课表导入。 [Issue #1](https://github.com/dlam12138/UPCPocket/issues/1) · [PR #5](https://github.com/dlam12138/UPCPocket/pull/5) · [PR #16](https://github.com/dlam12138/UPCPocket/pull/16)

感谢或许是小鸡、讨厌星期四和油利奈绪的反馈与调试支持。 [贡献与反馈致谢](https://github.com/SPV233e6/UPCPocket-LowAndroid-Compat/blob/f34f0640d4ce72634e614510622db0bb99956144/docs/releases/2.0.8-notice.md#致谢)
