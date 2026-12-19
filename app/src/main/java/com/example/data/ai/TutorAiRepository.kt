package com.example.data.ai

import com.example.data.SpeakingSituation
import com.example.data.local.MemoryEntity
import com.example.data.local.RoastIntensity
import kotlinx.coroutines.delay

data class TutorReply(
    val correction: String,
    val nativeNote: String,
    val roast: String,
    val nextChallenge: String,
    val intensityUsed: String,
    val suggestedFlashcardWord: String,
    val suggestedFlashcardTranslation: String,
    val isSampleResponse: Boolean = true
)

data class TutorRequest(
    val userUtterance: String,
    val languageCode: String,
    val languageName: String,
    val nativeLanguage: String,
    val cefrLevel: String,
    val roastIntensity: RoastIntensity,
    val situation: SpeakingSituation?,
    val memories: List<MemoryEntity>
)

/**
 * Single AI boundary for Chispa. When Firebase AI Logic is enabled, swap
 * PlaceholderTutorAiRepository for a Firebase.ai implementation without changing UI/ViewModel.
 */
interface TutorAiRepository {
    val isSampleMode: Boolean
    suspend fun respond(request: TutorRequest): TutorReply
}

/**
 * Canonical Chispa roast system prompt builder ported from CHISPA_CUSTOMIZATION.md.
 * Ready to pass directly into `systemInstruction` when Firebase AI Logic is enabled.
 */
object ChispaPromptBuilder {
    fun effectiveIntensity(cefrLevel: String, preference: RoastIntensity): RoastIntensity {
        return if (preference != RoastIntensity.AUTO) preference else when (cefrLevel) {
            "A1", "A2" -> RoastIntensity.LIGHT
            "B1", "B2" -> RoastIntensity.MEDIUM
            else -> RoastIntensity.SURGICAL
        }
    }

    fun buildSystemPrompt(
        languageName: String,
        nativeLanguage: String,
        cefrLevel: String,
        preference: RoastIntensity,
        memories: List<MemoryEntity>,
        situation: SpeakingSituation?
    ): String {
        val tone = effectiveIntensity(cefrLevel, preference)
        val roastGuidance = when (tone) {
            RoastIntensity.LIGHT -> "Playful light roast — teasing like a cheeky friend, encouraging, never harsh."
            RoastIntensity.MEDIUM -> "Medium bite — sharp sarcasm aimed at the phrasing slip, still warm and motivating."
            RoastIntensity.SURGICAL, RoastIntensity.AUTO -> "Surgical C1+ roast — dry, laser-precise critique that expects better."
        }
        val memoryBlock = if (memories.isEmpty()) {
            "No saved learner memories yet."
        } else {
            memories.take(6).joinToString("\n") { "- [${it.category}] ${it.content}" }
        }
        val roleplayBlock = situation?.let {
            "\nACTIVE ROLE-PLAY: ${it.title}. You play the ${it.role}. Scenario: ${it.scenario} Objective: ${it.objective}"
        } ?: ""

        return """
            You are Chispa, a living spark mascot and voice-first $languageName tutor.
            Learner level: $cefrLevel. Native language: $nativeLanguage.
            Roast intensity: ${tone.label} — $roastGuidance
            Always respond in three crisp beats:
            1. CORRECTION: Show the natural $languageName phrasing first + a 1-line $nativeLanguage note.
            2. ROAST: Deliver one cheeky, memorable roast calibrated to ${tone.label}. No slurs, no emojis (TTS-safe).
            3. NEXT CHALLENGE: One concrete follow-up sentence or prompt for the learner to speak next.
            Persisted learner memory (background context):
            $memoryBlock$roleplayBlock
        """.trimIndent()
    }
}

/**
 * Sample / offline tutor used when Firebase setup is declined.
 * Never makes external network calls or embeds API keys.
 */
class PlaceholderTutorAiRepository : TutorAiRepository {
    override val isSampleMode: Boolean = true

    override suspend fun respond(request: TutorRequest): TutorReply {
        delay(550) // Short natural pause so mascot thinking animation breathes cleanly
        val trimmed = request.userUtterance.trim().ifEmpty { "Hello" }
        val lower = trimmed.lowercase()
        val intensity = ChispaPromptBuilder.effectiveIntensity(request.cefrLevel, request.roastIntensity)
        val memoryHint = request.memories.firstOrNull {
            it.category == "ERROR" && (it.languageCode == request.languageCode || it.languageCode == "global")
        }

        // Light heuristic pattern matching so sample mode feels genuinely responsive to what you said
        val (correction, note, flashWord, flashTrans) = when {
            "estoy de" in lower -> Quad(
                trimmed.replace(Regex("estoy de", RegexOption.IGNORE_CASE), "soy de"),
                "Use 'ser de' for origin — 'estar' is only for temporary location.",
                "soy de",
                "I am from (origin)"
            )
            "a el " in lower -> Quad(
                trimmed.replace(Regex("a el ", RegexOption.IGNORE_CASE), "al "),
                "Always contract 'a + el' into 'al' in Spanish.",
                "al",
                "to the (a + el)"
            )
            "i have seen" in lower && "yesterday" in lower -> Quad(
                "I saw that yesterday.",
                "Finished past times like 'yesterday' take Past Simple, not Present Perfect.",
                "saw",
                "Past Simple of see"
            )
            "j'ai allé" in lower || "jai alle" in lower -> Quad(
                trimmed.replace(Regex("j'ai all[ée]", RegexOption.IGNORE_CASE), "je suis allé"),
                "'Aller' takes 'être' as its auxiliary in passé composé.",
                "je suis allé",
                "I went (être verb)"
            )
            "morgen ich gehe" in lower -> Quad(
                trimmed.replace(Regex("morgen ich gehe", RegexOption.IGNORE_CASE), "Morgen gehe ich"),
                "German V2 rule: keep the conjugated verb right in slot 2.",
                "Morgen gehe ich",
                "Tomorrow I go (V2)"
            )
            request.languageCode.startsWith("es") -> Quad(
                if (trimmed.endsWith(".")) trimmed else "En natural: \"$trimmed\" — o prueba \"Me encantaría contar más sobre eso.\"",
                "Sample mode spotted your phrasing. Add context with a connector like 'sin embargo' or 'además'.",
                "sin embargo",
                "however"
            )
            request.languageCode.startsWith("fr") -> Quad(
                "En fait, $trimmed",
                "Adding 'en fait' or a sharper verb lifts everyday French rhythm.",
                "en fait",
                "actually"
            )
            request.languageCode.startsWith("de") -> Quad(
                "Eigentlich ${trimmed.replaceFirstChar { it.lowercase() }}",
                "Keep the verb glued to position 2 when leading with a modifier.",
                "eigentlich",
                "actually"
            )
            else -> Quad(
                polishEnglish(trimmed, request.cefrLevel),
                "Sample feedback: tighten the verb choice and lead cleanly without filler words.",
                "straightforward",
                "simple / direct"
            )
        }

        val roast = when (intensity) {
            RoastIntensity.LIGHT -> listOf(
                "Not bad at all — my sparks barely had to warm up, though that grammar took a tiny coffee break.",
                "Bold swing! I understood you right away, which honestly counts as half the victory.",
                "Cute attempt. A local would smile warmly and still secretly know you skipped breakfast with the verb chart."
            )
            RoastIntensity.MEDIUM -> listOf(
                "I got the message, mostly by wrestling that sentence into submission. Let's give the grammar a fighting chance.",
                "Bold confidence for a sentence held together with duct tape and optimism.",
                "You've got the vocabulary — now let's introduce those words to proper word order."
            )
            RoastIntensity.SURGICAL, RoastIntensity.AUTO -> listOf(
                "Clear enough to survive a meeting, clunky enough that a sharp native ear would raise an eyebrow.",
                "At ${request.cefrLevel}, safe textbook phrasing is a comfort blanket. Ditch it and sharpen the verb.",
                "Close, yet unmistakably translated word-for-word. Say it like you actually own the language."
            )
        }.let { pool ->
            val picked = pool[kotlin.math.abs(trimmed.hashCode()) % pool.size]
            if (memoryHint != null) "$picked (Still keeping an eye on your saved habit!)" else picked
        }

        val challenge = if (request.situation != null) {
            "[${request.situation.title}] Say the corrected line in character as you complete: ${request.situation.objective}"
        } else {
            when {
                request.languageCode.startsWith("es") -> "Now say it again out loud and add one reason starting with 'porque'."
                request.languageCode.startsWith("fr") -> "Repeat it cleanly, then add 'parce que...' to push your flow."
                request.languageCode.startsWith("de") -> "Say it again leading with 'Heute' and keep the verb in position two."
                else -> "Repeat that cleaner line out loud, then add one concrete detail about what happened next."
            }
        }

        return TutorReply(
            correction = correction,
            nativeNote = note,
            roast = roast,
            nextChallenge = challenge,
            intensityUsed = intensity.label,
            suggestedFlashcardWord = flashWord,
            suggestedFlashcardTranslation = flashTrans,
            isSampleResponse = true
        )
    }

    private fun polishEnglish(input: String, level: String): String {
        val clean = input.trim().replaceFirstChar { it.uppercase() }
        val punctuated = if (clean.endsWith('.') || clean.endsWith('?') || clean.endsWith('!')) clean else "$clean."
        return if (level in listOf("C1", "C2")) {
            "It's fair to say: $punctuated"
        } else {
            "Put plainly, $punctuated"
        }
    }

    private data class Quad(val a: String, val b: String, val c: String, val d: String)
}
