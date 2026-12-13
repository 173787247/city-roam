package com.grandocean.qianshu.content

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import com.pico.spatial.ui.foundation.content.SpatialView

/** 全沉浸内容：按当前场景重建一个全景球。 */
@Composable
fun PanoVolume(modifier: Modifier = Modifier) {
    val scene = PanoState.current
    val light = PanoState.lightMode
    key(scene.id, light) {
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
                        content.addEntity(PanoSphereEntity(scene.asset, tint = tint))
                        // 三个凝视光点：左前 / 右前 / 身后，看一眼停 1.2 秒就切过去
                        content.addEntity(buildGazeMarkers())
                        GazeSelector.start { id ->
                            GazeSelector.spots.firstOrNull { it.id == id }?.let {
                                gotoPoiScene(it.sceneId)
                            }
                        }
                    }.onFailure { Log.e("Qianshu", "pano sphere failed: ${scene.id}", it) }
                },
            )
        }
    }
}
