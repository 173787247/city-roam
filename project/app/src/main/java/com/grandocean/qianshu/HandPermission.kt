package com.grandocean.qianshu

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * 手部追踪是运行时权限（com.picovr.permission.HAND_TRACKING）。
 * 不申请的话 HandTrackingProvider 会一直返回 WITHOUT_PERMISSION / PENDING。
 */
object HandPermission {
    const val HAND = "com.picovr.permission.HAND_TRACKING"
    private const val REQ = 1001

    fun ensure(ctx: Context) {
        runCatching {
            if (ContextCompat.checkSelfPermission(ctx, HAND) == PackageManager.PERMISSION_GRANTED) {
                Log.i("Qianshu", "hand permission: granted")
                return
            }
            val act = ctx as? Activity ?: return
            ActivityCompat.requestPermissions(act, arrayOf(HAND), REQ)
            Log.i("Qianshu", "hand permission: requesting")
        }.onFailure { Log.e("Qianshu", "hand permission failed", it) }
    }
}
