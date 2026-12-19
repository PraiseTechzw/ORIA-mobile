package com.example.domain.reference

/**
 * Editorial Hebrew/Greek Word Studies and Historical Biblical Journeys.
 * Approximate locations and debated dates are explicitly labeled for scholarly integrity.
 */
object WordStudiesAndJourneysData {

    val wordStudies: List<ReferenceEntry> = listOf(
        ReferenceEntry("ws_hesed", "Hesed (חֶסֶד) — Steadfast Love", "Hebrew · H2617", "Denotes loyal, covenant-keeping lovingkindness that refuses to abandon a relationship even when costly. Central to God's self-description in Exodus 34:6 and Psalm 136.", "OT ~248 occurrences", listOf(RefCitation("Exod 34:6", "EXO", 34, 6), RefCitation("Ps 136:1", "PSA", 136, 1), RefCitation("Mic 6:8", "MIC", 6, 8))),
        ReferenceEntry("ws_shalom", "Shalom (שָׁלוֹם) — Wholeness & Peace", "Hebrew · H7965", "Encompasses far more than absence of war: intactness, harmony, well-being, reconciled community, and thriving under God's care.", "OT ~237 occurrences", listOf(RefCitation("Num 6:26", "NUM", 6, 26), RefCitation("Isa 26:3", "ISA", 26, 3), RefCitation("Jer 29:7", "JER", 29, 7))),
        ReferenceEntry("ws_ruach", "Ruach (רוּחַ) — Spirit / Breath / Wind", "Hebrew · H7307", "Carries the concrete imagery of wind and living breath, portraying God's animating, empowering presence across creation and prophecy.", "OT ~378 occurrences", listOf(RefCitation("Gen 1:2", "GEN", 1, 2), RefCitation("Ezk 37:9", "EZK", 37, 9), RefCitation("Joel 2:28", "JOL", 2, 28))),
        ReferenceEntry("ws_emunah", "Emunah (אֱמוּנָה) — Faithfulness / Trust", "Hebrew · H530", "From the root 'aman' (firm, steady); emphasizes reliability and steadfast endurance more than mere intellectual agreement.", "OT ~49 occurrences", listOf(RefCitation("Hab 2:4", "HAB", 2, 4), RefCitation("Lam 3:23", "LAM", 3, 23))),
        ReferenceEntry("ws_logos", "Logos (λόγος) — Word / Reason / Message", "Greek · G3056", "Used in John 1 to declare God's eternal self-expression entering history as a person, uniting Hebrew 'davar' (creative word) with Greek intelligibility.", "NT ~330 occurrences", listOf(RefCitation("John 1:1", "JHN", 1, 1), RefCitation("John 1:14", "JHN", 1, 14))),
        ReferenceEntry("ws_charis", "Charis (χάρις) — Grace / Unmerited Gift", "Greek · G5485", "Expresses freely given favor, delight, and enabling generosity that initiates reconciliation before human merit exists.", "NT ~155 occurrences", listOf(RefCitation("Eph 2:8", "EPH", 2, 8), RefCitation("2 Cor 12:9", "2CO", 12, 9))),
        ReferenceEntry("ws_agape", "Agape (ἀγάπη) — Self-Giving Love", "Greek · G26", "Highlights intentional, faithful devotion that seeks the genuine good of another regardless of repayment or convenience.", "NT ~116 occurrences", listOf(RefCitation("1 Cor 13:4", "1CO", 13, 4), RefCitation("1 John 4:8", "1JN", 4, 8))),
        ReferenceEntry("ws_pistis", "Pistis (πίστις) — Faith / Allegiance", "Greek · G4102", "Conveys active trust, allegiance, and relational reliance upon God's faithfulness in Jesus Christ.", "NT ~243 occurrences", listOf(RefCitation("Rom 5:1", "ROM", 5, 1), RefCitation("Heb 11:1", "HEB", 11, 1))),
        ReferenceEntry("ws_metanoia", "Metanoia (μετάνοια) — Repentance", "Greek · G3341", "Literally a transformative 'change of mind and heart' turning away from harm toward God's restorative way.", "NT ~22 occurrences", listOf(RefCitation("Acts 3:19", "ACT", 3, 19), RefCitation("Rom 2:4", "ROM", 2, 4))),
        ReferenceEntry("ws_splagchnizomai", "Splagchnizomai (σπλαγχνίζομαι) — Deep Compassion", "Greek · G4697", "Visceral, gut-level compassion frequently used to describe Jesus' emotional response to grieving, hungry, or forgotten crowds.", "Gospels · 12 uses", listOf(RefCitation("Matt 9:36", "MAT", 9, 36), RefCitation("Luke 15:20", "LUK", 15, 20))),
        ReferenceEntry("ws_eirene", "Eirene (εἰρήνη) — Peace / Reconciled Order", "Greek · G1515", "Carries the full weight of Hebrew 'shalom' into the NT—peace with God and harmony bridging divided communities.", "NT ~92 occurrences", listOf(RefCitation("John 14:27", "JHN", 14, 27), RefCitation("Eph 2:14", "EPH", 2, 14))),
        ReferenceEntry("ws_parakletos", "Parakletos (παράκλητος) — Advocate / Comforter", "Greek · G3875", "Literally 'one called alongside' to strengthen, counsel, and defend; John applies it to both the Holy Spirit and Christ.", "John / 1 John · 5 uses", listOf(RefCitation("John 14:16", "JHN", 14, 16), RefCitation("1 John 2:1", "1JN", 2, 1)))
    )

    val journeys: List<BiblicalJourney> = listOf(
        BiblicalJourney(
            id = "j_abraham",
            title = "Journey of Abraham & Sarah",
            figure = "Abraham & Sarah",
            periodLabel = "c. 2000–1700 BCE (approx.)",
            summary = "Migration from Mesopotamia along the Fertile Crescent to Canaan in response to God's covenant promise.",
            uncertaintyNote = "Exact ancient dates and identification of Ur (southern Mesopotamia vs. northern site) are discussed among historians.",
            stops = listOf(
                JourneyStop("Ur of the Chaldeans", "Family origin before traveling northwest.", "Traditional: southern Iraq (Tell el-Muqayyar)", RefCitation("Gen 11:31", "GEN", 11, 31)),
                JourneyStop("Haran", "Major northern trade crossroads where Terah died.", "Modern southeastern Turkey", RefCitation("Gen 12:4", "GEN", 12, 4)),
                JourneyStop("Shechem & Bethel", "First altars built in Canaan receiving the land promise.", "Central hill country", RefCitation("Gen 12:6-8", "GEN", 12, 6)),
                JourneyStop("Hebron (Mamre)", "Long-term dwelling and family burial cave at Machpelah.", "Judean highlands", RefCitation("Gen 13:18", "GEN", 13, 18))
            )
        ),
        BiblicalJourney(
            id = "j_exodus",
            title = "Exodus Wilderness Route",
            figure = "Moses & Israel",
            periodLabel = "c. 1446 or 1260 BCE (debated)",
            summary = "Departure from Egypt toward the Sinai covenant and the eastern approach across Jordan into Canaan.",
            uncertaintyNote = "Both the exact date of the Exodus and the precise geographical sites of the Red Sea crossing and Mt. Sinai are debated in scholarship.",
            stops = listOf(
                JourneyStop("Goshen / Rameses", "Starting region in the eastern Nile Delta.", "Northeastern Egypt (approx.)", RefCitation("Exod 12:37", "EXO", 12, 37)),
                JourneyStop("Sea of Reeds Crossing", "Site of deliverance from Pharaoh's pursuit.", "Exact crossing site uncertain", RefCitation("Exod 14:21-22", "EXO", 14, 21)),
                JourneyStop("Mount Sinai (Horeb)", "Giving of the Ten Commandments and Tabernacle plan.", "Traditional: Jebel Musa; alternatives proposed", RefCitation("Exod 19:20", "EXO", 19, 20)),
                JourneyStop("Kadesh Barnea & Moab", "Years in wilderness; Moses views Canaan from Mt. Nebo.", "Negev / east of Jordan River", RefCitation("Deut 34:1", "DEU", 34, 1))
            )
        ),
        BiblicalJourney(
            id = "j_jesus",
            title = "Galilean & Judean Ministry of Jesus",
            figure = "Jesus of Nazareth",
            periodLabel = "c. 27–30/33 CE (approx.)",
            summary = "Teaching, healing, and meals across village Galilee, Samaria, and the climactic week in Jerusalem.",
            uncertaintyNote = "Minor chronological ordering differs between the Synoptic Gospels and John; exact crucifixion year (30 vs. 33 CE) is discussed.",
            stops = listOf(
                JourneyStop("Nazareth", "Hometown where Jesus read Isaiah 61 in the synagogue.", "Lower Galilee (~350 m elevation)", RefCitation("Luke 4:16", "LUK", 4, 16)),
                JourneyStop("Capernaum", "Lakeside ministry base and home of Peter.", "Northern shore, Sea of Galilee", RefCitation("Matt 4:13", "MAT", 4, 13)),
                JourneyStop("Sychar (Samaria)", "Conversation with the Samaritan woman at Jacob's well.", "Central ridge near ancient Shechem", RefCitation("John 4:5-7", "JHN", 4, 5)),
                JourneyStop("Jerusalem", "Triumphal entry, Last Supper, crucifixion, and empty tomb.", "Judean hill country (~750 m)", RefCitation("Luke 19:28", "LUK", 19, 28))
            )
        ),
        BiblicalJourney(
            id = "j_paul",
            title = "Paul's Mediterranean Missions",
            figure = "Apostle Paul",
            periodLabel = "c. 47–62 CE",
            summary = "Three missionary journeys planting diverse churches across Asia Minor and Greece, followed by the voyage to Rome.",
            uncertaintyNote = "Exact sequence of minor stops and later post-Acts traditions are approximated from Acts and Paul's letters.",
            stops = listOf(
                JourneyStop("Antioch (Syria)", "Sending church where followers were first called Christians.", "Modern Antakya, southern Turkey", RefCitation("Acts 13:1-3", "ACT", 13, 1)),
                JourneyStop("Philippi & Thessalonica", "First churches planted on European soil (Macedonia).", "Northern Greece", RefCitation("Acts 16:12", "ACT", 16, 12)),
                JourneyStop("Corinth & Ephesus", "Major port cities hosting long teaching residencies.", "Southern Greece / western Turkey", RefCitation("Acts 18:1", "ACT", 18, 1)),
                JourneyStop("Rome", "Two years of open gospel teaching under house arrest.", "Imperial capital, Italy", RefCitation("Acts 28:30-31", "ACT", 28, 30))
            )
        )
    )
}
