package com.grandocean.qianshu.content

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text

/**
 * 开场：先给一句「这是什么、为什么看」，再让人点进来。
 */
@Composable
fun WelcomePage(onStart: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.Center) {
        Text("城市漫游", fontSize = 48.sp)
        Spacer(Modifier.height(8.dp))
        val isMada = PanoState.group.id == "mada"
        Text(if (isMada) "马达加斯加 · 湖湾 · 泥地 · 红土路" else "柏林 · 圣米歇尔山 · 3D 重建", fontSize = 24.sp)
        Spacer(Modifier.height(6.dp))
        Text(
            if (isMada)
                "不是正片：抬头是云，脚下是红土，车陷进泥里，四周都是当时的人。"
            else
                "不是看图册：抬头有屋檐，脚下有石板，转身是同一个下午的一整圈。\n还有一段真能走进去的 3D 重建。",
            fontSize = 20.sp,
        )
        Spacer(Modifier.height(18.dp))
        PrimaryButton("开始漫游", onStart)
        Spacer(Modifier.height(14.dp))
        Text(
            if (isMada) "素材：2025-03 实拍（马达加斯加 / X4 360）" else "素材：2026-12 实拍（柏林 / 圣米歇尔山）",
            fontSize = 16.sp,
            color = Color(0x8A000000),
        )
    }
}

/** 收尾：闭环的一步，让人知道「逛完了」，并给一条下一步。 */
@Composable
fun OutroPage(onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.Center) {
        Text("逛到这里", fontSize = 40.sp)
        Spacer(Modifier.height(8.dp))
        Text("六处走完。换个光线档再看一遍，同一个地方是另一个时间。", fontSize = 20.sp)
        Spacer(Modifier.height(16.dp))
        PrimaryButton("再看一遍", onBack)
    }
}

@Composable
private fun PrimaryButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xCC000000))
            .clickable { onClick() },
        contentAlignment = androidx.compose.ui.Alignment.Center,
    ) {
        Text(label, fontSize = 30.sp, color = Color.White)
    }
}
