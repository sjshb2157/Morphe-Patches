package app.sjshb57.patches.tieba.post

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.calls
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hidePostProductCardsPatch = patch(
    name = "Hide Post Product Cards",
    description = "Hides product lists in the first post while keeping ordinary links.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Posts")

    execute {
        val binder = classDefByStrings("PB_card").flatMap { it.methods }.single {
            "Lcom/baidu/tieba/pb/pb/main/PbFirstFloorViewHolder;" in it.parameterTypes &&
                it.calls("Lcom/baidu/tieba/pb/pb/main/PbLinkGoodsRootView;")
        }.getMutableMethod()
        // Keep ordinary links in the shared container. Check and bind the same empty goods list.
        val body = binder.instructions
        val calls = body.indices.filter {
            body[it].getReference<MethodReference>()?.toString() ==
                "Lcom/baidu/tbadk/core/data/ThreadData;->getGoodsDataList()Ljava/util/List;"
        }
        check(calls.isNotEmpty()) { "Missing first floor product list" }
        calls.asReversed().forEach { index ->
            val result = body[index + 1] as OneRegisterInstruction
            check(result.opcode == Opcode.MOVE_RESULT_OBJECT)
            binder.replaceInstruction(index, "invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;")
        }
    }
}
