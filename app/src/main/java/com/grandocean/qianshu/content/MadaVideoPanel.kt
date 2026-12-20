package com.grandocean.qianshu.content

import android.content.Context
import android.util.Log
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.video.VideoDimensionMode
import com.pico.spatial.core.ecs.VideoPlayerComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MaterialCullingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.VideoMaterial
import com.pico.spatial.core.ecs.video.CypressMediaPlayer
import com.pico.spatial.core.ecs.video.CypressMediaPlayerCallback
import com.pico.spatial.core.ecs.video.CypressMediaPlayerErrorCode
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3

/**
 * 马达加斯加场景里的「视频窗」：循环播放 AI 剪辑样片。
 */
object MadaVideoPanel {
    private const val TAG = "Qianshu"
    private const val MARK = "mada-video-panel"
    private var player: CypressMediaPlayer? = null
    private var currentAsset: String? = null

    fun attach(ctx: Context, asset: String = "video/mada-edit.mp4", big: Boolean = false, addEntity: (Entity) -> Unit) {
        if (player != null && currentAsset != asset) {
            runCatching { player?.stop(); player?.close() }
            player = null
        }
        currentAsset = asset
        // 切场景回来：播放器还在，但上一块视频屏实体已随旧舞台销毁。
        // 这里不能直接 return，要把实体重新挂到新舞台上（复用同一个 player）。
        if (player == null) runCatching {
            val p = CypressMediaPlayer()
            p.setLoop(true)
            runCatching { p.setVolume(0f) }
            p.registerCypressMediaPlayerCallback(
                object : CypressMediaPlayerCallback {
                    override fun onPrepared() {
                        runCatching { p.play() }
                        Log.i(TAG, "$MARK prepared, playing")
                    }
                    override fun onStarted() {}
                    override fun onCompleted() {
                        runCatching { p.play() }
                    }
                    override fun onSeekToCompleted() {}
                    override fun onPaused() {}
                    override fun onStopped() {}
                    override fun onVideoSizeChanged(width: Int, height: Int) {
                        Log.i(TAG, "$MARK size ${width}x$height")
                    }
                    override fun onError(code: CypressMediaPlayerErrorCode) {
                        Log.e(TAG, "$MARK error ${code.code}")
                    }
                },
            )
            ctx.assets.openFd(asset).use { afd -> p.setDataSource(afd) }
            p.prepareAsync()
            player = p
        }.onFailure { Log.e(TAG, "$MARK create failed", it) }

        runCatching {
            val p = player ?: return
            val w = if (big) 3.2f else 1.9f
            val h = if (big) 1.8f else 1.06875f
            val mesh = MeshResource.createVideoPanel(w, h, 0.1f)
            if (!mesh.valid) {
                Log.e(TAG, "$MARK mesh invalid")
                return@runCatching
            }
            val mat = VideoMaterial(
                BlendingMode.OPAQUE,
                VideoDimensionMode.MONO,
                MaterialCullingMode.BACK,
            )
            val entity = Entity()
            entity.components.set(VideoPlayerComponent(p, mesh, mat))
            entity.components.set(
                TransformComponent().apply {
                    setPosition(if (big) Vector3(0f, 1.55f, -3.0f) else Vector3(1.75f, 1.5f, -2.9f))
                    eulerAngles = EulerAngles(0f, if (big) 0f else -32f, 0f)
                },
            )
            addEntity(entity)
            Log.i(TAG, "$MARK attached")
        }.onFailure { Log.e(TAG, "$MARK failed", it) }
    }

    fun detach() {
        runCatching {
            player?.stop()
            player?.close()
        }
        player = null
    }
}
