<p align="center"><img src="docs/logo.png" alt="BuWang Music" width="200"></p>

<h1 align="center">BuWang Music</h1>

<p align="center"><em>Minecraft 里的音乐播放器，基于 DangoMusic 修改并添加了一些功能</em></p>

当前版本 **v1.5.0**，支持 Minecraft **1.20.1 / 1.21.1 / 1.21.10 / 1.21.11 / 26.1–26.1.2 / 26.2 / 26.3**，每个版本都有 Fabric 与 Forge / NeoForge 两个加载器的产物，共 14 个。


本模组基于 [DangoMusic](https://github.com/Sorihiko/DangoMusic) 修改，播放器界面、3D 歌词、歌源登录、歌单和搜索都沿用上游；主要重写了「一起听歌」的同步层，按曾经用过的 [AllMusic](https://github.com/Coloryr/AllMusic) 模组的思路把权威状态放到服务端，不再依赖 Firebase 之类的第三方服务。仅用于和朋友联机时自用，所以有些看起来没必要的功能实际上是以自己朋友联机时的使用习惯修改的

## 功能

- **播放器**：默认按 `M` 打开，支持窗口拖动与边缘缩放；采用顶部导航栏 + 底部悬浮胶囊播放栏 + 首页播放台 + 封面流光全屏正在播放页 + 歌单左侧栏 + 分类设置页，提供推荐、排行榜、歌单/专辑、歌手页、搜索、听歌周报，以及队列抽屉与列表 / 封面墙视图；支持右键歌曲菜单（下一首播放、加入队列、查看歌手/专辑、复制链接、收藏到歌单）
- **五个音源**：网易云、QQ 音乐、酷狗（游戏内扫码登录，会员歌曲需要对应平台会员）、**Bilibili**、以及**本地音乐**；支持网易云 / QQ / 酷狗之间的**跨源兜底**与在线音源音质切换
- **音频与音效**：支持 MP3 / FLAC / Ogg Vorbis / B 站 AAC 解码、开头/结尾淡入淡出、5 段均衡器（含预设）、变速 / 变调（一起听歌房间内自动锁定 `1.0×` 播放速度，变调与均衡器照常生效）、真实空间环境混响、以及播放音乐时自动暂停原版背景音乐
- **Bilibili**：可直接搜索获取视频；复制视频 / 合集 / 收藏夹链接，在「B 站导入」页点一下导成歌单（支持多 P 抽屉选集）；扫码登录后会自动将「我的收藏」导入歌单
- **本地音乐**：默认扫描游戏内 `config/dangomusic/music` 文件夹，支持添加/移除多个文件夹（只收 `.mp3`），自动监听文件夹变化；支持按全部 / 歌手 / 专辑 / 文件夹筛选
- **歌词与 HUD**：逐字歌词、世界 3D 歌词、屏幕侧边**驾驶舱歌词**（支持封面配色 / 渐变 / 彩虹 / 极光、玻璃文字、视角惯性）、灵动岛与左上角歌曲卡片（均支持显示实时歌词与翻译，且可按住拖动定位）、Windows 外部播放器识别显示
- **外观与主题**：支持**透明**（液态玻璃）、**深色**、**浅色**三套主题与圆形展开切换动画、按游戏内时间 / 系统时间自动切换日夜主题、以及跟随当前封面的动态强调色；控制栏保留队列抽屉入口（内含「封面墙」快捷跳转）与气泡提示
- **凭据跨整合包共享与隔离**：登录凭据独立保存在系统用户目录（Windows `%APPDATA%\BuWangMusic`、macOS `~/Library/Application Support/BuWangMusic`、Linux `$XDG_DATA_HOME/buwangmusic`），首次启动自动迁移旧 `config/dangomusic/` 下的网易云 / QQ / 酷狗 / B 站凭据，换整合包无需重新登录且不与上游 DangoMusic 冲突
- **听歌周报**：本地统计本周听歌时长、曲数、歌手数、每日柱状图与 Top 5 排行（仅存本地 `config/dangomusic/weekly_report.json`）
- **服务端可管控**：`config/dangomusic-server.properties`（服务器启动时自动生成）可限制最高码率、是否允许共享本地音乐、是否允许房间里放 B 站曲目
- **一起听歌**

  - 改成由服务端同步，不再依赖Firebase
  - 房间码 + 服务器内房间列表，可创建、加入、离开
  - 共享播放列表：任何人点歌都追加到同一个列表
  - 房主可分别开关成员的「切歌 / 暂停与拖进度 / 点歌」权限
  - 本地歌也能一起听：房间里放本地歌时，房主把文件按实时速度转给其他成员（服务端只转发不解码，250 ms 一片、单片 ≤ 8 KB）；房主可选 **共享音质**（原始 / 128 / 96 / 64 kbps），界面按当前人数提示大约占用的上传带宽
  - B 站曲目不中转：每个成员用自己的账号各自取流

## 截图

**外观主题**

| 透明 | 深色 | 浅色 |
| --- | --- | --- |
| <img src="docs/screenshots/default-color.png" width="420"> | <img src="docs/screenshots/dark-color.png" width="420"> | <img src="docs/screenshots/light-color.png" width="420"> |

**HUD 歌词**

| 透明 | 深色 | 浅色 |
| --- | --- | --- |
| <img src="docs/screenshots/default-hud.png" width="420"> | <img src="docs/screenshots/dark-hud.png" width="420"> | <img src="docs/screenshots/light-hud.png" width="420"> |

## 安装

把对应 Minecraft 版本、对应加载器的 jar 放进 `mods/`；一起听歌要求服务端和客户端装同一个 jar。

| Minecraft | Fabric（需 [Fabric API](https://modrinth.com/mod/fabric-api)） | Forge / NeoForge                              |
| --------- | ------------------------------------------------------------- | --------------------------------------------- |
| 1.20.1    | `BuWangMusic-<版本>+1.20.1-fabric.jar`                      | Forge 47.x：`…+1.20.1-forge.jar`           |
| 1.21.1    | `BuWangMusic-<版本>+1.21.1-fabric.jar`                      | NeoForge 21.1.x：`…+1.21.1-neoforge.jar`   |
| 1.21.10   | `BuWangMusic-<版本>+1.21.10-fabric.jar`                     | NeoForge 21.10.x：`…+1.21.10-neoforge.jar` |
| 1.21.11   | `BuWangMusic-<版本>+1.21.11-fabric.jar`                     | NeoForge 21.11.x：`…+1.21.11-neoforge.jar` |
| 26.1–26.1.2 | `BuWangMusic-<版本>+26.1.2-fabric.jar`                    | NeoForge 26.1.x：`…+26.1.2-neoforge.jar`   |
| 26.2      | `BuWangMusic-<版本>+26.2-fabric.jar`                        | NeoForge 26.2：`…+26.2-neoforge.jar`       |
| 26.3      | `BuWangMusic-<版本>+26.3-fabric.jar`                        | NeoForge 26.3：`…+26.3-neoforge.jar`       |

一起听歌需要**服务端和客户端装同一个版本**：服务端没有装（或版本不一致）时，客户端只是没有「一起听歌」入口，单人游戏和普通播放不受影响。

服务端可选配置：`config/dangomusic-server.properties`（服务器启动时自动生成，改完重启生效）

```properties
allow-bilibili=true      # 是否允许房间里放 B 站曲目（各客户端自己取流，服务端只同步进度）
allow-local-music=true   # 是否允许房主共享本地音乐
max-bitrate=0            # 允许的最高中转码率（kbps），0 = 不限制
```

## 构建

`modern/`（1.20.1 / 1.21.1 / 1.21.10 / 1.21.11）需要 JDK 21，`modern26/`（26.1.2 / 26.2 / 26.3）需要 JDK 25 与 Gradle 9.7+：

```bash
cd modern
./gradlew :1.20.1-fabric:build :1.20.1-forge:build \
          :1.21.1-fabric:build :1.21.1-neoforge:build \
          :1.21.10-fabric:build :1.21.10-neoforge:build :1.21.11-fabric:build :1.21.11-neoforge:build

cd ../modern26
gradle :26.1.2-fabric:build :26.1.2-neoforge:build \
       :26.2-fabric:build   :26.2-neoforge:build \
       :26.3-fabric:build   :26.3-neoforge:build
```

产物在各 `versions/<目标>/build/libs/` 下。仓库根目录的 `build-all.bat` 会按上面的顺序构建全部 14 个目标，只把当前版本号的 `BuWangMusic-*.jar` 收进 `dist/`，并重算 `dist/SHA256SUMS.txt`（1.8.9 的 `legacy/` 不再构建）。

## 目录

```
common/core     与 Minecraft 无关的核心：播放器、音源、同步协议、界面无关逻辑
common/ui       界面绘制（Glass UI、3D 歌词、播放器页面）
modern/         Minecraft 1.20.1 / 1.21.1 / 1.21.10 / 1.21.11 的实现，按 versions/<目标> 分包
  src/main     所有现代版本共用（含一起听歌服务端 TogetherServer）
  src/mc<版本>  各版本 Minecraft 相关代码
modern26/       Minecraft 26.x 的实现，结构同上
legacy/         上游的 1.8.9 版本，本仓库不再维护
docs/           设计文档与改动记录
```

## 许可证

以 [GPL-3.0](LICENSE) 分发。上游 DangoMusic 使用 GPL-3.0，本仓库的修改也遵循同一许可证。

## 致谢

- [DangoMusic](https://github.com/Sorihiko/DangoMusic)：播放器、界面、歌词与音源接入的上游项目
- [AllMusic](https://github.com/Coloryr/AllMusic)：一起听歌「服务端权威 + 客户端同步」思路的参考
- [bilibili-API-collect](https://github.com/SocialSisterYi/bilibili-API-collect)：B 站接口行为的公开技术文档

B 站音源的 WBI 签名、DASH 与 fMP4 解析为本项目自行实现，AAC 解码使用 JCodec 及其内置的 JAAD 端口。
