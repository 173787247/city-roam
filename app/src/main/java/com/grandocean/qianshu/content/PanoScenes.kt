package com.grandocean.qianshu.content

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** 一个可站的场景。 */
data class PanoScene(
    val id: String,
    val title: String,
    val meta: String,
    val asset: String,
    /** 素材是否就绪。false 时不允许切入（避免切进去看到白卡片占位）。 */
    val ready: Boolean = true,
)

/** 一组场景（一个地点）。 */
data class SceneGroup(
    val id: String,
    val title: String,
    val scenes: List<PanoScene>,
)

/** 柏林实拍（2026-12-01/02，已拼成 2:1 等距圆柱）。 */
val berlinScenes =
    listOf(
        PanoScene("door", "勃兰登堡门", "52.5163, 13.3781 · 10:31", "pano/door.jpg"),
        PanoScene("tier-a", "歌德碑 · 晨", "52.5150, 13.3757 · 10:26", "pano/tier-a.jpg"),
        PanoScene("tier-b", "歌德碑 · 午", "52.5138, 13.3767 · 12:01", "pano/tier-b.jpg"),
        PanoScene("checkpoint", "查理检查站", "52.5072, 13.3905 · 12:51", "pano/checkpoint.jpg"),
        PanoScene("gallery", "东边画廊", "52.5082, 13.4345 · 14:17", "pano/gallery.jpg"),
        PanoScene("street", "Seydlitzstraße", "52.5009, 13.3581 · 14:58", "pano/street.jpg"),
        PanoScene("charlottenburg", "夏洛滕堡宫前院", "52.5208, 13.2958 · 10:53", "pano/charlottenburg.jpg"),
        PanoScene("charlottenburg-a", "夏洛滕堡宫前院 · 阴", "52.5208, 13.2958 · 10:37", "pano/charlottenburg-a.jpg"),
        PanoScene("kreuzberg", "区政厅街 · 蓝熊", "52.5164, 13.3020 · 11:27", "pano/kreuzberg.jpg"),
    )

/** 圣米歇尔山（2026-12-05 实拍，360 相机，经授权使用）。 */
val sjmScenes =
    listOf(
        PanoScene("sjm-010", "堤道 · 中轴", "法国 · 诺曼底 · 2026-12-05", "pano/sjm-010.jpg"),
        PanoScene("sjm-008", "堤道 · 远景", "法国 · 诺曼底 · 2026-12-05", "pano/sjm-008.jpg"),
        PanoScene("sjm-005", "院墙外 · 滩涂", "法国 · 诺曼底 · 2026-12-05", "pano/sjm-005.jpg"),
        PanoScene("sjm-011", "堤道 · 另一侧", "法国 · 诺曼底 · 2026-12-05", "pano/sjm-011.jpg"),
        PanoScene("sjm-videos", "影像墙 · 六段", "圣米歇尔山 · 6 × 15 秒", "pano/sjm-010.jpg"),
    )

val sceneGroups =
    listOf(
        SceneGroup("berlin", "柏林", berlinScenes),
        SceneGroup("sjm", "圣米歇尔山", sjmScenes),
    )

/** 当前场景（全进程共享）。 */
object PanoState {
    var groupIndex by mutableStateOf(0)
    var index by mutableStateOf(0)

    /** 0=晨 1=昼 2=暮。只调球面整体色温，不改素材。 */
    var lightMode by mutableStateOf(1)

    val group: SceneGroup get() = sceneGroups[groupIndex.coerceIn(0, sceneGroups.lastIndex)]
    val current: PanoScene get() = group.scenes[index.coerceIn(0, group.scenes.lastIndex)]

    fun select(group: Int, scene: Int) {
        groupIndex = group.coerceIn(0, sceneGroups.lastIndex)
        index = scene.coerceIn(0, sceneGroups[groupIndex].scenes.lastIndex)
    }
}
