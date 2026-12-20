package com.grandocean.qianshu.content

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * 主窗的界面状态。
 *
 * 放在全局而不是 remember：导览窗关掉再打开时，Compose 会重建，
 * remember 的 tab 会回到 0，用户会"迷路"。放这里就能保持上次所在的页。
 */
object UiState {
    var tab by mutableStateOf(0)

    /** 面板是否收起成一个小按钮（同一个窗口，靠 contentSize 自动缩） */
    var collapsed by mutableStateOf(true)

    /** 动线的当前站（放到全局，好让上一站/下一站常驻在光线栏下面） */
    var routeStep by mutableStateOf(0)

    /** 视频窗放大 / 还原 */
    var videoBig by mutableStateOf(false)

    /** 视频窗切换：false=成片（旁白+字幕），true=无字幕版 */
    var videoRaw by mutableStateOf(false)
}
