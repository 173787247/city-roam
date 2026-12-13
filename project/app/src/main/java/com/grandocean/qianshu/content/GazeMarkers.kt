package com.grandocean.qianshu.content

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelEntity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.Vector3

/** 凝视光点：三个小发光球，看一眼停 1.2 秒会切到对应场景。 */
fun buildGazeMarkers(): Entity =
    Entity().apply {
        val glow =
            UnlitMaterial.create().apply {
                setBaseColor(Color4(1.0f, 0.86f, 0.42f, 1f))
            }
        GazeSelector.spots.forEach { s ->
            val ball = ModelEntity(MeshResource.createSphere(0.085f), glow)
            ball.components.set(
                TransformComponent().apply { setPosition(Vector3(s.x, s.y, s.z)) },
            )
            addChild(ball)
        }
    }
