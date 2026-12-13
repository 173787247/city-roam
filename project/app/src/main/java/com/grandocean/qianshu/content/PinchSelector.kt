package com.grandocean.qianshu.content

import android.util.Log
import com.pico.spatial.tracking.DataProvider
import com.pico.spatial.tracking.hand.HandTrackingData
import com.pico.spatial.tracking.hand.HandTrackingProvider

/**
 * 捏合手势：食指与拇指捏一下（pinchValue 过阈值）就触发一次。
 *
 * 和凝视并存：凝视用来"看过去"，捏合用来"确认/前进"。
 * 模拟器里手部数据不一定有，所以这里只做"有就用、没有就安静"的处理。
 */
object PinchSelector {
    private const val TAG = "Qianshu"
    private const val PINCH_ON = 0.85f
    private const val PINCH_OFF = 0.5f

    private var provider: HandTrackingProvider? = null
    private var armed = true
    private var lastLog = 0L
    var hits: Int = 0
        private set

    fun start(onPinch: () -> Unit) {
        if (provider != null) return
        val p = HandTrackingProvider()
        val started =
            runCatching { p.start() }
                .onFailure { Log.e(TAG, "hand start failed", it) }
                .getOrNull()
        Log.i(TAG, "pinch: hand start=$started support=${p.supportState}")
        if (started?.name != "SUCCESS") {
            // 没有权限或尚未就绪：不要缓存 provider，下次进场景再试
            runCatching { p.stop() }
            return
        }
        p.addListener(
            object : DataProvider.DataListener<HandTrackingData> {
                override fun onProvideData(data: HandTrackingData) {
                    runCatching {
                        val left = data.leftPinch
                        val right = data.rightPinch
                        val v = maxOf(
                            if (left?.isReady == true) left.pinchValue else 0f,
                            if (right?.isReady == true) right.pinchValue else 0f,
                        )
                        val now = System.currentTimeMillis()
                        if (now - lastLog > 4000) {
                            lastLog = now
                            Log.i(TAG, "pinch: value=${"%.2f".format(v)} ready=${left?.isReady}/${right?.isReady}")
                        }
                        if (v >= PINCH_ON && armed) {
                            armed = false
                            hits += 1
                            Log.i(TAG, "pinch: hit ($hits)")
                            onPinch()
                        } else if (v <= PINCH_OFF) {
                            armed = true
                        }
                    }.onFailure { Log.e(TAG, "pinch handle failed", it) }
                }
            },
        )
        provider = p
    }

    fun stop() {
        runCatching { provider?.stop() }
        provider = null
        armed = true
    }
}
