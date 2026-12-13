package com.grandocean.qianshu.content

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelEntity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3

/**
 * 地面光带：从脚下往前铺一段发光条，指向"下一站"。
 *
 * 为什么这么做：商场里真正让人不迷路的是地上的指引，不是地图。
 * 光带比箭头温和，也不会挡住视线。
 *
 * 现在做的是**静态渐亮**（近处亮、远处暗），没有流动动画 ——
 * 逐帧改材质需要帧回调，模拟器上没验证过，先不做冒险的版本。
 */
fun buildFloorBand(
    from: Float = 0.8f,
    to: Float = 3.0f,
    segments: Int = 9,
    offsetX: Float = -2.5f,
): Entity =
    Entity().apply {
        val step = (to - from) / segments
        repeat(segments) { i ->
            val z = from + step * i
            // 越靠近观者越亮，远端收暗，形成"朝前"的方向感
            val t = i / (segments - 1f)
            val glow = 0.85f - 0.55f * t
            // 透明材质在模拟器上会把整个场景渲染成黑屏（和 Portal 一个症状），
            // 这里先用不透明，用亮度差表达"近亮远暗"
            val mat =
                UnlitMaterial.create().apply {
                    setBaseColor(Color4(glow, glow * 0.78f, glow * 0.38f, 1f))
                }
            val quad = ModelEntity(MeshResource.createPlane(0.42f, step * 0.55f), mat)
            quad.components.set(
                TransformComponent().apply {
                    setPosition(Vector3(offsetX, 0.012f, z))
                    // 平面默认立着，绕 X 转 -90° 躺到地上
                    setEulerAngles(EulerAngles(-90f, 0f, 0f))
                },
            )
            addChild(quad)
        }
    }
