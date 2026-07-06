plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    // ═══════════════════════════════════════════════════════════
    // 应用 AOP 日志插件（通过 includeBuild 从 aop-log-tool 引入）
    // ═══════════════════════════════════════════════════════════
    id("com.mimo.aoplog")
}

android {
    namespace = "com.example.demo"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.demo"
        minSdk = 21
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        debug {
            isDebuggable = true
        }
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }
}

// ══════════════════════════════════════════════════════════════
// AOP 日志插件配置
// ══════════════════════════════════════════════════════════════
aopLog {
    // 总开关：release 构建时设为 false，debug 构建设为 true
    enabled = true

    // 自定义 Handler 类的全限定名（必须实现 LogHandler 接口）
    handlerClass = "com.example.demo.handler.DebugLogHandler"

    // ─── 切点匹配规则（三种方式可同时使用） ───

    // 方式一：注解匹配 — 方法上加 @LogTrace 注解的才会被插桩
    matchAnnotations = listOf("com.mimo.aoplog.runtime.LogTrace")

    // 方式二：Pattern 匹配 — 通配符规则
    matchPatterns = listOf(
        "com.example.demo.sample.*.*",     // sample 包下所有类的所有方法
    )

    // 方式三：类名精确匹配（取消注释启用）
    // matchClasses = listOf("com.example.demo.sample.SampleRepository")

    // 排除规则（优先级最高）
    excludePatterns = listOf(
        "*.toString",
        "*.hashCode",
        "*.equals",
    )

    // ─── 可选行为 ───
    logArgs = true           // 传递参数给 Handler
    logReturnValue = true    // 传递返回值给 Handler
    computeCost = true       // 计算方法耗时
}

dependencies {
    // ═══════════════════════════════════════════════════════════
    // 引入 runtime 库（只在 debug 构建引入）
    // ═══════════════════════════════════════════════════════════
    debugImplementation("com.mimo.aoplog:aop-log-runtime:1.0.0")

    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
}
