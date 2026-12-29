package com.dragonball.offline.core

import java.util.Locale
import java.util.Random
import kotlin.math.abs

object BotNameGen {
    private val NAME_PREFIXES = arrayOf(
        "goku", "vegeta", "kakarot", "cuchoi", "nro", "goku",
        "thanhcy", "danchoi", "satthu", "acma", "ngocrong", "gacon",
        "trumpve", "noobgm", "saiyan", "cadic", "gohan", "broly",
        "kiwi", "ami", "becuoi", "uzunami", "xen", "fide",
        "nappa", "yamcha", "tien", "chaozu", "krillin", "bulma",
        "kamvd", "vigote", "fb21", "idol", "chuberong", "goten",
        "12sqwr", "213dhr", "netbean"
    )

    private val NAME_STARTS = arrayOf("mr", "kid", "top", "pro", "x", "zz", "the", "super")
    private val NAME_ENDS = arrayOf("x", "zz", "vn", "pro", "vip", "kun", "tv", "gm", "boy", "idol")

    fun pickName(botId: Int, origName: String?): String {
        if (origName == null || origName.startsWith("BOT test")) return origName ?: "bot"
        val bucket = abs(botId * 31 + 17) % 100
        return if (bucket < 65) {
            getName(botId).lowercase(Locale.US)
        } else {
            origName.lowercase(Locale.US)
        }
    }

    fun getName(botId: Int): String {
        val seed = (botId.toLong() * -0x61c8864680b583ebL) xor 0x517CC1B727220A95L
        val rnd = Random(seed)
        val baseName = NAME_PREFIXES[rnd.nextInt(NAME_PREFIXES.size)]
        val finalName = when (rnd.nextInt(7)) {
            0, 1 -> baseName + (rnd.nextInt(990) + 10)
            2 -> NAME_STARTS[rnd.nextInt(NAME_STARTS.size)] + baseName
            3 -> baseName + NAME_ENDS[rnd.nextInt(NAME_ENDS.size)]
            4 -> {
                val second = NAME_PREFIXES[rnd.nextInt(NAME_PREFIXES.size)]
                baseName.substring(0, minOf(baseName.length, 5)) +
                    second.substring(maxOf(0, second.length / 2))
            }
            5 -> baseName.replace('o', '0').replace('a', '4').replace('i', '1').replace('e', '3')
            else -> "x${baseName}x"
        }
        return normalizeName(finalName, rnd)
    }

    private fun normalizeName(name: String, rnd: Random): String {
        var result = name.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "")
        if (result.length > 10) result = result.substring(0, 10)
        while (result.length < 5) result += rnd.nextInt(10)
        return result
    }
}
