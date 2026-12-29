package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName
import app.sjshb57.patches.tieba.callsMethod
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.referenceIndex
import app.sjshb57.patches.tieba.tiebaExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val hidePromotionalDialogsPatch = patch(
    name = "Hide Promotional Dialogs",
    description = "Skips known campaign and live stream dialogs in the cloud dialog manager.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    dependsOn(tiebaExtensionPatch)

    execute {
        val data = "Lcom/baidu/tbadk/data/DialogStrategiesData;"
        val show = classDefByStrings("currentShowingDialogList").flatMap { it.methods }.single {
            it.returnType == "V" && it.hasString("alreadyShownDialogs") && it.callsMethod(data, "getDialogUrl")
        }.getMutableMethod()
        val url = show.referenceIndex(Opcode.INVOKE_VIRTUAL, "$data->getDialogUrl()Ljava/lang/String;")
        val result = show.instructions[url + 1] as OneRegisterInstruction
        check(result.opcode == Opcode.MOVE_RESULT_OBJECT)
        val register = show.registerName(result.registerA)
        show.addInstructions(url + 2, """
            invoke-static {$register}, Lapp/sjshb57/extension/tieba/DialogFilter;->isPromotion(Ljava/lang/String;)Z
            move-result t0
            if-eqz t0, :keep
            return-void
            :keep
        """)
    }
}
