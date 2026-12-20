package com.grandocean.qianshu.content

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.platform.containers.openWindowContainer

/** 全沉浸内容：按当前场景重建一个全景球。 */
@Composable
fun PanoVolume(modifier: Modifier = Modifier) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val scene = PanoState.current
    val light = PanoState.lightMode
    val isEmulator = android.os.Build.FINGERPRINT.contains("emulator", true) ||
        android.os.Build.MODEL.contains("x86_64", true)
    val asset = if (isEmulator) scene.asset else (scene.assetHi ?: scene.asset)
    val videoBig = UiState.videoBig
    val videoRaw = UiState.videoRaw
    val madaVideoAsset = if (videoRaw) "video/mada-raw.mp4" else "video/mada-edit.mp4"
    key(scene.id, light, asset, videoBig, videoRaw) {
        val tint =
            when (light) {
                0 -> com.pico.spatial.core.math.Color4(1.06f, 0.98f, 0.88f, 1f) // 晨：偏暖
                2 -> com.pico.spatial.core.math.Color4(0.52f, 0.56f, 0.72f, 1f) // 暮：压暗偏蓝
                else -> null
            }
        Box(modifier = modifier) {
            SpatialView(
                initial = { content, _ ->
                    runCatching {
                        content.addEntity(PanoSphereEntity(asset, tint = tint))
                        // 凝视整条链路在真机没跑起来（光点无反应、交叉验证不到朝向）
                        // → 2026-12-14 21:00 撤掉：光点不显示，切场景全部走面板点选
                        // content.addEntity(buildGazeMarkers())
                        // 世界锚点先关：每个场景都 createAnchor 一次，会出现好几个黄色小球，
                        // 用户看到"一堆黄点白点"就是它。等真要演示锚点再改成只建一个。
                        // AnchorMarker.attach { content.addEntity(it) }
                        // 雪：圣米歇尔山场景里飘雪（粒子特效的第一个样板）
                        // 入场旧地图也靠凝视才能消失（同一套追踪），一起撤掉，直接进场景
                        // IntroPortal.attach { content.addEntity(it) }
                        // IntroPortal.start { Log.i("Qianshu", "intro: welcome in") }
                        // 视频窗：模拟器上加 VideoPlayerComponent 会让整个 Stage 渲染异常、App 退回桌面
                        // （logcat 无 FATAL，只有 RenderPerfExceptionEvent），按 Portal 的老规矩先关掉，
                        // 真机阶段再打开。代码在 VideoPanel.kt。
                        // 真机阶段打开视频窗（模拟器上会让 Stage 渲染异常、App 退出）
                        if (scene.id == "sjm-videos") {
                            VideoWall.attach(ctx) { content.addEntity(it) }
                        } else if (scene.id.startsWith("sjm")) {
                            VideoPanel.attach(ctx) { content.addEntity(it) }
                        } else if (scene.id.startsWith("mada")) {
                            // 模拟器上 Stage 内视频窗会 ANR（2026-12-21 实测）→ 模拟器先只验全景；
                            // 真机（非模拟器）启用 AI 剪辑视频窗。
                            if (!isEmulator) {
                                MadaVideoPanel.attach(ctx, madaVideoAsset, videoBig) { content.addEntity(it) }
                            }
                        }
                        // GuideGaze.start { runCatching { ctx.openWindowContainer("guide") } }
                        // GazeSelector.start { id -> ... }
                    }.onFailure { Log.e("Qianshu", "pano sphere failed: ${scene.id}", it) }
                },
            )
        }
    }
}
