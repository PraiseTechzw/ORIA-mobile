package com.example.domain.bible

data class CanonicalBookSpec(
    val order: Int,
    val usfmCode: String,
    val englishName: String,
    val abbreviation: String,
    val testament: String, // "OT" or "NT"
    val category: String,
    val expectedChapters: Int
)

data class TranslationManifest(
    val code: String,
    val name: String,
    val shortName: String,
    val language: String,
    val languageCode: String,
    val description: String,
    val publisher: String,
    val licenseName: String,
    val licenseUrl: String,
    val attributionText: String,
    val versionLabel: String,
    val sourceUrl: String,
    val sourceFormat: String,
    val assetPath: String,
    val downloadSizeBytes: Long,
    val isDefault: Boolean = false
)

object CanonicalBibleCatalog {
    val books: List<CanonicalBookSpec> = listOf(
        // Old Testament (39 books, 929 chapters)
        CanonicalBookSpec(1, "GEN", "Genesis", "Gen", "OT", "Pentateuch", 50),
        CanonicalBookSpec(2, "EXO", "Exodus", "Exod", "OT", "Pentateuch", 40),
        CanonicalBookSpec(3, "LEV", "Leviticus", "Lev", "OT", "Pentateuch", 27),
        CanonicalBookSpec(4, "NUM", "Numbers", "Num", "OT", "Pentateuch", 36),
        CanonicalBookSpec(5, "DEU", "Deuteronomy", "Deut", "OT", "Pentateuch", 34),
        CanonicalBookSpec(6, "JOS", "Joshua", "Josh", "OT", "Historical", 24),
        CanonicalBookSpec(7, "JDG", "Judges", "Judg", "OT", "Historical", 21),
        CanonicalBookSpec(8, "RUT", "Ruth", "Ruth", "OT", "Historical", 4),
        CanonicalBookSpec(9, "1SA", "1 Samuel", "1 Sam", "OT", "Historical", 31),
        CanonicalBookSpec(10, "2SA", "2 Samuel", "2 Sam", "OT", "Historical", 24),
        CanonicalBookSpec(11, "1KI", "1 Kings", "1 Kgs", "OT", "Historical", 22),
        CanonicalBookSpec(12, "2KI", "2 Kings", "2 Kgs", "OT", "Historical", 25),
        CanonicalBookSpec(13, "1CH", "1 Chronicles", "1 Chr", "OT", "Historical", 29),
        CanonicalBookSpec(14, "2CH", "2 Chronicles", "2 Chr", "OT", "Historical", 36),
        CanonicalBookSpec(15, "EZR", "Ezra", "Ezra", "OT", "Historical", 10),
        CanonicalBookSpec(16, "NEH", "Nehemiah", "Neh", "OT", "Historical", 13),
        CanonicalBookSpec(17, "EST", "Esther", "Esth", "OT", "Historical", 10),
        CanonicalBookSpec(18, "JOB", "Job", "Job", "OT", "Wisdom & Poetry", 42),
        CanonicalBookSpec(19, "PSA", "Psalms", "Ps", "OT", "Wisdom & Poetry", 150),
        CanonicalBookSpec(20, "PRO", "Proverbs", "Prov", "OT", "Wisdom & Poetry", 31),
        CanonicalBookSpec(21, "ECC", "Ecclesiastes", "Eccl", "OT", "Wisdom & Poetry", 12),
        CanonicalBookSpec(22, "SNG", "Song of Solomon", "Song", "OT", "Wisdom & Poetry", 8),
        CanonicalBookSpec(23, "ISA", "Isaiah", "Isa", "OT", "Major Prophets", 66),
        CanonicalBookSpec(24, "JER", "Jeremiah", "Jer", "OT", "Major Prophets", 52),
        CanonicalBookSpec(25, "LAM", "Lamentations", "Lam", "OT", "Major Prophets", 5),
        CanonicalBookSpec(26, "EZK", "Ezekiel", "Ezek", "OT", "Major Prophets", 48),
        CanonicalBookSpec(27, "DAN", "Daniel", "Dan", "OT", "Major Prophets", 12),
        CanonicalBookSpec(28, "HOS", "Hosea", "Hos", "OT", "Minor Prophets", 14),
        CanonicalBookSpec(29, "JOL", "Joel", "Joel", "OT", "Minor Prophets", 3),
        CanonicalBookSpec(30, "AMO", "Amos", "Amos", "OT", "Minor Prophets", 9),
        CanonicalBookSpec(31, "OBA", "Obadiah", "Obad", "OT", "Minor Prophets", 1),
        CanonicalBookSpec(32, "JON", "Jonah", "Jonah", "OT", "Minor Prophets", 4),
        CanonicalBookSpec(33, "MIC", "Micah", "Mic", "OT", "Minor Prophets", 7),
        CanonicalBookSpec(34, "NAM", "Nahum", "Nah", "OT", "Minor Prophets", 3),
        CanonicalBookSpec(35, "HAB", "Habakkuk", "Hab", "OT", "Minor Prophets", 3),
        CanonicalBookSpec(36, "ZEP", "Zephaniah", "Zeph", "OT", "Minor Prophets", 3),
        CanonicalBookSpec(37, "HAG", "Haggai", "Hag", "OT", "Minor Prophets", 2),
        CanonicalBookSpec(38, "ZEC", "Zechariah", "Zech", "OT", "Minor Prophets", 14),
        CanonicalBookSpec(39, "MAL", "Malachi", "Mal", "OT", "Minor Prophets", 4),
        // New Testament (27 books, 260 chapters)
        CanonicalBookSpec(40, "MAT", "Matthew", "Matt", "NT", "Gospels", 28),
        CanonicalBookSpec(41, "MRK", "Mark", "Mark", "NT", "Gospels", 16),
        CanonicalBookSpec(42, "LUK", "Luke", "Luke", "NT", "Gospels", 24),
        CanonicalBookSpec(43, "JHN", "John", "John", "NT", "Gospels", 21),
        CanonicalBookSpec(44, "ACT", "Acts", "Acts", "NT", "History", 28),
        CanonicalBookSpec(45, "ROM", "Romans", "Rom", "NT", "Pauline Epistles", 16),
        CanonicalBookSpec(46, "1CO", "1 Corinthians", "1 Cor", "NT", "Pauline Epistles", 16),
        CanonicalBookSpec(47, "2CO", "2 Corinthians", "2 Cor", "NT", "Pauline Epistles", 13),
        CanonicalBookSpec(48, "GAL", "Galatians", "Gal", "NT", "Pauline Epistles", 6),
        CanonicalBookSpec(49, "EPH", "Ephesians", "Eph", "NT", "Pauline Epistles", 6),
        CanonicalBookSpec(50, "PHP", "Philippians", "Phil", "NT", "Pauline Epistles", 4),
        CanonicalBookSpec(51, "COL", "Colossians", "Col", "NT", "Pauline Epistles", 4),
        CanonicalBookSpec(52, "1TH", "1 Thessalonians", "1 Thess", "NT", "Pauline Epistles", 5),
        CanonicalBookSpec(53, "2TH", "2 Thessalonians", "2 Thess", "NT", "Pauline Epistles", 3),
        CanonicalBookSpec(54, "1TI", "1 Timothy", "1 Tim", "NT", "Pauline Epistles", 6),
        CanonicalBookSpec(55, "2TI", "2 Timothy", "2 Tim", "NT", "Pauline Epistles", 4),
        CanonicalBookSpec(56, "TIT", "Titus", "Titus", "NT", "Pauline Epistles", 3),
        CanonicalBookSpec(57, "PHM", "Philemon", "Phlm", "NT", "Pauline Epistles", 1),
        CanonicalBookSpec(58, "HEB", "Hebrews", "Heb", "NT", "General Epistles", 13),
        CanonicalBookSpec(59, "JAS", "James", "Jas", "NT", "General Epistles", 5),
        CanonicalBookSpec(60, "1PE", "1 Peter", "1 Pet", "NT", "General Epistles", 5),
        CanonicalBookSpec(61, "2PE", "2 Peter", "2 Pet", "NT", "General Epistles", 3),
        CanonicalBookSpec(62, "1JN", "1 John", "1 John", "NT", "General Epistles", 5),
        CanonicalBookSpec(63, "2JN", "2 John", "2 John", "NT", "General Epistles", 1),
        CanonicalBookSpec(64, "3JN", "3 John", "3 John", "NT", "General Epistles", 1),
        CanonicalBookSpec(65, "JUD", "Jude", "Jude", "NT", "General Epistles", 1),
        CanonicalBookSpec(66, "REV", "Revelation", "Rev", "NT", "Prophecy", 22)
    )

    val byUsfmCode: Map<String, CanonicalBookSpec> = books.associateBy { it.usfmCode }
    val byEnglishName: Map<String, CanonicalBookSpec> = books.associateBy { it.englishName.lowercase() }

    const val EXPECTED_BOOK_COUNT = 66
    const val EXPECTED_OT_BOOKS = 39
    const val EXPECTED_NT_BOOKS = 27
    const val EXPECTED_TOTAL_CHAPTERS = 1189

    val translations: List<TranslationManifest> = listOf(
        TranslationManifest(
            code = "KJV",
            name = "King James Version (1769)",
            shortName = "KJV",
            language = "English",
            languageCode = "en",
            description = "The classic Authorized Version of the 66-book Protestant Bible in its standardized 1769 text.",
            publisher = "Crosswire Bible Society / eBible.org",
            licenseName = "Public Domain",
            licenseUrl = "https://ebible.org/details.php?id=eng-kjv2006",
            attributionText = "Public Domain outside the United Kingdom (courtesy of Crosswire Bible Society & eBible.org). Standardized 1769 text, protocanon only. In the UK, printing is governed by Crown Letters Patent.",
            versionLabel = "1769 · eBible 2026-11",
            sourceUrl = "https://ebible.org/Scriptures/eng-kjv2006_usfm.zip",
            sourceFormat = "USFM 3.0",
            assetPath = "bibles/KJV.zip",
            downloadSizeBytes = 1_347_778L,
            isDefault = true
        ),
        TranslationManifest(
            code = "ASV",
            name = "American Standard Version (1901)",
            shortName = "ASV",
            language = "English",
            languageCode = "en",
            description = "Celebrated scholarly English translation first published in 1901 for precise literal fidelity.",
            publisher = "eBible.org",
            licenseName = "Public Domain",
            licenseUrl = "https://ebible.org/details.php?id=eng-asv",
            attributionText = "Public Domain. The American Standard Version of the Holy Bible (1901), provided courtesy of eBible.org. Textual-critical verses omitted in the 1901 main text are marked honestly without substitution.",
            versionLabel = "1901 · eBible 2026-12",
            sourceUrl = "https://ebible.org/Scriptures/eng-asv_usfm.zip",
            sourceFormat = "USFM 3.0",
            assetPath = "bibles/ASV.zip",
            downloadSizeBytes = 1_342_890L
        ),
        TranslationManifest(
            code = "WEB",
            name = "World English Bible",
            shortName = "WEB",
            language = "English",
            languageCode = "en",
            description = "Clear, modern public-domain English translation using 'Yahweh' for God's covenant name in the OT.",
            publisher = "eBible.org",
            licenseName = "Public Domain",
            licenseUrl = "https://ebible.org/details.php?id=engwebp",
            attributionText = "Public Domain. 'World English Bible' is a trademark of eBible.org. Text is preserved unmodified from the authoritative 66-book Protestant edition.",
            versionLabel = "2026-12-07",
            sourceUrl = "https://ebible.org/Scriptures/engwebp_usfm.zip",
            sourceFormat = "USFM 3.0",
            assetPath = "bibles/WEB.zip",
            downloadSizeBytes = 1_334_992L
        ),
        TranslationManifest(
            code = "SNA",
            name = "Biblica® Open Shona Contemporary Bible™",
            shortName = "Shona",
            language = "chiShona",
            languageCode = "sn",
            description = "Bhaibheri Dzvene Rakasununguka MuChiShona Chanhasi 2017 — Contemporary Shona translation for Zimbabwe and Southern Africa.",
            publisher = "Biblica, Inc.",
            licenseName = "CC BY-SA 4.0",
            licenseUrl = "https://creativecommons.org/licenses/by-sa/4.0",
            attributionText = "Biblica® Bhaibheri Dzvene Rakasununguka MuChiShona Chanhasi™ / Biblica® Open Shona Contemporary Bible™. Copyright © 2005, 2018 by Biblica, Inc. Licensed under Creative Commons Attribution-ShareAlike 4.0 International (CC BY-SA 4.0). Any adaptations must be shared under CC BY-SA 4.0 with attribution to Biblica, Inc. \"Biblica\" is a registered trademark of Biblica, Inc., used with permission.",
            versionLabel = "2017 · sna2017eb",
            sourceUrl = "https://ebible.org/Scriptures/sna_usfm.zip",
            sourceFormat = "USFM 3.0",
            assetPath = "bibles/SNA.zip",
            downloadSizeBytes = 1_357_543L
        ),
        TranslationManifest(
            code = "NDE",
            name = "Biblica® Open Ndebele Contemporary Bible™",
            shortName = "Ndebele",
            language = "isiNdebele",
            languageCode = "nd",
            description = "IBhayibhili Elingcwele LesiNdebele Elifinyelelekayo™ — Contemporary Zimbabwean isiNdebele translation.",
            publisher = "Biblica, Inc.",
            licenseName = "CC BY-SA 4.0",
            licenseUrl = "https://creativecommons.org/licenses/by-sa/4.0",
            attributionText = "Biblica® IBhayibhili Elingcwele LesiNdebele Elifinyelelekayo™ / Biblica® Open Ndebele Contemporary Bible™. Copyright © 2003, 2006, 2022 by Biblica, Inc. Licensed under Creative Commons Attribution-ShareAlike 4.0 International (CC BY-SA 4.0). Any adaptations must be shared under CC BY-SA 4.0 with attribution to Biblica, Inc. \"Biblica\" is a registered trademark of Biblica, Inc., used with permission.",
            versionLabel = "2022 · nde2022eb",
            sourceUrl = "https://ebible.org/Scriptures/nde_usfm.zip",
            sourceFormat = "USFM 3.0",
            assetPath = "bibles/NDE.zip",
            downloadSizeBytes = 1_422_610L
        )
    )
}
