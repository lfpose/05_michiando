package cl.pose.michiando.data

import kotlin.random.Random

/** Silly, very Chilean names for stray cats. */
object Names {
    private val titles = listOf(
        "don", "doña", "señor", "señora", "capitán", "capitana", "duque", "duquesa",
        "conde", "condesa", "sir", "lady", "profe", "tía", "tío", "general", "madame",
        "comandante", "barón", "baronesa", "el gran", "la gran", "agente", "doctor",
        "doctora", "maestro", "princesa", "príncipe", "abuelito", "cabo", "mister",
    )

    private val firsts = listOf(
        "bigotes", "pelusa", "calcetín", "sopaipilla", "empanada", "pantufla", "tostada",
        "fideo", "garbanzo", "manjar", "pebre", "humita", "porotito", "merengue",
        "zapallito", "palta", "galleta", "pompón", "canela", "almendra", "copito", "mote",
        "huesillo", "berlín", "kuchen", "chirimoya", "cuchufli", "alfajor", "marraqueta",
        "michelín", "tallarín", "pantruca", "cochayuyo", "polilla", "lentejita",
        "charqui", "ñoqui", "choclo", "pirulo", "tapioca", "maní", "miga", "bombón",
        "rulo", "botón", "tornillo", "pituto", "mostacilla", "chancaca", "calugón",
        "sushi", "tuerca", "pelotita", "chispa", "nube", "tizne", "carboncillo", "plumero",
    )

    private val suffixes = listOf(
        "el magnífico", "la sospechosa", "del tejado", "de la esquina", "sin cola",
        "tercero", "de los techos", "el inmortal", "la breve", "del fin del mundo",
        "el chascón", "de las 3 a.m.", "el filósofo", "la misteriosa", "de la reja",
        "el bandido", "primero de su nombre", "el gruñón", "del almacén", "de la feria",
        "el dormilón", "la invicta", "de la vereda", "sin apuro",
    )

    private val streetPrefixes = listOf(
        "avenida ", "av. ", "av ", "calle ", "pasaje ", "psje. ", "psje ", "camino ",
    )

    /** "Avenida Echeñique" -> "echeñique" */
    fun cleanStreet(street: String?): String? {
        var s = street?.trim()?.lowercase() ?: return null
        if (s.isEmpty()) return null
        for (p in streetPrefixes) if (s.startsWith(p)) { s = s.removePrefix(p); break }
        return s.trim().ifEmpty { null }
    }

    fun generate(seed: Long = System.nanoTime(), street: String? = null): String {
        val r = Random(seed)
        val parts = mutableListOf<String>()
        if (r.nextFloat() < 0.72f) parts += titles.random(r)
        parts += firsts.random(r)
        val clean = cleanStreet(street)
        when {
            clean != null && r.nextFloat() < 0.65f -> parts += "de $clean"
            r.nextFloat() < 0.4f -> parts += suffixes.random(r)
        }
        return parts.joinToString(" ")
    }
}
