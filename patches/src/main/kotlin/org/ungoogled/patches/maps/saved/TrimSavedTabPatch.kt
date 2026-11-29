package org.ungoogled.patches.maps.saved

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.ungoogled.patches.maps.ui.mapsId
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS

@Suppress("unused")
val trimSavedTabPatch = bytecodePatch(
    name = "Trim saved tab",
    description = "Removes Recently saved, Visited, Timeline shortcuts, Home/Work shortcuts, and " +
        "Recent places from the Saved tab, leaving only Your lists.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)

    execute {
        val yourListsTitleId = mapsId(ResourceType.STRING, "SAVED_TAB_YOUR_LISTS_MODULE_TITLE")
        val newListLabelId = mapsId(ResourceType.STRING, "SAVED_TAB_YOUR_LISTS_MODULE_NEW_LIST_BUTTON_LABEL")

        // 1. Dynamically identify all component types associated with Your Lists
        val yourListsTypes = mutableSetOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lorg/ungoogled/")) return@classDefForEach
            for (method in classDef.methods) {
                val instructions = method.implementation?.instructions ?: continue
                for (insn in instructions) {
                    val lit = (insn as? NarrowLiteralInstruction)?.narrowLiteral ?: continue
                    if (lit == yourListsTitleId || lit == newListLabelId) {
                        yourListsTypes.add(classDef.type)
                        break
                    }
                }
            }
        }

        if (yourListsTypes.isEmpty()) {
            throw PatchException("Your lists component classes not found")
        }

        // 2. Locate the Saved tab ImmutableList builder method dynamically
        var targetMethod: MutableMethod? = null
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lorg/ungoogled/")) return@classDefForEach
            for (method in classDef.methods) {
                val instructions = method.implementation?.instructions ?: continue
                var hasBuilder = false
                var hasYourLists = false
                for (insn in instructions) {
                    if (insn.opcode == Opcode.INVOKE_STATIC) {
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                        if (ref?.definingClass == "Lcom/google/common/collect/ImmutableList;" && ref.name == "builder") {
                            hasBuilder = true
                        }
                    } else if (insn.opcode == Opcode.NEW_INSTANCE) {
                        val ref = (insn as? ReferenceInstruction)?.reference as? TypeReference
                        if (ref?.type in yourListsTypes) {
                            hasYourLists = true
                        }
                    }
                }
                if (hasBuilder && hasYourLists) {
                    targetMethod = mutableClassDefBy(classDef.type).methods.first {
                        it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
                    }
                    return@classDefForEach
                }
            }
        }

        val method = targetMethod ?: throw PatchException("Saved tab content builder method not found")

        val instructions = method.implementation!!.instructions.toList()
        val addCalls = mutableListOf<Int>()

        for (i in instructions.indices) {
            val insn = instructions[i]
            if (insn.opcode != Opcode.INVOKE_VIRTUAL) continue
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;")) {
                addCalls.add(i)
            }
        }

        if (addCalls.size != 22) {
            throw PatchException("Unexpected number of module adds in Saved tab builder: ${addCalls.size} (expected 22)")
        }

        // Helper to find the NEW_INSTANCE type preceding an add call
        fun findPrecedingType(callIdx: Int): String? {
            for (j in callIdx - 1 downTo maxOf(0, callIdx - 8)) {
                val insn = instructions[j]
                if (insn.opcode == Opcode.NEW_INSTANCE) {
                    return ((insn as ReferenceInstruction).reference as? TypeReference)?.type
                }
            }
            return null
        }

        // Structural verification of the doomed modules:
        // Indices 3, 4: Recently saved (Branch 1)
        // Index 5: Visited & Timeline (Branch 1)
        // Index 8: Home/Work & Recent places (follows Your lists title/button)
        // Indices 17, 18: Recently saved (Branch 2)
        // Index 19: Visited & Timeline (Branch 2)
        val recentlySavedType = findPrecedingType(addCalls[3])
        val visitedType = findPrecedingType(addCalls[5])
        val recentPlacesType = findPrecedingType(addCalls[8])

        if (recentlySavedType == null || visitedType == null || recentPlacesType == null) {
            throw PatchException("Could not resolve doomed module types from Saved tab builder")
        }

        val doomedTypes = setOf(recentlySavedType, visitedType, recentPlacesType)
        if (doomedTypes.any { it in yourListsTypes }) {
            throw PatchException("Doomed types conflict with Your lists types")
        }

        val doomedAddIndices = listOf(3, 4, 5, 8, 17, 18, 19).map { addCalls[it] }

        for (idx in doomedAddIndices) {
            method.replaceInstruction(idx, "nop")
        }
    }
}
