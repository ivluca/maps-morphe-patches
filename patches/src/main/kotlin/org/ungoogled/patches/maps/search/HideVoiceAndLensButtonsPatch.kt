package org.ungoogled.patches.maps.search

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.ungoogled.patches.maps.ui.mapsId
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS

@Suppress("unused")
val hideVoiceAndLensButtonsPatch = bytecodePatch(
    name = "Hide voice and lens buttons",
    description = "Hides Voice Search (Microphone) and Google Lens buttons on the search bar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)

    execute {
        // 1. Locate ModSearchOmniboxMicrophoneLayout and ModSearchOmniboxLiveViewEntryLayout classes
        var micClass: String? = null
        var lensClass: String? = null

        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lorg/ungoogled/")) return@classDefForEach
            for (method in classDef.methods) {
                if (method.name != "<clinit>") continue
                val instructions = method.implementation?.instructions ?: continue
                for (insn in instructions) {
                    val str = ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ?: continue
                    if (str == "ModSearchOmniboxMicrophoneLayout") {
                        micClass = classDef.type
                    } else if (str == "ModSearchOmniboxLiveViewEntryLayout") {
                        lensClass = classDef.type
                    }
                }
            }
        }

        if (micClass == null) throw PatchException("ModSearchOmniboxMicrophoneLayout class not found")
        if (lensClass == null) throw PatchException("ModSearchOmniboxLiveViewEntryLayout class not found")

        // 2. Hide omnibox components by setting visibility flag to false in their layout builder method
        for (targetClass in listOf(micClass, lensClass)) {
            val mutableClass = mutableClassDefBy(targetClass)
            val buildMethod = mutableClass.methods.firstOrNull { method ->
                val instructions = method.implementation?.instructions ?: return@firstOrNull false
                instructions.any { insn ->
                    if (insn.opcode != Opcode.INVOKE_DIRECT) return@any false
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                    ref.name == "<init>" && ref.parameterTypes.size == 4 &&
                        ref.parameterTypes[1] == "Z" && ref.parameterTypes[2] == "Z"
                }
            } ?: throw PatchException("Layout build method not found in $targetClass")

            val instructions = buildMethod.implementation!!.instructions.toList()
            val bhxbInitIdx = instructions.indexOfFirst {
                if (it.opcode != Opcode.INVOKE_DIRECT) return@indexOfFirst false
                val ref = (it as? ReferenceInstruction)?.reference as? MethodReference ?: return@indexOfFirst false
                ref.name == "<init>" && ref.parameterTypes.size == 4 &&
                    ref.parameterTypes[1] == "Z" && ref.parameterTypes[2] == "Z"
            }

            if (bhxbInitIdx < 0) {
                throw PatchException("Component visibility init call not found in $targetClass")
            }

            // The instruction preceding the invoke sets the boolean visible register to 1 (const/4 vX, 0x1)
            var constIdx = bhxbInitIdx - 1
            while (constIdx >= 0 && constIdx >= bhxbInitIdx - 5 && instructions[constIdx].opcode != Opcode.CONST_4) {
                constIdx--
            }
            if (constIdx >= 0 && instructions[constIdx].opcode == Opcode.CONST_4) {
                val reg = (instructions[constIdx] as OneRegisterInstruction).registerA
                buildMethod.replaceInstruction(constIdx, "const/4 v$reg, 0x0")
            } else {
                throw PatchException("Expected const/4 instruction before component init in $targetClass")
            }
        }

        // 3. Also hide SearchView voice button if search_voice_btn is present in dex
        val searchVoiceBtnId = try {
            mapsId(ResourceType.ID, "search_voice_btn")
        } catch (_: Exception) {
            null
        }

        if (searchVoiceBtnId != null) {
            var searchViewInit: MutableMethod? = null
            classDefForEach { classDef ->
                if (classDef.type.startsWith("Lorg/ungoogled/")) return@classDefForEach
                for (method in classDef.methods) {
                    if (method.name != "<init>") continue
                    val instructions = method.implementation?.instructions ?: continue
                    for (insn in instructions) {
                        val lit = (insn as? NarrowLiteralInstruction)?.narrowLiteral ?: continue
                        if (lit == searchVoiceBtnId) {
                            searchViewInit = mutableClassDefBy(classDef.type).methods.first {
                                it.name == method.name && it.parameterTypes == method.parameterTypes
                            }
                            return@classDefForEach
                        }
                    }
                }
            }

            searchViewInit?.let { method ->
                val instructions = method.implementation!!.instructions.toList()
                val idIdx = instructions.indexOfFirst {
                    (it as? NarrowLiteralInstruction)?.narrowLiteral == searchVoiceBtnId
                }
                if (idIdx >= 0) {
                    val reg = (instructions[idIdx] as OneRegisterInstruction).registerA
                    method.replaceInstruction(idIdx, "const/4 v$reg, 0x0")
                }
            }
        }
    }
}
