package com.grandocean.qianshu.content

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ImageBasedLightSource
import com.pico.spatial.core.ecs.LoadType
import com.pico.spatial.core.ecs.StageEnvironmentLightingComponent
import com.pico.spatial.core.ecs.resource.TextureResource
import com.pico.spatial.ui.foundation.content.SpatialView

/** 全景环境实体：把一张图作为场景的环境背景。 */
class PanoIblEntity(private val path: String) : Entity() {
    suspend fun initialize() {
        val texture = TextureResource.load(path = path, loadType = LoadType.FROM_ASSETS)
        texture.use {
            val source = ImageBasedLightSource.Single(it)
            components.set(StageEnvironmentLightingComponent(source, 8f))
        }
    }
}

/** 全沉浸场景：先只放环境背景，验证「能不能站进去看到全景」。 */
@Composable
fun PanoScene(path: String = "pano_test.jpg") {
    var entity by remember { mutableStateOf<Entity?>(null) }

    LaunchedEffect(path) {
        val created = PanoIblEntity(path)
        created.initialize()
        entity = created
    }

    SpatialView(
        initial = { content, _ ->
            entity?.let { content.addEntity(it) }
        },
    )
}
