# Bilibili Media KOTS

基于 [WaterMedia v3](https://modrinth.com/mod/watermedia) 的 NeoForge 模组，为 WaterMedia v3 提供更方便的哔哩哔哩解析。

## 功能

- 解析 Bilibili 普通视频、番剧、直播间和 `b23.tv` 短链接。
- 可选本地缓存和 HTTP Range 请求；缓存按条目数量清理，支持启动和退出时清理。
- 提供 Bilibili 扫码登录、本地 Cookie 保存和本地缓存。

## 命令

- `/bilimedia login`：打开扫码登录窗口。
- `/bilimedia account`：检查本地登录状态。
- `/bilimedia logout`：清除本地 Cookie。
- `/bilimedia cache remove <key>`：删除指定缓存映射和文件。

登录 Cookie 保存在用户目录下的 `.bilimedia/cookie.properties`；无法写入该目录时改存到游戏目录。
