package app.sjshb57.patches.tieba

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy

// Wire uses the same builder for network responses and cached messages.
internal fun clearResponseFields(message: String, vararg names: String) {
    val type = "Ltbclient/$message;"
    val builder = mutableClassDefBy("Ltbclient/$message\$Builder;")
    val build = builder.methods.single {
        it.name == "build" && it.parameterTypes == listOf("Z") && it.returnType == type
    }
    for (name in names) {
        val field = builder.fields.single { it.name == name }
        val value = when (field.type) {
            "Ljava/util/List;" -> {
                val empty = classDefBy(type).fields.single {
                    it.name == "DEFAULT_${name.uppercase()}" && it.type == field.type
                }
                "sget-object t0, $empty"
            }
            else -> {
                check(field.type.startsWith("Ltbclient/"))
                "const/4 t0, 0x0"
            }
        }
        build.addInstructions(0, """
            $value
            iput-object t0, p0, $field
        """)
    }
}
