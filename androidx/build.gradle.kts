plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.metalava)
}

android {
    namespace = "io.github.oppsgo.android.theme.androidx"
    defaultConfig {
        // appcompat-resources 1.7.0 要求 minSdk 21；core 仍保持 16。
        minSdk = 21
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

metalava {
    filename.set("api/api.txt")
    javaSourceLevel.set(JavaVersion.VERSION_1_8)
    enforceCheck.set(true)
}

// 单测需要可选 UI 库在运行时 classpath 上；继承 compileOnly，避免同一坐标声明两次。
configurations.named("testImplementation") {
    extendsFrom(configurations["compileOnly"])
}

dependencies {
    api(projects.core)
    // 不传递、不锁版本；AppCompat / RV / CardView / ViewPager2 / Material 为可选能力，只参与编译。
    compileOnly(libs.androidx.appcompat)
    compileOnly(libs.androidx.core.ktx)
    compileOnly(libs.androidx.recyclerview)
    compileOnly(libs.androidx.cardview)
    compileOnly(libs.androidx.viewpager2)
    compileOnly(libs.androidx.material)

    testImplementation(libs.robolectric)
    testImplementation(libs.junit)
    testRuntimeOnly(libs.junit.vintage.engine)
}
