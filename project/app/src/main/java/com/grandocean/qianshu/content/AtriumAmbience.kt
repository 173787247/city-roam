package com.grandocean.qianshu.content

import android.util.Log
import com.pico.spatial.core.ecs.AmbientAudioComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.LoadType
import com.pico.spatial.core.ecs.resource.AudioResource

/**
 * 中庭环境声。
 *
 * 现在放的是**合成**的底噪循环（风/混响的示意），不是现场录音 —— 现场声要等实拍补。
 * AmbientAudioComponent 走的是"整体氛围"通道：声音不随转头改变方向，
 * 用来铺一层空间底噪；真正的方位感要等 ObjectAudioComponent + 现场素材。
 */
object AtriumAmbience {
    private const val TAG = "Qianshu"
    private const val NAME = "atrium-ambience"
    private const val PATH = "audio/atrium-ambience.ogg"

    private var player: com.pico.spatial.core.ecs.audio.AudioPlayerController? = null

    fun start(volume: Float = 0.45f, host: (Entity) -> Unit) {
        if (player?.isPlaying() == true) return
        runCatching {
            val res = AudioResource.load(name = NAME, path = PATH, loadType = LoadType.FROM_ASSETS)
            val e = Entity()
            e.components.set(AmbientAudioComponent(volume))
            // 音频实体必须真的挂进场景，否则不会产生音轨
            host(e)
            player = e.prepareAudio(res)?.also {
                val ok = it.play()
                Log.i(TAG, "ambient play=$ok playing=${it.isPlaying()}")
            }
        }.onFailure {
            Log.e(TAG, "ambient audio failed: ${it::class.java.simpleName}: ${it.message}", it)
        }
    }

    fun stop() {
        runCatching {
            player?.pause()
            player?.close()
        }
        player = null
    }
}
