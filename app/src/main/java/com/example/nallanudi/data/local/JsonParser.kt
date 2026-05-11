package com.example.nallanudi.data.local

import android.content.Context
import com.example.nallanudi.data.model.Word
import com.example.nallanudi.utils.Constants
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser as GsonJsonParser

class JsonParser(private val context: Context) {

    fun parseWordsFromAssets(fileName: String = "words.json"): List<WordEntity> {
        val jsonText = runCatching {
            context.assets.open(fileName).bufferedReader().use { it.readText() }
        }.getOrDefault("")

        if (jsonText.isBlank()) {
            return defaultWords().map { it.toEntity() }
        }

        val parsedWords = runCatching {
            val root = GsonJsonParser.parseString(jsonText)
            parseRoot(root)
        }.getOrElse {
            emptyList()
        }

        return if (parsedWords.isNotEmpty()) {
            parsedWords.distinctBy { "${it.englishWord.lowercase()}_${it.subject.lowercase()}" }
                .map { it.toEntity() }
        } else {
            defaultWords().map { it.toEntity() }
        }
    }

    private fun parseRoot(root: JsonElement): List<Word> {
        return when {
            root.isJsonArray -> root.asJsonArray.mapNotNull { mapJsonToWord(it) }
            root.isJsonObject -> {
                val asObject = root.asJsonObject
                when {
                    asObject.has("words") && asObject["words"].isJsonArray ->
                        asObject["words"].asJsonArray.mapNotNull { mapJsonToWord(it) }
                    else -> emptyList()
                }
            }
            else -> emptyList()
        }
    }

    private fun mapJsonToWord(element: JsonElement): Word? {
        if (!element.isJsonObject) return null
        val obj = element.asJsonObject

        val english = firstNonBlank(obj, listOf("englishWord", "english", "term", "word"))
        val kannada = firstNonBlank(obj, listOf("kannadaWord", "kannada", "meaning", "translation"))
        val explanation = firstNonBlank(
            obj,
            listOf("explanation", "kannadaExplanation", "description", "notes")
        )
        val subject = normalizeSubject(firstNonBlank(obj, listOf("subject", "category", "domain")))

        if (english.isBlank() || kannada.isBlank()) return null

        return Word(
            englishWord = english,
            kannadaWord = kannada,
            explanation = if (explanation.isBlank()) "ಸರಳ ವಿವರಣೆ ಲಭ್ಯವಿಲ್ಲ" else explanation,
            subject = subject
        )
    }

    private fun firstNonBlank(obj: JsonObject, keys: List<String>): String {
        keys.forEach { key ->
            if (obj.has(key)) {
                val value = obj.get(key)
                if (value != null && !value.isJsonNull) {
                    val text = value.asString.trim()
                    if (text.isNotBlank()) return text
                }
            }
        }
        return ""
    }

    private fun normalizeSubject(raw: String): String {
        val value = raw.trim().lowercase()
        return when {
            value.contains("computer") ||
                value.contains("program") ||
                value.contains("software") ||
                value.contains("data science") ||
                value.contains("database") ||
                value.contains("devops") ||
                value.contains("network") ||
                value.contains("cloud") ||
                value.contains("api") ||
                value.contains("web") ||
                value.contains("react") ||
                value.contains("javascript") ||
                value.contains("css") ||
                value.contains("html") ||
                value.contains("backend") ||
                value.contains("frontend") ||
                value.contains("cyber") ||
                value.contains("security") ||
                value.contains("ai") ||
                value.contains("machine learning") ||
                value.contains("testing") ||
                value.contains("microservices") ||
                value.contains("architecture") -> Constants.SUBJECT_COMPUTER_SCIENCE
            value.contains("math") -> Constants.SUBJECT_MATHEMATICS
            value.contains("algebra") ||
                value.contains("geometry") ||
                value.contains("trigonometry") ||
                value.contains("calculus") ||
                value.contains("statistics") ||
                value.contains("probability") ||
                value.contains("number") -> Constants.SUBJECT_MATHEMATICS
            value.contains("commerce") -> Constants.SUBJECT_COMMERCE
            value.contains("account") ||
                value.contains("finance") ||
                value.contains("econom") ||
                value.contains("business") ||
                value.contains("market") ||
                value.contains("tax") ||
                value.contains("audit") ||
                value.contains("bank") ||
                value.contains("investment") ||
                value.contains("trade") ||
                value.contains("entrepreneur") -> Constants.SUBJECT_COMMERCE
            value.contains("science") ||
                value.contains("physics") ||
                value.contains("chemistry") ||
                value.contains("biology") ||
                value.contains("environment") -> Constants.SUBJECT_SCIENCE
            else -> Constants.SUBJECT_SCIENCE
        }
    }

    private fun Word.toEntity(): WordEntity {
        return WordEntity(
            englishWord = englishWord.trim(),
            kannadaWord = kannadaWord.trim(),
            explanation = explanation.trim(),
            subject = normalizeSubject(subject)
        )
    }

    private fun defaultWords(): List<Word> {
        val fallbackJson = """
            [
              {"englishWord":"Atom","kannadaWord":"ಪರಮಾಣು","explanation":"ಪದಾರ್ಥದ ಅತಿ ಸಣ್ಣ ಘಟಕ","subject":"Science"},
              {"englishWord":"Velocity","kannadaWord":"ವೇಗ","explanation":"ದಿಕ್ಕಿನೊಂದಿಗೆ ಚಲನದ ವೇಗ","subject":"Science"},
              {"englishWord":"Matrix","kannadaWord":"ಆವರಣಿಕೆ","explanation":"ಸಾಲು-ಕಾಲಮ್ ಗಳಲ್ಲಿರುವ ಸಂಖ್ಯೆಗಳ ವಿನ್ಯಾಸ","subject":"Mathematics"},
              {"englishWord":"Derivative","kannadaWord":"ಉಪಪನ್ನ","explanation":"ಬದಲಾವಣೆಯ ದರವನ್ನು ಸೂಚಿಸುವ ಗಣಿತ ಕ್ರಿಯೆ","subject":"Mathematics"},
              {"englishWord":"Ledger","kannadaWord":"ಲೆಡ್ಜರ್","explanation":"ಹಣಕಾಸು ವ್ಯವಹಾರಗಳ ಮುಖ್ಯ ದಾಖಲೆ ಪುಸ್ತಕ","subject":"Commerce"},
              {"englishWord":"Capital","kannadaWord":"ಮೂಲಧನ","explanation":"ವ್ಯಾಪಾರ ಆರಂಭಿಸಲು ಬಳಸುವ ಹಣ ಅಥವಾ ಸಂಪತ್ತು","subject":"Commerce"},
              {"englishWord":"Algorithm","kannadaWord":"ಅಲ್ಗಾರಿತಮ್","explanation":"ಸಮಸ್ಯೆ ಪರಿಹರಿಸಲು ಕ್ರಮಬದ್ಧ ಹಂತಗಳ ಸಮೂಹ","subject":"Computer Science"},
              {"englishWord":"Compiler","kannadaWord":"ಕಂಪೈಲರ್","explanation":"ಮೂಲ ಕೋಡ್ ಅನ್ನು ಯಂತ್ರ ಭಾಷೆಗೆ ಅನುವಾದಿಸುವ ಸಾಫ್ಟ್‌ವೇರ್","subject":"Computer Science"}
            ]
        """.trimIndent()

        return Gson().fromJson(fallbackJson, Array<Word>::class.java).toList()
    }
}
