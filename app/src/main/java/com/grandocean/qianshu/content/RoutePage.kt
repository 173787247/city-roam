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


val madaRouteStops = listOf(
    RouteStop("湖畔村落", "2025-03-18", "船停在湖湾，四周是山", "mada-lake"),
    RouteStop("泥地推车", "2025-03-20", "车陷进红土，陌生人围上来推", "mada-mud"),
    RouteStop("红色村庄", "2025-03-20", "红土、老房子和广场", "mada-village"),
    RouteStop("红土路", "2025-03-21", "云影压着山脊，路伸向远方", "mada-road"),
    RouteStop("林间土路", "2025-03-22", "树影、红泥和一条窄路", "mada-path"),
    RouteStop("山谷推车", "2025-03-21", "车骑在红土坡上，人从两边围上来", "mada-push"),
    RouteStop("村口修车", "2025-03-20", "村口的车和人，停下来处理小毛病", "mada-fix"),
    RouteStop("林荫大道", "2025-03-23", "大树夹道，红土路伸向村子", "mada-avenue"),
)

fun routeForGroup(): List<RouteStop> =
    if (PanoState.group.id == "mada") madaRouteStops else routeStops

/** 当前球面在显示哪个场景（用于在动线页标出"已切到"）。 */
private fun currentSceneTitle(): String {
    val g = sceneGroups.getOrNull(PanoState.groupIndex) ?: return "—"
    val s = g.scenes.getOrNull(PanoState.index) ?: return "—"
    return s.title
}

@Composable
fun RoutePage() {
    val step = UiState.routeStep
    val stops = routeForGroup()
    val stop = stops[step.coerceIn(0, stops.lastIndex)]

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("走一条线", fontSize = 32.sp)
        Text("第 ${step + 1} / ${stops.size} 站 · 当前球面：${currentSceneTitle()}", fontSize = 12.sp, color = Color(0x8A000000))
        Spacer(Modifier.height(4.dp))

        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                .background(Color(0x1F000000)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(stop.title, fontSize = 34.sp)
            Text(stop.where, fontSize = 13.sp, color = Color(0x8A000000))
            Text(stop.note, fontSize = 15.sp)
        }

        Spacer(Modifier.height(2.dp))
        stops.forEachIndexed { i, s ->
            val done = i < step
            val on = i == step
            Text(
                (if (on) "▶ " else if (done) "✓ " else "· ") + s.title,
                fontSize = 14.sp,
                color = if (on) Color.White else Color(0x8A000000),
                modifier = Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (on) Color(0xCC000000) else Color(0x0A000000))
                    .clickable { UiState.routeStep = i; gotoPoiScene(stops[i].sceneId) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }

        // 上一站/下一站已移到面板顶部常驻（光线栏下面），这里不再重复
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
