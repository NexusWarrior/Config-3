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

    /** Декодирует команду из ячеек общей памяти УВМ. */
    fun decode(memory: Memory, pc: Int, end: Int): Instruction {
        val code = commandByte(memory, pc) and opcodeField.maxValue
        val opcode = Opcode.entries.firstOrNull { it.code == code }
            ?: throw IllegalArgumentException("Неизвестный код операции $code по адресу $pc")
        require(end - pc >= opcode.size) { "Неполная команда $opcode по адресу $pc" }

        val bytes = ByteArray(opcode.size) { commandByte(memory, pc + it).toByte() }
        return Instruction(opcode, opcode.operands.map { readField(bytes, it) })
    }

    private fun commandByte(memory: Memory, address: Int): Int {
        val value = memory[address]
        require(value in 0..UByte.MAX_VALUE.toInt()) {
            "В ячейке $address вместо байта команды находится $value"
        }
        return value
    }

    private fun readField(bytes: ByteArray, field: Field): Int {
        var value = 0
        for (bit in 0 until field.width) {
            val position = field.offset + bit
            val byte = bytes[position / BYTE_BITS].toInt()
            value = value or (((byte ushr (position % BYTE_BITS)) and 1) shl bit)
        }
        return value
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
