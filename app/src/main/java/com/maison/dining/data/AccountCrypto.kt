package com.maison.dining.data

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * 本机账号的密码工具：手机号归一化 + 加盐 SHA-256。
 * 账号只保存在本机 Room 数据库，不上传服务器；忘记密码只能重置数据。
 */
object AccountCrypto {

    /** 只保留数字，登录 / 注册 / 修改资料都用同一套归一化规则。 */
    fun normalizePhone(input: String): String = input.filter { it.isDigit() }

    fun newSalt(): String {
        val bytes = ByteArray(8)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun hash(salt: String, password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$salt:$password".toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    /** v2.1.0 升级上来的示例账号默认密码：123456。 */
    const val DEFAULT_SALT = "maison002"
    fun defaultHash(): String = hash(DEFAULT_SALT, "123456")
}
