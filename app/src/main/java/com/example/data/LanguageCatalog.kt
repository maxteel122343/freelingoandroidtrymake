package com.example.data

import java.util.Locale

data class StudyLanguage(
    val code: String,
    val shortCode: String,
    val name: String,
    val nativeName: String,
    val locale: Locale,
    val sampleGreeting: String
)

data class CurriculumUnit(
    val id: String,
    val level: String,
    val title: String,
    val competency: String,
    val durationMinutes: Int
)

data class PlacementQuestion(
    val id: Int,
    val level: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int
)

object LanguageCatalog {
    val CEFR_LEVELS = listOf("A1", "A2", "B1", "B2", "C1", "C2")
    val PLAN_DURATIONS_WEEKS = listOf(4, 8, 12, 16)
    val NATIVE_LANGUAGES = listOf("English", "Spanish", "French", "German", "Italian", "Portuguese", "Japanese", "Korean", "Chinese")

    // All 20 FreeLingo study language variants (en-GB is canonical default)
    val LANGUAGES: List<StudyLanguage> = listOf(
        StudyLanguage("en-GB", "GB", "English (UK)", "British English", Locale.UK, "Alright? Tell me about your day."),
        StudyLanguage("en-US", "US", "English (US)", "American English", Locale.US, "Hey! What's going on today?"),
        StudyLanguage("es-ES", "ES", "Spanish", "Español", Locale("es", "ES"), "¡Hola! ¿Qué tal tu día?"),
        StudyLanguage("fr-FR", "FR", "French", "Français", Locale.FRANCE, "Salut ! Raconte-moi ta journée."),
        StudyLanguage("de-DE", "DE", "German", "Deutsch", Locale.GERMANY, "Hallo! Wie läuft dein Tag?"),
        StudyLanguage("it-IT", "IT", "Italian", "Italiano", Locale.ITALY, "Ciao! Come va la tua giornata?"),
        StudyLanguage("pt-BR", "BR", "Portuguese (BR)", "Português (Brasil)", Locale("pt", "BR"), "Oi! Como está o seu dia?"),
        StudyLanguage("pt-PT", "PT", "Portuguese (PT)", "Português (Portugal)", Locale("pt", "PT"), "Olá! Como corre o teu dia?"),
        StudyLanguage("ja-JP", "JA", "Japanese", "日本語", Locale.JAPAN, "こんにちは！今日はどうでしたか？"),
        StudyLanguage("ko-KR", "KO", "Korean", "한국어", Locale.KOREA, "안녕하세요! 오늘 하루 어땠어요?"),
        StudyLanguage("zh-CN", "ZH", "Chinese", "简体中文", Locale.SIMPLIFIED_CHINESE, "你好！今天过得怎么样？"),
        StudyLanguage("nl-NL", "NL", "Dutch", "Nederlands", Locale("nl", "NL"), "Hoi! Hoe gaat je dag?"),
        StudyLanguage("sv-SE", "SV", "Swedish", "Svenska", Locale("sv", "SE"), "Hej! Hur är din dag?"),
        StudyLanguage("da-DK", "DA", "Danish", "Dansk", Locale("da", "DK"), "Hej! Hvordan går din dag?"),
        StudyLanguage("fi-FI", "FI", "Finnish", "Suomi", Locale("fi", "FI"), "Moi! Miten päiväsi menee?"),
        StudyLanguage("pl-PL", "PL", "Polish", "Polski", Locale("pl", "PL"), "Cześć! Jak mija twój dzień?"),
        StudyLanguage("cs-CZ", "CS", "Czech", "Čeština", Locale("cs", "CZ"), "Ahoj! Jaký máš den?"),
        StudyLanguage("hr-HR", "HR", "Croatian", "Hrvatski", Locale("hr", "HR"), "Bok! Kako ti ide dan?"),
        StudyLanguage("ro-RO", "RO", "Romanian", "Română", Locale("ro", "RO"), "Salut! Cum îți merge ziua?"),
        StudyLanguage("ru-RU", "RU", "Russian", "Русский", Locale("ru", "RU"), "Привет! Как проходит твой день?")
    )

    fun byCode(code: String): StudyLanguage {
        return LANGUAGES.firstOrNull { it.code == code } ?: LANGUAGES.first()
    }

    fun unitsForLevel(level: String): List<CurriculumUnit> = when (level) {
        "A1" -> listOf(
            CurriculumUnit("a1-u1", "A1", "Greetings & Identity", "Introduce yourself, origin, and basic courtesy", 10),
            CurriculumUnit("a1-u2", "A1", "Numbers, Time & Schedules", "Tell time, prices, and simple appointments", 12),
            CurriculumUnit("a1-u3", "A1", "Everyday Routines", "Describe daily habits and common present verbs", 12),
            CurriculumUnit("a1-u4", "A1", "Food & Café Orders", "Order drinks, snacks, and politely ask for the bill", 10),
            CurriculumUnit("a1-u5", "A1", "Getting Around Town", "Ask simple directions and clarify landmarks", 12)
        )
        "A2" -> listOf(
            CurriculumUnit("a2-u1", "A2", "Talking About Yesterday", "Narrate short completed events clearly", 14),
            CurriculumUnit("a2-u2", "A2", "Plans & Invitations", "Suggest activities, accept, or decline politely", 12),
            CurriculumUnit("a2-u3", "A2", "Shopping & Comparisons", "Compare sizes, prices, and preferences", 12),
            CurriculumUnit("a2-u4", "A2", "Health & Appointments", "Explain basic symptoms and reschedule times", 14),
            CurriculumUnit("a2-u5", "A2", "Travel Snags", "Report delays or room issues simply", 15)
        )
        "B1" -> listOf(
            CurriculumUnit("b1-u1", "B1", "Stories & Experiences", "Blend background context with key events", 15),
            CurriculumUnit("b1-u2", "B1", "Opinions & Trade-offs", "Support viewpoints with concise reasons", 15),
            CurriculumUnit("b1-u3", "B1", "Workplace Updates", "Explain progress, blockers, and next steps", 16),
            CurriculumUnit("b1-u4", "B1", "Resolving Misunderstandings", "Clarify intent calmly and negotiate solutions", 15),
            CurriculumUnit("b1-u5", "B1", "Future Possibilities", "Discuss realistic conditions and hypotheses", 16)
        )
        "B2" -> listOf(
            CurriculumUnit("b2-u1", "B2", "Sharp Argumentation", "Counter claims without sounding blunt", 18),
            CurriculumUnit("b2-u2", "B2", "Nuanced Negotiation", "Push back on deadlines and propose trade-offs", 18),
            CurriculumUnit("b2-u3", "B2", "Idioms & Register Shift", "Switch cleanly between casual and formal tone", 16),
            CurriculumUnit("b2-u4", "B2", "Critiquing Ideas", "Give constructive, precise spoken feedback", 18),
            CurriculumUnit("b2-u5", "B2", "Hypotheticals & Regret", "Express missed chances and alternate outcomes", 18)
        )
        "C1" -> listOf(
            CurriculumUnit("c1-u1", "C1", "Spontaneous Debate", "Structure persuasive spoken arguments on the fly", 20),
            CurriculumUnit("c1-u2", "C1", "Irony, Wit & Subtext", "Catch and deploy subtle tone and understatement", 20),
            CurriculumUnit("c1-u3", "C1", "Executive Synthesis", "Distill complex updates into crisp statements", 20),
            CurriculumUnit("c1-u4", "C1", "Precision Vocabulary", "Eliminate vague filler and pick exact verbs", 18)
        )
        else -> listOf(
            CurriculumUnit("c2-u1", "C2", "Rhetorical Mastery", "Control cadence, emphasis, and effortless flow", 22),
            CurriculumUnit("c2-u2", "C2", "Cultural & Idiomatic Agility", "Navigate humour, allusion, and regional nuance", 22),
            CurriculumUnit("c2-u3", "C2", "High-Stakes Diplomacy", "Disagree gracefully under pressure", 24),
            CurriculumUnit("c2-u4", "C2", "Zero-Crutch Fluency", "Eliminate subtle fossilised L1 habits", 20)
        )
    }

    val PLACEMENT_QUESTIONS = listOf(
        PlacementQuestion(
            1, "A1",
            "You meet someone new at a café. Which sentence is natural and accurate?",
            listOf("I am from Lisbon and I live here.", "I from Lisbon and live here.", "Me is Lisbon living."),
            0
        ),
        PlacementQuestion(
            2, "A2",
            "Choose the clearest way to describe yesterday:",
            listOf("Yesterday I go to the station early.", "Yesterday I went to the station early.", "Yesterday I am going to station."),
            1
        ),
        PlacementQuestion(
            3, "B1",
            "Pick the best polite way to suggest rescheduling:",
            listOf("Change meeting tomorrow.", "Could we possibly move the meeting to tomorrow?", "Move it now because I busy."),
            1
        ),
        PlacementQuestion(
            4, "B2",
            "Which option handles a hypothetical regret properly?",
            listOf("If I had checked the train time, I wouldn't have missed it.", "If I checked the time, I won't miss it yesterday.", "If I would check, I hadn't missed it."),
            0
        ),
        PlacementQuestion(
            5, "C1",
            "Select the most precise phrase to push back on a tight deadline:",
            listOf("That deadline is totally impossible.", "Given the current scope, hitting Friday's deadline would compromise quality.", "Maybe no Friday, too hard."),
            1
        ),
        PlacementQuestion(
            6, "C2",
            "Which phrasing carries dry, natural understatement?",
            listOf("The launch was very bad.", "It's fair to say the launch didn't quite go according to script.", "The launch was disaster big."),
            1
        )
    )

    fun scorePlacement(correctByLevel: List<Pair<String, Boolean>>): String {
        val score = correctByLevel.count { it.second }
        return when {
            score <= 1 -> "A1"
            score == 2 -> "A2"
            score == 3 -> "B1"
            score == 4 -> "B2"
            score == 5 -> "C1"
            else -> "C2"
        }
    }
}
