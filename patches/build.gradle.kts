group = "org.ungoogled"

patches {
    about {
        name = "ivluca patches"
        description = "GMaps: de-Googling, privacy and UI patches for Google Maps, with microG-RE support."
        source = "git@github.com:ivluca/maps-morphe-patches.git"
        author = "ivluca"
        contact = "https://github.com/ivluca"
        website = "https://github.com/ivluca/maps-morphe-patches"
        license = "GPLv3"
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
}

tasks {
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
