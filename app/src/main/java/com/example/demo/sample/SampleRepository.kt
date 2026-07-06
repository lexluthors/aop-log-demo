package com.example.demo.sample

import android.util.Log
import com.mimo.aoplog.runtime.LogTrace

/**
 * 被插桩的示例类 — 演示各种方法场景。
 *
 * 此类位于 com.example.demo.sample 包下，
 * 会被 aopLog { matchPatterns = ["com.example.demo.sample.*.*"] } 匹配并插桩。
 *
 * 场景覆盖：
 * ✓ 有参 + 有返回值
 * ✓ 多参数
 * ✓ void 方法
 * ✓ 抛出异常
 * ✓ 静态方法
 * ✓ @LogTrace 注解
 * ✓ 构造函数
 */
class SampleRepository {

    // ─── 构造函数 ───
    init {
        Log.d("SampleRepo", "构造函数被调用")
    }

    // ─── 有参 + 有返回值 ───
    fun getUserById(userId: String): Map<String, Any?> {
        Thread.sleep(23)  // 模拟耗时
        return mapOf(
            "id" to userId,
            "name" to "张三",
            "age" to 28,
            "email" to "zhangsan@example.com"
        )
    }

    // ─── 多参数（int, String 混合类型） ───
    fun searchUsers(keyword: String, page: Int, pageSize: Int): List<Map<String, Any?>> {
        Thread.sleep(150)  // 模拟慢查询 → 会显示 🐢
        return (1..pageSize).map { i ->
            mapOf(
                "id" to "user_${page * pageSize + i}",
                "name" to "$keyword 用户$i",
                "score" to (80..100).random()
            )
        }
    }

    // ─── void 方法（无返回值） ───
    fun saveUser(userId: String, data: Map<String, Any?>) {
        Thread.sleep(5)
        Log.d("SampleRepo", "保存用户 $userId: $data")
    }

    // ─── 抛出异常 ───
    fun deleteUser(userId: String): Boolean {
        Thread.sleep(10)
        if (userId == "forbidden") {
            throw SecurityException("无权删除用户: $userId")
        }
        return true
    }

    // ─── @LogTrace 注解（注解匹配方式） ───
    @LogTrace(tag = "网络请求")
    fun requestConfig(): String {
        Thread.sleep(50)
        return """{"appId":"demo","interval":30,"enabled":true}"""
    }

    // ─── 带 @LogTrace 且关闭参数记录 ───
    @LogTrace(logArgs = false)
    fun bulkInsert(items: List<String>): Int {
        Thread.sleep(30)
        return items.size
    }

    // ─── 静态方法 ───
    companion object {
        @JvmStatic
        fun formatUserId(raw: String): String {
            return raw.trim().lowercase()
        }

        @JvmStatic
        fun generateId(): String {
            return "id_${System.currentTimeMillis()}"
        }
    }
}
