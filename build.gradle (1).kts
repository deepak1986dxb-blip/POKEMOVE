plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android { namespace = "com.pokemove.gps"; compileSdk = 35
 defaultConfig { applicationId = "com.pokemove.gps"; minSdk = 26; targetSdk = 34; versionCode = 2; versionName = "2.0" }
}
dependencies { implementation("org.osmdroid:osmdroid-android:6.1.20") }
