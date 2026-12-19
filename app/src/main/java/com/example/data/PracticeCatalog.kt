package com.example.data

import com.example.data.local.FlashcardEntity
import com.example.data.local.MemoryEntity

data class GrammarReference(
    val id: String,
    val languageCode: String,
    val level: String,
    val title: String,
    val summary: String,
    val structure: String,
    val rules: List<String>,
    val examples: List<Pair<String, String>>,
    val commonMistakeWrong: String,
    val commonMistakeRight: String,
    val mistakeNote: String
)

data class PhraseItem(
    val id: String,
    val languageCode: String,
    val category: String,
    val text: String,
    val meaning: String,
    val register: String // "informal", "neutral", "formal"
)

data class VocabPair(
    val target: String,
    val translation: String
)

data class SentenceChallenge(
    val languageCode: String,
    val level: String,
    val hint: String,
    val orderedWords: List<String>
)

data class ErrorDetectiveChallenge(
    val languageCode: String,
    val level: String,
    val brokenSentence: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

object PracticeCatalog {
    fun starterFlashcards(): List<FlashcardEntity> = listOf(
        // English (UK) — canonical default
        FlashcardEntity(languageCode = "en-GB", word = "brilliant", definition = "Very good, clever, or impressive (everyday UK usage).", exampleSentence = "That's a brilliant idea, let's do it.", translation = "Excellent / great", source = "curriculum"),
        FlashcardEntity(languageCode = "en-GB", word = "queue", definition = "A line of people waiting their turn.", exampleSentence = "There was a massive queue outside the bakery.", translation = "Line / waiting line", source = "curriculum"),
        FlashcardEntity(languageCode = "en-GB", word = "pop in", definition = "To visit briefly and informally.", exampleSentence = "Pop in for tea whenever you're nearby.", translation = "Drop by briefly", source = "curriculum"),
        FlashcardEntity(languageCode = "en-GB", word = "straightforward", definition = "Easy to understand or accomplish without complications.", exampleSentence = "The directions to the station were straightforward.", translation = "Simple / direct", source = "curriculum"),
        FlashcardEntity(languageCode = "en-GB", word = "sort out", definition = "To organize, fix, or resolve a problem.", exampleSentence = "I'll sort out the train tickets tonight.", translation = "Fix / arrange", source = "curriculum"),

        // Spanish
        FlashcardEntity(languageCode = "es-ES", word = "aprovechar", definition = "To make the most of an opportunity or moment.", exampleSentence = "Vamos a aprovechar el buen tiempo hoy.", translation = "To take advantage of", source = "curriculum"),
        FlashcardEntity(languageCode = "es-ES", word = "madrugar", definition = "To wake up very early in the morning.", exampleSentence = "No me gusta madrugar los lunes.", translation = "To wake up early", source = "curriculum"),
        FlashcardEntity(languageCode = "es-ES", word = "estar de acuerdo", definition = "To share the same opinion.", exampleSentence = "Estoy de acuerdo contigo en eso.", translation = "To agree", source = "curriculum"),
        FlashcardEntity(languageCode = "es-ES", word = "sin embargo", definition = "Used to introduce a contrast between ideas.", exampleSentence = "Es difícil; sin embargo, merece la pena.", translation = "However / nevertheless", source = "curriculum"),

        // French
        FlashcardEntity(languageCode = "fr-FR", word = "en fait", definition = "Used to clarify or gently correct a point.", exampleSentence = "En fait, je préfère le train.", translation = "Actually / in fact", source = "curriculum"),
        FlashcardEntity(languageCode = "fr-FR", word = "se débrouiller", definition = "To manage or get by on your own.", exampleSentence = "Ne t'inquiète pas, je vais me débrouiller.", translation = "To manage / get by", source = "curriculum"),

        // German
        FlashcardEntity(languageCode = "de-DE", word = "eigentlich", definition = "Expresses contrast or what is true in reality.", exampleSentence = "Eigentlich habe ich heute keine Zeit.", translation = "Actually", source = "curriculum"),
        FlashcardEntity(languageCode = "de-DE", word = "Feierabend", definition = "The moment work ends and evening leisure begins.", exampleSentence = "Endlich Feierabend! Lass uns spazieren gehen.", translation = "End of the workday", source = "curriculum"),

        // Japanese
        FlashcardEntity(languageCode = "ja-JP", word = "なるほど", definition = "Shows understanding when something clicks.", exampleSentence = "なるほど、そういう意味ですね。", translation = "I see / that makes sense", source = "curriculum"),
        // Italian
        FlashcardEntity(languageCode = "it-IT", word = "magari", definition = "Expresses a strong wish or hopeful 'maybe'.", exampleSentence = "Magari potessimo partire domani!", translation = "I wish / maybe!", source = "curriculum")
    )

    fun starterMemories(): List<MemoryEntity> = listOf(
        MemoryEntity(category = "ERROR", languageCode = "es-ES", content = "Mixes up ser vs. estar for origin (says 'estoy de Madrid' instead of 'soy de Madrid')."),
        MemoryEntity(category = "TOPIC", languageCode = "global", content = "Prefers sharp café banter, travel hiccups, and real workplace negotiation."),
        MemoryEntity(category = "NOTE", languageCode = "en-GB", content = "Responds well to concise punchy corrections before attempting a longer follow-up.")
    )

    fun grammarTopics(languageCode: String): List<GrammarReference> {
        val esTopics = listOf(
            GrammarReference(
                id = "es-ser",
                languageCode = "es-ES",
                level = "A1",
                title = "El verbo ser",
                summary = "Identity, origin, profession, time, and defining characteristics.",
                structure = "yo soy · tú eres · él/ella/usted es · nosotros somos · vosotros sois · ellos son",
                rules = listOf(
                    "Use 'ser de + place' for origin or nationality.",
                    "Subject pronouns are optional because the verb ending already marks the person.",
                    "No auxiliary verb is used in yes/no questions: ¿Eres tú?"
                ),
                examples = listOf(
                    "Soy estudiante de español." to "I am a Spanish student.",
                    "¿Eres de Argentina?" to "Are you from Argentina?",
                    "Son las dos y media." to "It is half past two."
                ),
                commonMistakeWrong = "Estoy de Madrid.",
                commonMistakeRight = "Soy de Madrid.",
                mistakeNote = "'Ser de' marks origin; 'estar' expresses location, never origin."
            ),
            GrammarReference(
                id = "es-articulos",
                languageCode = "es-ES",
                level = "A1",
                title = "Artículos definidos",
                summary = "Agreement for el, la, los, las plus mandatory contractions al and del.",
                structure = "el (m. sg.) · la (f. sg.) · los (m. pl.) · las (f. pl.)",
                rules = listOf(
                    "Mandatory contractions: a + el = al, de + el = del.",
                    "Use 'el' before stressed initial a/ha feminine nouns: el agua, el águila.",
                    "Neutral 'lo' precedes adjectives or adverbs to form abstract nouns."
                ),
                examples = listOf(
                    "Voy al cine los sábados." to "I go to the cinema on Saturdays.",
                    "El libro está en la mesa." to "The book is on the table."
                ),
                commonMistakeWrong = "Voy a el parque.",
                commonMistakeRight = "Voy al parque.",
                mistakeNote = "Always contract 'a + el' into 'al'."
            ),
            GrammarReference(
                id = "es-subjuntivo",
                languageCode = "es-ES",
                level = "B1",
                title = "Presente de subjuntivo",
                summary = "Wishes, doubt, emotion, and polite recommendations.",
                structure = "espero que + subj. · no creo que + subj. · es mejor que + subj.",
                rules = listOf(
                    "Flip the vowel: -ar verbs take -e endings; -er/-ir take -a endings.",
                    "Triggered when the main clause expresses influence, doubt, or feeling."
                ),
                examples = listOf(
                    "Espero que tengas buen viaje." to "I hope you have a good trip.",
                    "No creo que llegue a tiempo." to "I don't think he'll arrive on time."
                ),
                commonMistakeWrong = "Quiero que vienes pronto.",
                commonMistakeRight = "Quiero que vengas pronto.",
                mistakeNote = "'Querer que' requires the subjunctive mood."
            )
        )

        val enTopics = listOf(
            GrammarReference(
                id = "en-present-perfect",
                languageCode = "en-GB",
                level = "A2",
                title = "Present Perfect vs Past Simple",
                summary = "Choose between unfinished life experience and finished past moments.",
                structure = "have/has + past participle  vs.  verb + -ed / irregular past",
                rules = listOf(
                    "Use Past Simple with finished time markers: yesterday, last week, in 2022.",
                    "Use Present Perfect for recent news, 'just', 'yet', 'already', and 'ever'."
                ),
                examples = listOf(
                    "I've just sent the email." to "Unfinished/recent relevance.",
                    "I sent the email yesterday." to "Specific finished time."
                ),
                commonMistakeWrong = "I have seen her yesterday.",
                commonMistakeRight = "I saw her yesterday.",
                mistakeNote = "Never pair Present Perfect with a closed past timestamp like 'yesterday'."
            ),
            GrammarReference(
                id = "en-conditionals",
                languageCode = "en-GB",
                level = "B2",
                title = "Third Conditional (Regrets)",
                summary = "Talk sharply about past situations that did not happen.",
                structure = "If + past perfect, would have + past participle",
                rules = listOf(
                    "Never put 'would have' inside the 'if' clause.",
                    "Contract smoothly in speech: 'If I'd known, I'd have called.'"
                ),
                examples = listOf(
                    "If I had left earlier, I would have caught the train." to "Unreal past outcome."
                ),
                commonMistakeWrong = "If I would have known, I called you.",
                commonMistakeRight = "If I had known, I would have called you.",
                mistakeNote = "Keep 'had + participle' strictly on the condition side."
            ),
            GrammarReference(
                id = "en-hedging",
                languageCode = "en-GB",
                level = "C1",
                title = "Understatement & Diplomatic Hedging",
                summary = "Sound effortlessly fluent when disagreeing or critiquing ideas.",
                structure = "It's fair to say… · I'm not entirely convinced… · To some extent…",
                rules = listOf(
                    "Replace blunt absolutes ('wrong', 'impossible') with calm precision.",
                    "British English uses softeners like 'a bit' or 'not quite' even for big issues."
                ),
                examples = listOf(
                    "That timeline feels a bit ambitious given the scope." to "Firm, polite pushback."
                ),
                commonMistakeWrong = "Your plan is completely unrealistic.",
                commonMistakeRight = "I have a few reservations about whether that timeline is realistic.",
                mistakeNote = "Directness works best when paired with composure."
            )
        )

        val frTopics = listOf(
            GrammarReference(
                id = "fr-passe-compose",
                languageCode = "fr-FR",
                level = "A2",
                title = "Passé composé : avoir vs être",
                summary = "Forming completed past actions cleanly.",
                structure = "avoir/être + participe passé",
                rules = listOf(
                    "Reflexive verbs and key motion/change verbs (aller, venir, arriver) take 'être'.",
                    "With 'être', the past participle agrees in gender and number with the subject."
                ),
                examples = listOf(
                    "Elle est allée au marché." to "She went to the market."
                ),
                commonMistakeWrong = "J'ai allé à Paris.",
                commonMistakeRight = "Je suis allé(e) à Paris.",
                mistakeNote = "'Aller' always uses 'être' as its auxiliary."
            )
        )

        val deTopics = listOf(
            GrammarReference(
                id = "de-v2",
                languageCode = "de-DE",
                level = "A1",
                title = "V2 Word Order Rule",
                summary = "The conjugated verb always sits in position 2 in main clauses.",
                structure = "[Time/Topic] + [Conjugated Verb] + [Subject] + …",
                rules = listOf(
                    "When you start with a time expression ('Morgen'), the subject moves behind the verb."
                ),
                examples = listOf(
                    "Morgen gehe ich ins Büro." to "Tomorrow I'm going to the office."
                ),
                commonMistakeWrong = "Morgen ich gehe ins Büro.",
                commonMistakeRight = "Morgen gehe ich ins Büro.",
                mistakeNote = "Push the subject right after the verb whenever position 1 isn't the subject."
            )
        )

        return when {
            languageCode.startsWith("es") -> esTopics
            languageCode.startsWith("fr") -> frTopics
            languageCode.startsWith("de") -> deTopics
            else -> enTopics
        }
    }

    fun phrasebook(languageCode: String): List<PhraseItem> = when {
        languageCode.startsWith("es") -> listOf(
            PhraseItem("es-p1", "es-ES", "Greetings", "¡Hola! ¿Qué tal?", "Hi! How's it going?", "informal"),
            PhraseItem("es-p2", "es-ES", "Greetings", "Buenos días.", "Good morning.", "neutral"),
            PhraseItem("es-p3", "es-ES", "Greetings", "Mucho gusto.", "Nice to meet you.", "neutral"),
            PhraseItem("es-p4", "es-ES", "Greetings", "Soy de [ciudad].", "I'm from [city].", "neutral"),
            PhraseItem("es-p5", "es-ES", "Café", "Un café con leche, por favor.", "A latte / coffee with milk, please.", "neutral"),
            PhraseItem("es-p6", "es-ES", "Café", "¿Me trae la cuenta?", "Could you bring me the bill?", "formal"),
            PhraseItem("es-p7", "es-ES", "Survival", "¿Puedes repetir más despacio?", "Can you repeat that slower?", "informal"),
            PhraseItem("es-p8", "es-ES", "Work", "Lo reviso y te digo hoy.", "I'll review it and let you know today.", "neutral")
        )
        languageCode.startsWith("fr") -> listOf(
            PhraseItem("fr-p1", "fr-FR", "Greetings", "Salut ! Ça va ?", "Hi! How are you?", "informal"),
            PhraseItem("fr-p2", "fr-FR", "Greetings", "Enchanté(e).", "Nice to meet you.", "neutral"),
            PhraseItem("fr-p3", "fr-FR", "Café", "L'addition, s'il vous plaît.", "The bill, please.", "formal"),
            PhraseItem("fr-p4", "fr-FR", "Survival", "Pouvez-vous parler plus lentement ?", "Could you speak more slowly?", "formal")
        )
        languageCode.startsWith("de") -> listOf(
            PhraseItem("de-p1", "de-DE", "Greetings", "Guten Tag!", "Good day!", "formal"),
            PhraseItem("de-p2", "de-DE", "Café", "Die Rechnung, bitte.", "The bill, please.", "neutral"),
            PhraseItem("de-p3", "de-DE", "Survival", "Können Sie das wiederholen?", "Can you repeat that?", "formal")
        )
        else -> listOf(
            PhraseItem("en-p1", "en-GB", "Greetings", "Alright? Lovely to meet you.", "Warm everyday UK greeting.", "informal"),
            PhraseItem("en-p2", "en-GB", "Café", "Could I grab a flat white to take away?", "Polite café order.", "neutral"),
            PhraseItem("en-p3", "en-GB", "Café", "Whenever you're ready, could we get the bill?", "Courteous restaurant phrase.", "formal"),
            PhraseItem("en-p4", "en-GB", "Work", "Happy to jump on a quick call to sort that out.", "Collaborative workplace phrase.", "neutral"),
            PhraseItem("en-p5", "en-GB", "Survival", "Sorry, I missed that — mind saying it once more?", "Natural way to ask for repetition.", "neutral"),
            PhraseItem("en-p6", "en-GB", "Polite Pushback", "I hear you, though I'd suggest slightly more buffer.", "Diplomatic disagreement.", "formal")
        )
    }

    fun vocabPairs(languageCode: String): List<VocabPair> = when {
        languageCode.startsWith("es") -> listOf(
            VocabPair("madrugar", "wake up early"),
            VocabPair("aprovechar", "make the most of"),
            VocabPair("la cuenta", "the bill"),
            VocabPair("despacio", "slowly"),
            VocabPair("sin embargo", "however"),
            VocabPair("el horario", "the schedule")
        )
        languageCode.startsWith("fr") -> listOf(
            VocabPair("en fait", "actually"),
            VocabPair("l'addition", "the bill"),
            VocabPair("se débrouiller", "get by"),
            VocabPair("lentement", "slowly"),
            VocabPair("la gare", "train station"),
            VocabPair("bientôt", "soon")
        )
        languageCode.startsWith("de") -> listOf(
            VocabPair("Feierabend", "end of workday"),
            VocabPair("eigentlich", "actually"),
            VocabPair("die Rechnung", "the bill"),
            VocabPair("Bahnhof", "train station"),
            VocabPair("morgen", "tomorrow"),
            VocabPair("genau", "exactly")
        )
        else -> listOf(
            VocabPair("queue", "waiting line"),
            VocabPair("sort out", "fix / arrange"),
            VocabPair("pop in", "visit briefly"),
            VocabPair("brilliant", "excellent"),
            VocabPair("straightforward", "simple"),
            VocabPair("reckon", "think / suppose")
        )
    }

    fun sentenceChallenges(languageCode: String): List<SentenceChallenge> = when {
        languageCode.startsWith("es") -> listOf(
            SentenceChallenge("es-ES", "A1", "Say where you are from:", listOf("Soy", "de", "Barcelona", "y", "vivo", "aquí.")),
            SentenceChallenge("es-ES", "A2", "Order coffee politely:", listOf("Un", "café", "con", "leche,", "por", "favor."))
        )
        languageCode.startsWith("fr") -> listOf(
            SentenceChallenge("fr-FR", "A1", "Ask for the bill politely:", listOf("L'addition,", "s'il", "vous", "plaît.")),
            SentenceChallenge("fr-FR", "A2", "Say you went to Paris:", listOf("Je", "suis", "allé", "à", "Paris", "hier."))
        )
        languageCode.startsWith("de") -> listOf(
            SentenceChallenge("de-DE", "A1", "Use V2 word order for tomorrow:", listOf("Morgen", "gehe", "ich", "ins", "Büro."))
        )
        else -> listOf(
            SentenceChallenge("en-GB", "A2", "Put the past simple sentence in order:", listOf("Yesterday", "I", "caught", "the", "early", "train.")),
            SentenceChallenge("en-GB", "B2", "Craft a polite pushback:", listOf("Could", "we", "push", "the", "deadline", "back?"))
        )
    }

    fun errorDetectiveChallenges(languageCode: String): List<ErrorDetectiveChallenge> = when {
        languageCode.startsWith("es") -> listOf(
            ErrorDetectiveChallenge(
                languageCode = "es-ES",
                level = "A1",
                brokenSentence = "Estoy de Madrid y quiero ir a el parque.",
                options = listOf(
                    "Soy de Madrid y quiero ir al parque.",
                    "Estoy de Madrid y quiero ir al parque.",
                    "Soy en Madrid y quiero ir a el parque."
                ),
                correctIndex = 0,
                explanation = "Use 'ser de' for origin and contract 'a + el' into 'al'."
            ),
            ErrorDetectiveChallenge(
                languageCode = "es-ES",
                level = "B1",
                brokenSentence = "Espero que tienes un buen viaje.",
                options = listOf(
                    "Espero que tienes buen viaje.",
                    "Espero que tengas un buen viaje.",
                    "Espero de tener un buen viaje."
                ),
                correctIndex = 1,
                explanation = "'Espero que' triggers the subjunctive form 'tengas'."
            )
        )
        languageCode.startsWith("fr") -> listOf(
            ErrorDetectiveChallenge(
                languageCode = "fr-FR",
                level = "A2",
                brokenSentence = "Hier, j'ai allé au marché.",
                options = listOf(
                    "Hier, je suis allé au marché.",
                    "Hier, j'ai été allé au marché.",
                    "Hier, je vais allé au marché."
                ),
                correctIndex = 0,
                explanation = "'Aller' uses 'être' as its auxiliary in passé composé."
            )
        )
        else -> listOf(
            ErrorDetectiveChallenge(
                languageCode = "en-GB",
                level = "A2",
                brokenSentence = "I have visited London last weekend.",
                options = listOf(
                    "I visited London last weekend.",
                    "I have visit London last weekend.",
                    "I was visit London last weekend."
                ),
                correctIndex = 0,
                explanation = "Finished time markers like 'last weekend' require Past Simple, not Present Perfect."
            ),
            ErrorDetectiveChallenge(
                languageCode = "en-GB",
                level = "B2",
                brokenSentence = "If I would have known, I called you sooner.",
                options = listOf(
                    "If I knew, I would have called you sooner.",
                    "If I had known, I would have called you sooner.",
                    "If I have known, I will called you sooner."
                ),
                correctIndex = 1,
                explanation = "The third conditional pairs 'If + had + past participle' with 'would have + past participle'."
            )
        )
    }
}
