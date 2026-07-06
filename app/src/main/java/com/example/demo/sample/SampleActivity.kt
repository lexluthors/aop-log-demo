package com.example.demo.sample

import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.demo.R

/**
 * Demo Activity — 点击按钮触发被插桩的方法。
 *
 * 使用方法：
 * 1. 安装运行 Demo App
 * 2. 点击各个按钮
 * 3. Logcat 过滤标签 "AopLog" 查看插桩输出
 *
 * 预期输出示例：
 * ▶ [com.example.demo.sample.SampleRepository#getUserById]
 *   args: [0]="user_001"
 *   this: SampleRepository@a1b2c3
 *   thread: main
 * ◀ [com.example.demo.sample.SampleRepository#getUserById]
 *   args: [0]="user_001"
 *   return: {id=user_001, name=张三, age=28, email=zhangsan@example.com}
 *   cost: 23ms ✅
 */
class SampleActivity : AppCompatActivity() {

    private val repo = SampleRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sample)

        // 按钮 1：普通查询
        findViewById<Button>(R.id.btn_query)?.setOnClickListener {
            logDivider("普通查询（有参数 + 返回值）")
            val user = repo.getUserById("user_001")
            Log.d("SampleActivity", "结果: $user")
        }

        // 按钮 2：慢查询（观察耗时 🐢 标记）
        findViewById<Button>(R.id.btn_slow_query)?.setOnClickListener {
            logDivider("慢查询（150ms，预期 🐢）")
            val users = repo.searchUsers("测试", page = 1, pageSize = 3)
            Log.d("SampleActivity", "结果: ${users.size} 条")
        }

        // 按钮 3：保存（void 方法，无返回值）
        findViewById<Button>(R.id.btn_save)?.setOnClickListener {
            logDivider("保存（void 方法）")
            repo.saveUser("user_002", mapOf("name" to "李四", "age" to 25))
        }

        // 按钮 4：异常
        findViewById<Button>(R.id.btn_exception)?.setOnClickListener {
            logDivider("触发异常（预期 ✖ THROW）")
            try {
                repo.deleteUser("forbidden")
            } catch (e: SecurityException) {
                Log.e("SampleActivity", "业务捕获异常: ${e.message}")
            }
        }

        // 按钮 5：静态方法
        findViewById<Button>(R.id.btn_static)?.setOnClickListener {
            logDivider("静态方法")
            val formatted = SampleRepository.formatUserId("  USER_003  ")
            Log.d("SampleActivity", "结果: '$formatted'")
        }

        // 按钮 6：@LogTrace 注解匹配
        findViewById<Button>(R.id.btn_annotation)?.setOnClickListener {
            logDivider("@LogTrace 注解方法")
            val config = repo.requestConfig()
            Log.d("SampleActivity", "结果: $config")
        }

        // 按钮 7：调用链（观察调用栈）
        findViewById<Button>(R.id.btn_chain)?.setOnClickListener {
            logDivider("调用链 step1 → step2 → step3 → repo")
            step1()
        }

        // 按钮 8：连续批量调用（观察计数）
        findViewById<Button>(R.id.btn_batch)?.setOnClickListener {
            logDivider("连续 5 次调用")
            repeat(5) { i ->
                repo.getUserById("batch_$i")
            }
        }
    }

    private fun step1() { step2() }
    private fun step2() { step3() }
    private fun step3() {
        repo.getUserById("chain_user")
    }

    private fun logDivider(title: String) {
        Log.d("SampleActivity", "\n════════ $title ════════")
    }
}
