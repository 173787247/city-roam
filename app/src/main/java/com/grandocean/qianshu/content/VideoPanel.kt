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
 * 空间里的「视频窗」：在场景侧面挂一块 16:9 的面板，循环播放实拍片段。
 *
 * 素材：圣米歇尔山院墙外 15 秒（360 相机拍摄后经 Studio 导出为平面视频）。
 * 这条是「视频进空间」的最小实现，做不成也不影响主流程。
 */
object VideoPanel {
    private const val TAG = "Qianshu"
    private const val MARK = "video-panel"
    private const val ASSET = "video/sjm-panel-15s.mp4"

    private var player: CypressMediaPlayer? = null

    fun attach(ctx: Context, addEntity: (Entity) -> Unit) {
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
            ctx.assets.openFd(ASSET).use { afd -> p.setDataSource(afd) }
            p.prepareAsync()
            player = p
        }.onFailure { Log.e(TAG, "$MARK create failed", it) }

        runCatching {
            val p = player ?: return
            val mesh = MeshResource.createVideoPanel(1.6f, 0.9f, 0.1f)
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
                    setPosition(Vector3(2.4f, 1.45f, -2.6f))
                    eulerAngles = EulerAngles(0f, -55f, 0f)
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
