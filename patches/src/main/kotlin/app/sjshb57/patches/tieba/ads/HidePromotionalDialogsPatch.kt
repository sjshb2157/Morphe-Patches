package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val hidePromotionalDialogsPatch = patch(
    name = "Hide Promotional Dialogs",
    description = "Skips known campaign, game and live promotions in the cloud dialog queue.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val data = "Lcom/baidu/tbadk/data/DialogStrategiesData;"
        val promotions = "dialoginternal://(operateNew|homeLiveRemind|newGod|jointGameToastTip|" +
            "homeTopicBubble|frsWishingLights)([/?#].*)?|" +
            "https?://tieba[.]baidu[.]com/mo/q/hybrid/popups[?]page=god-invite([&#].*)?"
        for (marker in listOf("client_preload", "default")) {
            val callback = classDefByStrings(marker).single {
                it.type.startsWith("Lcom/baidu/tbadk/core/dialog/yun/YunDialogManager\$")
            }
            val process = mutableClassDefBy(callback).methods.single {
                it.name == "onResult" && it.parameterTypes == listOf("Ljava/util/List;")
            }
            val instructions = checkNotNull(process.implementation).instructions
            val cast = instructions.indices.single {
                instructions[it].opcode == Opcode.CHECK_CAST && instructions[it].getReference<TypeReference>()?.type == data
            }
            val item = process.registerName((instructions[cast] as OneRegisterInstruction).registerA)
            val loop = (0 until cast).single {
                instructions[it].getReference<MethodReference>()?.toString() == "Ljava/util/Iterator;->hasNext()Z"
            }
            process.addInstructions(
                cast + 1,
                """
                    invoke-virtual {$item}, $data->getDialogUrl()Ljava/lang/String;
                    move-result-object t0
                    if-eqz t0, :keep
                    const-string t1, "$promotions"
                    invoke-virtual {t0, t1}, Ljava/lang/String;->matches(Ljava/lang/String;)Z
                    move-result t0
                    if-nez t0, :next
                    :keep
                """,
                ExternalLabel("next", loop)
            )
        }
    }
}
