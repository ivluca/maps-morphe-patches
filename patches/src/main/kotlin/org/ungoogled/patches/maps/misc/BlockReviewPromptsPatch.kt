package org.ungoogled.patches.maps.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.resource.ResourceType
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import org.ungoogled.patches.maps.ui.mapsId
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

        // 2. Short-circuit AtAPlaceNotificationWorkScheduler implementations
        classDefForEach { classDef ->
            val isScheduler = classDef.interfaces.any { it.contains("AtAPlaceNotificationWorkScheduler") }
            if (isScheduler) {
                val mutableClass = mutableClassDefBy(classDef.type)
                val scheduleMethod = mutableClass.methods.firstOrNull { it.name == "scheduleWork" }
                scheduleMethod?.let { method ->
                    method.addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
                }
            }
        }

        // 3. Suppress review notification builder by locating review notification string resources
        val reviewSubtitleId = try {
            mapsId(ResourceType.STRING, "REVIEW_AT_A_PLACE_NOTIFICATION_SUBTITLE")
        } catch (_: Exception) {
            null
        }

        if (reviewSubtitleId != null) {
            classDefForEach { classDef ->
                if (classDef.type.startsWith("Lorg/ungoogled/")) return@classDefForEach
                for (method in classDef.methods) {
                    val instructions = method.implementation?.instructions ?: continue
                    for (insn in instructions) {
                        val lit = (insn as? NarrowLiteralInstruction)?.narrowLiteral ?: continue
                        if (lit == reviewSubtitleId) {
                            val mutableMethod = mutableClassDefBy(classDef.type).methods.first {
                                it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
                            }
                            if (mutableMethod.returnType == "V") {
                                mutableMethod.addInstructions(0, "return-void")
                            } else if (mutableMethod.returnType.startsWith("L") || mutableMethod.returnType.startsWith("[")) {
                                mutableMethod.addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
                            }
                            break
                        }
                    }
                }
            }
        }
    }
}
