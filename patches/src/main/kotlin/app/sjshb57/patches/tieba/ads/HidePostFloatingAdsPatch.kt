package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.calls
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hidePostFloatingAdsPatch = patch(
    name = "Hide Post Floating Ads",
    description = "Hides floating ads on post pages and clears a previously displayed ad.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val view = "Lcom/baidu/tbadk/widget/RightFloatLayerView;"
        val render = classDefByStrings("pb_share_red_dot_shown").flatMap { it.methods }.single {
            it.returnType == "V" && it.parameterTypes.size == 2 && it.calls(view) &&
                it.calls("Lcom/baidu/tbadk/widget/RightFloatLayerLottieView;")
        }.getMutableMethod()
        val body = render.instructions
        val gate = body.indices.single { i ->
            val call = body[i].getReference<MethodReference>()
            body[i].opcode == Opcode.INVOKE_STATIC && call?.definingClass == view &&
                call.parameterTypes.isEmpty() && call.returnType == "Z"
        }
        // Fall through to the existing cleanup path, including when the view was previously shown.
        check(body[gate + 1].opcode == Opcode.MOVE_RESULT && body[gate + 2].opcode == Opcode.IF_NEZ &&
            body[gate + 3].getReference<MethodReference>()?.definingClass == render.definingClass &&
            body[gate + 4].opcode == Opcode.RETURN_VOID)
        render.removeInstructions(gate, 3)
    }
}
