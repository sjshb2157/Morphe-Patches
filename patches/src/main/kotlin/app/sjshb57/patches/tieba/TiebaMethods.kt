package app.sjshb57.patches.tieba

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal fun Method.calls(owner: String): Boolean = instructionsOrNull?.any {
    it.getReference<MethodReference>()?.definingClass == owner
} == true

internal fun Method.hasString(value: String): Boolean = instructionsOrNull?.any {
    it.getReference<StringReference>()?.string == value
} == true

internal fun MutableMethod.clearObjectRead(field: String) {
    val instructions = checkNotNull(implementation).instructions
    val index = instructions.indices.single {
        instructions[it].opcode == Opcode.IGET_OBJECT &&
            instructions[it].getReference<FieldReference>()?.toString() == field
    }
    val register = (instructions[index] as TwoRegisterInstruction).registerA
    replaceInstruction(index, BuilderInstruction11n(Opcode.CONST_4, register, 0))
}
