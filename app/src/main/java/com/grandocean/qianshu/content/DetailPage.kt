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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.platform.containers.closeWindowContainer

/**
 * 详情窗内容：空间里的第二块面板。
 * 主窗负责"逛"，这里负责"看这一件"——两者并排，才算多窗口。
 */
@Composable
fun DetailPage(onClosed: () -> Unit) {
    val ctx = LocalContext.current
    Column(
        modifier = Modifier.fillMaxSize().padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text(DetailState.title.ifBlank { "还没选东西" }, fontSize = 20.sp)
                Spacer(Modifier.height(2.dp))
                Text(DetailState.meta, fontSize = 12.sp, color = Color(0x8A000000))
            }
            Text(
                "关闭",
                fontSize = 22.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xCC000000))
                    .clickable {
                        runCatching { ctx.closeWindowContainer("detail") }
                        DetailState.clear()
                        onClosed()
                    }
                    .padding(horizontal = 26.dp, vertical = 12.dp),
            )
        }

        Spacer(Modifier.height(2.dp))
        if (DetailState.lines.isEmpty()) {
            Text("在「楼层」里点一家店，或在「场景」里点一个场景，这里会显示详情。", fontSize = 13.sp)
        } else {
            DetailState.lines.forEach { line ->
                Text("· " + line, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}
