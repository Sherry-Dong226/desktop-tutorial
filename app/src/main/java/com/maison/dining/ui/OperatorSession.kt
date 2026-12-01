package com.maison.dining.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * 店长身份（经营者）会话。
 *
 * 后厨管理、AI 经营简报这类"经营者视角"的功能只在解锁后可进入；
 * 解锁状态只存在内存里，应用重启后自动失效，避免顾客误入。
 */
object OperatorSession {
    /** 演示用店长密码；真实项目应改为服务端校验 + 加盐哈希。 */
    private const val PASSWORD = "dxr20070226"

    var unlocked by mutableStateOf(false)
        private set

    /** 校验密码，成功则解锁本次会话。 */
    fun tryUnlock(input: String): Boolean {
        return if (input.trim() == PASSWORD) {
            unlocked = true
            true
        } else {
            false
        }
    }

    fun lock() {
        unlocked = false
    }
}
