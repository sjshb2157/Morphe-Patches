package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.callsMethod
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val disableFeedAdRequestsPatch = patch(
    name = "Disable Feed Ad Requests",
    description = "Blocks FunAd requests for the home, forum and comment feeds.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val requests = classDefByStrings("frs广告位").flatMap { it.methods }.filter {
            it.returnType == "Z" && it.parameterTypes.firstOrNull() == "Landroid/app/Activity;" &&
                it.callsMethod("Lcom/baidu/tieba/funAd/http/FunAdRecordHttpMessage;", "uploadRequestRecord") &&
                it.instructionsOrNull?.any { instruction ->
                    instruction.getReference<MethodReference>()?.name == "isAdReady"
                } == true
        }
        check(requests.isNotEmpty()) { "Missing FunAd feed requests" }
        requests.forEach { it.getMutableMethod().returnEarly(false) }
    }
}
