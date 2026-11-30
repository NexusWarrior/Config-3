package uvm

import java.nio.file.Path
import kotlin.io.path.bufferedWriter

const val MAX_ADDRESS = (1 shl 30) - 1

/** Общая память для байтов команд и целочисленных данных. */
class Memory {
    private val cells = mutableMapOf<Int, Int>()

    operator fun get(address: Int): Int {
        checkAddress(address)
        return cells[address] ?: 0
    }

    operator fun set(address: Int, value: Int) {
        checkAddress(address)
        if (value == 0) cells.remove(address) else cells[address] = value
    }

    fun dump(path: Path, addresses: IntRange) {
        path.bufferedWriter().use { writer ->
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<memory>\n")
            for (address in addresses) {
                writer.write("  <cell address=\"$address\">${this[address]}</cell>\n")
            }
            writer.write("</memory>\n")
        }
    }

    private fun checkAddress(address: Int) {
        require(address in 0..MAX_ADDRESS) { "Адрес вне диапазона памяти: $address" }
    }
}
