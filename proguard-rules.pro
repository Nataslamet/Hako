# Aturan R8 Hako (build manual). Shrink + optimasi, TANPA
# obfuscate supaya crash log di HP tetap terbaca.
-dontobfuscate
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Komponen yang dirujuk manifest/layout widget: akar shrink.
-keep class com.nata.scraper.MainActivity { *; }
-keep class com.nata.scraper.App { *; }
-keep class com.nata.scraper.ApkProvider { *; }
-keep class com.nata.scraper.ScheduleReceiver { *; }
-keep class com.nata.scraper.PasteWidgetProvider { *; }
-keep class com.nata.scraper.DownloadService { *; }
-keep class com.nata.scraper.MainActivity$ZoomImageView { *; }
-keep class com.nata.scraper.MainActivity$CheckmarkView { *; }
-keep class com.nata.scraper.PlatformIconView { *; }

# Anotasi compile-only library (OkHttp/Media3/Guava/Kotlin).
-dontwarn javax.annotation.**
-dontwarn org.checkerframework.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn kotlin.annotations.jvm.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn com.google.j2objc.annotations.**
-dontwarn java.lang.ClassValue
-dontwarn java.lang.SafeVarargs
-dontwarn javax.lang.model.element.Modifier
-dontwarn sun.misc.Unsafe
