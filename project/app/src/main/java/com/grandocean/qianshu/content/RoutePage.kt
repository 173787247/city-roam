package com.grandocean.qianshu.content

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text

/** 一条推荐动线：从一个地点走到下一个。到站时把全景切到对应场景。 */
data class RouteStop(
    val title: String,
    val where: String,
    val note: String,
    val sceneId: String,
)

val routeStops = listOf(
    RouteStop("勃兰登堡门", "巴黎广场", "从城门开始，这里是整座城最认得出的正面", "door"),
    RouteStop("歌德碑", "蒂尔加滕公园", "往南进公园，一块纪念碑立在树中间", "tier-b"),
    RouteStop("查理检查站", "弗里德里希大街", "继续往下走，到这里街口变窄", "checkpoint"),
    RouteStop("东边画廊", "施普雷河畔", "往东，墙还在，一整排壁画", "gallery"),
    RouteStop("Seydlitzstraße", "夏洛滕堡区", "最后拐进一条普通街道，看一眼日常", "street"),
)

/** 当前球面在显示哪个场景（用于在动线页标出"已切到"）。 */
private fun currentSceneTitle(): String {
    val g = sceneGroups.getOrNull(PanoState.groupIndex) ?: return "—"
    val s = g.scenes.getOrNull(PanoState.index) ?: return "—"
    return s.title
}

@Composable
fun RoutePage() {
    var step by remember { mutableStateOf(0) }
    val stop = routeStops[step.coerceIn(0, routeStops.lastIndex)]

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("走一条线", fontSize = 22.sp)
        Text("第 ${step + 1} / ${routeStops.size} 站 · 当前球面：${currentSceneTitle()}", fontSize = 12.sp, color = Color(0x8A000000))
        Spacer(Modifier.height(4.dp))

        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                .background(Color(0x1F000000)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(stop.title, fontSize = 24.sp)
            Text(stop.where, fontSize = 13.sp, color = Color(0x8A000000))
            Text(stop.note, fontSize = 15.sp)
        }

        Spacer(Modifier.height(2.dp))
        routeStops.forEachIndexed { i, s ->
            val done = i < step
            val on = i == step
            Text(
                (if (on) "▶ " else if (done) "✓ " else "· ") + s.title,
                fontSize = 14.sp,
                color = if (on) Color(0xFF000000) else Color(0x8A000000),
                modifier = Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (on) Color(0x1F000000) else Color(0x0A000000))
                    .clickable { step = i; gotoPoiScene(routeStops[i].sceneId) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }

        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ActionChip("上一站") {
                if (step > 0) { step -= 1; gotoPoiScene(routeStops[step].sceneId) }
            }
            ActionChip(if (step == routeStops.lastIndex) "回到起点" else "下一站") {
                if (step == routeStops.lastIndex) { step = 0 } else { step += 1 }
                gotoPoiScene(routeStops[step].sceneId)
            }
        }
    }
}

@Composable
private fun ActionChip(label: String, onClick: () -> Unit) {
    Text(
        label,
        fontSize = 14.sp,
        color = Color.White,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xCC000000))
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 8.dp),
    )
}
