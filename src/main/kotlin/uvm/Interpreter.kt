package uvm

object Interpreter {
    /** Читает очередную команду из общей памяти и выполняет её. */
    fun run(binary: ByteArray): Memory {
        require(binary.size.toLong() <= MAX_ADDRESS.toLong() + 1) {
            "Программа не помещается в память"
        }
        val memory = Memory()
        binary.forEachIndexed { address, byte ->
            memory[address] = byte.toUByte().toInt()
        }
        var pc = 0
        while (pc < binary.size) {
            val instruction = MachineCode.decode(memory, pc, binary.size)
            execute(instruction, memory)
            pc += instruction.opcode.size
        }
        return memory
    }

    private fun execute(instruction: Instruction, memory: Memory) {
        val (b, c) = instruction.values
        when (instruction.opcode) {
            Opcode.CONST -> memory[c] = b
            Opcode.READ -> memory[b] = memory[memory[c]]
            Opcode.WRITE -> memory[memory[c] + b] = memory[instruction.values[2]]
            Opcode.XOR -> memory[instruction.values[2]] = memory[memory[c]] xor memory[b]
        }
    }
}
