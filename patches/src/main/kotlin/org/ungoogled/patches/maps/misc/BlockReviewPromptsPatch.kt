package org.ungoogled.patches.maps.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS
import org.w3c.dom.Element

private val blockReviewPromptsManifestPatch = resourcePatch(
    description = "Removes review broadcast receivers from the manifest.",
) {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val receivers = manifest.getElementsByTagName("receiver")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until receivers.length) {
                val receiver = receivers.item(i) as Element
                val name = receiver.getAttribute("android:name")
                if (name.contains("ReviewAtAPlace") || name.contains("ugc.clientnotification.review")) {
                    toRemove.add(receiver)
                }
            }
            for (receiver in toRemove) {
                receiver.parentNode.removeChild(receiver)
            }
        }
    }
}

@Suppress("unused")
val blockReviewPromptsPatch = bytecodePatch(
    name = "Block review prompts",
    description = "Blocks place review reminders, 'Rate and review' notifications, and post-visit review nudges.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(blockReviewPromptsManifestPatch)

    execute {
        // 1. Short-circuit ReviewAtAPlaceNotificationUpdater onReceive if present in bytecode
        classDefForEach { classDef ->
            if (classDef.type.contains("ReviewAtAPlaceNotificationUpdater")) {
                val mutableClass = mutableClassDefBy(classDef.type)
                val onReceiveMethod = mutableClass.methods.firstOrNull { it.name == "onReceive" }
                onReceiveMethod?.addInstructions(0, "return-void")
            }
        }
    }
}
