package app.sjshb57.patches.baidumap.home

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.Reference

@Suppress("unused")
val hideHomeSearchHotWordsPatch = patch(
    name = "Hide Home Search Hot Words",
    description = "Restores the default search hint instead of rotating or static recommended queries.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Home")

    execute {
        val owner = "Lcom/baidu/baidumaps/aihome/search/SearchPresenter;"
        val method = mutableClassDefBy(owner).methods.single {
            it.name == "showSwitcherResult" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        val implementation = checkNotNull(method.implementation)
        val instructions = implementation.instructions
        fun referenceAt(index: Int) = instructions.getOrNull(index)?.getReference<Reference>()?.toString()
        fun calls(index: Int, name: String) = instructions.getOrNull(index)?.opcode == Opcode.INVOKE_DIRECT &&
            referenceAt(index) == "$owner->$name"

        val linkage = instructions.indices.single { calls(it, "tryToShowLinkageSearch()Z") }
        val result = instructions[linkage + 1]
        val branch = instructions[linkage + 2] as BuilderOffsetInstruction
        check(result.opcode == Opcode.MOVE_RESULT && branch.opcode == Opcode.IF_EQZ &&
            (result as OneRegisterInstruction).registerA == (branch as OneRegisterInstruction).registerA &&
            instructions[linkage + 3].opcode == Opcode.RETURN_VOID) { "Unexpected search linkage branch" }
        val start = branch.target.location.index
        check(instructions.getOrNull(start)?.opcode == Opcode.IGET_OBJECT &&
            referenceAt(start) == "$owner->operateList:Ljava/util/ArrayList;") { "Unexpected search recommendation branch" }

        val fallback = instructions.indices.single {
            calls(it, "setDefaultDatas()V") && calls(it + 1, "showSearchBoxTx()V") &&
                instructions.getOrNull(it + 2)?.opcode == Opcode.RETURN_VOID
        }
        check(fallback > start && (start until fallback).any { calls(it, "showSearchBoxSwitcher()V") }) {
            "Unexpected default search hint path"
        }

        // Reuse the native default hint path; keep the independent linkage path intact.
        method.replaceInstruction(start, BuilderInstruction30t(Opcode.GOTO_32, implementation.newLabelForIndex(fallback)))
    }
}
