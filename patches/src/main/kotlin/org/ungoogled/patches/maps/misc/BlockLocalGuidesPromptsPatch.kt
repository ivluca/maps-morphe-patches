package org.ungoogled.patches.maps.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.ungoogled.patches.maps.ui.mapsId
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS

@Suppress("unused")
val blockLocalGuidesPromptsPatch = bytecodePatch(
    name = "Block Local Guides prompts",
    description = "Disables Local Guides program invites, points and level-up popups, and contribution prompts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)

    execute {
        // 1. Suppress prompt/dialog display methods referencing Local Guides strings
        val stringResourceNames = listOf(
            "AWARD_NEW_LOCAL_GUIDE_LEVEL",
            "EARNED_LOCAL_GUIDES_POINTS",
            "LOCAL_GUIDE_LEARN_MORE",
        )

        val localGuideStringIds = stringResourceNames.mapNotNull { name ->
            try {
                mapsId(ResourceType.STRING, name)
            } catch (_: Exception) {
                null
            }
        }.toSet()

        if (localGuideStringIds.isNotEmpty()) {
            classDefForEach { classDef ->
                if (classDef.type.startsWith("Lorg/ungoogled/")) return@classDefForEach
                for (method in classDef.methods) {
                    val instructions = method.implementation?.instructions ?: continue
                    for (insn in instructions) {
                        val lit = (insn as? NarrowLiteralInstruction)?.narrowLiteral ?: continue
                        if (lit in localGuideStringIds) {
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

        // 2. Suppress achievement popups referencing LocalGuideLevelUpAchievementState / ReachedLocalGuideLevelAchievementState
        val achievementStrings = setOf(
            "LocalGuideLevelUpAchievementState",
            "ReachedLocalGuideLevelAchievementState",
        )

        val achievementClasses = mutableSetOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lorg/ungoogled/")) return@classDefForEach
            for (method in classDef.methods) {
                val instructions = method.implementation?.instructions ?: continue
                for (insn in instructions) {
                    val str = ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ?: continue
                    if (achievementStrings.any { str.contains(it) }) {
                        achievementClasses.add(classDef.type)
                        break
                    }
                }
            }
        }

        // Suppress any factory/builder method that instantiates these achievement states
        if (achievementClasses.isNotEmpty()) {
            classDefForEach { classDef ->
                if (classDef.type.startsWith("Lorg/ungoogled/")) return@classDefForEach
                for (method in classDef.methods) {
                    val instructions = method.implementation?.instructions ?: continue
                    for (insn in instructions) {
                        if (insn.opcode == Opcode.NEW_INSTANCE) {
                            val ref = (insn as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.TypeReference
                            if (ref?.type in achievementClasses) {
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
}
