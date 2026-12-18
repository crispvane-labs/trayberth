# Trayberth R8 / ProGuard rules
-keepattributes SourceFile,LineNumberTable

# Explicit keeps for reflective ViewModel Factory construction and DataStore preference types
-keep class com.crispvanelabs.trayberth.ui.TrayberthViewModel { *; }
-keep class com.crispvanelabs.trayberth.ui.TrayberthViewModel$Factory { *; }
-keep class com.crispvanelabs.trayberth.data.** { *; }
-dontwarn androidx.datastore.**
