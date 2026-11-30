package uvm

import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.google.gson.JsonParseException
import com.google.gson.Strictness

object Assembler {
    private val gson = GsonBuilder().setStrictness(Strictness.STRICT).create()

    /** Превращает массив JSON-команд в список команд УВМ. */
    fun parse(source: String): List<Instruction> {
        val program = try {
            gson.fromJson(source, JsonElement::class.java)
        } catch (error: JsonParseException) {
            throw IllegalArgumentException("Некорректный JSON: ${error.message}", error)
        }
        require(program?.isJsonArray == true) { "Ожидается массив команд JSON" }
        return program.asJsonArray.mapIndexed { index, command ->
            try {
                parseCommand(command)
            } catch (error: IllegalArgumentException) {
                throw IllegalArgumentException("Команда №${index + 1}: ${error.message}", error)
            }
        }
    }

    private fun parseCommand(command: JsonElement): Instruction {
        require(command.isJsonObject) { "Ожидается объект JSON" }
        val fields = command.asJsonObject
        val mnemonic = fields.get("op")
        require(mnemonic?.isJsonPrimitive == true && mnemonic.asJsonPrimitive.isString) {
            "Поле op должно быть строкой"
        }
        val opcode = Opcode.entries.firstOrNull { it.name == mnemonic.asString }
            ?: throw IllegalArgumentException("Неизвестная мнемоника ${mnemonic.asString}")
        val expectedKeys = opcode.operands.map { it.name }.toSet() + "op"
        require(fields.keySet() == expectedKeys) {
            "Для $opcode требуются поля ${expectedKeys.joinToString()}"
        }
        return Instruction(opcode, opcode.operands.map { readOperand(fields.get(it.name), it) })
    }

    private fun readOperand(element: JsonElement, field: Field): Int {
        require(element.isJsonPrimitive && element.asJsonPrimitive.isNumber) {
            "Поле ${field.name} должно быть целым числом"
        }
        return element.asString.toIntOrNull()?.takeIf { it in 0..field.maxValue }
            ?: throw IllegalArgumentException("Поле ${field.name}: диапазон 0..${field.maxValue}")
    }
}
