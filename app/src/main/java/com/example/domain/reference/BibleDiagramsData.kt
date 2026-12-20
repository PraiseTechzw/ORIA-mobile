package com.example.domain.reference

/**
 * Offline curated datasets powering ORIA's Advanced Bible Visualizations (Diagrams) under World Explorer:
 * 1. Canonical 66-book division structure (39 OT + 27 NT)
 * 2. Cross-reference promise-to-fulfillment ribbon arcs
 * 3. Dual-track Old Testament Kingdoms swimlane (United → Israel vs. Judah)
 * 4. Redemptive Covenant progression flow
 * 5. Tabernacle / Temple architectural floorplan stations
 * 6. New Testament writings chronology (c. 48–96 CE)
 */

data class CanonDivisionEntry(
    val id: String,
    val testament: String,
    val name: String,
    val bookCount: Int,
    val rangeLabel: String,
    val summary: String,
    val sampleCitation: RefCitation
)

data class CrossRefArcEntry(
    val id: String,
    val fromBookIndex: Int, // 0..65
    val toBookIndex: Int,   // 0..65
    val fromLabel: String,
    val toLabel: String,
    val theme: String,
    val explanation: String,
    val fromCitation: RefCitation,
    val toCitation: RefCitation
)

data class KingdomSpan(
    val id: String,
    val track: String, // "United", "Israel", "Judah"
    val label: String,
    val startYearBce: Int, // descending toward 0 (e.g. 1050 → 586)
    val endYearBce: Int,
    val note: String,
    val citation: RefCitation
)

data class CovenantNode(
    val id: String,
    val order: Int,
    val title: String,
    val figure: String,
    val approxEra: String,
    val sign: String,
    val promise: String,
    val citation: RefCitation
)

data class SanctuaryStation(
    val id: String,
    val zone: String, // "Outer Court", "Holy Place", "Most Holy Place"
    val name: String,
    val xFraction: Float,
    val yFraction: Float,
    val symbolism: String,
    val citation: RefCitation
)

data class NtWritingPoint(
    val id: String,
    val title: String,
    val group: String, // "Pauline", "Gospels & Acts", "General", "Apocalyptic"
    val yearCeStart: Int,
    val yearCeEnd: Int,
    val isDisputed: Boolean,
    val note: String,
    val citation: RefCitation
)

object BibleDiagramsData {

    val canonDivisions: List<CanonDivisionEntry> = listOf(
        CanonDivisionEntry(
            "ot_law", "OT", "Law (Torah)", 5, "Genesis – Deuteronomy",
            "Creation, patriarchal promises, the Exodus, and covenant instruction at Sinai.",
            RefCitation("GEN 1:1", "GEN", 1, 1)
        ),
        CanonDivisionEntry(
            "ot_history", "OT", "History", 12, "Joshua – Esther",
            "Settlement, judges, monarchy, division, exile, and return to Jerusalem.",
            RefCitation("JOS 1:8", "JOS", 1, 8)
        ),
        CanonDivisionEntry(
            "ot_poetry", "OT", "Poetry & Wisdom", 5, "Job – Song of Solomon",
            "Songs of worship, lament, practical wisdom, and reflections on suffering and love.",
            RefCitation("PSA 23:1", "PSA", 23, 1)
        ),
        CanonDivisionEntry(
            "ot_major", "OT", "Major Prophets", 5, "Isaiah – Daniel",
            "Sustained prophetic calls to covenant faithfulness, justice, exile warning, and future hope.",
            RefCitation("ISA 40:1", "ISA", 40, 1)
        ),
        CanonDivisionEntry(
            "ot_minor", "OT", "Minor Prophets", 12, "Hosea – Malachi",
            "Twelve shorter prophetic scrolls addressing Assyria, Babylon, restoration, and the Day of the Lord.",
            RefCitation("MIC 6:8", "MIC", 6, 8)
        ),
        CanonDivisionEntry(
            "nt_gospels", "NT", "Gospels", 4, "Matthew – John",
            "Four portraits of the life, teaching, death, and resurrection of Jesus.",
            RefCitation("JHN 1:1", "JHN", 1, 1)
        ),
        CanonDivisionEntry(
            "nt_acts", "NT", "Acts", 1, "Acts of the Apostles",
            "Pentecost and the expansion of the early church from Jerusalem to Rome.",
            RefCitation("ACT 1:8", "ACT", 1, 8)
        ),
        CanonDivisionEntry(
            "nt_paul", "NT", "Pauline Letters", 13, "Romans – Philemon",
            "Pastoral and theological letters written to churches and coworkers across the Mediterranean.",
            RefCitation("ROM 8:1", "ROM", 8, 1)
        ),
        CanonDivisionEntry(
            "nt_general", "NT", "General Letters", 8, "Hebrews – Jude",
            "Encouragement, endurance, and ethical wisdom addressed to wider Christian communities.",
            RefCitation("JAS 1:2", "JAS", 1, 2)
        ),
        CanonDivisionEntry(
            "nt_rev", "NT", "Prophecy", 1, "Revelation",
            "Apocalyptic vision of Christ's victory, perseverance under empire, and new creation.",
            RefCitation("REV 21:1", "REV", 21, 1)
        )
    )

    val crossRefArcs: List<CrossRefArcEntry> = listOf(
        CrossRefArcEntry(
            "arc_1", 0, 65, "Gen 3:15", "Rev 12:9", "Seed & Victory",
            "The opening promise of victory over the serpent echoes in Revelation's climactic vision.",
            RefCitation("GEN 3:15", "GEN", 3, 15), RefCitation("REV 12:9", "REV", 12, 9)
        ),
        CrossRefArcEntry(
            "arc_2", 0, 42, "Gen 1:1", "John 1:1", "New Creation",
            "John deliberately opens with 'In the beginning' to portray Christ as the living Word of creation.",
            RefCitation("GEN 1:1", "GEN", 1, 1), RefCitation("JHN 1:1", "JHN", 1, 1)
        ),
        CrossRefArcEntry(
            "arc_3", 0, 47, "Gen 15:6", "Gal 3:6", "Faith & Promise",
            "Paul cites Abraham's trust in God's promise as the root of faith across the nations.",
            RefCitation("GEN 15:6", "GEN", 15, 6), RefCitation("GAL 3:6", "GAL", 3, 6)
        ),
        CrossRefArcEntry(
            "arc_4", 1, 45, "Exod 12:13", "1 Cor 5:7", "Passover",
            "The Passover deliverance in Egypt shapes the NT understanding of redemption in Christ.",
            RefCitation("EXO 12:13", "EXO", 12, 13), RefCitation("1CO 5:7", "1CO", 5, 7)
        ),
        CrossRefArcEntry(
            "arc_5", 1, 57, "Exod 25:40", "Heb 8:5", "Sanctuary Pattern",
            "Hebrews reflects on the earthly tabernacle as a shadow of the heavenly sanctuary.",
            RefCitation("EXO 25:40", "EXO", 25, 40), RefCitation("HEB 8:5", "HEB", 8, 5)
        ),
        CrossRefArcEntry(
            "arc_6", 9, 41, "2 Sam 7:12", "Luke 1:32", "Davidic Kingdom",
            "The enduring throne promised to David frames Luke's announcement of Jesus' birth.",
            RefCitation("2SA 7:12", "2SA", 7, 12), RefCitation("LUK 1:32", "LUK", 1, 32)
        ),
        CrossRefArcEntry(
            "arc_7", 18, 40, "Ps 22:1", "Mark 15:34", "Lament & Cross",
            "Jesus prays the opening line of Psalm 22 from the cross, uniting suffering and trust.",
            RefCitation("PSA 22:1", "PSA", 22, 1), RefCitation("MRK 15:34", "MRK", 15, 34)
        ),
        CrossRefArcEntry(
            "arc_8", 18, 43, "Ps 110:1", "Acts 2:34", "Royal Exaltation",
            "One of the most frequently quoted OT verses in the NT, pointing to the risen Messiah.",
            RefCitation("PSA 110:1", "PSA", 110, 1), RefCitation("ACT 2:34", "ACT", 2, 34)
        ),
        CrossRefArcEntry(
            "arc_9", 22, 39, "Isa 7:14", "Matt 1:23", "Immanuel",
            "Matthew links Isaiah's sign of 'God with us' directly to the birth of Jesus.",
            RefCitation("ISA 7:14", "ISA", 7, 14), RefCitation("MAT 1:23", "MAT", 1, 23)
        ),
        CrossRefArcEntry(
            "arc_10", 22, 43, "Isa 53:7", "Acts 8:32", "Suffering Servant",
            "Philip explains Isaiah's servant poem to the Ethiopian official on the road to Gaza.",
            RefCitation("ISA 53:7", "ISA", 53, 7), RefCitation("ACT 8:32", "ACT", 8, 32)
        ),
        CrossRefArcEntry(
            "arc_11", 23, 57, "Jer 31:31", "Heb 8:8", "New Covenant",
            "Jeremiah's promise of a covenant written on the heart anchors the epistle to the Hebrews.",
            RefCitation("JER 31:31", "JER", 31, 31), RefCitation("HEB 8:8", "HEB", 8, 8)
        ),
        CrossRefArcEntry(
            "arc_12", 25, 42, "Ezek 36:26", "John 3:5", "Spirit & Rebirth",
            "Ezekiel's promise of water and a new heart illuminates Jesus' conversation with Nicodemus.",
            RefCitation("EZK 36:26", "EZK", 36, 26), RefCitation("JHN 3:5", "JHN", 3, 5)
        ),
        CrossRefArcEntry(
            "arc_13", 28, 43, "Joel 2:28", "Acts 2:17", "Outpouring of Spirit",
            "Peter declares Joel's promise fulfilled at Pentecost as the Spirit empowers the church.",
            RefCitation("JOL 2:28", "JOL", 2, 28), RefCitation("ACT 2:17", "ACT", 2, 17)
        ),
        CrossRefArcEntry(
            "arc_14", 32, 39, "Mic 5:2", "Matt 2:6", "Bethlehem",
            "Micah's prophecy names humble Bethlehem as the birthplace of Israel's ruler.",
            RefCitation("MIC 5:2", "MIC", 5, 2), RefCitation("MAT 2:6", "MAT", 2, 6)
        ),
        CrossRefArcEntry(
            "arc_15", 37, 44, "Zech 9:9", "Matt 21:5", "Humble King",
            "A peaceful king riding a colt frames Jesus' triumphal entry into Jerusalem.",
            RefCitation("ZEC 9:9", "ZEC", 9, 9), RefCitation("MAT 21:5", "MAT", 21, 5)
        ),
        CrossRefArcEntry(
            "arc_16", 0, 65, "Gen 2:9", "Rev 22:2", "Tree of Life",
            "The Bible closes where it began: humanity restored to the tree of life in God's presence.",
            RefCitation("GEN 2:9", "GEN", 2, 9), RefCitation("REV 22:2", "REV", 22, 2)
        )
    )

    val kingdomSpans: List<KingdomSpan> = listOf(
        KingdomSpan("k_saul", "United", "Saul", 1050, 1010, "First king of Israel; anointing & early tribal unity.", RefCitation("1SA 10:1", "1SA", 10, 1)),
        KingdomSpan("k_david", "United", "David", 1010, 970, "Jerusalem capital & Davidic covenant promise.", RefCitation("2SA 5:4", "2SA", 5, 4)),
        KingdomSpan("k_solomon", "United", "Solomon", 970, 930, "First Temple built; wisdom literature peaks.", RefCitation("1KI 6:1", "1KI", 6, 1)),
        KingdomSpan("k_isr_early", "Israel", "Jeroboam I – Omri", 930, 874, "Northern tribes separate; Bethel & Dan shrines; Samaria founded.", RefCitation("1KI 12:20", "1KI", 12, 20)),
        KingdomSpan("k_isr_ahab", "Israel", "Ahab & Jehu", 874, 814, "Elijah & Elisha confront Baal worship at Carmel.", RefCitation("1KI 18:21", "1KI", 18, 21)),
        KingdomSpan("k_isr_late", "Israel", "Jeroboam II – Hoshea", 793, 722, "Amos & Hosea warn of injustice; falls to Assyria (722 BCE).", RefCitation("2KI 17:6", "2KI", 17, 6)),
        KingdomSpan("k_jud_early", "Judah", "Rehoboam – Jehoshaphat", 930, 848, "Southern kingdom holds Jerusalem & Davidic line.", RefCitation("1KI 14:21", "1KI", 14, 21)),
        KingdomSpan("k_jud_mid", "Judah", "Joash – Ahaz", 835, 715, "Temple repair; Isaiah & Micah minister during Assyrian crisis.", RefCitation("2KI 12:4", "2KI", 12, 4)),
        KingdomSpan("k_jud_hez", "Judah", "Hezekiah – Manasseh", 715, 642, "Jerusalem spared in 701 BCE; long idolatrous reign follows.", RefCitation("2KI 19:35", "2KI", 19, 35)),
        KingdomSpan("k_jud_jos", "Judah", "Josiah – Zedekiah", 640, 586, "Book of the Law rediscovered; Jeremiah warns; Babylon destroys Temple (586 BCE).", RefCitation("2KI 22:8", "2KI", 22, 8))
    )

    val covenants: List<CovenantNode> = listOf(
        CovenantNode("cov_1", 1, "Creation", "Adam & Eve", "Primeval", "Sabbath", "Reflect God's image and steward creation.", RefCitation("GEN 1:27", "GEN", 1, 27)),
        CovenantNode("cov_2", 2, "Noahic", "Noah", "Primeval", "Rainbow", "Preservation of earth and living creatures.", RefCitation("GEN 9:13", "GEN", 9, 13)),
        CovenantNode("cov_3", 3, "Abrahamic", "Abraham", "c. 2000–1800 BCE*", "Circumcision", "Land, descendants, and blessing to all nations.", RefCitation("GEN 12:2", "GEN", 12, 2)),
        CovenantNode("cov_4", 4, "Sinai (Mosaic)", "Israel", "c. 1446 or 1260 BCE*", "Sabbath & Law", "A kingdom of priests living faithfully by Torah.", RefCitation("EXO 19:5", "EXO", 19, 5)),
        CovenantNode("cov_5", 5, "Davidic", "David", "c. 1000 BCE", "Enduring Throne", "A royal house whose kingdom endures forever.", RefCitation("2SA 7:16", "2SA", 7, 16)),
        CovenantNode("cov_6", 6, "New Covenant", "Jesus", "c. 30–33 CE", "Cup & Spirit", "Forgiveness of sins and law written on the heart.", RefCitation("LUK 22:20", "LUK", 22, 20))
    )

    val sanctuaryStations: List<SanctuaryStation> = listOf(
        SanctuaryStation("s_gate", "Outer Court", "East Gate", 0.90f, 0.50f, "Single entrance facing the rising sun, inviting worshippers to draw near.", RefCitation("EXO 27:16", "EXO", 27, 16)),
        SanctuaryStation("s_altar", "Outer Court", "Bronze Altar", 0.72f, 0.50f, "Place of burnt offering and atonement upon entering the court.", RefCitation("EXO 27:1", "EXO", 27, 1)),
        SanctuaryStation("s_laver", "Outer Court", "Bronze Basin", 0.55f, 0.50f, "Ritual washing for priests before stepping inside the Holy Place.", RefCitation("EXO 30:18", "EXO", 30, 18)),
        SanctuaryStation("s_menorah", "Holy Place", "Lampstand", 0.36f, 0.72f, "Seven-branched golden light symbolizing God's guidance and life.", RefCitation("EXO 25:31", "EXO", 25, 31)),
        SanctuaryStation("s_bread", "Holy Place", "Bread Table", 0.36f, 0.28f, "Twelve loaves representing God's covenant provision for every tribe.", RefCitation("EXO 25:30", "EXO", 25, 30)),
        SanctuaryStation("s_incense", "Holy Place", "Incense Altar", 0.26f, 0.50f, "Rising fragrant smoke symbolizing continuous prayer before God.", RefCitation("EXO 30:1", "EXO", 30, 1)),
        SanctuaryStation("s_veil", "Most Holy Place", "Inner Veil", 0.20f, 0.50f, "Woven curtain separating the inner sanctuary; torn at the cross (Matt 27:51).", RefCitation("EXO 26:31", "EXO", 26, 31)),
        SanctuaryStation("s_ark", "Most Holy Place", "Ark & Mercy Seat", 0.11f, 0.50f, "Houses the Ten Commandments tablets; seat of God's forgiving presence.", RefCitation("EXO 25:17", "EXO", 25, 17))
    )

    val ntWritings: List<NtWritingPoint> = listOf(
        NtWritingPoint("nt_gal", "Galatians", "Pauline", 48, 55, true, "Earliest or mid-50s letter defending grace for Gentiles.", RefCitation("GAL 2:16", "GAL", 2, 16)),
        NtWritingPoint("nt_1th", "1 Thessalonians", "Pauline", 50, 51, false, "Widely dated earliest surviving Pauline letter (from Corinth).", RefCitation("1TH 1:3", "1TH", 1, 3)),
        NtWritingPoint("nt_1co", "1 Corinthians", "Pauline", 53, 55, false, "Written from Ephesus addressing unity, love, and resurrection.", RefCitation("1CO 13:1", "1CO", 13, 1)),
        NtWritingPoint("nt_rom", "Romans", "Pauline", 56, 57, false, "Comprehensive gospel synthesis written from Corinth.", RefCitation("ROM 1:16", "ROM", 1, 16)),
        NtWritingPoint("nt_php", "Philippians", "Pauline", 60, 62, false, "Prison epistle calling for humble Christ-centered joy.", RefCitation("PHP 2:5", "PHP", 2, 5)),
        NtWritingPoint("nt_mrk", "Gospel of Mark", "Gospels & Acts", 65, 70, true, "Widely viewed by scholars as the earliest written Gospel.", RefCitation("MRK 1:1", "MRK", 1, 1)),
        NtWritingPoint("nt_jas", "James", "General", 45, 62, true, "Wisdom letter on active faith; exact decade debated.", RefCitation("JAS 2:17", "JAS", 2, 17)),
        NtWritingPoint("nt_heb", "Hebrews", "General", 64, 70, true, "Anonymous sermonic letter centering on Christ our High Priest.", RefCitation("HEB 4:14", "HEB", 4, 14)),
        NtWritingPoint("nt_mat", "Gospel of Matthew", "Gospels & Acts", 70, 85, true, "Connects Jesus' teaching closely with Torah and prophecy.", RefCitation("MAT 5:3", "MAT", 5, 3)),
        NtWritingPoint("nt_luk", "Luke – Acts", "Gospels & Acts", 75, 85, true, "Two-volume narrative from Jesus' birth to Rome.", RefCitation("LUK 1:3", "LUK", 1, 3)),
        NtWritingPoint("nt_jhn", "Gospel of John", "Gospels & Acts", 85, 95, true, "Poetic theological Gospel centered on life and light.", RefCitation("JHN 20:31", "JHN", 20, 31)),
        NtWritingPoint("nt_rev", "Revelation", "Apocalyptic", 95, 96, false, "Most commonly dated to Domitian's reign on Patmos.", RefCitation("REV 1:9", "REV", 1, 9))
    )
}
