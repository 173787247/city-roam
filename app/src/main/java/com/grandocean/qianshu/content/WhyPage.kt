package com.grandocean.qianshu.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text

/** 为什么值得这样看：只讲这套东西自己能做到的事，不做外部事实断言。 */
private data class Reason(
    val no: String,
    val title: String,
    val body: String,
    val accent: Color,
)

private val reasons =
    listOf(
        Reason(
            "01",
            "视点就是现场",
            "不是一张广角照片：抬头有屋檐，脚下有石板，转身是同一个下午的一整圈光。",
            Color(0xFF7BA05B),
        ),
        Reason(
            "02",
            "一处一处走",
            "六处地点连成一条线。不是翻图册，是走一段、停一下、再看下一处。",
            Color(0xFF5B7BA0),
        ),
        Reason(
            "03",
            "看一眼就过去",
            "视线落在光点上停 1.2 秒，场景自己切过去。不用手柄，不用点击。",
            Color(0xFFC08A4E),
        ),
    )

@Composable
fun WhyPage() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("为什么值得站进去", fontSize = 20.sp)
        Text("三件事：视点、走法、身体", fontSize = 12.sp, color = Color(0x8A000000))
        Spacer(Modifier.height(2.dp))
        reasons.forEach { r ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x1F000000))
                    .padding(14.dp),
            ) {
                Column(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(9.dp)).background(r.accent)) {}
                Spacer(Modifier.size(12.dp))
                Column {
                    Text(r.no + " · " + r.title, fontSize = 16.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(r.body, fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            "素材：2026-12 柏林实拍，2:1 等距圆柱",
            fontSize = 11.sp,
            color = Color(0x6E000000),
        )
    }
}
