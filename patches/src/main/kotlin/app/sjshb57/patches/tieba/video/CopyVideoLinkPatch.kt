package app.sjshb57.patches.tieba.video

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName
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
        val data = fragment.fields.single { it.type == VIDEO }
        val setup = fragment.methods.single { it.name == "onCreateView" && it.hasString("video_data") }
        val index = setup.referenceIndex(Opcode.IGET_OBJECT, listener.toString())
        val read = setup.instructions[index] as TwoRegisterInstruction
        val bind = setup.instructions[index + 1] as FiveRegisterInstruction
        check(bind.opcode == Opcode.INVOKE_VIRTUAL && bind.registerD == read.registerA &&
            bind.getReference<MethodReference>()?.name == "setOnClickListener")
        val view = setup.registerName(bind.registerC)
        setup.addInstructions(index + 2, """
            iget-object t0, p0, $data
            if-eqz t0, :done
            iget-object t0, t0, $VIDEO->video_url:Ljava/lang/String;
            invoke-static {$view, t0}, $MENU->attach(Landroid/view/View;Ljava/lang/String;)V
            :done
        """)
    }
}
