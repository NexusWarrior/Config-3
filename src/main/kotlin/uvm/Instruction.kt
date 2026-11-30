package uvm

/** Формат поля команды: позиция младшего бита и ширина. */
data class Field(val name: String, val offset: Int, val width: Int) {
    val maxValue: Int = (1 shl width) - 1
}

enum class Opcode(val code: Int, val size: Int, vararg val operands: Field) {
    CONST(21, 6, Field("B", 5, 11), Field("C", 16, 30)),
    READ(14, 9, Field("B", 5, 30), Field("C", 35, 30)),
    WRITE(1, 10, Field("B", 5, 13), Field("C", 18, 30), Field("D", 48, 30)),
    XOR(0, 12, Field("B", 5, 30), Field("C", 35, 30), Field("D", 65, 30)),
}

data class Instruction(val opcode: Opcode, val values: List<Int>) {
    fun describe(): String {
        val operands = opcode.operands.zip(values)
        return (listOf("A" to opcode.code) + operands.map { (field, value) ->
            field.name to value
        }).joinToString(", ") { (name, value) -> "$name=$value" }
    }
}
