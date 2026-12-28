package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName
import app.sjshb57.patches.tieba.forumDataConverter
import app.sjshb57.patches.tieba.readsObject
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val FORUM = "Ltbclient/FrsPage/DataRes;"
private const val PROMOTION = "$FORUM->business_promot:Ltbclient/FrsPage/BusinessPromot;"

@Suppress("unused")
val hideForumBannerAdsPatch = patch(
    name = "Hide Forum Banner Ads",
    description = "Hides forum banners marked as ads while keeping ordinary announcements.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val legacy = mutableClassDefBy(classDefByStrings("frs_service_version_").single()).methods.single {
            it.parameterTypes == listOf(FORUM) && it.returnType == "V"
        }
        legacy.ignoreAd("$FORUM->activityhead:Ltbclient/FrsPage/ActivityHead;")
        legacy.ignoreAd(PROMOTION)
        forumDataConverter(PROMOTION).ignoreAd(PROMOTION)

        val prefetch = classDefByStrings("BannerController").flatMap { it.methods }.single {
            it.returnType == "V" && it.readsObject(PROMOTION)
        }
        mutableClassDefBy(prefetch.definingClass).methods.single { it == prefetch }.ignoreAd(PROMOTION)

        val web = classDefByStrings("business_promot").flatMap { it.methods }.single {
            it.parameterTypes == listOf(FORUM) && it.returnType == "Lorg/json/JSONObject;" && it.readsObject(PROMOTION)
        }
        mutableClassDefBy(web.definingClass).methods.single { it == web }.ignoreAd(PROMOTION)
    }
}

private fun MutableMethod.ignoreAd(field: String) {
    val instructions = checkNotNull(implementation).instructions
    val index = instructions.indices.first {
        instructions[it].opcode == Opcode.IGET_OBJECT && instructions[it].getReference<FieldReference>()?.toString() == field
    }
    val item = registerName((instructions[index] as TwoRegisterInstruction).registerA)
    val type = field.substringAfter(':')
    addInstructions(index + 1, """
        if-eqz $item, :keep
        iget-object t0, $item, $type->is_ad:Ljava/lang/Boolean;
        sget-object t1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
        invoke-virtual {t1, t0}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z
        move-result t0
        if-eqz t0, :keep
        const/4 $item, 0x0
        :keep
    """)
}
