package uvm

import java.io.IOException
import java.nio.file.Path
import kotlin.io.path.readText
import kotlin.io.path.writeBytes
import kotlin.system.exitProcess

private const val ASSEMBLE = "assemble <исходник.json> <программа.bin> [--test]"

fun main(args: Array<String>) {
    try {
        when (args.firstOrNull()) {
            "assemble" -> assemble(args.drop(1))
            "-h", "--help", null -> println(ASSEMBLE)
            else -> error("Неизвестная команда. Использование: $ASSEMBLE")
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
    require(args.size == 2 || (args.size == 3 && args.last() == "--test")) { ASSEMBLE }
    val program = Assembler.parse(Path.of(args[0]).readText())
    val instructions = program.map(MachineCode::encode)
    val binary = instructions.fold(java.io.ByteArrayOutputStream()) { output, bytes ->
        output.apply { writeBytes(bytes) }
    }.toByteArray()
    Path.of(args[1]).writeBytes(binary)
    println("Размер двоичного файла: ${binary.size} байт")
    if (args.size == 3) {
        instructions.forEach { println(MachineCode.hex(it)) }
    }
}

private fun fail(error: Exception): Nothing {
    System.err.println("Ошибка: ${error.message}")
    exitProcess(1)
}
