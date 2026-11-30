package uvm

object MachineCode {
    private const val BYTE_BITS = 8
    private val opcodeField = Field("A", 0, 5)

    /** Упаковывает поля в байты, начиная с младшего бита первого байта. */
    fun encode(instruction: Instruction): ByteArray {
        val bytes = ByteArray(instruction.opcode.size)
        writeField(bytes, opcodeField, instruction.opcode.code)
        instruction.opcode.operands.zip(instruction.values).forEach { (field, value) ->
            writeField(bytes, field, value)
        }
        return bytes
    }

    private fun writeField(bytes: ByteArray, field: Field, value: Int) {
        for (bit in 0 until field.width) {
            val position = field.offset + bit
            val index = position / BYTE_BITS
            val mask = ((value ushr bit) and 1) shl (position % BYTE_BITS)
            bytes[index] = (bytes[index].toInt() or mask).toByte()
        }
    }

    fun hex(bytes: ByteArray): String =
        bytes.joinToString(", ") { "0x%02X".format(it.toInt() and 0xFF) }
}
