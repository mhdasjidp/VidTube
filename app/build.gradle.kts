import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Base64
import java.util.Properties

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
  alias(libs.plugins.firebase.crashlytics)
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
  testOptions {
    unitTests {
      isIncludeAndroidResources = true
      all { testTask ->
        val localRobolectricDir = file("/home/appuser/.m2/repository/org/robolectric/android-all-instrumented/16-robolectric-13921718-i7")
        if (localRobolectricDir.isDirectory) {
          testTask.systemProperty("robolectric.offline", "true")
          testTask.systemProperty("robolectric.dependency.dir", localRobolectricDir.absolutePath)
        }
      }
    }
  }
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

dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.process)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.webkit)
  implementation("androidx.media:media:1.7.0")
  implementation("androidx.media3:media3-exoplayer:1.5.1")
  implementation(libs.coil.compose)
  implementation(libs.firebase.messaging)
  implementation(libs.firebase.crashlytics)
  implementation("com.google.firebase:firebase-analytics")
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.okhttp)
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

@org.gradle.api.tasks.UntrackedTask(because = "Ensures debug.keystore is decoded from debug.keystore.base64 and removes stale flavor dirs before build")
abstract class EnsureDebugKeystoreTask : org.gradle.api.DefaultTask() {
  @get:org.gradle.api.tasks.Internal
  abstract val rootDirProperty: org.gradle.api.provider.Property<File>

  @org.gradle.api.tasks.TaskAction
  fun ensureKeystore() {
    val rootDirFile = rootDirProperty.orNull ?: return
    rootDirFile.resolve("app/src/videos").deleteRecursively()
    rootDirFile.resolve("app/src/browser").deleteRecursively()
    val keystoreFile = rootDirFile.resolve("debug.keystore")
    val keystoreBase64File = rootDirFile.resolve("debug.keystore.base64")
    if (!keystoreFile.exists() && keystoreBase64File.exists()) {
      val decoded = Base64.getMimeDecoder().decode(keystoreBase64File.readText(Charsets.UTF_8))
      keystoreFile.writeBytes(decoded)
    }
  }
}

val ensureDebugKeystore = tasks.register<EnsureDebugKeystoreTask>("ensureDebugKeystore") {
  rootDirProperty.set(rootDir)
}

tasks.matching { it.name == "preBuild" }.configureEach {
  dependsOn(ensureDebugKeystore)
}

