# 城市漫游 · city-roam

PICO Space Program 2026 参赛作品 · 团队 **grandocean**（1 人）

> 六处实拍街景 + 圣米歇尔山修道院，戴上头显就站在那儿：抬头有屋檐，脚下有石板，转身是同一个下午的一整圈光。

## 这是什么

一套「实景空间漫游」原型：把 2:1 等距圆柱实拍素材变成可以站进去的场景，
用空间窗口把地点、动线、视频串起来。

- **平台**：PICO Spatial SDK 6.2.8（Kotlin + Jetpack Compose），不是 Unity
- **工程**：仓库根目录就是 Android Gradle 工程（`./gradlew assembleDebug` 或 `./gradlew assembleRelease`）
- **包名**：`com.grandocean.qianshu`
- **应用名**：城市漫游

## 场景

**柏林**（2026-12 实拍，9 景）：勃兰登堡门 / 歌德碑晨·午 / 查理检查站 / 东边画廊 /
Seydlitzstraße / 夏洛滕堡宫前院（晴·阴）/ 区政厅街。

**圣米歇尔山**（法国·诺曼底，2026-12-05 实拍，4 景）：堤道中轴 / 堤道远景 /
院墙外·滩涂 / 堤道另一侧。

**影像墙 · 六段**：六段 15 秒实拍片段（院墙外 / 修道院内部 / 草坪小径 /
村落屋顶 / 石阶庭院 / 堤道全景）同时播放，6 块 2×1.125m 的屏排成 160° 弧。

## 几条只有戴头显才成立的

1. **视点就是现场** —— 全景球内壁贴实拍（8192×4096），转头的每一度都是真的
2. **两个窗口** —— 主窗看内容，详情窗独立打开（多窗口）
3. **视频进空间** —— 单块视频屏挂在场景里；另有六块屏的「影像墙」
4. **一条动线** —— 五站，顶部常驻上一站/下一站，到站全景自动切
5. **晨 / 昼 / 暮** —— 同一个场景三档光线（球面整体调色）

## 面板（空间窗口）

- 启动先看场景：面板收缩成「导览」按钮，点它展开
- 面板内 6 个标签：导览 / 地点 / 场景 / 动线 / 长图 / 为什么
- 内容可上下滚（底部「▲ 往上」「▼ 往下」大按钮）
- 底部整宽「收起面板（点这里）」—— 收回按钮状态
- 字号/按钮按头显可读性放大

## 目录

```
app/                    PICO Spatial 应用源码（Kotlin / Compose）
  src/main/assets/pano   13 张 8192×4096 全景（镜像）
  src/main/assets/video  六段片段 + 单屏片段
gradlew / gradlew.bat  Gradle Wrapper（8.13）
build.gradle.kts / settings.gradle.kts / gradle.properties
docs/
  作品说明.md        对外提交用的作品描述
  作品形态.md        范围、技术路线、当前完成度
  技术架构.md        一页结构图与关键技术决定
  为什么是空间应用.md
  素材来源与状态.md
  演示脚本-三分钟.md
  概念片脚本-60秒.md
  screenshots/      真机截图（4 张）
  icon.png / poster.png
```

## 构建

前置：JDK 21、Android SDK（platform 35、build-tools 34）、Gradle 8.10.2。

```bash
# 在 local.properties 里写好 sdk.dir=你的 Android SDK 路径
./gradlew assembleDebug              # Windows: gradlew.bat assembleDebug
./gradlew assembleRelease            # Vibe Lab 自动打包用的就是这一条
```

产物：`app/build/outputs/apk/debug/app-debug.apk`（release 在 `app/build/outputs/apk/release/`）

## 素材

全部为团队实拍（2026-12-01～12-05，手机环拍 + 360 相机），经授权使用。
每张图是什么、哪来的见 `docs/素材来源与状态.md`。
