plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    id("maven-publish")
}

android {
    namespace = "com.aman.imagepicker2"
    compileSdk = 35

    defaultConfig {
        minSdk = 24
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)

    // For image loading
    implementation("io.coil-kt:coil:2.6.0")

    // Activity/Fragment KTX for result contracts
    implementation("androidx.activity:activity-ktx:1.9.2")
    implementation("androidx.fragment:fragment-ktx:1.8.2")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}

// Publishing configuration
afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])

                groupId = "com.github.aman"
                artifactId = "imagepicker2"
                version = "1.0.0"

                pom {
                    name.set("ImagePicker2")
                    description.set("A beautiful Kotlin image picker library with camera & gallery support.")
                    url.set("https://github.com/aman/ImagePicker2")

                    licenses {
                        license {
                            name.set("Apache License 2.0")
                            url.set("https://www.apache.org/licenses/LICENSE-2.0")
                        }
                    }

                    developers {
                        developer {
                            id.set("aman")
                            name.set("Aman")
                            email.set("you@example.com")
                        }
                    }

                    scm {
                        connection.set("scm:git:github.com/aman/ImagePicker2.git")
                        developerConnection.set("scm:git:ssh://github.com/aman/ImagePicker2.git")
                        url.set("https://github.com/aman/ImagePicker2")
                    }
                }
            }
        }
    }
}
