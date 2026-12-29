package app.sjshb57.patches.tieba.video

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.calls
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.referenceIndex
import app.sjshb57.patches.tieba.tiebaExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val VIDEO = "Lcom/baidu/tieba/video/VideoItemData;"
private const val MENU = "Lapp/sjshb57/extension/tieba/VideoLinkMenu;"

@Suppress("unused")
val copyVideoLinkPatch = patch(
    name = "Copy Video Link",
    description = "Adds a direct video link menu when long-pressing the share button on the video page.",
    default = false
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Player")

    dependsOn(tiebaExtensionPatch)

    execute {
        val fragment = mutableClassDefBy("Lcom/baidu/tieba/videoplay/VideoPlayFragment;")
        val share = classDefByStrings("c12797").single { owner ->
            owner.methods.any { it.name == "onClick" && it.hasString("c12797") && it.calls(fragment.type) }
        }
        val init = fragment.methods.single { it.name == "<init>" && it.calls(share.type) }
        val create = init.instructions.indices.single {
            val call = init.instructions[it].getReference<MethodReference>()
            call?.definingClass == share.type && call.name == "<init>"
        }
        val store = init.instructions[create + 1]
        val listener = store.getReference<FieldReference>()!!
        check(store.opcode == Opcode.IPUT_OBJECT && listener.type == "Landroid/view/View\$OnClickListener;")
        val setup = fragment.methods.single { it.name == "onCreateView" && it.hasString("video_data") }
        val index = setup.referenceIndex(Opcode.IGET_OBJECT, listener.toString())
        val button = setup.instructions[index - 1] as TwoRegisterInstruction
        val view = button.getReference<FieldReference>()!!
        val read = setup.instructions[index] as TwoRegisterInstruction
        val bind = setup.instructions[index + 1] as FiveRegisterInstruction
        val click = bind.getReference<MethodReference>()
        check(button.opcode == Opcode.IGET_OBJECT && view.definingClass == fragment.type &&
            button.registerA == bind.registerC && button.registerB == read.registerB &&
            bind.registerD == read.registerA && bind.opcode == Opcode.INVOKE_VIRTUAL &&
            click?.definingClass == view.type && click.name == "setOnClickListener")

        // Both the initial URL and the async response reach this setter.
        val setter = setup.instructions.asSequence().zipWithNext().mapNotNull { (url, invoke) ->
            if (url.opcode != Opcode.IGET_OBJECT || invoke.opcode != Opcode.INVOKE_VIRTUAL ||
                url.getReference<FieldReference>()?.toString() != "$VIDEO->video_url:Ljava/lang/String;") return@mapNotNull null
            invoke.getReference<MethodReference>()?.takeIf {
                it.definingClass == fragment.type && it.parameterTypes == listOf("Ljava/lang/String;") &&
                    it.returnType == "V" && (invoke as FiveRegisterInstruction).registerD == (url as TwoRegisterInstruction).registerA
            }
        }.single().getMutableMethod()
        setter.addInstructions(0, """
            iget-object t0, p0, $view
            invoke-static {t0, p1}, $MENU->attach(Landroid/view/View;Ljava/lang/String;)V
        """)
    }
}
