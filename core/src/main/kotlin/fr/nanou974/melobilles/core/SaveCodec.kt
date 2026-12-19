package fr.nanou974.melobilles.core

/**
 * Format texte de la sauvegarde : des lignes `clé=valeur`, lisibles et faciles à compresser
 * (ce même texte servira au code de sauvegarde et au QR code).
 */
object SaveCodec {
    const val HEADER = "melobilles-save"
    const val VERSION = 1

    fun encode(s: Snapshot): String = buildString {
        appendLine(HEADER)
        appendLine("version=$VERSION")
        appendLine("balance=${s.balance}")
        appendLine("stock=${s.stock}")
        appendLine("purchases=${s.purchases}")
        appendLine("xp=${s.xp}")
        appendLine("rescues=${s.rescues}")
        appendLine("ballsDropped=${s.ballsDropped}")
        appendLine("ballsLanded=${s.ballsLanded}")
        appendLine("billetsEarned=${s.billetsEarned}")
        appendLine("billetsSpent=${s.billetsSpent}")
        appendLine("bestGain=${s.bestGain}")
        appendLine("playSeconds=${s.playSeconds}")
        appendLine("landedPerSlot=${s.landedPerSlot.joinToString(",")}")
    }

    /** Relit une sauvegarde. Renvoie `null` si le texte n'est pas une sauvegarde valide : on ne devine jamais. */
    fun decode(text: String): Snapshot? {
        val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.firstOrNull() != HEADER) return null
        val values = HashMap<String, String>()
        for (line in lines.drop(1)) {
            val i = line.indexOf('=')
            if (i <= 0) return null
            values[line.substring(0, i)] = line.substring(i + 1)
        }
        if (values["version"]?.toIntOrNull() != VERSION) return null

        val defaults = Snapshot()
        fun money(key: String, default: Double): Double? {
            val raw = values[key] ?: return default
            val v = raw.toDoubleOrNull() ?: return null
            return if (v.isFinite() && v >= 0.0) v else null
        }
        fun count(key: String, default: Long): Long? {
            val raw = values[key] ?: return default
            val v = raw.toLongOrNull() ?: return null
            return if (v >= 0) v else null
        }

        val perSlot = values["landedPerSlot"]?.split(",")?.map { it.toLongOrNull() ?: return null }
            ?: defaults.landedPerSlot
        if (perSlot.size != BoardLayout.SLOT_COUNT || perSlot.any { it < 0 }) return null
        val stock = count("stock", defaults.stock.toLong()) ?: return null
        if (stock > Int.MAX_VALUE) return null

        return Snapshot(
            balance = money("balance", defaults.balance) ?: return null,
            stock = stock.toInt(),
            purchases = count("purchases", 0) ?: return null,
            xp = money("xp", 0.0) ?: return null,
            rescues = count("rescues", 0) ?: return null,
            ballsDropped = count("ballsDropped", 0) ?: return null,
            ballsLanded = count("ballsLanded", 0) ?: return null,
            billetsEarned = money("billetsEarned", 0.0) ?: return null,
            billetsSpent = money("billetsSpent", 0.0) ?: return null,
            bestGain = money("bestGain", 0.0) ?: return null,
            playSeconds = money("playSeconds", 0.0) ?: return null,
            landedPerSlot = perSlot,
        )
    }
}
