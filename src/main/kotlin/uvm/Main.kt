package uvm

import java.io.IOException
import java.nio.file.Path
import kotlin.io.path.readBytes
import kotlin.io.path.readText
import kotlin.io.path.writeBytes
import kotlin.system.exitProcess

private const val ASSEMBLE = "assemble <исходник.json> <программа.bin> [--test]"

private const val EXECUTE = "run <программа.bin> <дамп.xml> <начало> <конец>"
private const val ASSEMBLE_ARGUMENT_COUNT = 2
private const val ASSEMBLE_TEST_ARGUMENT_COUNT = ASSEMBLE_ARGUMENT_COUNT + 1
private const val RUN_ARGUMENT_COUNT = 4

fun main(args: Array<String>) {
    try {
        when (args.firstOrNull()) {
            "assemble" -> assemble(args.drop(1))
            "run" -> execute(args.drop(1))
            "-h", "--help", null -> println("$ASSEMBLE\n$EXECUTE")
            else -> error("Неизвестная команда. Использование: $ASSEMBLE или $EXECUTE")
        }
    } catch (error: IllegalArgumentException) {
        fail(error)
    } catch (error: IllegalStateException) {
        fail(error)
    } catch (error: IOException) {
        fail(error)
    }
}

private fun assemble(args: List<String>) {
    val testMode = args.size == ASSEMBLE_TEST_ARGUMENT_COUNT && args.last() == "--test"
    require(args.size == ASSEMBLE_ARGUMENT_COUNT || testMode) { ASSEMBLE }
    val program = Assembler.parse(Path.of(args[0]).readText())
    val instructions = program.map(MachineCode::encode)
    val binary = instructions.fold(java.io.ByteArrayOutputStream()) { output, bytes ->
        output.apply { writeBytes(bytes) }
    }.toByteArray()
    Path.of(args[1]).writeBytes(binary)
    println("Размер двоичного файла: ${binary.size} байт")
    if (testMode) {
        instructions.forEach { println(MachineCode.hex(it)) }
    }
}

private fun execute(args: List<String>) {
    require(args.size == RUN_ARGUMENT_COUNT) { EXECUTE }
    val start = args[2].toIntOrNull()
    val end = args[3].toIntOrNull()
    require(start != null && end != null && start in 0..MAX_ADDRESS && end in start..MAX_ADDRESS) {
        "Ожидается диапазон адресов от 0 до $MAX_ADDRESS с началом не больше конца"
    }
    val memory = Interpreter.run(Path.of(args[0]).readBytes())
    memory.dump(Path.of(args[1]), start..end)
}

private fun fail(error: Exception): Nothing {
    System.err.println("Ошибка: ${error.message}")
    exitProcess(1)
}
