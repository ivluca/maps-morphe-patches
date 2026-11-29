package org.ungoogled.patches.maps.home

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.ungoogled.patches.maps.ui.mapsId
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS

@Suppress("unused")
val trimNavigationTabsPatch = bytecodePatch(
    name = "Trim navigation tabs",
    description = "Removes Contribute and Merchant tabs from the bottom navigation bar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)

    execute {
        val contributeId = mapsId(ResourceType.STRING, "CONTRIBUTE_TAB_BUTTON")
        val merchantId = mapsId(ResourceType.STRING, "MERCHANT_TAB_BUTTON")

        var targetMethod: MutableMethod? = null
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lorg/ungoogled/")) return@classDefForEach
            for (method in classDef.methods) {
                val instructions = method.implementation?.instructions ?: continue
                val literals = instructions.mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }.toSet()
                if (contributeId in literals && merchantId in literals) {
                    targetMethod = mutableClassDefBy(classDef.type).methods.first {
                        it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
                    }
                    return@classDefForEach
                }
            }
        }

        val method = targetMethod ?: throw PatchException("Bottom navigation builder method not found")

        for (resId in listOf(contributeId, merchantId)) {
            val instructions = method.implementation!!.instructions.toList()
            val strIndex = instructions.indexOfFirst {
                (it as? NarrowLiteralInstruction)?.narrowLiteral == resId
            }
            if (strIndex < 0) throw PatchException("Resource $resId not found in ${method.definingClass}")
            val moveResultIndex = (strIndex - 1 downTo 0).firstOrNull { i ->
                instructions[i].opcode == Opcode.MOVE_RESULT
            } ?: throw PatchException("move-result before $resId not found")

            val reg = (instructions[moveResultIndex] as OneRegisterInstruction).registerA
            method.replaceInstruction(moveResultIndex, "const/4 v$reg, 0x0")
        }
    }
}
