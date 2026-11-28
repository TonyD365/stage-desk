<p align="center">
  <img src="docs/images/banner.svg" alt="StageDesk：Minecraft 里的触控 DMX 灯光控制台" width="820">
</p>

<p align="center">
  <a href="https://github.com/TonyD365/stage-desk/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/TonyD365/stage-desk?color=e8892b&include_prereleases"></a>
  <a href="https://github.com/TonyD365/stage-desk/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/TonyD365/stage-desk/actions/workflows/ci.yml/badge.svg"></a>
  <img alt="Minecraft 1.20.1" src="https://img.shields.io/badge/Minecraft-1.20.1-62B47A">
  <img alt="Fabric" src="https://img.shields.io/badge/loader-Fabric-DBD0B4">
  <img alt="Needs Theatrical" src="https://img.shields.io/badge/needs-Theatrical-e8892b">
  <a href="LICENSE"><img alt="MIT license" src="https://img.shields.io/github/license/TonyD365/stage-desk?color=22d3ee"></a>
</p>

<p align="center">
  <a href="https://github.com/TonyD365/stage-desk/releases/latest"><b>⬇️ 下载</b></a> ·
  <a href="#功能">功能</a> ·
  <a href="#安装">安装</a> ·
  <a href="CHANGELOG.md">更新日志</a> ·
  <a href="README.md">English</a> ·
  <a href="https://github.com/TonyD365/stage-desk/issues/new/choose">反馈问题</a>
</p>

**StageDesk** 把一台完整尺寸的剧场灯光控制台搬进 Minecraft。走到台前，像真正的灯光师一样操作：
在命令行输入（`Chan 1 Thru 10 @ Full Enter`）、推推子、录 Cue、按 **GO**。它通过 DMX 控制
[Theatrical](https://modrinth.com/mod/theatrical) 的灯具。

按键、推子、亮度滚轮和触屏全部在世界里直接点击，中间没有菜单，和姊妹模组
[VenueSound](https://github.com/TonyD365/venue-sound) 的调音台一样。

> 🚧 **开发中。** 控制台按阶段制作，目前能用的功能见[更新日志](CHANGELOG.md)。

## 功能

<!-- 每个阶段完成后在这里补充。 -->

- 命令行编程、通道显示、带 GO/BACK 的 Cue、Submaster 推子。
- 通过 DMX 控制 Theatrical 的灯具。
- 每个阶段都会加更多功能，见[更新日志](CHANGELOG.md)。

## 安装

| 需要 | 版本 |
|---|---|
| Minecraft | 1.20.1 |
| [Fabric Loader](https://fabricmc.net/use/) | 0.15 或更新 |
| [Fabric API](https://modrinth.com/mod/fabric-api) | 1.20.1 版 |
| [Theatrical](https://modrinth.com/mod/theatrical) | 1.20.1（Fabric）版 |
| [Architectury API](https://modrinth.com/mod/architectury-api) | Theatrical 需要 |

从[最新发布](https://github.com/TonyD365/stage-desk/releases/latest)下载 StageDesk 的 jar，和上面这些模组一起放进 `mods` 文件夹。

## 帮助与反馈

- 发现 bug 或有想法？[提交 issue](https://github.com/TonyD365/stage-desk/issues/new/choose)。
- 另见 [SUPPORT.md](SUPPORT.md) 和 [CONTRIBUTING.md](CONTRIBUTING.md)。

## 许可

[MIT](LICENSE)。StageDesk 是独立的爱好者项目，与任何灯光控制台厂商无关。
