// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    // Pertahankan plugin lain yang sudah ada.
    id("com.google.devtools.ksp") version "2.3.14" apply false
}
