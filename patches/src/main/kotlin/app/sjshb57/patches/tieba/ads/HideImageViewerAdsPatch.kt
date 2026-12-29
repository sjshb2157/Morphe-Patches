package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.calls
import app.sjshb57.patches.tieba.clearFieldRead
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.referenceIndex
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val hideImageViewerAdsPatch = patch(
    name = "Hide Image Viewer Ads",
    description = "Skips ad requests and embedded ads when browsing images.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val viewer = mutableClassDefBy("Lcom/baidu/tieba/image/ImageViewerActivity;")
        val save = viewer.methods.single { it.name == "onSaveInstanceState" && it.hasString("need_request_ad") }
        val key = save.referenceIndex(Opcode.CONST_STRING, "need_request_ad")
        val read = save.instructions[key - 1]
        val field = read.getReference<FieldReference>()!!
        check(read.opcode == Opcode.IGET_BOOLEAN && field.definingClass == viewer.type)
        val requests = viewer.methods.filter { method ->
            method != save && method.returnType == "V" && !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.instructionsOrNull?.any {
                    it.opcode == Opcode.IGET_BOOLEAN && it.getReference<FieldReference>() == field
                } == true
        }
        check(requests.isNotEmpty()) { "Missing image viewer ad requests" }
        requests.forEach { it.clearFieldRead(field.toString(), Opcode.IGET_BOOLEAN) }

        classDefByStrings("recom_live_list").flatMap { it.methods }.single {
            it.returnType == "V" && it.parameterTypes == listOf("Lorg/json/JSONObject;") &&
                it.hasString("ad_id") && it.calls("Lcom/baidu/tbadk/core/data/AdvertAppInfo;")
        }.getMutableMethod().returnEarly()
    }
}
