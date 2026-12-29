package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.disableAdTest
import app.sjshb57.patches.tieba.postResponse
import app.sjshb57.patches.tieba.referenceIndex
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val hidePostCommentAdsPatch = patch(
    name = "Hide Post Comment Ads",
    description = "Hides comment ads without removing replies or post headers.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        disableAdTest("isPbCommentFunAdABTest")

        // The parser iterates this list unconditionally before loading video recommendations.
        val parser = postResponse()
        val index = parser.referenceIndex(Opcode.IGET_OBJECT, "Ltbclient/BannerList;->app:Ljava/util/List;")
        val list = (parser.instructions[index] as TwoRegisterInstruction).registerA
        parser.replaceInstruction(index, "sget-object v$list, Ltbclient/BannerList;->DEFAULT_APP:Ljava/util/List;")
    }
}
