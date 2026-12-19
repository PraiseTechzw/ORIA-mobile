# ORIA ProGuard / R8 release rules
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,AnnotationDefault

# Room database, entities, DAOs & generated implementations
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keepclassmembers class * {
    @androidx.room.Insert *;
    @androidx.room.Update *;
    @androidx.room.Delete *;
    @androidx.room.Query *;
}
-keep class com.example.data.local.** { *; }

# Firebase AI Logic, App Check, Firestore, Auth & reCAPTCHA Enterprise
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.appcheck.** { *; }
-keep class com.google.firebase.firestore.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.android.recaptcha.** { *; }
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers @androidx.annotation.Keep class * { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.recaptcha.**

# Credential Manager & Google Identity
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.**

# Kotlin Coroutines & Serialization Metadata
-keepclassmembers class kotlinx.coroutines.internal.** { *; }
-dontwarn kotlinx.coroutines.**

# Keep ORIA BroadcastReceivers, AppWidgetProvider & Deep Link parsers
-keep public class com.example.domain.plans.ReadingReminderReceiver
-keep public class com.example.domain.audio.OriaAudioActionReceiver
-keep public class com.example.widget.OriaVerseWidgetProvider
-keep class com.example.widget.DailyWidgetVerse { *; }
-keep class com.example.widget.WidgetLayoutConfig { *; }

# Keep Android Keystore vault & Backup serialization models
-keep class com.example.core.security.OriaKeystoreVault { *; }
-keep class com.example.core.security.OriaBackupManager { *; }
-keep class com.example.domain.ai.ContextualVerseAnalysis { *; }
-keep class com.example.domain.ai.SermonDraft { *; }
-keep class com.example.domain.ai.BibleLessonDraft { *; }
-keep class com.example.domain.ai.PrayerDraft { *; }
-keep class com.example.domain.ai.QuizDraft { *; }
-keep class com.example.domain.ai.QuizQuestionDraft { *; }

# Preserve reflection-safe enum values
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
