pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
    }
}

// ══════════════════════════════════════════════════════════════
// 引入 aop-log-tool 作为 composite build
// 路径指向 aop-log-tool 项目根目录
// ══════════════════════════════════════════════════════════════
includeBuild("../aop-log-tool")

rootProject.name = "aop-log-demo"
include(":app")
