package com.ibng.typemaster.domain.models

enum class Language(val label: String) {
    ENGLISH("English"),
    BENGALI("বাংলা")
}

enum class TestMode(val label: String) {
    TIME("Time"),
    WORDS("Words"),
    QUOTE("Quote"),
    PARAGRAPH("Paragraph"),
    CUSTOM("Custom text"),
    ZEN("Zen")
}

data class TestConfig(
    val language: Language = Language.ENGLISH,
    val mode: TestMode = TestMode.TIME,
    val durationSeconds: Int = 60,
    val wordCount: Int = 25,
    val customText: String = ""
)

data class WeakKey(val key: String, val misses: Int)

data class TestResult(
    val config: TestConfig,
    val wpm: Double,
    val cpm: Double,
    val accuracy: Double,
    val correctChars: Int,
    val incorrectChars: Int,
    val correctKeystrokes: Int,
    val errorKeystrokes: Int,
    val durationMs: Long,
    val consistency: Double?,
    val weakKeys: List<WeakKey>
)
