# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# ============================================================================
# REGLAS DE SEGURIDAD - ProGuard/R8
# ============================================================================

# Mantener clases de Firebase (necesarias para funcionamiento correcto)
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# Mantener modelos de datos para Firestore (necesario para serialización)
-keep class com.example.application.models.** { *; }
-keepclassmembers class com.example.application.models.** { *; }

# Mantener clases de Tink (librería de cifrado)
-keep class com.google.crypto.tink.** { *; }
-dontwarn com.google.crypto.tink.**

# Mantener clases de Glide (carga de imágenes)
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule { <init>(...); }
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
  **[] $VALUES;
  public *;
}
-keep class com.bumptech.glide.load.data.ParcelFileDescriptorRewinder$InternalRewinder {
  *** rewind();
}

# Ofuscar agresivamente todo lo demás
-repackageclasses ''
-allowaccessmodification
-overloadaggressively

# Optimizaciones
-optimizations !code/simplification/arithmetic,!code/simplification/cast,!field/*,!class/merging/*
-optimizationpasses 5

# SEGURIDAD: Remover logs en producción para no exponer información sensible
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
    public static *** w(...);
    public static *** e(...);
}

# Mantener atributos necesarios para debugging de crashes (sin revelar código fuente)
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Mantener nombres de clases de excepción para debugging
-keepnames class * extends java.lang.Exception

# Mantener anotaciones
-keepattributes *Annotation*

# Mantener métodos nativos
-keepclasseswithmembernames class * {
    native <methods>;
}

# Mantener setters/getters usados por reflection
-keepclassmembers public class * {
    void set*(***);
    *** get*();
}
