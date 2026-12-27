# 开发文档索引

版本专属的开发方案、验收报告和脱敏证据统一存放在 `releases/<上游版本>/`。不同版本分别建目录，不覆盖旧版本的测试结论。

| 版本 | 兼容版 | 开发与验收资料 |
| --- | --- | --- |
| 2.2.3 | 2.2.3-api28 / 89 | [原版同步与兼容处理](releases/2.2.3/COMPAT.md) · [校内服务和缺失资源](releases/2.2.3/OVERLAY.md) · [测试记录](releases/2.2.3/TESTING.md) |
| 2.2.2 | 2.2.2-api28 / 80 | [兼容方案](releases/2.2.2/COMPAT.md) · [本地实现及占位](releases/2.2.2/OVERLAY.md) · [验收记录](releases/2.2.2/TESTING.md) |
| 2.2.1 | 2.2.1-api28 / 67；发布状态以 Releases 为准 | [兼容方案与改动](releases/2.2.1/COMPAT.md) · [逐文件清单](releases/2.2.1/CHANGES.md) · [验收记录](releases/2.2.1/TESTING.md) · [证据](releases/2.2.1/evidence/) |
| 2.2.0 | 2.2.0-api28 / 56；附件发布状态以 Releases 为准 | [兼容方案与初轮验收](releases/2.2.0/COMPAT.md) · [校园网追加验收](releases/2.2.0/CAMPUS.md) · [最终人工验收](releases/2.2.0/MANUAL.md) · [证据与检查脚本](releases/2.2.0/evidence/) |

本目录仅索引当前工作树实际保留的版本资料。较早版本的开发文档按相应 Git 历史或发布归档查阅，不将本次测试结果复制为旧版本结论。这里的 `releases` 是开发文档目录，APK 附件仍由仓库 Releases 分发。

以下为跨版本共用资料，不随单个版本归档迁移：

| 目录 | 用途 |
| --- | --- |
| [third-party](third-party/) | 第三方来源、署名和许可证 |
| [upc](upc/) | 学校服务入口及来源资料；包含历史接入说明，当前行为以相应版本验收为准 |
| [updates](updates/) | 构建读取的更新清单验签公钥；不是 APK 发行私钥 |
