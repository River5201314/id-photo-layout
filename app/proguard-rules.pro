# ===== 保留应用层全部：Composable / View / 回调 / 数据，避免内部类与方法被裁 =====
-keep class com.osmanjan.idphoto.** { *; }

# ===== COUI 组件库（含反射接入的主题 LocalTextStyles，避免被裁剪/改名） =====
-keep class io.github.suqi8.coui.** { *; }
-keep class io.github.itoseo.coui.** { *; }

# ===== 协程 =====
-keep class kotlinx.coroutines.** { *; }

# ===== Native 方法 =====
-keepclasseswithmembernames class * { native <methods>; }

# ===== 枚举反射 =====
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# ===== 通用属性保留 =====
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes EnclosingMethod
-keepattributes InnerClasses
-keepattributes JavascriptInterface
