package com.grandocean.qianshu.content

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.platform.containers.openWindowContainer
import com.pico.spatial.ui.design.Text

private val SELECTED = Color(0xFFE4EEE4)
private val NORMAL = Color(0xFFF3F3F0)

/** 场景清单：上面切地点，下面选场景。 */
@Composable
fun SceneListPage(modifier: Modifier = Modifier) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    Column(modifier = modifier.fillMaxWidth().padding(24.dp)) {
        Text("站在那里", fontSize = 42.sp)
        Text("点一处，四周就换成那里", fontSize = 22.sp, color = Color(0xFF6B6B6B))
        Spacer(Modifier.height(12.dp))

        // 地点
        Row(Modifier.fillMaxWidth()) {
            sceneGroups.forEachIndexed { gi, g ->
                val on = PanoState.groupIndex == gi
                Column(
                    Modifier.padding(end = 8.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (on) SELECTED else NORMAL)
                        .clickable { PanoState.select(gi, 0) }
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) { Text(g.title, fontSize = 26.sp) }
            }
        }

        Spacer(Modifier.height(12.dp))

        // 场景
        PanoState.group.scenes.forEachIndexed { si, scene ->
            val on = PanoState.index == si
            Column(
                Modifier.fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (on) SELECTED else NORMAL)
                    .clickable {
                        PanoState.select(PanoState.groupIndex, si)
                        DetailState.showScene(scene)
                        runCatching { ctx.openWindowContainer("detail") }
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(scene.title, fontSize = 30.sp)
                Text(scene.meta, fontSize = 19.sp, color = Color(0xFF7A7A7A))
            }
        }
    }
}
