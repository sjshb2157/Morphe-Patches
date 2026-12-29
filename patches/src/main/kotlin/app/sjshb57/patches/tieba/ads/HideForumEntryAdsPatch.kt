package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.calls
import app.sjshb57.patches.tieba.callsMethod
import app.sjshb57.patches.tieba.hasString
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideForumEntryAdsPatch = patch(
    name = "Hide Forum Entry Ads",
    description = "Skips the forum tab ad request and hides the cached placement.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val model = mutableClassDefBy("Lcom/baidu/tieba/enterForum/model/EnterForumAdModel;")
        model.methods.single {
            it.parameterTypes.isEmpty() && it.returnType == "V" &&
                it.callsMethod("Lcom/baidu/adp/framework/MessageManager;", "sendMessage") &&
                it.calls("Lcom/baidu/adp/framework/message/HttpMessage;")
        }.returnEarly()

        // Both the layout height and the ad view consult the model's cached item.
        val bind = mutableClassDefBy("Lcom/baidu/tieba/enterForum/view/EnterForumAdView;").methods.single {
            it.hasString("common_exp") && it.hasString("a025")
        }
        bind.instructions.mapNotNull { it.getReference<MethodReference>() }.single {
            it.definingClass == model.type && it.parameterTypes.isEmpty() && it.returnType.startsWith("L")
        }.getMutableMethod().returnEarly(null)
    }
}
