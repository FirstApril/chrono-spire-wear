# Keep kotlinx.serialization serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.chronospire.wear.model.**$$serializer { *; }
-keepclassmembers class com.chronospire.wear.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.chronospire.wear.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
