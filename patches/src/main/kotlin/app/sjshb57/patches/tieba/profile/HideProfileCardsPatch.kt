package app.sjshb57.patches.tieba.profile

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName
import app.sjshb57.patches.tieba.calls
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.skipCardTypes
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction20t
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PROFILE = "Ltbclient/Profile/DataRes;"
private const val ZONE = "Ltbclient/Profile/ZoneInfo;"
private const val COMMON = "Ltbclient/Profile/CommonFuncInfo;"

@Suppress("unused")
val hideProfileTaskCardsPatch = profilePatch(
    name = "Hide Profile Task Cards",
    description = "Hides the store, badge and task cards below the profile shortcuts."
) {
    val common = profileConverter("common_func_noraml", COMMON)
    common.emptyJsonList(COMMON, "common_func_other")
    if (common.hasString("common_func_other_new")) {
        common.emptyJsonList(COMMON, "common_func_other_new")
    }

    // 原生页组装时要求两组数据都非空，只收起下排任务列表。
    val view = mutableClassDefBy("Lcom/baidu/tieba/personpage/view/PersonCommonFuncView;")
    val setup = view.methods.single {
        it.returnType == "V" && it.parameterTypes.isEmpty() &&
            it.calls("Lcom/baidu/tieba/personpage/adapter/PersonPageOftenActionsAdapter;")
    }
    val instructions = checkNotNull(setup.implementation).instructions
    val read = instructions.indices.single {
        instructions[it].opcode == Opcode.IGET_OBJECT &&
            instructions[it].getReference<FieldReference>()?.type == "Lcom/baidu/adp/widget/ListView/BdRecyclerView;"
    }
    val list = (instructions[read] as TwoRegisterInstruction).registerA
    val guard = instructions[read + 1]
    check(guard.opcode == Opcode.IF_EQZ && (guard as OneRegisterInstruction).registerA == list)
    setup.addInstructions(read + 2, """
        const/16 t0, 0x8
        invoke-virtual {${setup.registerName(list)}, t0}, Landroid/view/View;->setVisibility(I)V
        return-void
    """.trimIndent())
}

@Suppress("unused")
val hideProfileWalletPatch = profilePatch(
    name = "Hide Profile Wallet",
    description = "Hides the wallet and loan offers on the profile tab."
) {
    val data = profileConverter("zone_info", PROFILE)
    data.skipOptionalField(PROFILE, "finance_tab")
    data.skipOptionalField(PROFILE, "namoaixud_entry")
    data.skipZone("commerce").skipOptionalField(ZONE, "namoaixud_entry")
}

@Suppress("unused")
val hideProfileBannersPatch = profilePatch(
    name = "Hide Profile Banners",
    description = "Hides promotional banners below the profile shortcuts and keeps the membership header."
) {
    val data = profileConverter("zone_info", PROFILE)
    data.emptyJsonList(PROFILE, "banner")
    data.skipZone("banner")
}

@Suppress("unused")
val hideProfileGamesPatch = profilePatch(
    name = "Hide Profile Games",
    description = "Hides the games section on the profile tab."
) {
    profileConverter("zone_info", PROFILE).skipZone("game")
}

private fun profilePatch(name: String, description: String, edit: () -> Unit) =
    patch(name = name, description = description, default = true) {
        compatibleWith(AppCompatibilities.BAIDU_TIEBA)
        category("Profile")

        execute { edit() }
    }

private fun profileConverter(key: String, input: String) = mutableClassDefBy(
    classDefByStrings(key).single()
).methods.single {
    it.parameterTypes == listOf(input) && it.returnType == "Lorg/json/JSONObject;" && it.hasString(key)
}

// 保留网页端原有的数组结构，直接走空列表的写入分支。
private fun MutableMethod.emptyJsonList(owner: String, name: String) {
    val instructions = checkNotNull(implementation).instructions
    val read = instructions.indices.single { i ->
        instructions[i].getReference<FieldReference>()?.toString() == "$owner->$name:Ljava/util/List;" &&
            instructions[i + 1].getReference<MethodReference>()?.toString() ==
            "Ljava/util/List;->iterator()Ljava/util/Iterator;"
    }
    check(instructions[read - 1].getReference<MethodReference>()?.toString() == "Lorg/json/JSONArray;-><init>()V")
    val end = (read + 1 until instructions.size).first { instructions[it].opcode == Opcode.IF_EQZ }
    val target = (instructions[end] as BuilderOffsetInstruction).target
    check(instructions[target.location.index].getReference<StringReference>()?.string == name)
    replaceInstruction(read, BuilderInstruction20t(Opcode.GOTO_16, target))
}

private fun MutableMethod.skipOptionalField(owner: String, name: String) {
    val instructions = checkNotNull(implementation).instructions
    // 只让首次判空走缺省分支，后面组装列表、读取日志参数的指令保持原样。
    val index = instructions.indices.first { i ->
        val field = instructions[i].getReference<FieldReference>()
        instructions[i].opcode == Opcode.IGET_OBJECT && field?.definingClass == owner && field.name == name
    }
    val register = (instructions[index] as TwoRegisterInstruction).registerA
    val guard = instructions[index + 1]
    check(guard.opcode == Opcode.IF_EQZ && (guard as OneRegisterInstruction).registerA == register)
    replaceInstruction(index, BuilderInstruction11n(Opcode.CONST_4, register, 0))
}

private fun MutableMethod.skipZone(type: String): MutableMethod {
    val native = classDefByStrings("start build zone info").single()
    mutableClassDefBy(native).methods.single {
        it.parameterTypes == listOf(PROFILE) && it.returnType == "V" && it.hasString(type)
    }.skipOptionalField(ZONE, type)

    val instructions = checkNotNull(implementation).instructions
    val call = instructions.indices.single { i ->
        val method = instructions[i].getReference<MethodReference>()
        instructions[i].opcode == Opcode.INVOKE_STATIC && method?.parameterTypes == listOf(ZONE) &&
            method.returnType == "Lorg/json/JSONObject;"
    }
    val convert = checkNotNull(instructions[call].getReference<MethodReference>())
    val result = instructions[call + 1]
    check(result.opcode == Opcode.MOVE_RESULT_OBJECT)
    val register = (result as OneRegisterInstruction).registerA
    val loop = (call - 1 downTo 0).first {
        instructions[it].getReference<MethodReference>()?.toString() == "Ljava/util/Iterator;->hasNext()Z"
    }

    // 多个分区共用一个跳转，空结果不写入 JSON 数组。
    val next = instructions[call + 2]
    if (next.opcode == Opcode.IF_EQZ) {
        check((next as OneRegisterInstruction).registerA == register &&
            (next as BuilderOffsetInstruction).target.location.index == loop)
    } else {
        check(next.getReference<MethodReference>()?.toString() ==
            "Lorg/json/JSONArray;->put(Ljava/lang/Object;)Lorg/json/JSONArray;")
        addInstructions(call + 2, "if-eqz ${registerName(register)}, :next", ExternalLabel("next", loop))
    }

    val zone = mutableClassDefBy(convert.definingClass).methods.single { it == convert }
    zone.skipCardTypes("type", type)
    return zone
}
