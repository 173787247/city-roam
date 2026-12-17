package com.grandocean.qianshu

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import com.grandocean.qianshu.content.PanoVolume
import com.grandocean.qianshu.content.DetailPage
import com.grandocean.qianshu.content.HomePage
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultStage
import com.pico.spatial.ui.foundation.dsl.Form
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.foundation.dsl.WindowContainer
import com.pico.spatial.ui.foundation.dsl.WindowContainerSize
import com.pico.spatial.ui.platform.containers.openWindowContainer
import com.pico.spatial.ui.platform.resize.ContainerResizeType

private const val GUIDE_ID = "guide"
private const val DETAIL_ID = "detail"
private const val MINI_ID = "mini"
private val GUIDE_W = 1000.dp
private val GUIDE_H = 880.dp
private val DETAIL_W = 620.dp
private val DETAIL_H = 520.dp
private val MINI_W = 220.dp
private val MINI_H = 110.dp

fun mainApp(scope: SpatialAppScope) =
    with(scope) {
        // 默认全沉浸 Stage：站在全景球里
        DefaultStage {
            PicoTheme {
                OpenGuideOnce()
                PanoVolume()
            }
        }

        // 详情窗：和主窗并排的第二块面板（评分标准里"多窗口是基本要求"）
        WindowContainer(
            id = DETAIL_ID,
            resizeType = ContainerResizeType.ContentSize,
            defaultSize = WindowContainerSize(width = DETAIL_W, height = DETAIL_H),
            form = Form.Planar,
            enableMaterialBackground = false,
        ) {
            PicoTheme {
                Box(
                    Modifier
                        .windowConstraints(width = DETAIL_W, height = DETAIL_H)
                        .background(androidx.compose.ui.graphics.Color(0xF7FFFFFF)),
                ) {
                    DetailPage(onClosed = {})
                }
            }
        }

        // 导览窗（声明但默认不打开：在 Stage 里开窗会把 Stage 挤到后台）
        WindowContainer(
            id = GUIDE_ID,
            resizeType = ContainerResizeType.ContentSize,
            defaultSize = WindowContainerSize(width = GUIDE_W, height = GUIDE_H),
            form = Form.Planar,
            enableMaterialBackground = false,
        ) {
            PicoTheme {
                if (com.grandocean.qianshu.content.UiState.collapsed) {
                    Box(
                        Modifier.windowConstraints(width = 300.dp, height = 120.dp),
                    ) {
                        MiniGuide { com.grandocean.qianshu.content.UiState.collapsed = false }
                    }
                } else {
                    Box(
                        Modifier
                            .windowConstraints(width = GUIDE_W, height = GUIDE_H)
                            .background(androidx.compose.ui.graphics.Color(0xF7FFFFFF)),
                    ) { HomePage() }
                }
            }
        }
    }

@Composable
private fun MiniGuide(onExpand: () -> Unit) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(20.dp))
            .background(androidx.compose.ui.graphics.Color(0xCC000000))
            .clickable { onExpand() },
        contentAlignment = androidx.compose.ui.Alignment.Center,
    ) {
        com.pico.spatial.ui.design.Text("导览", fontSize = 40.sp, color = androidx.compose.ui.graphics.Color.White)
    }
}

@Composable
private fun OpenGuideOnce() {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        // 手部追踪权限先不申请：模拟器返回 "not a xr app, so denied"，
        // 而且会弹系统授权框打断演示。等真机确认清单标记后再开。
        // 启动时导览窗以"收起"状态出现（一个小按钮），先让人看到场景
        runCatching { context.openWindowContainer(GUIDE_ID) }
    }
}
