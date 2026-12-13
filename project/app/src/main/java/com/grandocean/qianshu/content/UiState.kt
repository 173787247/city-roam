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
}
