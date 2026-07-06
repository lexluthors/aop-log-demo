package com.example.demo

import android.app.Application
import android.util.Log
import com.example.demo.handler.DebugLogHandler
import com.mimo.aoplog.runtime.LogManager
import com.mimo.aoplog.runtime.handler.CompositeHandler
import com.mimo.aoplog.runtime.handler.CountLogHandler
import com.mimo.aoplog.runtime.handler.FileLogHandler
import com.mimo.aoplog.runtime.handler.LogcatLogHandler
import com.mimo.aoplog.runtime.handler.FilterHandler

/**
 * Demo Application — 展示 LogManager 的多种初始化方式。
 *
 * 运行时切换不同的初始化方式，观察 Logcat 输出差异。
 */
class SampleApp : Application() {

    // 保存计数 Handler 引用，用于 dump 统计报告
    private var counterHandler: CountLogHandler? = null

    override fun onCreate() {
        super.onCreate()

        // ═══════════════════════════════════════════USER_003
        // ════════
        // ★ 当前使用：自定义 Handler（推荐）
        // ═══════════════════════════════════════════════════
        LogManager.init(DebugLogHandler())


        // ═══════════════════════════════════════════════════
        // 以下方案取消注释即可切换，体验不同的输出效果
        // ═══════════════════════════════════════════════════


        // ─── 方案 A：内置 Logcat 输出 ───
        // LogManager.init(LogcatLogHandler(
        //     LogcatLogHandler.Config(
        //         showThread = true,
        //         showCost = true,
        //         showCallStack = false
        //     )
        // ))


        // ─── 方案 B：Logcat + 文件 同时输出 ───
        // val fileHandler = FileLogHandler(this)
        // LogManager.init(CompositeHandler(
        //     LogcatLogHandler(),
        //     fileHandler
        // ))
        // // 在 Activity.onPause 中调用 fileHandler.flush()


        // ─── 方案 C：Logcat + 计数统计 ───
        // counterHandler = CountLogHandler()
        // LogManager.init(CompositeHandler(
        //     LogcatLogHandler(),
        //     counterHandler!!
        // ))
        // // 在需要时调用：Log.d("Stats", counterHandler!!.dumpReport())


        // ─── 方案 D：过滤器（只关注 sample 包，耗时 > 10ms 才输出） ───
        // LogManager.init(FilterHandler(
        //     LogcatLogHandler(),
        //     FilterHandler.Config(
        //         includePackages = listOf("com.example.demo.sample"),
        //         minCostMs = 10
        //     )
        // ))


        // ─── 方案 E：完全自定义（匿名类，内部可用任意第三方库） ───
        // LogManager.init(object : com.mimo.aoplog.runtime.LogHandler {
        //     override fun onEnter(className: String, methodName: String,
        //                          descriptor: String, isStatic: Boolean,
        //                          instance: Any?, args: Array<Any?>?) {
        //         // 用 Gson 序列化、用 OkHttp 上报...
        //     }
        //     override fun onExit(className: String, methodName: String,
        //                         descriptor: String, isStatic: Boolean,
        //                         instance: Any?, args: Array<Any?>?,
        //                         returnValue: Any?, costMs: Long) {}
        //     override fun onThrow(className: String, methodName: String,
        //                          descriptor: String, isStatic: Boolean,
        //                          instance: Any?, args: Array<Any?>?,
        //                          throwable: Throwable, costMs: Long) {}
        // })


        Log.d("SampleApp", "✅ AOP Log initialized")
    }
}
