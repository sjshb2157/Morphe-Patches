package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName
import app.sjshb57.patches.tieba.callsMethod
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.referenceIndex
import app.sjshb57.patches.tieba.tiebaExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hidePromotionalDialogsPatch = patch(
    name = "Hide Promotional Dialogs",
    description = "Skips home promotions, invitations and known cloud campaign and live stream dialogs.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    dependsOn(tiebaExtensionPatch)

    execute {
        fun skipCandidate(marker: String, getter: String) {
            val singleton = "Lcom/baidu/tbadk/TbSingleton;"
            val candidate = classDefByStrings(marker).flatMap { it.methods }.single {
                it.returnType == "V" && it.parameterTypes.size == 1 &&
                    it.hasString(marker) && it.callsMethod(singleton, getter)
            }.getMutableMethod()
            val index = candidate.instructions.indices.single {
                val call = candidate.instructions[it].getReference<MethodReference>()
                call?.definingClass == singleton && call.name == getter && call.parameterTypes.isEmpty()
            }
            val result = candidate.instructions[index + 1] as OneRegisterInstruction
            check(result.opcode == Opcode.MOVE_RESULT_OBJECT)
            // Let the original no-data branch notify the queue and advance to the next dialog.
            candidate.removeInstruction(index + 1)
            candidate.replaceInstruction(index, BuilderInstruction21s(Opcode.CONST_16, result.registerA, 0))
        }
        skipCandidate("key_new_god_pop_is_show", "getNewGodData")
        skipCandidate("not_show", "getHomeOperateData")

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
