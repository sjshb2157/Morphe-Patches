package app.sjshb57.patches.tieba.post

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.calls
import app.sjshb57.patches.tieba.referenceIndex
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val hidePostProductCardsPatch = patch(
    name = "Hide Post Product Cards",
    description = "Hides product lists in the first post while keeping ordinary links.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Posts")

    execute {
        val holder = "Lcom/baidu/tieba/pb/pb/main/PbFirstFloorViewHolder;"
        val binder = classDefByStrings("feed_landmine_goods").single { candidate ->
            candidate.methods.any { holder in it.parameterTypes }
        }
        val bind = mutableClassDefBy(binder).methods.single {
            holder in it.parameterTypes && it.calls("Lcom/baidu/tieba/pb/pb/main/PbLinkGoodsRootView;")
        }
        val call = bind.referenceIndex(
            Opcode.INVOKE_VIRTUAL,
            "Lcom/baidu/tbadk/core/data/ThreadData;->getGoodsDataList()Ljava/util/List;"
        )
        val result = checkNotNull(bind.implementation).instructions[call + 1]
        check(result.opcode == Opcode.MOVE_RESULT_OBJECT)
        val register = (result as OneRegisterInstruction).registerA
        bind.replaceInstruction(call, BuilderInstruction21s(Opcode.CONST_16, register, 0))
        bind.removeInstruction(call + 1)
    }
}
