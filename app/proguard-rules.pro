# Keep Room schemas and entities
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Retrofit & Gson
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.mtrx.store.data.remote.dto.** { *; }

# Coil
-keep class coil.** { *; }
-dontwarn coil.**

# Preserve Gson TypeToken generic signatures under R8
-keepattributes Signature
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keep class com.mtrx.store.data.remote.dto.** { *; }
