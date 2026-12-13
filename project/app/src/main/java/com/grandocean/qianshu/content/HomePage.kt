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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
        Text("柏林 · 空间漫游", fontSize = 24.sp)
        Spacer(Modifier.height(3.dp))
        Text("六处街景，站进去看：抬头、转身、走过去", fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TabChip("导览", tab == 0) { UiState.tab = 0 }
            TabChip("地点", tab == 1) { UiState.tab = 1 }
            TabChip("场景", tab == 2) { UiState.tab = 2 }
            TabChip("动线", tab == 3) { UiState.tab = 3 }
            TabChip("长图", tab == 4) { UiState.tab = 4 }
            TabChip("为什么", tab == 5) { UiState.tab = 5 }
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("光线", fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
            TabChip("晨", PanoState.lightMode == 0) { PanoState.lightMode = 0 }
            TabChip("昼", PanoState.lightMode == 1) { PanoState.lightMode = 1 }
            TabChip("暮", PanoState.lightMode == 2) { PanoState.lightMode = 2 }
        }
        Spacer(Modifier.height(10.dp))

        when (tab) {
            0 ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    guideItems.forEach { guide -> GuideCard(guide) }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "结束漫游",
                        fontSize = 13.sp,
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
}

@Composable
private fun TabChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        label,
        fontSize = 14.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) Color(0x44000000) else Color(0x14000000))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 4.dp),
    )
}

private data class Guide(val name: String, val where: String, val note: String, val accent: Color)

private val guideItems = listOf(
    Guide("勃兰登堡门", "巴黎广场", "柏林最认得出的城门，站门下抬头看", Color(0xFF7BA05B)),
    Guide("查理检查站", "弗里德里希大街", "冷战最著名的街口，四周就是普通街景", Color(0xFFC08A4E)),
    Guide("东边画廊", "施普雷河畔", "墙还在，一整排壁画", Color(0xFF5B7BA0)),
    Guide("夏洛滕堡宫", "夏洛滕堡区", "前院中轴对称，绕一圈是完整 360°", Color(0xFF9B6B8A)),
)

@Composable
private fun GuideCard(guide: Guide) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0x1F000000)).padding(12.dp),
    ) {
        Column(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(guide.accent)) {}
        Spacer(Modifier.width(12.dp))
        Column {
            Text(guide.name, fontSize = 16.sp)
            Spacer(Modifier.height(2.dp))
            Text(guide.where, fontSize = 11.sp)
            Spacer(Modifier.height(2.dp))
            Text(guide.note, fontSize = 12.sp)
        }
    }
}
