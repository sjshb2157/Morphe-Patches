package app.sjshb57.patches.baidumap.home

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.baidumap.baiduMapMethod
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val hideHomeFeedPatch = patch(
    name = "Hide Home Feed",
    description = "Hides the home recommendation feed while preserving the route shortcuts and address controls.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Home")

    execute {
        val owner = "Lcom/baidu/baidumaps/duhelper/commute/FeedUIComponent;"
        val method = baiduMapMethod("duhelper/commute/FeedUIComponent", "getView()Landroid/view/View;")
        val implementation = checkNotNull(method.implementation)
        val instructions = implementation.instructions
        val receiver = implementation.registerCount - 1
        val index = instructions.indices.single { index ->
            val instruction = instructions[index]
            instruction.opcode == Opcode.IGET_OBJECT &&
                (instruction as? ReferenceInstruction)?.reference?.toString() ==
                "$owner->rootView:Landroid/widget/FrameLayout;" &&
                instructions.getOrNull(index + 1)?.opcode == Opcode.RETURN_OBJECT
        }
        val field = instructions[index] as TwoRegisterInstruction
        val root = field.registerA
        check(field.registerB == receiver && (instructions[index + 1] as OneRegisterInstruction).registerA == root) {
            "Unexpected home feed root register"
        }
        val rootRegister = method.registerName(root)
        method.addInstructions(index + 1, """
            const/16 t0, 0x8
            invoke-virtual {$rootRegister, t0}, Landroid/view/View;->setVisibility(I)V
        """.trimIndent())
    }
}
