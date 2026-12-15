import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Base64
import java.util.Properties

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

val versionPropsFile = rootProject.file("version.properties")
val versionProps = Properties().apply {
  if (versionPropsFile.exists()) {
    versionPropsFile.inputStream().use { stream -> load(stream) }
  }
}
val resolvedVersionMajor = versionProps.getProperty("VERSION_MAJOR", "1").trim()
val resolvedVersionMinor = versionProps.getProperty("VERSION_MINOR", "0").trim()
val resolvedVersionPatch = versionProps.getProperty("VERSION_PATCH", "2").trim()
val resolvedVersionCode = versionProps.getProperty("VERSION_CODE", "2").trim().toIntOrNull() ?: 2
val resolvedVersionName = "$resolvedVersionMajor.$resolvedVersionMinor.$resolvedVersionPatch"
val formattedBuildTimestamp = ZonedDateTime.now(ZoneId.of("Asia/Kolkata"))
  .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z"))

android {
  namespace = "com.example"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.aistudio.obsidian.oknnoj.videos"
    minSdk = 24
    targetSdk = 35
    versionCode = resolvedVersionCode
    versionName = resolvedVersionName

    buildConfigField("boolean", "IS_STANDALONE_VIDEOS_APP", "true")
    buildConfigField("String", "APP_NAME", "\"VidTube\"")
    buildConfigField("String", "BUILD_TIMESTAMP", "\"$formattedBuildTimestamp\"")
    manifestPlaceholders["appName"] = "VidTube"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  // Do not remove or modify these signingConfigs. They are necessary for building, installing,
  // and updating Android apps in AI Studio.
  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  androidResources {
    localeFilters += listOf("en")
  }
  packaging {
    resources {
      excludes += listOf(
        "/META-INF/{AL2.0,LGPL2.1}",
        "META-INF/LICENSE*",
        "META-INF/NOTICE*",
        "META-INF/DEPENDENCIES",
        "DebugProbesKt.bin",
        "kotlin-tooling-metadata.json"
      )
    }
  }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
}

googleServices { missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN }

// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in the future if needed.
dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  // implementation(libs.androidx.biometric)
  // implementation(libs.androidx.fragment.ktx)
  // implementation(libs.androidx.camera.camera2)
  // implementation(libs.androidx.camera.core)
  // implementation(libs.androidx.camera.lifecycle)
  // implementation(libs.androidx.camera.view)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  // implementation(libs.androidx.compose.material3.windowsize)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  // implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  // implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.process)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  // implementation(libs.androidx.lifecycle.viewmodel.compose)
  // implementation(libs.androidx.navigation.compose)
  // implementation(libs.androidx.room.ktx)
  // implementation(libs.androidx.room.runtime)
  implementation(libs.androidx.webkit)
  implementation(libs.androidx.media3.exoplayer)
  implementation(libs.androidx.media3.exoplayer.dash)
  implementation(libs.androidx.media3.exoplayer.hls)
  implementation(libs.androidx.media3.ui)
  // implementation(libs.androidx.media3.session)
  implementation("androidx.media:media:1.7.0")
  implementation(libs.coil.compose)
  // implementation(libs.converter.moshi)
  // implementation(libs.firebase.ai)
  // Uncomment to use Firestore:
  // implementation(libs.firebase.firestore)
  implementation(libs.firebase.messaging)

  // Uncomment ALL FOUR of the following dependencies together to use Firebase Auth and Google
  // Sign-In via Credential Manager:
  // implementation(libs.firebase.auth)
  // implementation(libs.androidx.credentials)
  // implementation(libs.androidx.credentials.play.services)
  // implementation(libs.googleid)
  // implementation(libs.firebase.appcheck.recaptcha)
  // implementation(libs.firebase.appcheck.debug)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  // implementation(libs.logging.interceptor)
  // implementation(libs.moshi.kotlin)
  implementation(libs.okhttp)
  // implementation(libs.okhttp.dnsoverhttps)
  // implementation(libs.play.services.location)
  // implementation(libs.retrofit)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  // debugImplementation(libs.androidx.compose.ui.test.manifest)
  // debugImplementation(libs.androidx.compose.ui.tooling)
  // "ksp"(libs.androidx.room.compiler)
  // "ksp"(libs.moshi.kotlin.codegen)
}

abstract class ExportVidTubeApkTask : org.gradle.api.DefaultTask() {
  @get:org.gradle.api.tasks.Internal
  abstract val buildDirProperty: org.gradle.api.file.DirectoryProperty

  @get:org.gradle.api.tasks.Internal
  abstract val rootDirProperty: org.gradle.api.provider.Property<File>

  @get:org.gradle.api.tasks.Internal
  var didExportApkSuccessfully: Boolean = false

  @org.gradle.api.tasks.TaskAction
  fun exportApk() {
    didExportApkSuccessfully = false
    val buildDirFile = buildDirProperty.get().asFile
    val rootDirFile = rootDirProperty.get()
    val apkOutputsRoot = buildDirFile.resolve("outputs/apk")
    val debugApkDir = apkOutputsRoot.resolve("debug")
    val exportDir = rootDirFile.resolve("exported_apk")
    exportDir.mkdirs()
    val targetApk = exportDir.resolve("VidTube-latest.apk")
    val allowedCanonicalPath = targetApk.canonicalPath

    // Remove empty legacy flavor directories if present
    rootDirFile.resolve("app/src/videos").deleteRecursively()
    rootDirFile.resolve("app/src/browser").deleteRecursively()

    if (debugApkDir.exists()) {
      val builtApks = debugApkDir.walkTopDown()
        .filter { it.isFile && it.extension.equals("apk", ignoreCase = true) }
        .toList()
      val newestApk = builtApks.maxByOrNull { it.lastModified() }
      if (newestApk != null) {
        newestApk.copyTo(targetApk, overwrite = true)

        // Ensure debug.keystore is decoded from debug.keystore.base64 if missing, then sign with v1+v2+v3
        val keystoreFile = rootDirFile.resolve("debug.keystore")
        val keystoreBase64File = rootDirFile.resolve("debug.keystore.base64")
        if (!keystoreFile.exists() && keystoreBase64File.exists()) {
          val decoded = Base64.getMimeDecoder().decode(keystoreBase64File.readText(Charsets.UTF_8))
          keystoreFile.writeBytes(decoded)
        }
        val sdkRoot = System.getenv("ANDROID_SDK_ROOT") ?: System.getenv("ANDROID_HOME")
        if (keystoreFile.exists() && !sdkRoot.isNullOrBlank()) {
          val buildToolsDir = File(sdkRoot, "build-tools")
          val apksigner = buildToolsDir.listFiles()
            ?.filter { it.isDirectory }
            ?.sortedBy { it.name }
            ?.mapNotNull { dir ->
              val candidate = File(dir, "apksigner")
              if (candidate.isFile && candidate.canExecute()) candidate else null
            }
            ?.lastOrNull()
          if (apksigner != null) {
            val signProcess = ProcessBuilder(
              apksigner.absolutePath,
              "sign",
              "--ks", keystoreFile.absolutePath,
              "--ks-key-alias", "androiddebugkey",
              "--ks-pass", "pass:android",
              "--key-pass", "pass:android",
              "--v1-signing-enabled", "true",
              "--v2-signing-enabled", "true",
              "--v3-signing-enabled", "true",
              targetApk.absolutePath
            ).redirectErrorStream(true).start()
            val signOutput = signProcess.inputStream.bufferedReader().readText()
            val exitCode = signProcess.waitFor()
            if (exitCode != 0) {
              throw org.gradle.api.GradleException("apksigner failed (exit $exitCode): $signOutput")
            }
          }
        }

        didExportApkSuccessfully = targetApk.exists() && targetApk.length() > 0L
      }
      builtApks.forEach { it.delete() }
    }

    // Delete app/build/outputs/apk/ and any stale or intermediate .apk files across the project
    // so strictly exported_apk/VidTube-latest.apk exists
    apkOutputsRoot.deleteRecursively()
    rootDirFile.walkTopDown()
      .filter {
        it.isFile &&
          it.extension.equals("apk", ignoreCase = true) &&
          it.canonicalPath != allowedCanonicalPath
      }
      .forEach { it.delete() }
    rootDirFile.resolve("apk").deleteRecursively()
  }
}

tasks.register<ExportVidTubeApkTask>("exportVidTubeApk") {
  buildDirProperty.set(layout.buildDirectory)
  rootDirProperty.set(rootDir)
  doLast {
    val exportTask = this as ExportVidTubeApkTask
    val rootDirFile = exportTask.rootDirProperty.get()
    val exportedApk = rootDirFile.resolve("exported_apk/VidTube-latest.apk")
    val propsFile = rootDirFile.resolve("version.properties")
    if (exportTask.didExportApkSuccessfully && exportedApk.exists() && propsFile.exists()) {
      val currentProps = Properties().apply {
        propsFile.inputStream().use { stream -> load(stream) }
      }
      val major = currentProps.getProperty("VERSION_MAJOR", "1").trim()
      val minor = currentProps.getProperty("VERSION_MINOR", "0").trim()
      val currentPatch = currentProps.getProperty("VERSION_PATCH", "2").trim().toIntOrNull() ?: 2
      val currentCode = currentProps.getProperty("VERSION_CODE", "2").trim().toIntOrNull() ?: 2
      val compiledVersionName = "$major.$minor.$currentPatch"
      val publishedAtUtc = ZonedDateTime.now(ZoneId.of("UTC"))
        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'"))

      val changelogFile = rootDirFile.resolve("changelog.txt")
      val changelogBullets = if (changelogFile.exists()) {
        val topSectionBullets = mutableListOf<String>()
        var seenSectionHeaders = 0
        for (rawLine in changelogFile.readLines(Charsets.UTF_8)) {
          val trimmed = rawLine.trim()
          if (trimmed.isEmpty()) continue
          if (trimmed.startsWith("##")) {
            seenSectionHeaders++
            if (seenSectionHeaders >= 2 || topSectionBullets.isNotEmpty()) {
              break
            }
            continue
          }
          if (trimmed.startsWith("#")) {
            continue
          }
          val cleaned = trimmed.replace(Regex("^[-*•]+\\s*"), "").trim()
          if (cleaned.isNotEmpty()) {
            topSectionBullets.add(cleaned)
          }
        }
        topSectionBullets
      } else {
        emptyList()
      }.ifEmpty {
        listOf("Bug fixes and stability improvements in v$compiledVersionName")
      }

      fun escapeJsonString(raw: String): String {
        val sb = StringBuilder(raw.length + 16)
        for (ch in raw) {
          when (ch) {
            '\\' -> sb.append("\\\\")
            '"' -> sb.append("\\\"")
            '\b' -> sb.append("\\b")
            '\u000C' -> sb.append("\\f")
            '\n' -> sb.append("\\n")
            '\r' -> sb.append("\\r")
            '\t' -> sb.append("\\t")
            else -> {
              if (ch.code < 0x20) {
                sb.append(String.format("\\u%04x", ch.code))
              } else {
                sb.append(ch)
              }
            }
          }
        }
        return sb.toString()
      }

      val apkVersionSnapshotFile = rootDirFile.resolve("exported_apk/apk-version.json")
      apkVersionSnapshotFile.parentFile?.mkdirs()
      apkVersionSnapshotFile.writeText(
        buildString {
          appendLine("{")
          appendLine("  \"versionCode\": $currentCode,")
          appendLine("  \"versionName\": \"${escapeJsonString(compiledVersionName)}\",")
          appendLine("  \"publishedAt\": \"${escapeJsonString(publishedAtUtc)}\",")
          appendLine("  \"changelog\": [")
          changelogBullets.forEachIndexed { index, bullet ->
            val trailingComma = if (index < changelogBullets.lastIndex) "," else ""
            appendLine("    \"${escapeJsonString(bullet)}\"$trailingComma")
          }
          appendLine("  ]")
          appendLine("}")
        }
      )

      println("==================================================================")
      println("VidTube APK Exported: v$compiledVersionName (versionCode=$currentCode)")
      println("Published At (UTC):   $publishedAtUtc")
      println("What's New Changelog (${changelogBullets.size} items):")
      changelogBullets.forEach { bullet ->
        println("  • $bullet")
      }
      println("==================================================================")

      val nextPatch = currentPatch + 1
      val nextCode = currentCode + 1
      propsFile.writeText(
        buildString {
          appendLine("VERSION_MAJOR=$major")
          appendLine("VERSION_MINOR=$minor")
          appendLine("VERSION_PATCH=$nextPatch")
          appendLine("VERSION_CODE=$nextCode")
        }
      )
    }
  }
}

tasks.matching { it.name == "assembleDebug" }.configureEach {
  finalizedBy("exportVidTubeApk")
}

@org.gradle.api.tasks.UntrackedTask(because = "Installs JVM-wide AWT uncaught exception guard for KSP and cleans stale flavor dirs")
abstract class InstallKspAwtGuardTask : org.gradle.api.DefaultTask() {
  @get:org.gradle.api.tasks.Internal
  abstract val rootDirProperty: org.gradle.api.provider.Property<File>

  @org.gradle.api.tasks.TaskAction
  fun installGuard() {
    val rootDirFile = rootDirProperty.orNull
    if (rootDirFile != null) {
      rootDirFile.resolve("app/src/videos").deleteRecursively()
      rootDirFile.resolve("app/src/browser").deleteRecursively()
      listOf(
        "img_aegis_simple_logo_1795638835226.jpg",
        "img_launcher_aegis_1795638534230.jpg",
        "img_launcher_obsidian_1795617374924.jpg",
        "img_startpage_backdrop_1795617487496.jpg"
      ).forEach { name ->
        rootDirFile.resolve("app/src/main/res/drawable/$name").delete()
      }
      rootDirFile.resolve("exported_apk/Bravo-latest.apk").delete()
      val keystoreFile = rootDirFile.resolve("debug.keystore")
      val keystoreBase64File = rootDirFile.resolve("debug.keystore.base64")
      if (!keystoreFile.exists() && keystoreBase64File.exists()) {
        val decoded = Base64.getMimeDecoder().decode(keystoreBase64File.readText(Charsets.UTF_8))
        keystoreFile.writeBytes(decoded)
      }
    }
    val kspGuardHandler = Thread.UncaughtExceptionHandler { thread, throwable ->
      val isKspDisposedAwtError =
        thread.name.startsWith("AWT-EventQueue") &&
          (throwable.message?.contains("ksp.com.intellij.") == true ||
            throwable.stackTrace.any { it.className.startsWith("ksp.com.intellij.") })
      if (!isKspDisposedAwtError) {
        System.err.print("Exception in thread \"${thread.name}\" ")
        throwable.printStackTrace(System.err)
      }
    }
    Thread.setDefaultUncaughtExceptionHandler(kspGuardHandler)
    Thread.getAllStackTraces().keys
      .filter { it.name.startsWith("AWT-EventQueue") }
      .forEach { it.uncaughtExceptionHandler = kspGuardHandler }
  }
}

val kspBootGuardHandler = Thread.UncaughtExceptionHandler { thread, throwable ->
  val isKspDisposedAwtError =
    thread.name.startsWith("AWT-EventQueue") &&
      (throwable.message?.contains("ksp.com.intellij.") == true ||
        throwable.stackTrace.any { it.className.startsWith("ksp.com.intellij.") })
  if (!isKspDisposedAwtError) {
    System.err.print("Exception in thread \"${thread.name}\" ")
    throwable.printStackTrace(System.err)
  }
}
Thread.setDefaultUncaughtExceptionHandler(kspBootGuardHandler)
Thread.getAllStackTraces().keys
  .filter { it.name.startsWith("AWT-EventQueue") }
  .forEach { it.uncaughtExceptionHandler = kspBootGuardHandler }

val installKspAwtGuard = tasks.register<InstallKspAwtGuardTask>("installKspAwtGuard") {
  rootDirProperty.set(rootDir)
}

tasks.matching { it.name.startsWith("ksp") || it.name == "preBuild" }.configureEach {
  dependsOn(installKspAwtGuard)
}


