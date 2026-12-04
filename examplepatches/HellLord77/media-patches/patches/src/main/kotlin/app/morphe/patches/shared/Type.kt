package app.morphe.patches.shared

object Type {
    val boolean: String = Boolean::class.javaPrimitiveType!!.descriptorString()
    val char: String = Char::class.javaPrimitiveType!!.descriptorString()
    val byte: String = Byte::class.javaPrimitiveType!!.descriptorString()
    val short: String = Short::class.javaPrimitiveType!!.descriptorString()
    val int: String = Int::class.javaPrimitiveType!!.descriptorString()
    val float: String = Float::class.javaPrimitiveType!!.descriptorString()
    val long: String = Long::class.javaPrimitiveType!!.descriptorString()
    val double: String = Double::class.javaPrimitiveType!!.descriptorString()
    val void: String = Void::class.javaPrimitiveType!!.descriptorString()

    @Deprecated(
        "Use String instead",
        ReplaceWith("String.toString()", "app.morphe.patches.shared.morphe.java.lang.String"),
    )
    val STRING: String = String::class.java.descriptorString()
}
