package com.example.domain.reference

enum class LexiconLanguage(val label: String) {
    HEBREW("Hebrew (OT)"),
    GREEK("Greek (NT)")
}

data class StrongsLexiconEntry(
    val strongsNumber: String,
    val language: LexiconLanguage,
    val originalScript: String,
    val transliteration: String,
    val pronunciation: String,
    val partOfSpeech: String,
    val gloss: String,
    val definition: String,
    val theologicalNote: String,
    val citations: List<RefCitation>
)

/**
 * Curated offline Strong's Concordance lexicon (public-domain numbering and lexical roots)
 * covering core Hebrew (Old Testament) and Greek (New Testament) theological vocabulary.
 */
object StrongsLexiconData {
    val entries: List<StrongsLexiconEntry> = listOf(
        // HEBREW (OT)
        StrongsLexiconEntry(
            strongsNumber = "H430",
            language = LexiconLanguage.HEBREW,
            originalScript = "אֱלֹהִים",
            transliteration = "Elohim",
            pronunciation = "el-o-heem'",
            partOfSpeech = "Noun (masculine plural)",
            gloss = "God, Supreme Creator",
            definition = "Plural of majesty used for the one true God of Israel, emphasizing supreme power, transcendence, and creative authority.",
            theologicalNote = "In Genesis 1:1, Elohim is paired with a singular verb (bara, created), reflecting singular unity and fullness of majesty.",
            citations = listOf(RefCitation("Genesis 1:1", "GEN", 1, 1), RefCitation("Psalm 46:1", "PSA", 46, 1), RefCitation("Deuteronomy 6:4", "DEU", 6, 4))
        ),
        StrongsLexiconEntry(
            strongsNumber = "H3068",
            language = LexiconLanguage.HEBREW,
            originalScript = "יהוה",
            transliteration = "YHWH (Yahweh)",
            pronunciation = "yeh-ho-vaw'",
            partOfSpeech = "Proper Noun (Tetragrammaton)",
            gloss = "The LORD, the Self-Existent One",
            definition = "The covenant name of God revealed to Moses at the burning bush, connected with the verb 'to be' (I AM WHO I AM). Traditionally rendered 'LORD' in small caps in English Bibles.",
            theologicalNote = "Expresses God's faithful, eternal presence with His covenant people across generations.",
            citations = listOf(RefCitation("Exodus 3:14", "EXO", 3, 14), RefCitation("Psalm 23:1", "PSA", 23, 1), RefCitation("Isaiah 42:8", "ISA", 42, 8))
        ),
        StrongsLexiconEntry(
            strongsNumber = "H2617",
            language = LexiconLanguage.HEBREW,
            originalScript = "חֶסֶד",
            transliteration = "chesed",
            pronunciation = "kheh'-sed",
            partOfSpeech = "Noun (masculine)",
            gloss = "Steadfast love, covenant mercy",
            definition = "Loyal, enduring lovingkindness rooted in covenant commitment. No single English word captures it fully; translations use 'mercy,' 'steadfast love,' or 'unfailing kindness.'",
            theologicalNote = "Describes God's faithful devotion that persists even when people stumble.",
            citations = listOf(RefCitation("Lamentations 3:22", "LAM", 3, 22), RefCitation("Psalm 136:1", "PSA", 136, 1), RefCitation("Micah 6:8", "MIC", 6, 8))
        ),
        StrongsLexiconEntry(
            strongsNumber = "H7965",
            language = LexiconLanguage.HEBREW,
            originalScript = "שָׁלוֹם",
            transliteration = "shalom",
            pronunciation = "shaw-lome'",
            partOfSpeech = "Noun (masculine)",
            gloss = "Peace, wholeness, flourishing",
            definition = "Far deeper than the absence of conflict; signifies completeness, harmony with God, well-being, justice, and restoration of right order.",
            theologicalNote = "Used both as a greeting and as a prophetic promise of Messianic wholeness.",
            citations = listOf(RefCitation("Numbers 6:26", "NUM", 6, 26), RefCitation("Isaiah 26:3", "ISA", 26, 3), RefCitation("Isaiah 9:6", "ISA", 9, 6))
        ),
        StrongsLexiconEntry(
            strongsNumber = "H530",
            language = LexiconLanguage.HEBREW,
            originalScript = "אֱמוּנָה",
            transliteration = "emunah",
            pronunciation = "em-oo-naw'",
            partOfSpeech = "Noun (feminine)",
            gloss = "Faithfulness, steadfastness, trust",
            definition = "Derived from the root aman (to support, confirm, be reliable). Emphasizes steady loyalty and dependable trustworthiness over mere intellectual assent.",
            theologicalNote = "Habakkuk 2:4 uses emunah in the promise quoted three times in the New Testament: 'the righteous shall live by faith.'",
            citations = listOf(RefCitation("Habakkuk 2:4", "HAB", 2, 4), RefCitation("Lamentations 3:23", "LAM", 3, 23), RefCitation("Psalm 33:4", "PSA", 33, 4))
        ),
        StrongsLexiconEntry(
            strongsNumber = "H160",
            language = LexiconLanguage.HEBREW,
            originalScript = "אַהֲבָה",
            transliteration = "ahavah",
            pronunciation = "ah-hab-aw'",
            partOfSpeech = "Noun (feminine)",
            gloss = "Love, affection, devotion",
            definition = "Deep personal love expressed in covenant loyalty, choice, and action—from God toward humanity and between people.",
            theologicalNote = "In Song of Songs and Hosea, ahavah depicts passionate fidelity and redeeming mercy.",
            citations = listOf(RefCitation("Jeremiah 31:3", "JER", 31, 3), RefCitation("Deuteronomy 6:5", "DEU", 6, 5), RefCitation("Proverbs 10:12", "PRO", 10, 12))
        ),
        StrongsLexiconEntry(
            strongsNumber = "H3820",
            language = LexiconLanguage.HEBREW,
            originalScript = "לֵב",
            transliteration = "lev",
            pronunciation = "labe",
            partOfSpeech = "Noun (masculine)",
            gloss = "Heart, mind, inner will",
            definition = "In Hebrew thought, the center of the whole person—encompassing intellect, memory, desire, conscience, and moral decision.",
            theologicalNote = "Calls to 'trust with all your heart' invite whole-person allegiance, not emotion alone.",
            citations = listOf(RefCitation("Proverbs 3:5", "PRO", 3, 5), RefCitation("Proverbs 4:23", "PRO", 4, 23), RefCitation("Psalm 51:10", "PSA", 51, 10))
        ),
        StrongsLexiconEntry(
            strongsNumber = "H7307",
            language = LexiconLanguage.HEBREW,
            originalScript = "רוּחַ",
            transliteration = "ruach",
            pronunciation = "roo'-akh",
            partOfSpeech = "Noun (feminine/masculine)",
            gloss = "Spirit, breath, wind",
            definition = "Life-giving breath, moving wind, or the Spirit of God empowering creation, prophecy, and spiritual renewal.",
            theologicalNote = "Directly parallels Greek pneuma (G4151) in both Genesis 1:2 and Ezekiel's vision of dry bones.",
            citations = listOf(RefCitation("Genesis 1:2", "GEN", 1, 2), RefCitation("Ezekiel 37:9", "EZK", 37, 9), RefCitation("Psalm 51:11", "PSA", 51, 11))
        ),
        StrongsLexiconEntry(
            strongsNumber = "H8451",
            language = LexiconLanguage.HEBREW,
            originalScript = "תּוֹרָה",
            transliteration = "torah",
            pronunciation = "to-raw'",
            partOfSpeech = "Noun (feminine)",
            gloss = "Instruction, teaching, law",
            definition = "From the root yarah (to point out, guide, teach). Denotes God's loving guidance and covenant direction rather than cold legalism alone.",
            theologicalNote = "Psalm 1 and Psalm 119 celebrate Torah as wisdom and delight.",
            citations = listOf(RefCitation("Psalm 1:2", "PSA", 1, 2), RefCitation("Psalm 119:97", "PSA", 119, 97), RefCitation("Isaiah 2:3", "ISA", 2, 3))
        ),
        StrongsLexiconEntry(
            strongsNumber = "H1285",
            language = LexiconLanguage.HEBREW,
            originalScript = "בְּרִית",
            transliteration = "berit",
            pronunciation = "ber-eeth'",
            partOfSpeech = "Noun (feminine)",
            gloss = "Covenant, solemn agreement",
            definition = "A binding relational pledge initiated by God with Noah, Abraham, Moses, David, and promised anew through the prophets.",
            theologicalNote = "Forms the structural backbone connecting the Old and New Testaments.",
            citations = listOf(RefCitation("Genesis 17:7", "GEN", 17, 7), RefCitation("Jeremiah 31:31", "JER", 31, 31), RefCitation("Exodus 19:5", "EXO", 19, 5))
        ),
        StrongsLexiconEntry(
            strongsNumber = "H3519",
            language = LexiconLanguage.HEBREW,
            originalScript = "כָּבוֹד",
            transliteration = "kavod",
            pronunciation = "kaw-bode'",
            partOfSpeech = "Noun (masculine)",
            gloss = "Glory, weight, honor",
            definition = "Literally 'heaviness' or substance; signifies God's weighty presence, radiant majesty, and unmatched splendor.",
            theologicalNote = "Conveys that God's glory is real, tangible worth—not fragile reputation.",
            citations = listOf(RefCitation("Psalm 19:1", "PSA", 19, 1), RefCitation("Isaiah 6:3", "ISA", 6, 3), RefCitation("Exodus 40:34", "EXO", 40, 34))
        ),
        StrongsLexiconEntry(
            strongsNumber = "H3444",
            language = LexiconLanguage.HEBREW,
            originalScript = "יְשׁוּעָה",
            transliteration = "yeshuah",
            pronunciation = "yesh-oo'-aw",
            partOfSpeech = "Noun (feminine)",
            gloss = "Salvation, deliverance, rescue",
            definition = "Rescue from distress, oppression, or sin into safety and spacious freedom. Shares the same Hebrew root as the names Joshua and Jesus.",
            theologicalNote = "Frequently appears in the Psalms and Isaiah as confident praise for God's rescuing hand.",
            citations = listOf(RefCitation("Exodus 15:2", "EXO", 15, 2), RefCitation("Isaiah 12:2", "ISA", 12, 2), RefCitation("Psalm 27:1", "PSA", 27, 1))
        ),

        // GREEK (NT)
        StrongsLexiconEntry(
            strongsNumber = "G26",
            language = LexiconLanguage.GREEK,
            originalScript = "ἀγάπη",
            transliteration = "agape",
            pronunciation = "ag-ah'-pay",
            partOfSpeech = "Noun (feminine)",
            gloss = "Self-giving, unconditional love",
            definition = "Deliberate, sacrificial love seeking the true good of another regardless of merit or return. Elevated in the New Testament to define God's very character.",
            theologicalNote = "Expressed supremely in the cross (Romans 5:8) and celebrated in 1 Corinthians 13.",
            citations = listOf(RefCitation("John 3:16", "JHN", 3, 16), RefCitation("1 Corinthians 13:4", "1CO", 13, 4), RefCitation("1 John 4:8", "1JN", 4, 8))
        ),
        StrongsLexiconEntry(
            strongsNumber = "G3056",
            language = LexiconLanguage.GREEK,
            originalScript = "λόγος",
            transliteration = "logos",
            pronunciation = "log'-os",
            partOfSpeech = "Noun (masculine)",
            gloss = "Word, reason, divine message",
            definition = "Spoken expression, meaningful thought, or message. John applies it personally to Christ as the eternal self-expression of God made flesh.",
            theologicalNote = "Bridges Jewish 'Word of the LORD' theology and Greek philosophical vocabulary.",
            citations = listOf(RefCitation("John 1:1", "JHN", 1, 1), RefCitation("John 1:14", "JHN", 1, 14), RefCitation("Hebrews 4:12", "HEB", 4, 12))
        ),
        StrongsLexiconEntry(
            strongsNumber = "G4102",
            language = LexiconLanguage.GREEK,
            originalScript = "πίστις",
            transliteration = "pistis",
            pronunciation = "pis'-tis",
            partOfSpeech = "Noun (feminine)",
            gloss = "Faith, trust, allegiance",
            definition = "Relational confidence, reliance, and faithful obedience toward God in Christ. Used for both human trust and God's own faithfulness.",
            theologicalNote = "Connects directly to Hebrew emunah (H530) in the Septuagint translation.",
            citations = listOf(RefCitation("Hebrews 11:1", "HEB", 11, 1), RefCitation("Ephesians 2:8", "EPH", 2, 8), RefCitation("Romans 1:17", "ROM", 1, 17))
        ),
        StrongsLexiconEntry(
            strongsNumber = "G5485",
            language = LexiconLanguage.GREEK,
            originalScript = "χάρις",
            transliteration = "charis",
            pronunciation = "khar'-ece",
            partOfSpeech = "Noun (feminine)",
            gloss = "Grace, unmerited favor",
            definition = "Free, generous kindness given without obligation or earning. Also carries the nuance of spiritual empowerment for faithful living.",
            theologicalNote = "A hallmark greeting across nearly all New Testament epistles alongside eirene (peace).",
            citations = listOf(RefCitation("Ephesians 2:8", "EPH", 2, 8), RefCitation("2 Corinthians 12:9", "2CO", 12, 9), RefCitation("John 1:16", "JHN", 1, 16))
        ),
        StrongsLexiconEntry(
            strongsNumber = "G1515",
            language = LexiconLanguage.GREEK,
            originalScript = "εἰρήνη",
            transliteration = "eirene",
            pronunciation = "i-ray'-nay",
            partOfSpeech = "Noun (feminine)",
            gloss = "Peace, reconciliation, rest",
            definition = "Harmony and reconciliation with God and others, absorbing the rich wholeness of Hebrew shalom (H7965).",
            theologicalNote = "Jesus distinguishes His enduring peace from temporary worldly calm (John 14:27).",
            citations = listOf(RefCitation("John 14:27", "JHN", 14, 27), RefCitation("Philippians 4:7", "PHP", 4, 7), RefCitation("Romans 5:1", "ROM", 5, 1))
        ),
        StrongsLexiconEntry(
            strongsNumber = "G3341",
            language = LexiconLanguage.GREEK,
            originalScript = "μετάνοια",
            transliteration = "metanoia",
            pronunciation = "met-an'-oy-ah",
            partOfSpeech = "Noun (feminine)",
            gloss = "Repentance, renewal of mind",
            definition = "A decisive change of mind, direction, and heart—turning away from destructive paths toward God's kingdom.",
            theologicalNote = "Emphasizes genuine transformation of orientation rather than temporary regret.",
            citations = listOf(RefCitation("Mark 1:15", "MRK", 1, 15), RefCitation("Acts 3:19", "ACT", 3, 19), RefCitation("2 Corinthians 7:10", "2CO", 7, 10))
        ),
        StrongsLexiconEntry(
            strongsNumber = "G1680",
            language = LexiconLanguage.GREEK,
            originalScript = "ἐλπίς",
            transliteration = "elpis",
            pronunciation = "el-pece'",
            partOfSpeech = "Noun (feminine)",
            gloss = "Hope, confident expectation",
            definition = "Not wishful guessing, but joyful, grounded certainty anchored in God's faithful promises.",
            theologicalNote = "Described as 'an anchor for the soul, firm and secure' in Hebrews 6:19.",
            citations = listOf(RefCitation("Romans 15:13", "ROM", 15, 13), RefCitation("Hebrews 6:19", "HEB", 6, 19), RefCitation("1 Peter 1:3", "1PE", 1, 3))
        ),
        StrongsLexiconEntry(
            strongsNumber = "G4151",
            language = LexiconLanguage.GREEK,
            originalScript = "πνεῦμα",
            transliteration = "pneuma",
            pronunciation = "pnyoo'-mah",
            partOfSpeech = "Noun (neuter)",
            gloss = "Spirit, breath, wind",
            definition = "Counterpart to Hebrew ruach (H7307); refers to the Holy Spirit, the human spirit, or wind/breath.",
            theologicalNote = "John 3:8 plays intentionally on the dual sense of wind and Spirit.",
            citations = listOf(RefCitation("John 3:8", "JHN", 3, 8), RefCitation("Galatians 5:22", "GAL", 5, 22), RefCitation("Romans 8:16", "ROM", 8, 16))
        ),
        StrongsLexiconEntry(
            strongsNumber = "G1343",
            language = LexiconLanguage.GREEK,
            originalScript = "δικαιοσύνη",
            transliteration = "dikaiosyne",
            pronunciation = "dik-ah-yos-oo'-nay",
            partOfSpeech = "Noun (feminine)",
            gloss = "Righteousness, justice, right-standing",
            definition = "Moral integrity, covenant faithfulness, and God's gift of restored right relationship.",
            theologicalNote = "Spans both God's saving justice and ethical living among neighbors.",
            citations = listOf(RefCitation("Matthew 5:6", "MAT", 5, 6), RefCitation("Romans 3:22", "ROM", 3, 22), RefCitation("Matthew 6:33", "MAT", 6, 33))
        ),
        StrongsLexiconEntry(
            strongsNumber = "G4991",
            language = LexiconLanguage.GREEK,
            originalScript = "σωτηρία",
            transliteration = "soteria",
            pronunciation = "so-tay-ree'-ah",
            partOfSpeech = "Noun (feminine)",
            gloss = "Salvation, rescue, restoration",
            definition = "Deliverance from sin and death into eternal life, healing, and wholeness through Christ.",
            theologicalNote = "Used in past, present, and future senses across the New Testament.",
            citations = listOf(RefCitation("Acts 4:12", "ACT", 4, 12), RefCitation("Romans 1:16", "ROM", 1, 16), RefCitation("Luke 19:9", "LUK", 19, 9))
        ),
        StrongsLexiconEntry(
            strongsNumber = "G2222",
            language = LexiconLanguage.GREEK,
            originalScript = "ζωή",
            transliteration = "zoe",
            pronunciation = "dzo-ay'",
            partOfSpeech = "Noun (feminine)",
            gloss = "Life, abundant eternal vitality",
            definition = "In contrast to bios (physical existence), zoe denotes vibrant, God-given life in its fullest qualitative and eternal sense.",
            theologicalNote = "John's Gospel emphasizes zoe as knowing the Father and the Son now and forever.",
            citations = listOf(RefCitation("John 10:10", "JHN", 10, 10), RefCitation("John 14:6", "JHN", 14, 6), RefCitation("1 John 5:12", "1JN", 5, 12))
        ),
        StrongsLexiconEntry(
            strongsNumber = "G1411",
            language = LexiconLanguage.GREEK,
            originalScript = "δύναμις",
            transliteration = "dynamis",
            pronunciation = "doo'-nam-is",
            partOfSpeech = "Noun (feminine)",
            gloss = "Power, strength, mighty work",
            definition = "Inherent ability, enabling strength, or miracle. Used of the Spirit's empowerment and the Gospel's transforming power.",
            theologicalNote = "Highlighted in Acts 1:8 as enabling witness rather than worldly domination.",
            citations = listOf(RefCitation("Acts 1:8", "ACT", 1, 8), RefCitation("2 Timothy 1:7", "2TI", 1, 7), RefCitation("Ephesians 3:20", "EPH", 3, 20))
        ),
        StrongsLexiconEntry(
            strongsNumber = "G4678",
            language = LexiconLanguage.GREEK,
            originalScript = "σοφία",
            transliteration = "sophia",
            pronunciation = "sof-ee'-ah",
            partOfSpeech = "Noun (feminine)",
            gloss = "Wisdom, spiritual insight",
            definition = "Practical, reverent skill for living rightly in alignment with God's truth—not merely abstract knowledge.",
            theologicalNote = "James describes wisdom from above as pure, peace-loving, gentle, and full of mercy.",
            citations = listOf(RefCitation("James 1:5", "JAS", 1, 5), RefCitation("James 3:17", "JAS", 3, 17), RefCitation("1 Corinthians 1:24", "1CO", 1, 24))
        ),
        StrongsLexiconEntry(
            strongsNumber = "G2842",
            language = LexiconLanguage.GREEK,
            originalScript = "κοινωνία",
            transliteration = "koinonia",
            pronunciation = "koy-nohn-ee'-ah",
            partOfSpeech = "Noun (feminine)",
            gloss = "Fellowship, partnership, shared life",
            definition = "Active participation, generous sharing, and deep community among believers and with God.",
            theologicalNote = "Captures both spiritual communion and practical mutual generosity (Acts 2:42).",
            citations = listOf(RefCitation("Acts 2:42", "ACT", 2, 42), RefCitation("1 John 1:3", "1JN", 1, 3), RefCitation("Philippians 2:1", "PHP", 2, 1))
        )
    )

    fun search(query: String, language: LexiconLanguage? = null): List<StrongsLexiconEntry> {
        val q = query.trim().lowercase()
        return entries.filter { entry ->
            val langOk = language == null || entry.language == language
            val textOk = q.isEmpty() ||
                entry.strongsNumber.lowercase().contains(q) ||
                entry.transliteration.lowercase().contains(q) ||
                entry.originalScript.contains(q) ||
                entry.gloss.lowercase().contains(q) ||
                entry.definition.lowercase().contains(q)
            langOk && textOk
        }
    }
}
