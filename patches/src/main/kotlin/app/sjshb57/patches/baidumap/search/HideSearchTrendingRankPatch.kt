package app.sjshb57.patches.baidumap.search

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
val hideSearchTrendingRankPatch = patch(
    name = "Hide Search Trending Rank",
    description = "Hides the ranking card on the search page while retaining search history.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Search")

    execute {
        val owner = "Lcom/baidu/baidumaps/poi/newpoi/home/presenter/PoiNoteListPresenter;"
        val method = mutableClassDefBy(owner).methods.single {
            it.name == "handleNoteData" && it.parameterTypes.isEmpty() &&
                it.returnType == "Ljava/util/ArrayList;"
        }
        val instructions = checkNotNull(method.implementation).instructions
        fun referenceAt(index: Int) = instructions.getOrNull(index)?.getReference<Reference>()?.toString()
        val field = instructions.indices.single {
            instructions[it].opcode == Opcode.IGET_OBJECT &&
                referenceAt(it) == "$owner->rankingInfo:Lcom/baidu/entity/pb/HwResult\$RankingInfo;"
        }
        val branch = instructions[field + 1] as BuilderOffsetInstruction
        val target = branch.target.location.index
        val allocation = instructions[field - 2] as OneRegisterInstruction
        val result = instructions[target] as OneRegisterInstruction
        check(branch.opcode == Opcode.IF_EQZ &&
            (branch as OneRegisterInstruction).registerA == (instructions[field] as OneRegisterInstruction).registerA &&
            allocation.opcode == Opcode.NEW_INSTANCE && referenceAt(field - 2) == "Ljava/util/ArrayList;" &&
            instructions[field - 1].opcode == Opcode.INVOKE_DIRECT &&
            referenceAt(field - 1) == "Ljava/util/ArrayList;-><init>()V" &&
            result.opcode == Opcode.RETURN_OBJECT && result.registerA == allocation.registerA &&
            target > field + 1) { "Unexpected search ranking empty-list path" }

        // Return the native empty ranking list before creating the card model.
        method.replaceInstruction(field + 1, BuilderInstruction30t(Opcode.GOTO_32, branch.target))
    }
}
