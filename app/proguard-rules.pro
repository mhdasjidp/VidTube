# VidTube R8 / ProGuard Keep Rules
# Preserves WebView JS bridges, Ad Shield, JSON/API models, MediaSession,
# GitHub updater, background download service, and Firebase Messaging.

# Keep annotations (critical for @JavascriptInterface), generics, inner classes, and stack trace line numbers
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,SourceFile,LineNumberTable

# --- WebView JavaScript Bridges & Custom WebViews ---
-keep class android.webkit.JavascriptInterface
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keep class com.example.ui.components.NativeYouTubePlayerEngine$BravoPlayerBridge {
    public *;
    @android.webkit.JavascriptInterface *;
}
-keep class com.example.ui.components.NativeYouTubePlayerEngine$ShortsSlotBBridge {
    public *;
    @android.webkit.JavascriptInterface *;
}
-keep class com.example.browser.BackgroundAwareWebView {
    public *;
}
-keep class com.example.browser.BackgroundAwareWebView$AndroidMediaBridge {
    public *;
    @android.webkit.JavascriptInterface *;
}

# Keep AndroidX WebKit support library boundary interfaces (document-start ad shield scripts)
-keep class androidx.webkit.** { *; }
-keep class org.chromium.support_lib_boundary.** { *; }

# --- Ad Shield & Network Interception ---
-keep class com.example.privacy.** { *; }

# --- Feed, Search, Comments, Descriptions, Channels, RYD, Auth, Playlists & Progress ---
-keep class com.example.browser.** { *; }

# --- Activities, Foreground Services, GitHub Updater & Firebase Messaging ---
-keep class com.example.MainActivity { *; }
-keep class com.example.MediaPlaybackService { *; }
-keep class com.example.update.** { *; }

# --- MediaSessionCompat & Lock-Screen MediaStyle Notification Controls ---
-keep class android.support.v4.media.** { *; }
-keep class androidx.media.** { *; }
-keep class androidx.media.app.NotificationCompat$MediaStyle { *; }

# --- Firebase Cloud Messaging ---
-keep class com.google.firebase.messaging.** { *; }
-keep class com.google.firebase.iid.** { *; }
-keepclassmembers class * extends com.google.firebase.messaging.FirebaseMessagingService {
    public void onMessageReceived(...);
    public void onNewToken(...);
}

# --- Kotlin Enums & Android Parcelables ---
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

# --- Media3 ExoPlayer (Shorts 2-Instance Native Pool: Progressive, Adaptive, HLS, DASH) ---
-keep class androidx.media3.exoplayer.hls.HlsMediaSource$Factory { <init>(...); }
-keep class androidx.media3.exoplayer.dash.DashMediaSource$Factory { <init>(...); }
-keep class androidx.media3.exoplayer.source.DefaultMediaSourceFactory { *; }
-keep class androidx.media3.ui.PlayerView { *; }

# --- Suppress Harmless Optional Dependency Warnings (OkHttp / TLS / Play Services) ---
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
-dontwarn org.bouncycastle.**
-dontwarn okhttp3.internal.platform.**
