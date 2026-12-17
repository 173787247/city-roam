package com.grandocean.qianshu.content

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import kotlinx.coroutines.launch
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Box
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
import com.pico.spatial.ui.platform.containers.closeWindowContainer

@Composable
fun HomePage() {
    var entered by remember { mutableStateOf(false) }
    var outro by remember { mutableStateOf(false) }
    if (!entered) {
        WelcomePage { entered = true }
        return
    }
    if (outro) {
        OutroPage { outro = false }
        return
    }
    val tab = UiState.tab

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("城市漫游", fontSize = 36.sp)
        Spacer(Modifier.height(3.dp))
        Text("第一组：柏林 · 抬头、转身、走过去", fontSize = 18.sp)
        Spacer(Modifier.height(10.dp))

        val ctx = androidx.compose.ui.platform.LocalContext.current
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            TabChip("导览", tab == 0) { UiState.tab = 0 }
            TabChip("地点", tab == 1) { UiState.tab = 1 }
            TabChip("场景", tab == 2) { UiState.tab = 2 }
            TabChip("动线", tab == 3) { UiState.tab = 3 }
            TabChip("长图", tab == 4) { UiState.tab = 4 }
            TabChip("为什么", tab == 5) { UiState.tab = 5 }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Text("光线", fontSize = 18.sp, modifier = Modifier.padding(top = 10.dp))
            TabChip("晨", PanoState.lightMode == 0) { PanoState.lightMode = 0 }
            TabChip("昼", PanoState.lightMode == 1) { PanoState.lightMode = 1 }
            TabChip("暮", PanoState.lightMode == 2) { PanoState.lightMode = 2 }
        }
        Spacer(Modifier.height(10.dp))

        // 上一站 / 下一站：放在光线栏下面，常驻，不用切到"动线"页
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xCC000000))
                    .clickable {
                        if (UiState.routeStep > 0) UiState.routeStep -= 1
                        gotoPoiScene(routeStops[UiState.routeStep.coerceIn(0, routeStops.lastIndex)].sceneId)
                    },
                contentAlignment = androidx.compose.ui.Alignment.Center,
            ) { Text("◀ 上一站", fontSize = 24.sp, color = Color.White) }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xCC000000))
                    .clickable {
                        UiState.routeStep =
                            if (UiState.routeStep >= routeStops.lastIndex) 0 else UiState.routeStep + 1
                        gotoPoiScene(routeStops[UiState.routeStep].sceneId)
                    },
                contentAlignment = androidx.compose.ui.Alignment.Center,
            ) {
                Text(
                    if (UiState.routeStep >= routeStops.lastIndex) "下一站 ▶（回到起点）" else "下一站 ▶",
                    fontSize = 24.sp,
                    color = Color.White,
                )
            }
        }
        // 现在在哪一站：大字显示，避免"点了不知道到哪"
        val curStop = routeStops[UiState.routeStep.coerceIn(0, routeStops.lastIndex)]
        Text(
            "第 ${UiState.routeStep + 1} / ${routeStops.size} 站 · ${curStop.title}",
            fontSize = 22.sp,
            color = Color(0xCC000000),
            modifier = Modifier.padding(top = 6.dp),
        )
        Spacer(Modifier.height(8.dp))

        val scrollState = rememberScrollState()
        val scrollScope = androidx.compose.runtime.rememberCoroutineScope()
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState),
        ) {
        when (tab) {
            0 ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    guideItems.forEach { guide ->
                        GuideCard(guide) { gotoPoiScene(guide.sceneId) }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "结束漫游",
                        fontSize = 20.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x1A000000))
                            .clickable { outro = true }
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                }
            1 -> FloorPage()
            2 -> SceneListPage(Modifier)
            3 -> RoutePage()
            4 -> SweepPage()
            else -> WhyPage()
        }
        }

        // 底部：上下翻页 + 收起（头显里拖动手感差，给大按钮更可靠）
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xCC000000))
                    .clickable {
                        scrollScope.launch {
                            scrollState.animateScrollTo((scrollState.value - 400).coerceAtLeast(0))
                        }
                    },
                contentAlignment = androidx.compose.ui.Alignment.Center,
            ) {
                Text("▲ 往上", fontSize = 24.sp, color = Color.White)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xCC000000))
                    .clickable {
                        scrollScope.launch {
                            scrollState.animateScrollTo(
                                (scrollState.value + 400).coerceAtMost(scrollState.maxValue),
                            )
                        }
                    },
                contentAlignment = androidx.compose.ui.Alignment.Center,
            ) {
                Text("▼ 往下", fontSize = 24.sp, color = Color.White)
            }
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xCC000000))
                .clickable { UiState.collapsed = true },
            contentAlignment = androidx.compose.ui.Alignment.Center,
        ) {
            Text("收起面板（点这里）", fontSize = 24.sp, color = Color.White)
        }
    }
}

@Composable
private fun TabChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        label,
        fontSize = 22.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) Color(0x44000000) else Color(0x14000000))
            .clickable { onClick() }
            .padding(horizontal = 22.dp, vertical = 12.dp),
    )
}

private data class Guide(
    val name: String,
    val where: String,
    val note: String,
    val accent: Color,
    val sceneId: String,
)

private val guideItems = listOf(
    Guide("勃兰登堡门", "巴黎广场", "柏林最认得出的城门，站门下抬头看", Color(0xFF7BA05B), "door"),
    Guide("查理检查站", "弗里德里希大街", "冷战最著名的街口，四周就是普通街景", Color(0xFFC08A4E), "checkpoint"),
    Guide("东边画廊", "施普雷河畔", "墙还在，一整排壁画", Color(0xFF5B7BA0), "gallery"),
    Guide("夏洛滕堡宫", "夏洛滕堡区", "前院中轴对称，绕一圈是完整 360°", Color(0xFF9B6B8A), "charlottenburg"),
)

@Composable
private fun GuideCard(guide: Guide, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x1F000000))
            .clickable { onClick() }
            .padding(10.dp),
    ) {
        Column(modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)).background(guide.accent)) {}
        Spacer(Modifier.width(12.dp))
        Column {
            Text(guide.name, fontSize = 26.sp)
            Spacer(Modifier.height(4.dp))
            Text(guide.where, fontSize = 16.sp)
            Spacer(Modifier.height(4.dp))
            Text(guide.note, fontSize = 18.sp)
        }
    }
}
