package app.sjshb57.patches.tieba.post

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val hidePostAppCardsPatch = patch(
    name = "Hide Post App Cards",
    description = "Hides attached app download cards while keeping the main item and ordinary reviews.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Posts")

    execute {
        val parser = mutableClassDefBy("Lcom/baidu/tieba/tbadkcore/data/PostData;").methods.single {
            it.returnType == "V" && it.parameterTypes == listOf("Ltbclient/Post;", "Lcom/baidu/tbadk/core/data/ThreadData;")
        }
        val instructions = checkNotNull(parser.implementation).instructions
        val index = instructions.indices.first {
            instructions[it].opcode == Opcode.IGET_OBJECT &&
                instructions[it].getReference<FieldReference>()?.toString() == "Ltbclient/Post;->outer_item:Ltbclient/Item;"
        }
        val register = (instructions[index] as TwoRegisterInstruction).registerA
        val guard = instructions[index + 1]
        check(guard.opcode == Opcode.IF_EQZ && (guard as OneRegisterInstruction).registerA == register)
        val item = parser.registerName(register)
        parser.addInstructions(index + 1, """
            if-eqz $item, :keep
            iget-object t0, $item, Ltbclient/Item;->apk_detail:Ltbclient/ApkDetail;
            if-eqz t0, :keep
            iget-object t0, $item, Ltbclient/Item;->button_link:Ljava/lang/String;
            invoke-static {t0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
            move-result t0
            if-nez t0, :keep
            const/4 $item, 0x0
            :keep
        """)
    }
}
