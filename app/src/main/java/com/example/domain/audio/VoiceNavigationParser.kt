package com.example.domain.audio

import com.example.domain.bible.BibleSearchEngine

sealed interface VoiceNavCommand {
    data class OpenPassage(val usfmCode: String, val chapter: Int, val verse: Int) : VoiceNavCommand
    data class SearchScripture(val query: String) : VoiceNavCommand
    data object ReadAloud : VoiceNavCommand
    data object StopAudio : VoiceNavCommand
    data object OpenMemory : VoiceNavCommand
    data object OpenWorldExplorer : VoiceNavCommand
    data class Unrecognized(val rawText: String) : VoiceNavCommand
}

/**
 * Pure Kotlin parser converting Android speech-recognition transcripts into safe in-app
 * navigation actions. Zero network dependency after transcript delivery.
 */
object VoiceNavigationParser {

    fun parse(rawTranscript: String): VoiceNavCommand {
        val clean = rawTranscript.trim()
        if (clean.isEmpty()) return VoiceNavCommand.Unrecognized("")
        val lower = clean.lowercase()

        if (lower.contains("stop audio") || lower.contains("stop reading") || lower == "stop") {
            return VoiceNavCommand.StopAudio
        }
        if (lower.contains("read aloud") || lower.contains("play chapter") || lower.contains("listen")) {
            return VoiceNavCommand.ReadAloud
        }
        if (lower.contains("memoriz") || lower.contains("memorise") || lower.contains("flashcard")) {
            return VoiceNavCommand.OpenMemory
        }
        if (lower.contains("timeline") || lower.contains("world explorer") || lower.contains("journeys")) {
            return VoiceNavCommand.OpenWorldExplorer
        }
        if (lower.startsWith("search ")) {
            val q = clean.substringAfter(" ").trim()
            if (q.isNotBlank()) return VoiceNavCommand.SearchScripture(q)
        }

        // Normalize spoken verse phrasing like "John 3 verse 16" -> "John 3:16"
        val normalizedRef = clean
            .replace(Regex("^(go to|open|read|turn to|show me)\\s+", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\s+chapter\\s+", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("\\s+verse\\s+", RegexOption.IGNORE_CASE), ":")
            .trim()

        val parsed = BibleSearchEngine.parseReference(normalizedRef)
        if (parsed != null) {
            return VoiceNavCommand.OpenPassage(
                usfmCode = parsed.usfmCode,
                chapter = parsed.chapterNumber,
                verse = parsed.startVerse ?: 1
            )
        }

        return VoiceNavCommand.Unrecognized(clean)
    }
}
