# 柏林 · 空间漫游

PICO Space Program 2026 参赛作品 · 团队 **grandocean**（1 人）

> 六处实拍街景，戴上头显就站在那儿：抬头有屋檐，脚下有石板，转身是同一个下午的一整圈光。

## 这是什么

一套「实景空间漫游」原型：把 2:1 等距圆柱实拍素材变成可以站进去的场景，
用空间交互把六个地点串成一条线。

- **平台**：PICO Spatial SDK（Kotlin + Jetpack Compose），不是 Unity
- **工程**：`project/`（可直接 `gradlew assembleDebug`）
- **包名**：`com.grandocean.qianshu`

## 六处地点

| 地点 | 在这里看什么 |
|---|---|
| 勃兰登堡门 | 站门下抬头，12 根柱子排成一排 |
| 歌德碑（蒂尔加滕公园） | 同一天晨、午两个时段 |
| 查理检查站 | 冷战最著名的街口，四周是普通街景 |
| 东边画廊 | 墙还在，一整排壁画 |
| Seydlitzstraße | 一条普通街道 —— 不光是地标能站进去 |
| 夏洛滕堡宫前院 | 中轴对称，绕一圈是完整 360° |

## 三条只有戴头显才成立的

1. **视点就是现场** —— 全景球内壁贴实拍，转头的每一度都是真的
2. **看一眼就过去** —— 视线落在光点上停 1.2 秒，场景自己切过去
3. **两个窗口** —— 主窗看内容，详情窗在右侧独立打开

## 目录

```
project/          PICO Spatial 工程（Kotlin / Compose）
docs/
  作品说明.md      对外提交用的作品描述
  作品形态.md      范围、技术路线、当前完成度
  技术架构.md      一页结构图与关键技术决定
  为什么是空间应用.md  三条实测论证
  素材来源与状态.md   每张图是什么、哪来的
  演示脚本-三分钟.md  路演讲解顺序
  概念片脚本-60秒.md  60 秒分镜
```

## 构建

前置：JDK 21、Android SDK（platform 35、build-tools 34）、Gradle 8.10.2。

```bash
cd project
# 在 local.properties 里写好 sdk.dir=你的 Android SDK 路径
gradlew assembleDebug        # Windows: gradlew.bat assembleDebug
```

产物：`app/build/outputs/apk/debug/app-debug.apk`

## 素材

全部为团队自有实拍（2026-12-01～12-04 柏林），OpenCV Stitcher 拼接后做 2:1 等距圆柱。
无第三方素材、无授权受限内容。逐项登记见 `docs/素材来源与状态.md`。

## 已知边界

- 手势捏合：系统判「非 XR 应用」拒权限，代码保留未启用
- Portal（穿门换场景）：模拟器上整屏黑，留到真机
- 空间音频：资源需走 Spatial Editor 的 AssetBundle，未排

## 许可

代码与素材版权归团队所有，仅用于本次赛事评审与展示。
