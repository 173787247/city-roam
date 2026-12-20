package com.grandocean.qianshu.content

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelEntity
import com.pico.spatial.core.ecs.resource.MaterialCullingMode
import com.pico.spatial.core.ecs.resource.MaterialTextureParameter
import com.pico.spatial.core.ecs.resource.MaterialTextureSampler
import com.pico.spatial.core.ecs.resource.SamplerWrapMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PrimitiveSphereTopology
import com.pico.spatial.core.ecs.resource.SphereOption
import com.pico.spatial.core.ecs.resource.TextureResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial

/**
 * 全景球：把等距柱状图贴到球的内壁上，人站在球心就是环视。
 * 内翻面用 MaterialCullingMode.FRONT，这样从里往外看才不会被剔除。
 */
class PanoSphereEntity(
    texturePath: String,
    radius: Float = 5f,
    tint: com.pico.spatial.core.math.Color4? = null,
) : Entity() {
    init {
        val texture = TextureResource(texturePath)
        val mesh =
            MeshResource.createSphere(
                SphereOption(radius).setTopology(PrimitiveSphereTopology.LATLON).setName("panoSphere")
            )
        val sampler = MaterialTextureSampler().apply {
            // 经度方向循环采样，消除全景球 UV 接缝处的一像素裂缝
            sWrapMode = SamplerWrapMode.REPEAT
            tWrapMode = SamplerWrapMode.CLAMP_TO_EDGE
        }
        val material =
            UnlitMaterial.create().apply {
                setBaseColorTextureParameter(MaterialTextureParameter(texture, sampler, 0))
                setCullingMode(MaterialCullingMode.FRONT)
                if (tint != null) setBaseColor(tint)
            }
        addChild(ModelEntity(mesh, material))
    }
}
