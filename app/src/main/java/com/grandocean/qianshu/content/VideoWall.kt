package com.grandocean.qianshu.content

import android.content.Context
import android.util.Log
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.VideoPlayerComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MaterialCullingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.VideoMaterial
import com.pico.spatial.core.ecs.video.CypressMediaPlayer
import com.pico.spatial.core.ecs.video.CypressMediaPlayerCallback
import com.pico.spatial.core.ecs.video.CypressMediaPlayerErrorCode
import com.pico.spatial.core.ecs.video.VideoDimensionMode
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3

/**
 * 「影像墙」：6 段 15 秒实拍片段同时播放，排成一道 160° 的弧，人站在中间转头看。
 *
 * 这是「视频进空间」的完整版——单块屏是 VideoPanel（挂在场景侧面），
 * 这里把 6 块屏摆成扇形：左三块、右三块，正前方空出来看全景。
 * 每块 2.0×1.125m，离人约 3.2m，相邻夹角 32°。
 */
object VideoWall {
    private const val TAG = "Qianshu"
    private const val MARK = "video-wall"
    private const val RADIUS = 3.2f
    private const val HEIGHT = 1.55f
    private const val SPREAD_DEG = 32f

    /** 六段：院墙外 / 修道院内部 / 草坪小径 / 村落屋顶 / 石阶庭院 / 堤道全景 */
    private val CLIPS =
        listOf(
            "video/clip-002.mp4",
            "video/clip-003.mp4",
            "video/clip-004.mp4",
            "video/clip-006.mp4",
            "video/clip-007.mp4",
            "video/clip-009.mp4",
        )

    private val players = mutableListOf<CypressMediaPlayer>()

    fun attach(ctx: Context, addEntity: (Entity) -> Unit) {
        if (players.isEmpty()) {
            CLIPS.forEachIndexed { i, path ->
                runCatching {
                    val p = CypressMediaPlayer()
                    p.setLoop(true)
                    runCatching { p.setVolume(0f) }
                    p.registerCypressMediaPlayerCallback(
                        object : CypressMediaPlayerCallback {
                            override fun onPrepared() {
                                runCatching { p.play() }
                                Log.i(TAG, "$MARK $i prepared, playing")
                            }
                            override fun onStarted() {}
                            override fun onCompleted() {}
                            override fun onSeekToCompleted() {}
                            override fun onPaused() {}
                            override fun onStopped() {}
                            override fun onVideoSizeChanged(width: Int, height: Int) {
                                Log.i(TAG, "$MARK $i size ${width}x$height")
                            }
                            override fun onError(code: CypressMediaPlayerErrorCode) {
                                Log.e(TAG, "$MARK $i error ${code.code}")
                            }
                        },
                    )
                    ctx.assets.openFd(path).use { afd -> p.setDataSource(afd) }
                    p.prepareAsync()
                    players += p
                }.onFailure { Log.e(TAG, "$MARK create $i failed", it) }
            }
        }

        runCatching {
            if (players.size != CLIPS.size) {
                Log.e(TAG, "$MARK players=${players.size}/${CLIPS.size} -> fallback to single panel")
                VideoPanel.attach(ctx) { addEntity(it) }
                return
            }
            players.forEachIndexed { i, p ->
                val mesh = MeshResource.createVideoPanel(2.0f, 1.125f, 0.1f)
                if (!mesh.valid) {
                    Log.e(TAG, "$MARK mesh $i invalid")
                    return@runCatching
                }
                val mat =
                    VideoMaterial(
                        BlendingMode.OPAQUE,
                        VideoDimensionMode.MONO,
                        MaterialCullingMode.BACK,
                    )
                val entity = Entity()
                entity.components.set(VideoPlayerComponent(p, mesh, mat))
                val theta = (-SPREAD_DEG * (CLIPS.size - 1) / 2f) + SPREAD_DEG * i
                val rad = Math.toRadians(theta.toDouble())
                entity.components.set(
                    TransformComponent().apply {
                        setPosition(
                            Vector3(
                                (Math.sin(rad) * RADIUS).toFloat(),
                                HEIGHT,
                                -(Math.cos(rad) * RADIUS).toFloat(),
                            ),
                        )
                        eulerAngles = EulerAngles(0f, -theta, 0f)
                    },
                )
                addEntity(entity)
            }
            Log.i(TAG, "$MARK attached ${CLIPS.size} panels")
        }.onFailure { Log.e(TAG, "$MARK attach failed", it) }
    }
}
