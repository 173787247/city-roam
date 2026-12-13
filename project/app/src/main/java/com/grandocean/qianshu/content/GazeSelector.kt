package com.grandocean.qianshu.content

import android.util.Log
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.tracking.DataProvider
import com.pico.spatial.tracking.hmd.HMDTrackingData
import com.pico.spatial.tracking.hmd.HMDTrackingProvider

/**
 * 凝视交互：头显正前方 10° 内有「光点」并停留 1.2 秒，就触发一次动作。
 *
 * 为什么用头显朝向而不是眼动：眼动要单独开权限、在模拟器里也拿不到；
 * 头显朝向在所有设备上都稳定，评审现场也不会因为校准失败而"点不中"。
 *
 * 三个光点分别在左前、右前、身后 —— 正前方故意不放东西，
 * 这样刚进场景不会被自动切走，必须自己转头才会遇到。
 */
object GazeSelector {
    private const val TAG = "Qianshu"
    private const val DWELL_MS = 1200L
    private const val COS_TOLERANCE = 0.985f // ≈10°

    data class Spot(
        val id: Int,
        val label: String,
        val x: Float,
        val y: Float,
        val z: Float,
        val sceneId: String,
    )

    val spots =
        listOf(
            // 实测：头显正前方是 +Z（fwd=(0,0,1)）
            Spot(0, "勃兰登堡门", -2.6f, 1.4f, 1.5f, "door"),
            Spot(1, "查理检查站", 2.6f, 1.4f, 1.5f, "checkpoint"),
            Spot(2, "东边画廊", 0f, 1.4f, -2.6f, "gallery"),
        )

    var focused: Int? = null
        private set
    var hits: Int = 0
        private set

    private var provider: HMDTrackingProvider? = null
    private var enterAt = 0L
    private var lastLog = 0L

    fun start(onSelect: (Int) -> Unit) {
        if (provider != null) return
        val p = HMDTrackingProvider()
        val started =
            runCatching { p.start() }
                .onFailure { Log.e(TAG, "hmd start failed", it) }
                .getOrNull()
        Log.i(TAG, "gaze: hmd start=$started support=${p.supportState}")
        p.addListener(
            object : DataProvider.DataListener<HMDTrackingData> {
                override fun onProvideData(data: HMDTrackingData) = handle(data, onSelect)
            },
        )
        provider = p
    }

    fun stop() {
        runCatching { provider?.stop() }
        provider = null
        focused = null
        enterAt = 0L
    }

    private fun handle(data: HMDTrackingData, onSelect: (Int) -> Unit) {
        runCatching {
            val pose = data.hmdPose
            val eye = pose.position
            val fwd = pose.rotation.rotateVector(Vector3.FORWARD)
            val now = System.currentTimeMillis()

            var bestId: Int? = null
            spots.forEach { s ->
                val dir = Vector3(s.x - eye.x, s.y - eye.y, s.z - eye.z)
                val len = kotlin.math.sqrt(dir.x * dir.x + dir.y * dir.y + dir.z * dir.z)
                if (len < 0.15f) return@forEach
                val cos = (dir.x * fwd.x + dir.y * fwd.y + dir.z * fwd.z) / len
                if (cos > COS_TOLERANCE) bestId = s.id
            }

            if (bestId != focused) {
                focused = bestId
                enterAt = now
            }
            val id = bestId
            if (id != null && now - enterAt >= DWELL_MS) {
                enterAt = now + 60_000 // 冷却，避免连续触发
                hits += 1
                Log.i(TAG, "gaze: hit spot=$id ($hits)")
                onSelect(id)
            }
            if (now - lastLog > 2000) {
                lastLog = now
                Log.i(
                    TAG,
                    "gaze: eye=(${fmt(eye.x)},${fmt(eye.y)},${fmt(eye.z)}) " +
                        "fwd=(${fmt(fwd.x)},${fmt(fwd.y)},${fmt(fwd.z)}) focus=$focused",
                )
            }
        }.onFailure { Log.e(TAG, "gaze handle failed", it) }
    }

    private fun fmt(v: Float) = String.format("%.2f", v)
}
