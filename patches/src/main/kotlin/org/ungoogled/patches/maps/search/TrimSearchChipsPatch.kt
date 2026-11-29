package org.ungoogled.patches.maps.search

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS

private const val MISSING_METADATA_STRING = "CategoricalType %s is missing from CATEGORICAL_TYPE_TO_METADATA."

/**
 * Finds the category chip appender method (Lbesu;->ad in 26.44).
 * This method builds each categorical search chip and appends it to the home screen
 * search chips carousel.
 */
private object AddCategoryChipFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string(MISSING_METADATA_STRING)),
)

@Suppress("unused")
val trimSearchChipsPatch = bytecodePatch(
    name = "Trim search chips",
    description = "Removes unwanted category chips (Restaurants, Hotels, Attractions, Bars, EV Charging, Museums) " +
        "from the search chips carousel under the search bar, keeping Coffee, Gas, Groceries, Parks, Pharmacies, and ATMs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)

    execute {
        val method = AddCategoryChipFingerprint.originalMethod
        val mutableMethod = mutableClassDefBy(method.definingClass).methods.first {
            it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
        }

        // Parameter 2 (p2) is the CategoricalType enum instance.
        // If it matches any of the categories requested to be removed, return early before adding.
        val firstInsn = mutableMethod.implementation!!.instructions.first()
        mutableMethod.addInstructionsWithLabels(
            0,
            """
                if-eqz p2, :cond_filter_done
                invoke-virtual { p2 }, Ljava/lang/Enum;->name()Ljava/lang/String;
                move-result-object v0

                const-string v1, "RESTAURANTS"
                invoke-virtual { v0, v1 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :cond_check_hotels
                return-void

                :cond_check_hotels
                const-string v1, "HOTELS"
                invoke-virtual { v0, v1 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :cond_check_attractions
                return-void

                :cond_check_attractions
                const-string v1, "ATTRACTIONS"
                invoke-virtual { v0, v1 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :cond_check_bars
                return-void

                :cond_check_bars
                const-string v1, "BARS"
                invoke-virtual { v0, v1 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :cond_check_ev
                return-void

                :cond_check_ev
                const-string v1, "ELECTRIC_VEHICLE_CHARGING"
                invoke-virtual { v0, v1 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :cond_check_museums
                return-void

                :cond_check_museums
                const-string v1, "MUSEUMS"
                invoke-virtual { v0, v1 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :cond_filter_done
                return-void
            """,
            ExternalLabel("cond_filter_done", firstInsn),
        )
    }
}
