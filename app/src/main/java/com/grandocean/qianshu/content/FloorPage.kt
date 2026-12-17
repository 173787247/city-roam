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
import com.pico.spatial.ui.platform.containers.openWindowContainer

/** 地点页：六处地点列出，点一处切全景并在详情窗里给一张卡。 */
@Composable
fun FloorPage() {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var detail by remember { mutableStateOf<PoiEntry?>(null) }

    val d = detail
    if (d != null) {
        PoiDetail(d) { detail = null }
        return
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text("${poiCatalog.size} 处地点", fontSize = 22.sp)
        Spacer(Modifier.height(4.dp))
        Text("点一处就站过去；右侧会开一张信息卡", fontSize = 12.sp, color = Color(0x8A000000))
        Spacer(Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            poiCatalog.forEach { poi ->
                PoiRow(poi, onOpen = { detail = poi }) {
                    gotoPoiScene(poi.sceneId)
                }
            }
        }
    }
}

@Composable
private fun PoiRow(poi: PoiEntry, onOpen: () -> Unit, onGoto: () -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x14000000))
            .clickable {
                onGoto()
                DetailState.showPoi(poi)
                runCatching { ctx.openWindowContainer("detail") }
                onOpen()
            }
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Row {
            Text(poi.name, fontSize = 17.sp, modifier = Modifier.weight(1f))
            Text(poi.area, fontSize = 12.sp, color = Color(0x8A000000))
        }
    }
}

/** 按场景 id 切过去。 */
fun gotoPoiScene(sceneId: String) {
    sceneGroups.forEachIndexed { gi, group ->
        group.scenes.forEachIndexed { si, scene ->
            if (scene.id == sceneId) {
                PanoState.select(gi, si)
                return
            }
        }
    }
}

/** 地点详情卡：独立窗口打开。 */
@Composable
fun PoiDetail(poi: PoiEntry, onBack: () -> Unit) {
    val scene = sceneGroups.flatMap { it.scenes }.firstOrNull { it.id == poi.sceneId }
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(poi.name, fontSize = 22.sp, modifier = Modifier.weight(1f))
            Text(
                "← 返回",
                fontSize = 20.sp,
                color = Color.White,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xCC000000))
                    .clickable { onBack() }
                    .padding(horizontal = 26.dp, vertical = 12.dp),
            )
        }
        Text(poi.area, fontSize = 14.sp, color = Color(0x8A000000))
        Spacer(Modifier.height(4.dp))
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                .background(Color(0x14000000)).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("在这里看什么", fontSize = 12.sp, color = Color(0x8A000000))
            Text(poi.note, fontSize = 14.sp)
            Spacer(Modifier.height(4.dp))
            Text("拍摄信息", fontSize = 12.sp, color = Color(0x8A000000))
            Text(scene?.meta ?: "—", fontSize = 13.sp)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "素材为 2026-12 柏林实拍，2:1 等距圆柱",
            fontSize = 11.sp,
            color = Color(0x8A000000),
        )
    }
}
