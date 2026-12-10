package com.ibng.typemaster.domain.engine

import com.ibng.typemaster.domain.models.Language
import com.ibng.typemaster.domain.models.Lesson
import com.ibng.typemaster.domain.models.LessonLevel

/**
 * Lesson file format (plain UTF-8 text):
 *   === id | category | level | title
 *   body lines (joined with single spaces) until the next header
 */
object LessonParser {
    private const val HEADER = "==="

    fun parse(language: Language, raw: String): List<Lesson> {
        val out = ArrayList<Lesson>()
        var header: List<String>? = null
        val body = StringBuilder()

        fun flush() {
            val h = header
            if (h != null && h.size >= 4) {
                val text = ContentProvider.normalize(body.toString())
                if (text.isNotEmpty()) {
                    val level = LessonLevel.entries.firstOrNull { it.name.equals(h[2], ignoreCase = true) }
                        ?: LessonLevel.BEGINNER
                    out.add(Lesson(h[0], language, h[1], level, h[3], text))
                }
            }
            body.clear()
        }

        for (line in raw.lineSequence()) {
            if (line.startsWith(HEADER)) {
                flush()
                header = line.removePrefix(HEADER).split("|").map { it.trim() }
            } else {
                body.append(line).append(' ')
            }
        }
        flush()
        return out
    }
}
