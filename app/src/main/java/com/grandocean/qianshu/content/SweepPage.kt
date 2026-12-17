package com.grandocean.qianshu.content

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.unit.dp as dpu
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 长图页：把 10 张拼成的 200° 宽幅全景横着滑。
 *
 * 为什么不放进球面场景：球面需要完整的 360°，这里只有约 200°，
 * 剩下的部分只能靠镜像补，拼出来一眼假（方尖碑会出现两次）。
 */
@Composable
fun SweepPage() {
    val ctx = LocalContext.current
    var bmp by remember { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(Unit) {
        bmp = withContext(Dispatchers.IO) {
            runCatching {
                val raw = ctx.assets.open("pano/concorde-sweep.jpg").use { BitmapFactory.decodeStream(it) }
                val target = 2560
                val scaled = if (raw.width > target) {
                    val h = (raw.height.toFloat() * target / raw.width).toInt()
                    android.graphics.Bitmap.createScaledBitmap(raw, target, h, true)
                } else raw
                scaled.asImageBitmap()
            }.getOrNull()
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text("协和广场 · 约 200°", fontSize = 15.sp)
        Spacer(Modifier.height(4.dp))
        Text("10 张拼成，不是完整一圈：画面会自己慢慢横移", fontSize = 11.sp)
        Spacer(Modifier.height(8.dp))

        val image = bmp
        if (image == null) {
            Text("载入中…", fontSize = 12.sp)
            return@Column
        }
        // 自动横移：不依赖拖动，模拟器与真机都能直接看到整条
        val imgH = 250.dp
        val imgW = imgH * (image.width.toFloat() / image.height.toFloat())
        var shift by remember { mutableStateOf(0f) }
        var playing by remember { mutableStateOf(true) }
        LaunchedEffect(image, playing) {
            var x = shift
            while (playing) {
                kotlinx.coroutines.delay(16)
                x += 1.2f
                if (x > 640f) x = 0f
                shift = x
            }
        }
        val toggle = Modifier.clickable {
            playing = !playing
        }
        Text(
            if (playing) "点画面暂停" else "已暂停 · 点画面继续",
            fontSize = 11.sp,
            color = Color(0x8A000000),
        )
        Spacer(Modifier.height(4.dp))
        Box(modifier = Modifier.fillMaxWidth().height(imgH).then(toggle)) {
            Image(
                bitmap = image,
                contentDescription = "协和广场宽幅全景",
                modifier = Modifier.height(imgH).offset(x = (-shift).dp),
                contentScale = ContentScale.FillHeight,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text("这一页是 200° 宽幅：不做球面，因为补满 360° 只能镜像，方尖碑会出现两次", fontSize = 11.sp)
    }
}
