package org.ungoogled.patches.maps.search

import app.morphe.patcher.patch.resourcePatch
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS
import java.io.File

@Suppress("unused")
val hideVoiceAndLensButtonsPatch = resourcePatch(
    name = "Hide voice and lens buttons",
    description = "Hides Voice Search (Microphone) and Google Lens buttons on the search bar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)

    execute {
        val emptyVector = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="1dp"
    android:height="1dp"
    android:viewportWidth="1"
    android:viewportHeight="1" />
""".trimIndent() + "\n"

        val targetNames = setOf(
            "gs_google_lens_2_vd_theme_24",
            "gs_mic_detect_auto_vd_theme_24",
            "abc_ic_voice_search_api_material",
            "ic_color_mic",
            "ic_mic",
            "KOL1",
            "iOm",
            "GC9",
            "ADG",
            "1gs"
        )

        val res = this["res"]
        res.walkTopDown().forEach { file ->
            if (file.isFile && file.extension == "xml") {
                val nameWithoutExt = file.nameWithoutExtension
                if (nameWithoutExt in targetNames) {
                    file.writeText(emptyVector)
                }
            }
        }
    }
}
