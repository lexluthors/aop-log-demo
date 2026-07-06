package com.example.demo.handler

import android.util.Log
import com.mimo.aoplog.runtime.BaseLogHandler

/**
 * 自定义日志 Handler 示例。
 *
 * 演示了 Handler 可以做到的一切：
 * ✅ 自定义输出格式（带 emoji 标记、颜色区分）
 * ✅ 参数安全序列化（防止 OOM）
 * ✅ 耗时分级标记（快/慢/超慢）
 * ✅ 异常调用栈精简输出
 * ✅ 可随意引入第三方库（Gson/OkHttp/Room 等）
 *
 * 在 Logcat 中过滤 "AopLog" 即可看到输出。
 */
class DebugLogHandler : BaseLogHandler() {

    companion object {
        private const val TAG = "AopLog"

        // 用 emoji 区分不同阶段（Logcat 中一目了然）
        private const val ICON_ENTER = "▶"
        private const val ICON_EXIT = "◀"
        private const val ICON_THROW = "✖"
    }

    // ═══════════════════════════════════════════════════════════
    // onEnter — 方法进入时
    // ═══════════════════════════════════════════════════════════
    override fun onEnter(
        className: String, methodName: String, descriptor: String,
        isStatic: Boolean, instance: Any?, args: Array<Any?>?
    ) {
        val sb = StringBuilder()
        sb.appendLine("$ICON_ENTER [$className#$methodName]")

        // 打印参数
        if (!args.isNullOrEmpty()) {
            sb.append("  args: ")
            args.forEachIndexed { index, arg ->
                val argStr = safeString(arg)
                sb.append("[$index]=$argStr")
                if (index < args.size - 1) sb.append(", ")
            }
            sb.appendLine()
        }

        // 打印实例（非静态方法）
        if (!isStatic && instance != null) {
            sb.appendLine("  this: ${instance.javaClass.simpleName}@${instance.hashCode().toString(16)}")
        }

        // 打印线程
        sb.append("  thread: ${Thread.currentThread().name}")

        Log.d(TAG, sb.toString())
    }

    // ═══════════════════════════════════════════════════════════
    // onExit — 方法正常返回时
    // ═══════════════════════════════════════════════════════════
    override fun onExit(
        className: String, methodName: String, descriptor: String,
        isStatic: Boolean, instance: Any?, args: Array<Any?>?,
        returnValue: Any?, costMs: Long
    ) {
        val sb = StringBuilder()
        sb.appendLine("$ICON_EXIT [$className#$methodName]")

        // 打印参数（方便对照入参和返回值）
        if (!args.isNullOrEmpty()) {
            sb.append("  args: ")
            args.forEachIndexed { index, arg ->
                sb.append("[$index]=${safeString(arg)}")
                if (index < args.size - 1) sb.append(", ")
            }
            sb.appendLine()
        }

        // 打印返回值
        if (returnValue != null) {
            sb.appendLine("  return: ${safeString(returnValue)}")
        }

        // 打印耗时（分级标记：快 ✅ / 一般 ⚠️ / 慢 🐢）
        if (costMs >= 0) {
            val level = when {
                costMs < 16 -> "✅"      // 一帧内，流畅
                costMs < 100 -> "⚠️"     // 可感知
                else -> "🐢"             // 卡顿
            }
            sb.appendLine("  cost: ${costMs}ms $level")
        }

        Log.d(TAG, sb.toString())
    }

    // ═══════════════════════════════════════════════════════════
    // onThrow — 方法抛出异常时
    // ═══════════════════════════════════════════════════════════
    override fun onThrow(
        className: String, methodName: String, descriptor: String,
        isStatic: Boolean, instance: Any?, args: Array<Any?>?,
        throwable: Throwable, costMs: Long
    ) {
        val sb = StringBuilder()
        sb.appendLine("$ICON_THROW [$className#$methodName]")

        // 打印参数
        if (!args.isNullOrEmpty()) {
            sb.append("  args: ")
            args.forEachIndexed { index, arg ->
                sb.append("[$index]=${safeString(arg)}")
                if (index < args.size - 1) sb.append(", ")
            }
            sb.appendLine()
        }

        // 打印异常
        sb.appendLine("  error: ${throwable.javaClass.simpleName}: ${throwable.message}")

        // 打印耗时
        if (costMs >= 0) {
            sb.appendLine("  cost: ${costMs}ms")
        }

        // 打印精简调用栈（只显示项目内的栈帧）
        val projectFrames = throwable.stackTrace
            .filter { it.className.startsWith("com.example") }
            .take(5)
        if (projectFrames.isNotEmpty()) {
            sb.appendLine("  at:")
            projectFrames.forEach { frame ->
                sb.appendLine("    ${frame.className}.${frame.methodName}(:${frame.lineNumber})")
            }
        }

        Log.e(TAG, sb.toString())
    }

    // ═══════════════════════════════════════════════════════════
    // 工具方法
    // ═══════════════════════════════════════════════════════════

    /**
     * 安全序列化对象。
     * 可替换为 Gson：Gson().toJson(obj).take(maxLen)
     */
    private fun safeString(obj: Any?, maxLen: Int = 100): String {
        return try {
            when (obj) {
                null -> "null"
                is String -> "\"${obj.take(maxLen)}\""
                is ByteArray -> "byte[${obj.size}]"
                is IntArray -> "int${obj.contentToString()}"
                is Array<*> -> "[${obj.joinToString(",") { safeString(it, 40) }}]"
                is Collection<*> -> "(${obj.size}items)"
                is Map<*, *> -> "{${obj.size}keys}"
                else -> obj.toString().take(maxLen)
            }
        } catch (e: Exception) {
            "<err:${e.message}>"
        }
    }
}
