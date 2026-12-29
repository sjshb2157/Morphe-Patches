package app.sjshb57.patches.tieba.profile

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.referenceIndex
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val DATA = "Ltbclient/Profile/DataRes;"

private fun profileParser() = classDefByStrings("key_my_tab_item_red_tip_data").flatMap { it.methods }.single {
    it.parameterTypes == listOf("Ltbclient/Profile/ProfileResIdl;") && it.returnType == "V"
}.getMutableMethod()

private fun profileCardPatch(name: String, description: String, field: String) = patch(
    name = name,
    description = description,
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Profile")

    execute {
        val parser = profileParser()
        val body = parser.instructions
        val read = parser.referenceIndex(Opcode.IGET_OBJECT, field)
        val start = (0 until read).last { body[it].getReference<FieldReference>()?.type == DATA }
        val call = read + if (body[read + 1].opcode == Opcode.IF_EQZ) 2 else 1
        val add = body[call].getReference<MethodReference>()!!
        check(body[call].opcode == Opcode.INVOKE_VIRTUAL && add.definingClass == parser.definingClass &&
            add.returnType == "V" && add.parameterTypes == listOf(field.substringAfter(':')) &&
            (body[call] as FiveRegisterInstruction).registerD == (body[read] as TwoRegisterInstruction).registerA)
        check((start until call).all {
            val instruction = body[it]
            instruction.opcode == Opcode.IGET_OBJECT || instruction.opcode == Opcode.IF_EQZ &&
                (instruction as BuilderOffsetInstruction).target.location.index == call + 1
        })
        parser.removeInstructions(start, call - start + 1)
    }
}

@Suppress("unused")
val hideProfileMembershipPatch = profileCardPatch(
    name = "Hide Profile Membership",
    description = "Hides the membership card on the profile tab.",
    field = "$DATA->vip_banner:Ltbclient/Profile/VipBanner;"
)

@Suppress("unused")
val hideProfileGrowthPatch = profileCardPatch(
    name = "Hide Profile Growth",
    description = "Hides the growth level and its tasks on the profile tab.",
    field = "Ltbclient/User;->user_growth:Ltbclient/UserGrowth;"
)

@Suppress("unused")
val hideProfileMiniProgramsPatch = profileCardPatch(
    name = "Hide Profile Mini Programs",
    description = "Hides the mini programs section on the profile tab.",
    field = "$DATA->recom_naws_list:Ljava/util/List;"
)

// Each grid uses its built-in menu when the server list is empty.
private fun skipGrid(field: String, keepLocal: Boolean): MethodReference {
    val parser = profileParser()
    val body = parser.instructions
    val read = body.indexOfFirst { it.getReference<FieldReference>()?.toString() == "$DATA->$field:Ljava/util/List;" }
    check(read > 0 && body[read - 1].getReference<FieldReference>()?.type == DATA &&
        body[read + 1].getReference<MethodReference>()?.name == "isEmpty" && body[read + 3].opcode == Opcode.IF_NEZ)
    val local = (body[read + 3] as BuilderOffsetInstruction).target.location.index
    val fallback = body[local].getReference<MethodReference>()!!
    check(local > read && body[local].opcode == Opcode.INVOKE_VIRTUAL &&
        fallback.definingClass == parser.definingClass && fallback.parameterTypes.isEmpty() && fallback.returnType == "V")
    val start = read - 1
    val end = if (keepLocal) local else local + 1
    parser.removeInstructions(start, end - start)
    return fallback
}

@Suppress("unused")
val hideProfileCommonFunctionsPatch = patch(
    name = "Hide Profile Common Functions",
    description = "Hides the common functions section on the profile tab.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Profile")

    execute {
        skipGrid("custom_grid", keepLocal = false)
    }
}

@Suppress("unused")
val simplifyProfileToolsPatch = patch(
    name = "Simplify Profile Tools",
    description = "Keeps only Service Center, Privacy Settings and More in the profile tools section.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Profile")

    execute {
        val menu = skipGrid("more_grid", keepLocal = true).getMutableMethod()
        val body = menu.instructions
        val adds = body.indices.filter {
            body[it].getReference<MethodReference>()?.toString() == "Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z"
        }
        val types = adds.mapIndexed { i, end ->
            val start = if (i == 0) 0 else adds[i - 1] + 1
            val type = body.subList(start, end).single { it.opcode == Opcode.CONST_16 }
            (type as NarrowLiteralInstruction).narrowLiteral
        }
        val keep = listOf(31, 61, 33) // Service Center, Privacy Settings, More
        check(types.first() == keep.first() && types.filter { it in keep } == keep)
        for (i in adds.lastIndex downTo 1) {
            if (types[i] !in keep) menu.removeInstructions(adds[i - 1] + 1, adds[i] - adds[i - 1])
        }
    }
}
