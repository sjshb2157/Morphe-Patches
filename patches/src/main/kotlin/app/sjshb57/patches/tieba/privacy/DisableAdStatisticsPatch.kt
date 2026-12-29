package app.sjshb57.patches.tieba.privacy

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.callsMethod
import app.sjshb57.patches.tieba.hasString
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val disableAdStatisticsPatch = patch(
    name = "Disable Ad Statistics",
    description = "Disables FunAd request, impression, click and splash skip records, plus discarded ad reports.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Privacy")

    execute {
        val records = classDefBy("Lcom/baidu/tieba/funAd/http/FunAdRecordHttpMessage;").methods.filter {
            it.returnType == "V" && it.callsMethod("Lcom/baidu/tbadk/switchs/FunAdServerRecordSwitch;", "isOpen")
        }
        check(records.isNotEmpty()) { "Missing FunAd record uploads" }
        records.forEach { it.getMutableMethod().returnEarly() }

        val logType = "Lcom/baidu/nadcore/stats/request/ClogBuilder\$LogType;"
        fun Method.reportsDiscard() = returnType == "V" && instructionsOrNull?.any {
            it.opcode == Opcode.SGET_OBJECT &&
                it.getReference<FieldReference>()?.toString() == "$logType->DISCARD:$logType"
        } == true

        val feed = classDefByStrings("PB_BANNER").single { owner ->
            owner.methods.any { it.hasString("PB_BANNER") && it.reportsDiscard() }
        }
        val reporters = listOf(
            feed,
            classDefBy("Lcom/baidu/tieba/image/ImageViewerActivity;"),
            classDefBy("Lcom/baidu/prologue/business/data/BaseVM;")
        )
        for (owner in reporters) {
            val reports = owner.methods.filter { it.reportsDiscard() }
            check(reports.isNotEmpty()) { "Missing discarded ad reports in ${owner.type}" }
            reports.forEach { it.getMutableMethod().returnEarly() }
        }
    }
}
