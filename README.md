# Coordinate Book

A coordinate book for small Fabric servers: keep your own positions locally and push any spot to the whole team with one click. The server holds the shared board, so nobody needs teleport rights and nothing about survival balance changes.

## What it does

- **Save here** — records your current position (dimension + XYZ + yaw) locally
- **Share to team** — sends your current spot to the server; every online player gets it immediately, and players who join later receive the full board on login
- **Team waypoints** — a read-only board of everything the team has shared, with paging and copy
- **Copy / Delete** — works on both your own entries and the shared ones
- Your own entries live in `config/coordinatebook.txt`, one per line, hand-editable; the team board is `coordbook-team.txt` next to the server jar
- Re-sharing the same spot from the same player updates the name instead of duplicating it; the board keeps at most 500 points (oldest drops first)

The personal file format is `dimension|x|y|z|yaw|name`; lines starting with `#` are ignored, so you can annotate it by hand.

## Requirements

- Minecraft 26.3, Fabric Loader 0.20.1 (0.16+ is declared)
- Fabric API (`fabric-screen-api-v1`, `fabric-networking-api-v1`)
- **Both sides** need the mod: the client draws the UI, the server owns the board
- In a single-player world sharing is disabled and the button tells you why

## Language

Bundled: English, 简体中文, 繁體中文, 日本語, 한국어, Deutsch, Español, Français, Português (BR), Русский. UI text follows the game language; missing keys fall back to English.

## License

MIT.

---

# 坐标书签

给小服务器用的坐标书：自己的坐标存在本地，任何一个位置都能一键推到全队。共享路点板放在服务端，不需要传送权限，也不影响生存平衡。

## 功能

- **存下这里**：在本地记录当前位置（维度 + XYZ + 朝向）
- **分享到队伍**：把当前位置发给服务端，在线的人立刻收到；之后进服的人登录时也会拿到整块路点板
- **队伍路点**：只读的共享列表，支持翻页和复制
- **复制 / 删除**：自己的记录和共享记录都适用
- 自己的记录存在 `config/coordinatebook.txt`，一行一条，可以手改；队伍路点存在服务端根目录的 `coordbook-team.txt`
- 同一个人重复分享同一个点只会更新名字，不会重复堆叠；整块板最多保留 500 个点（超出丢最早的）

个人记录的文件格式是 `维度|x|y|z|朝向|名字`，以 `#` 开头的行会被忽略，可以自己加备注。

## 环境要求

- Minecraft 26.3、Fabric Loader 0.20.1（声明最低 0.16+）
- Fabric API（`fabric-screen-api-v1`、`fabric-networking-api-v1`）
- **两端都要装**：客户端负责界面，服务端负责保存和广播
- 单人世界里分享按钮会直接提示不可用

## 语言

内置：English、简体中文、繁體中文、日本語、한국어、Deutsch、Español、Français、Português (BR)、Русский。界面跟随游戏语言，缺键时自动回退英文。

## 许可证

MIT。
