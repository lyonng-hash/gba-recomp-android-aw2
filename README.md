# GBA Recomp → Android 4.0 / 240×240

## 目标
1. 240×240 屏幕全屏显示，不留黑边（GBA 原生 240×160）。
2. 兼容 Android 4.0（API 14/15），产出可安装的 APK。

## 第一步：放 ROM
把 Advance Wars 2: Black Hole Rising (USA) 的 ROM 放到 `roms/`，例如：

```
roms/aw2bhr.gba
```

参考校验（Eebit/aw2bhr）：
- SHA-1: `14dd0b22c894865867aff89e8116b2dffae25605`
- Game Code: `AW2E`

拿到 ROM 后先做：`sha1sum roms/*.gba` 与 header 检查，确认版本，再跑静态 recomp 分析。

## 路线草案
- **静态 recomp**：ROM 在 PC 上分析并翻译成 C/C++（不在手机上跑分析），链接 GBA 硬件运行时（PPU/APU/DMA/定时器/中断/Flash 存档）。
  - 参考工具链：`mstan/gbarecomp`（含 Android/SwiftShader? 实为 SDL2 + GLES2 Android 路径，且支持 Adaptive Widescreen）或 `sp00nznet/gbarecomp`（AW1 已跑通，C + SDL2）。
  - AW2 已有社区集成参考：`Zaxaerith/AdvanceWars2BlackHoleRisingRecomp`（基于 mstan/gbarecomp，Windows x64， BIOS LLE + Flash 存档已通）。
- **240×240 不留黑边**（两种做法，待定）：
  - A. 简单拉伸：240×160 直接纵向拉到 240（1× 横 / 1.5× 纵），无黑边但画面变形；实现成本最低。
  - B. 扩展可视行：把 PPU 可见行数从 160 扩到 240（上下各多 40 行），需配合游戏 UI/相机布局调整，画面不变形、无黑边；工作量大但效果最好。
- **Android 4.0（API 14/15）**：
  - 必须 `armeabi-v7a` 原生库；现代 NDK（r23+）已不再支持 API 14，需用旧 NDK（如 r10e–r14b）或旧 sysroot/headers 编译，Java 侧只用 API 14 及以下的接口（无 `androidx`、无 runtime permission 请求）。
  - 资源/SurfaceView 或 SDL2 旧版 + GLES1/2 渲染；虚拟按键用 `View`/`SurfaceView` 自绘，兼容 API 14。
  - ROM 与 BIOS 不随 APK 分发，仅本地测试用（或走运行时读取用户提供的文件）。

## 备注
 ROM 和生成代码均不提交、不分发。
