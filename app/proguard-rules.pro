# NuroDash R8 / ProGuard rules
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Keep domain models & enums cleanly
-keep class com.nurodash.braingame.domain.** { *; }
-keep class com.nurodash.braingame.data.** { *; }
