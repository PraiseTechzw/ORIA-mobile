package com.example.domain.reference

/**
 * Verified offline historical, geographical, chronological, and genealogical dataset
 * powering ORIA's Biblical World Explorer. Works 100% without internet access.
 */
object WorldExplorerData {

    val places: List<BiblicalPlace> = listOf(
        BiblicalPlace(
            id = "jerusalem", name = "Jerusalem", region = "Judea", lat = 31.7767, lon = 35.2345,
            modernName = "Jerusalem", period = "All Eras",
            summary = "Ancient Jebusite stronghold captured by David, site of Solomon's and Herod's Temples, Jesus' crucifixion and resurrection, and the birth of the Church at Pentecost.",
            source = "2 Samuel 5; Archaeological Survey of the City of David",
            citations = listOf(RefCitation("2 Sam 5:6-7", "2SA", 5, 6), RefCitation("Ps 122:3", "PSA", 122, 3), RefCitation("Luke 19:28", "LUK", 19, 28), RefCitation("Acts 2:1-4", "ACT", 2, 1))
        ),
        BiblicalPlace(
            id = "bethlehem", name = "Bethlehem", region = "Judea", lat = 31.7054, lon = 35.2024,
            modernName = "Bethlehem (West Bank)", period = "Patriarchs to Gospels",
            summary = "Birthplace of King David and Jesus of Nazareth; setting of Ruth and Boaz's story.",
            source = "Micah 5:2; Gospels of Matthew & Luke",
            citations = listOf(RefCitation("Ruth 1:19", "RUT", 1, 19), RefCitation("Mic 5:2", "MIC", 5, 2), RefCitation("Luke 2:4-7", "LUK", 2, 4))
        ),
        BiblicalPlace(
            id = "nazareth", name = "Nazareth", region = "Galilee", lat = 32.7019, lon = 35.3035,
            modernName = "Nazareth, Israel", period = "Gospels",
            summary = "Small village in Lower Galilee where Jesus grew up and proclaimed Isaiah 61 in the synagogue.",
            source = "Gospels; Israel Antiquities Authority Excavations",
            citations = listOf(RefCitation("Luke 2:39-40", "LUK", 2, 39), RefCitation("Luke 4:16-21", "LUK", 4, 16))
        ),
        BiblicalPlace(
            id = "galilee", name = "Capernaum & Galilee", region = "Galilee", lat = 32.8803, lon = 35.5753,
            modernName = "Kfar Nahum, Sea of Galilee", period = "Gospels",
            summary = "Fishing town on the northern shore of the Sea of Galilee serving as Jesus' primary ministry base.",
            source = "Synoptic Gospels; Franciscan Custody Excavations",
            citations = listOf(RefCitation("Matt 4:13", "MAT", 4, 13), RefCitation("Mark 2:1-5", "MRK", 2, 1), RefCitation("John 6:59", "JHN", 6, 59))
        ),
        BiblicalPlace(
            id = "samaria", name = "Samaria / Sychar", region = "Samaria", lat = 32.2141, lon = 35.2817,
            modernName = "Tell Balata / Sebastia region", period = "Monarchy to Early Church",
            summary = "Former capital of the Northern Kingdom (Israel) and central hill region where Jesus met the Samaritan woman at Jacob's well.",
            source = "1 Kings 16; John 4; Acts 8",
            citations = listOf(RefCitation("1 Kgs 16:24", "1KI", 16, 24), RefCitation("John 4:5-14", "JHN", 4, 5), RefCitation("Acts 8:5", "ACT", 8, 5))
        ),
        BiblicalPlace(
            id = "judea", name = "Hebron & Judea", region = "Judea", lat = 31.5326, lon = 35.0998,
            modernName = "Hebron (al-Khalil)", period = "Patriarchs to Monarchy",
            summary = "Southern hill region of Israel, burial cave of the patriarchs at Machpelah, and David's first royal capital.",
            source = "Genesis 23; 2 Samuel 2",
            citations = listOf(RefCitation("Gen 23:19", "GEN", 23, 19), RefCitation("2 Sam 2:4", "2SA", 2, 4))
        ),
        BiblicalPlace(
            id = "egypt", name = "Goshen / Nile Delta", region = "Egypt", lat = 30.8025, lon = 31.8364,
            modernName = "Eastern Nile Delta, Egypt", period = "Patriarchs & Exodus",
            summary = "Fertile delta region where Jacob's family settled under Joseph and from which Israel departed in the Exodus.",
            source = "Genesis 46–47; Exodus 12",
            isLocationUncertain = true, uncertaintyNote = "Exact boundaries of Goshen and Pi-Rameses are identified provisionally near Qantir/Tell el-Dab'a.",
            citations = listOf(RefCitation("Gen 47:6", "GEN", 47, 6), RefCitation("Exod 12:37", "EXO", 12, 37))
        ),
        BiblicalPlace(
            id = "sinai", name = "Mount Sinai (Horeb)", region = "Sinai", lat = 28.5394, lon = 33.9750,
            modernName = "Traditionally Jebel Musa, Egypt", period = "Exodus & Wilderness",
            summary = "Sacred mountain where Moses encountered the burning bush and Israel received the Ten Commandments.",
            source = "Exodus 19–20; 1 Kings 19",
            isLocationUncertain = true, uncertaintyNote = "Jebel Musa is the traditional site since the 4th century CE; scholars also propose northern Sinai and NW Arabian sites.",
            citations = listOf(RefCitation("Exod 3:1", "EXO", 3, 1), RefCitation("Exod 19:20", "EXO", 19, 20))
        ),
        BiblicalPlace(
            id = "babylon", name = "Babylon", region = "Mesopotamia", lat = 32.5364, lon = 44.4208,
            modernName = "Hillah, Iraq", period = "Exile",
            summary = "Capital of the Neo-Babylonian Empire under Nebuchadnezzar II, where Judeans lived in exile following 586 BCE.",
            source = "2 Kings 25; Babylonian Chronicles (British Museum)",
            citations = listOf(RefCitation("2 Kgs 25:8-11", "2KI", 25, 8), RefCitation("Ps 137:1", "PSA", 137, 1), RefCitation("Dan 1:1-4", "DAN", 1, 1))
        ),
        BiblicalPlace(
            id = "ur", name = "Ur of the Chaldeans", region = "Mesopotamia", lat = 30.9627, lon = 46.1031,
            modernName = "Tell el-Muqayyar, Iraq", period = "Patriarchs",
            summary = "Ancient Mesopotamian city identified traditionally as the ancestral homeland of Abraham and Sarah.",
            source = "Genesis 11; Leonard Woolley Excavations",
            isLocationUncertain = true, uncertaintyNote = "Some historians suggest an alternative northern Ur near Haran in Upper Mesopotamia.",
            citations = listOf(RefCitation("Gen 11:31", "GEN", 11, 31))
        ),
        BiblicalPlace(
            id = "haran", name = "Haran", region = "Mesopotamia", lat = 36.8639, lon = 39.0315,
            modernName = "Harran, southeastern Turkey", period = "Patriarchs",
            summary = "Northern trade crossroads where Terah died and Abraham departed for Canaan.",
            source = "Genesis 11–12; 27",
            citations = listOf(RefCitation("Gen 12:4", "GEN", 12, 4), RefCitation("Gen 28:10", "GEN", 28, 10))
        ),
        BiblicalPlace(
            id = "antioch", name = "Antioch (Syria)", region = "Syria", lat = 36.2021, lon = 36.1606,
            modernName = "Antakya, Turkey", period = "Early Church",
            summary = "Cosmopolitan sending church where disciples were first called Christians and Paul's missions launched.",
            source = "Acts 11 & 13; Josephus",
            citations = listOf(RefCitation("Acts 11:26", "ACT", 11, 26), RefCitation("Acts 13:1-3", "ACT", 13, 1))
        ),
        BiblicalPlace(
            id = "damascus", name = "Damascus", region = "Syria", lat = 33.5138, lon = 36.2765,
            modernName = "Damascus, Syria", period = "Patriarchs to Early Church",
            summary = "One of the oldest continuously inhabited cities; site of Paul's encounter with the risen Christ on the road.",
            source = "Acts 9; Galatians 1",
            citations = listOf(RefCitation("Acts 9:3-6", "ACT", 9, 3), RefCitation("2 Cor 11:32", "2CO", 11, 32))
        ),
        BiblicalPlace(
            id = "corinth", name = "Corinth", region = "Greece", lat = 37.9061, lon = 22.8802,
            modernName = "Ancient Corinth, Greece", period = "Apostolic",
            summary = "Wealthy Roman port colony where Paul worked with Priscilla and Aquila for 18 months and wrote foundational letters.",
            source = "Acts 18; American School of Classical Studies (Gallio Inscription)",
            citations = listOf(RefCitation("Acts 18:1-11", "ACT", 18, 1), RefCitation("1 Cor 1:2", "1CO", 1, 2))
        ),
        BiblicalPlace(
            id = "ephesus", name = "Ephesus", region = "Asia Minor", lat = 37.9411, lon = 27.3420,
            modernName = "Selçuk, western Turkey", period = "Apostolic",
            summary = "Leading port of Roman Asia where Paul taught for nearly three years; later addressed in Revelation 2.",
            source = "Acts 19; Austrian Archaeological Institute",
            citations = listOf(RefCitation("Acts 19:8-10", "ACT", 19, 8), RefCitation("Eph 1:1", "EPH", 1, 1), RefCitation("Rev 2:1", "REV", 2, 1))
        ),
        BiblicalPlace(
            id = "rome", name = "Rome", region = "Italy", lat = 41.9028, lon = 12.4964,
            modernName = "Rome, Italy", period = "Apostolic",
            summary = "Imperial capital reached by Paul around 60 CE, where he preached the kingdom openly under house arrest.",
            source = "Acts 28; Epistle to the Romans; Tacitus",
            citations = listOf(RefCitation("Rom 1:7", "ROM", 1, 7), RefCitation("Acts 28:30-31", "ACT", 28, 30))
        ),
        BiblicalPlace(
            id = "philippi", name = "Philippi", region = "Macedonia", lat = 41.0131, lon = 24.2861,
            modernName = "Kavala region, Greece", period = "Apostolic",
            summary = "First European city where Paul planted a church, beginning with Lydia and the Philippian jailer.",
            source = "Acts 16; Letter to the Philippians",
            citations = listOf(RefCitation("Acts 16:12-15", "ACT", 16, 12), RefCitation("Phil 1:1", "PHP", 1, 1))
        ),
        BiblicalPlace(
            id = "thessalonica", name = "Thessalonica", region = "Macedonia", lat = 40.6401, lon = 22.9444,
            modernName = "Thessaloniki, Greece", period = "Apostolic",
            summary = "Capital of Roman Macedonia receiving two of Paul's earliest surviving letters.",
            source = "Acts 17; 1–2 Thessalonians",
            citations = listOf(RefCitation("Acts 17:1-4", "ACT", 17, 1), RefCitation("1 Thess 1:1", "1TH", 1, 1))
        ),
        BiblicalPlace(
            id = "tarsus", name = "Tarsus", region = "Asia Minor", lat = 36.9167, lon = 34.8950,
            modernName = "Tarsus, southern Turkey", period = "Apostolic",
            summary = "Birthplace of the Apostle Paul, a major center of learning and trade in Roman Cilicia.",
            source = "Acts 9:11; 21:39",
            citations = listOf(RefCitation("Acts 21:39", "ACT", 21, 39))
        ),
        BiblicalPlace(
            id = "patmos", name = "Patmos", region = "Aegean Sea", lat = 37.3094, lon = 26.5472,
            modernName = "Patmos, Dodecanese, Greece", period = "Late Apostolic",
            summary = "Small Aegean island where John records receiving the visions of Revelation.",
            source = "Revelation 1:9",
            citations = listOf(RefCitation("Rev 1:9", "REV", 1, 9))
        ),
        BiblicalPlace(
            id = "cyprus", name = "Salamis / Paphos (Cyprus)", region = "Mediterranean", lat = 35.1844, lon = 33.8994,
            modernName = "Cyprus", period = "Apostolic",
            summary = "Island homeland of Barnabas and first stop of Paul and Barnabas's first missionary journey.",
            source = "Acts 4:36; 13:4-6",
            citations = listOf(RefCitation("Acts 13:4-6", "ACT", 13, 4))
        )
    )

    val placeById: Map<String, BiblicalPlace> = places.associateBy { it.id }

    val routes: List<BiblicalRoute> = listOf(
        BiblicalRoute(
            id = "r_abraham", title = "Abraham's Covenant Journey", figure = "Abraham & Sarah", category = "Patriarchs",
            periodLabel = "c. 2000–1700 BCE (approx.)",
            summary = "Migration along the Fertile Crescent trade corridor from Mesopotamia into the hill country of Canaan.",
            isReconstructionUncertain = true,
            uncertaintyNote = "Approximate dates and northern vs. southern identification of Ur remain debated among historians.",
            source = "Genesis 11–13; ANE Caravan Routes",
            waypoints = listOf(
                RouteWaypoint("ur", "Ur", "Ancestral city of Terah's household.", RefCitation("Gen 11:31", "GEN", 11, 31), true),
                RouteWaypoint("haran", "Haran", "Major crossroads; God calls Abram onward.", RefCitation("Gen 12:1-4", "GEN", 12, 1)),
                RouteWaypoint("damascus", "Near Damascus", "Northern approach into the Levant.", RefCitation("Gen 15:2", "GEN", 15, 2)),
                RouteWaypoint("samaria", "Shechem", "First altar in Canaan receiving the land promise.", RefCitation("Gen 12:6-7", "GEN", 12, 6)),
                RouteWaypoint("judea", "Hebron (Mamre)", "Long-term settlement and family tomb.", RefCitation("Gen 13:18", "GEN", 13, 18))
            )
        ),
        BiblicalRoute(
            id = "r_exodus", title = "Exodus & Wilderness Route", figure = "Moses & Israel", category = "Exodus",
            periodLabel = "c. 1446 or 1260 BCE (debated)",
            summary = "Israel's deliverance from Egypt, Sinai covenant, wilderness journey, and approach east of the Jordan.",
            isReconstructionUncertain = true,
            uncertaintyNote = "Both the Exodus date and exact sites of the Red Sea crossing and Mt. Sinai are uncertain reconstructions.",
            source = "Exodus 12–19; Numbers 33",
            waypoints = listOf(
                RouteWaypoint("egypt", "Goshen / Rameses", "Departure from the eastern Nile Delta.", RefCitation("Exod 12:37", "EXO", 12, 37), true),
                RouteWaypoint("sinai", "Mount Sinai", "Traditional location for the Ten Commandments.", RefCitation("Exod 19:20", "EXO", 19, 20), true),
                RouteWaypoint("judea", "Southern Canaan Border", "Spy mission toward Hebron before 40-year journey.", RefCitation("Num 13:22", "NUM", 13, 22), true),
                RouteWaypoint("jerusalem", "Approach to Canaan", "Crossed Jordan opposite Jericho (later Jerusalem).", RefCitation("Josh 3:17", "JOS", 3, 17))
            )
        ),
        BiblicalRoute(
            id = "r_exile", title = "Israel's Exile & Return", figure = "Judeans / Zerubbabel / Ezra", category = "Exile",
            periodLabel = "586–445 BCE",
            summary = "Forced deportation to Babylon after Jerusalem's fall, followed by the return under Cyrus's edict.",
            isReconstructionUncertain = false,
            uncertaintyNote = "Core imperial dates (586 BCE fall, 538 BCE edict, 516 BCE Temple) are firmly anchored in Babylonian & Persian records.",
            source = "2 Kings 25; Ezra 1–6; Cyrus Cylinder",
            waypoints = listOf(
                RouteWaypoint("jerusalem", "Jerusalem (586 BCE)", "Temple destroyed; exiles marched north.", RefCitation("2 Kgs 25:9-11", "2KI", 25, 9)),
                RouteWaypoint("damascus", "Northern Corridor", "Fertile Crescent highway avoiding desert.", RefCitation("Jer 52:9", "JER", 52, 9), true),
                RouteWaypoint("haran", "Upper Euphrates", "Trade corridor leading southeast.", RefCitation("Ezra 8:31", "EZR", 8, 31), true),
                RouteWaypoint("babylon", "Babylon", "Decades of exile; hope preserved by Ezekiel & Daniel.", RefCitation("Ps 137:1", "PSA", 137, 1)),
                RouteWaypoint("jerusalem", "Return (538–445 BCE)", "Rebuilding Temple & walls under Ezra/Nehemiah.", RefCitation("Ezra 1:1-3", "EZR", 1, 1))
            )
        ),
        BiblicalRoute(
            id = "r_jesus", title = "Jesus' Ministry Journey", figure = "Jesus of Nazareth", category = "Jesus",
            periodLabel = "c. 27–30/33 CE (approx.)",
            summary = "Key locations from Jesus' birth in Bethlehem, upbringing in Nazareth, Galilean teaching, Samaria, and Jerusalem.",
            isReconstructionUncertain = false,
            uncertaintyNote = "Minor sequencing differences occur between the Synoptics and John; crucifixion year (30 vs. 33 CE) is discussed.",
            source = "Matthew, Mark, Luke & John",
            waypoints = listOf(
                RouteWaypoint("bethlehem", "Bethlehem", "Birthplace of Jesus.", RefCitation("Luke 2:4-7", "LUK", 2, 4)),
                RouteWaypoint("egypt", "Egypt (Infancy)", "Refuge from Herod the Great.", RefCitation("Matt 2:13-15", "MAT", 2, 13), true),
                RouteWaypoint("nazareth", "Nazareth", "Hometown & synagogue proclamation.", RefCitation("Luke 4:16", "LUK", 4, 16)),
                RouteWaypoint("galilee", "Capernaum & Galilee", "Sermons, healings, & meals by the sea.", RefCitation("Matt 4:13", "MAT", 4, 13)),
                RouteWaypoint("samaria", "Sychar (Samaria)", "Living water dialogue at Jacob's well.", RefCitation("John 4:5-14", "JHN", 4, 5)),
                RouteWaypoint("jerusalem", "Jerusalem", "Last Supper, cross, and empty tomb.", RefCitation("Luke 19:28", "LUK", 19, 28))
            )
        ),
        BiblicalRoute(
            id = "r_paul_2", title = "Paul's Missionary Journeys (1st–3rd)", figure = "Apostle Paul", category = "Paul",
            periodLabel = "c. 47–57 CE",
            summary = "Church-planting network spanning Syria, Cyprus, Asia Minor, Macedonia, and Greece.",
            isReconstructionUncertain = false,
            uncertaintyNote = "Roman road & sea routes are well attested; exact months of shorter visits are approximated from Acts and letters.",
            source = "Acts 13–21; Paul's Epistles; Gallio Inscription (51/52 CE)",
            waypoints = listOf(
                RouteWaypoint("antioch", "Antioch (Syria)", "Sending church for all three missions.", RefCitation("Acts 13:1-3", "ACT", 13, 1)),
                RouteWaypoint("cyprus", "Cyprus", "First stop with Barnabas & John Mark.", RefCitation("Acts 13:4", "ACT", 13, 4)),
                RouteWaypoint("tarsus", "Tarsus / Cilicia", "Strengthening churches on the overland road.", RefCitation("Acts 15:41", "ACT", 15, 41)),
                RouteWaypoint("ephesus", "Ephesus", "Nearly three years teaching at Tyrannus' hall.", RefCitation("Acts 19:8-10", "ACT", 19, 8)),
                RouteWaypoint("philippi", "Philippi", "First church planted in Europe.", RefCitation("Acts 16:12", "ACT", 16, 12)),
                RouteWaypoint("thessalonica", "Thessalonica", "Believers turning from idols to Christ.", RefCitation("Acts 17:1-4", "ACT", 17, 1)),
                RouteWaypoint("corinth", "Corinth", "18-month residency with Priscilla & Aquila.", RefCitation("Acts 18:1-11", "ACT", 18, 1))
            )
        ),
        BiblicalRoute(
            id = "r_paul_rome", title = "Paul's Voyage to Rome", figure = "Apostle Paul & Luke", category = "Paul",
            periodLabel = "c. 59–62 CE",
            summary = "Final sea voyage from Judea as a Roman appellant, culminating in open gospel ministry in Rome.",
            isReconstructionUncertain = false,
            uncertaintyNote = "Eastern Mediterranean wind currents corroborate Luke's nautical account in Acts 27.",
            source = "Acts 27–28",
            waypoints = listOf(
                RouteWaypoint("jerusalem", "Jerusalem", "Arrest in the Temple courtyard.", RefCitation("Acts 21:33", "ACT", 21, 33)),
                RouteWaypoint("antioch", "Syrian Coast", "Coastal sailing northwest toward Myra.", RefCitation("Acts 27:2-5", "ACT", 27, 2), true),
                RouteWaypoint("patmos", "Aegean Sea Approach", "Near Asia's southwestern islands.", RefCitation("Acts 27:7", "ACT", 27, 7), true),
                RouteWaypoint("rome", "Rome", "Two years welcoming visitors & preaching.", RefCitation("Acts 28:30-31", "ACT", 28, 30))
            )
        )
    )

    val timelineEras: List<TimelineEra> = listOf(
        TimelineEra("e_creation", "Primeval", "Pre-history / Traditional", "Creation Narratives & Noah", "Genesis proclaims God as Creator of all things, human vocation, the fall, and the covenant with Noah.", true, "Ancient theological/narrative prologue; dates are outside verifiable historical chronologies.", "Genesis 1–11", listOf("Adam", "Eve", "Noah"), listOf("ur"), listOf("ev_creation"), listOf(RefCitation("Gen 1:1", "GEN", 1, 1), RefCitation("Gen 9:13", "GEN", 9, 13))),
        TimelineEra("e_patriarchs", "Patriarchs", "c. 2000–1700 BCE (approx.)", "Patriarchal Period", "God's covenant promises to Abraham, Isaac, Jacob, and Joseph's rise in Egypt.", true, "Scholarly dates vary across the Middle Bronze Age (2100–1550 BCE).", "Genesis 12–50", listOf("Abraham", "Sarah", "Isaac", "Jacob", "Joseph"), listOf("ur", "haran", "judea", "egypt"), listOf("ev_abraham", "ev_joseph"), listOf(RefCitation("Gen 12:1-3", "GEN", 12, 1), RefCitation("Gen 46:6", "GEN", 46, 6))),
        TimelineEra("e_exodus", "Exodus", "c. 1446 or 1260 BCE (debated)", "The Exodus from Egypt", "Deliverance from slavery through Moses, the Passover, and crossing the Sea of Reeds.", true, "Two major scholarly theories: early date (15th c. BCE) vs. late Ramesside date (13th c. BCE).", "Exodus 1–15", listOf("Moses", "Aaron", "Miriam"), listOf("egypt", "sinai"), listOf("ev_exodus"), listOf(RefCitation("Exod 12:41", "EXO", 12, 41), RefCitation("Exod 14:21", "EXO", 14, 21))),
        TimelineEra("e_wilderness", "Wilderness", "c. 1406 or 1220 BCE (approx.)", "Wilderness & Sinai Covenant", "Forty years of covenant formation, Torah, Tabernacle, and renewal on the plains of Moab.", true, "Chronology follows the debated Exodus date.", "Exodus 19–Deuteronomy 34", listOf("Moses", "Joshua", "Caleb"), listOf("sinai"), listOf("ev_sinai"), listOf(RefCitation("Exod 20:1-17", "EXO", 20, 1), RefCitation("Deut 34:1", "DEU", 34, 1))),
        TimelineEra("e_judges", "Judges", "c. 1200–1050 BCE (approx.)", "Settlement & Period of Judges", "Entry into Canaan under Joshua followed by tribal judges including Deborah, Gideon, Samson, and Samuel.", true, "Transition from Late Bronze to Iron Age I; overlapping regional judgeships likely.", "Joshua; Judges; Ruth; 1 Sam 1–7", listOf("Joshua", "Deborah", "Gideon", "Ruth", "Samuel"), listOf("judea", "samaria"), listOf("ev_judges"), listOf(RefCitation("Josh 1:9", "JOS", 1, 9), RefCitation("Judg 4:4", "JDG", 4, 4))),
        TimelineEra("e_united", "United Monarchy", "c. 1050–930 BCE", "Saul, David & Solomon", "Israel unites under monarchy, Jerusalem becomes capital (~1000 BCE), and the First Temple is built (~960 BCE).", false, "Minor ±10-year variation across biblical chronologists.", "1–2 Samuel; 1 Kings 1–11", listOf("Saul", "David", "Solomon"), listOf("jerusalem", "bethlehem", "judea"), listOf("ev_temple1"), listOf(RefCitation("2 Sam 5:4", "2SA", 5, 4), RefCitation("1 Kgs 6:1", "1KI", 6, 1))),
        TimelineEra("e_divided", "Divided Kingdom", "c. 930–586 BCE", "Israel (North) & Judah (South)", "Kingdom splits after Solomon; Assyria defeats Samaria (722 BCE); major prophets speak to covenant justice.", false, "Anchored by Assyrian & Babylonian astronomical synchronisms (Edwin Thiele / Kitchen).", "1–2 Kings; Isaiah; Amos; Micah", listOf("Elijah", "Elisha", "Hezekiah", "Josiah", "Isaiah"), listOf("samaria", "jerusalem"), listOf("ev_samaria722", "ev_fall586"), listOf(RefCitation("1 Kgs 12:16", "1KI", 12, 16), RefCitation("2 Kgs 17:6", "2KI", 17, 6))),
        TimelineEra("e_exile", "Exile", "586–538 BCE", "Babylonian Exile", "Destruction of Jerusalem & Temple; Judean community preserves Scripture and hope in Babylon.", false, "Firmly dated via Babylonian Chronicles.", "2 Kings 25; Jeremiah; Ezekiel; Daniel", listOf("Jeremiah", "Ezekiel", "Daniel"), listOf("babylon", "jerusalem"), listOf("ev_fall586"), listOf(RefCitation("2 Kgs 25:9", "2KI", 25, 9), RefCitation("Jer 29:11", "JER", 29, 11))),
        TimelineEra("e_return", "Restoration", "538–c. 430 BCE", "Return from Exile", "Cyrus allows return (538 BCE); Second Temple completed (516 BCE); Ezra teaches Torah & Nehemiah rebuilds walls.", false, "Firmly dated via Persian royal records & Elephantine papyri.", "Ezra; Nehemiah; Haggai; Zechariah", listOf("Zerubbabel", "Ezra", "Nehemiah", "Esther"), listOf("babylon", "jerusalem"), listOf("ev_cyrus"), listOf(RefCitation("Ezra 1:1-3", "EZR", 1, 1), RefCitation("Neh 6:15", "NEH", 6, 15))),
        TimelineEra("e_intertestamental", "Intertestamental", "c. 430–6 BCE", "Persian, Greek & Roman Bridge", "Alexander the Great (332 BCE), Septuagint translation (~250 BCE), Maccabean Revolt (167 BCE), and Roman Judea (63 BCE).", false, "Documented by 1 Maccabees, Josephus, and Dead Sea Scrolls.", "Josephus; 1 Maccabees (historical context)", listOf("Alexander", "Judas Maccabeus", "Herod"), listOf("jerusalem", "egypt", "rome"), listOf("ev_lxx"), listOf(RefCitation("Dan 8:21", "DAN", 8, 21), RefCitation("Gal 4:4", "GAL", 4, 4))),
        TimelineEra("e_jesus", "Gospels", "c. 6/4 BCE – 30/33 CE", "Life & Ministry of Jesus", "Birth in Bethlehem, baptism, Galilean kingdom teaching, cross under Pilate, and resurrection.", true, "Birth c. 6–4 BCE (before Herod's death); crucifixion debated between 30 CE and 33 CE.", "Matthew, Mark, Luke, John", listOf("Jesus", "Mary", "Peter", "John", "Mary Magdalene"), listOf("bethlehem", "nazareth", "galilee", "samaria", "jerusalem"), listOf("ev_jesus_birth", "ev_resurrection"), listOf(RefCitation("Luke 2:1-7", "LUK", 2, 1), RefCitation("Matt 28:6", "MAT", 28, 6))),
        TimelineEra("e_early_church", "Early Church", "c. 30–49 CE", "Pentecost & Jerusalem Church", "Outpouring of the Spirit, spread to Samaria & Antioch, and Jerusalem Council welcoming Gentile believers.", false, "Synchronized with Roman governors & Acts chronology.", "Acts 1–15", listOf("Peter", "Stephen", "Barnabas", "James"), listOf("jerusalem", "samaria", "antioch", "damascus"), listOf("ev_pentecost", "ev_council"), listOf(RefCitation("Acts 2:1-4", "ACT", 2, 1), RefCitation("Acts 15:19", "ACT", 15, 19))),
        TimelineEra("e_apostolic", "Apostolic", "c. 47–96 CE", "Apostolic Journeys & Epistles", "Paul's Mediterranean missions, writing of New Testament letters, fall of Temple (70 CE), and Revelation.", true, "Paul's Corinth stay anchored by Gallio Inscription (51/52 CE); Revelation commonly dated c. 95 CE.", "Acts 13–28; NT Epistles; Revelation", listOf("Paul", "Luke", "Timothy", "Priscilla", "John"), listOf("antioch", "ephesus", "corinth", "philippi", "rome", "patmos"), listOf("ev_gallio", "ev_temple70"), listOf(RefCitation("Acts 18:12", "ACT", 18, 12), RefCitation("Rev 1:9", "REV", 1, 9)))
    )

    val otKings: List<OtKingEntry> = listOf(
        OtKingEntry("k_saul", "Saul", "United", "c. 1050–1010 BCE", 40, 1050, 1010, "Mixed / Rejected", "First anointed king; battled Philistines", "Samuel", true, "1 Sam 9–31", listOf(RefCitation("1 Sam 10:1", "1SA", 10, 1))),
        OtKingEntry("k_david", "David", "United", "c. 1010–970 BCE", 40, 1010, 970, "Faithful", "Captured Jerusalem; Davidic covenant; Psalms", "Nathan, Gad", true, "2 Sam 5–24", listOf(RefCitation("2 Sam 5:4", "2SA", 5, 4), RefCitation("2 Sam 7:16", "2SA", 7, 16))),
        OtKingEntry("k_solomon", "Solomon", "United", "c. 970–930 BCE", 40, 970, 930, "Mixed", "Built First Temple; renowned wisdom; later idolatry", "Nathan, Ahijah", true, "1 Kgs 1–11", listOf(RefCitation("1 Kgs 6:1", "1KI", 6, 1))),
        OtKingEntry("k_rehoboam", "Rehoboam", "Judah", "c. 930–913 BCE", 17, 930, 913, "Unfaithful", "Kingdom divided after harsh refusal to lighten labor", "Shemaiah", false, "1 Kgs 12–14", listOf(RefCitation("1 Kgs 12:16", "1KI", 12, 16))),
        OtKingEntry("k_jeroboam", "Jeroboam I", "Israel", "c. 930–910 BCE", 22, 930, 910, "Unfaithful", "First northern king; golden calves at Bethel & Dan", "Ahijah", false, "1 Kgs 12–14", listOf(RefCitation("1 Kgs 12:28", "1KI", 12, 28))),
        OtKingEntry("k_asa", "Asa", "Judah", "c. 910–869 BCE", 41, 910, 869, "Faithful", "Religious reform removing idols in Judah", "Azariah, Hanani", false, "1 Kgs 15", listOf(RefCitation("1 Kgs 15:11", "1KI", 15, 11))),
        OtKingEntry("k_omri", "Omri", "Israel", "c. 885–874 BCE", 12, 885, 874, "Unfaithful", "Built northern capital Samaria (Mesha Stele)", "—", false, "1 Kgs 16; Mesha Stele", listOf(RefCitation("1 Kgs 16:24", "1KI", 16, 24))),
        OtKingEntry("k_ahab", "Ahab", "Israel", "c. 874–853 BCE", 22, 874, 853, "Unfaithful", "Promoted Baal worship; confronted at Mt. Carmel", "Elijah, Micaiah", false, "1 Kgs 16–22; Kurkh Monolith", listOf(RefCitation("1 Kgs 18:17-19", "1KI", 18, 17))),
        OtKingEntry("k_jehoshaphat", "Jehoshaphat", "Judah", "c. 872–848 BCE", 25, 872, 848, "Faithful", "Strengthened law teaching & judicial fairness", "Jehu, Jahaziel", false, "2 Chr 17–20", listOf(RefCitation("2 Chr 17:3-6", "2CH", 17, 3))),
        OtKingEntry("k_jehu", "Jehu", "Israel", "c. 841–814 BCE", 28, 841, 814, "Mixed", "Overthrew Omride house (Black Obelisk)", "Elisha", false, "2 Kgs 9–10; Black Obelisk", listOf(RefCitation("2 Kgs 9:6", "2KI", 9, 6))),
        OtKingEntry("k_joash", "Joash (Jehoash)", "Judah", "c. 835–796 BCE", 40, 835, 796, "Mixed", "Hidden as infant; repaired Temple under Jehoiada", "Jehoiada", false, "2 Kgs 11–12", listOf(RefCitation("2 Kgs 12:2", "2KI", 12, 2))),
        OtKingEntry("k_jeroboam2", "Jeroboam II", "Israel", "c. 793–753 BCE", 41, 793, 753, "Unfaithful", "Peak northern wealth alongside deep injustice", "Amos, Hosea, Jonah", false, "2 Kgs 14:23-29", listOf(RefCitation("Amos 7:9", "AMO", 7, 9))),
        OtKingEntry("k_uzziah", "Uzziah (Azariah)", "Judah", "c. 792–740 BCE", 52, 792, 740, "Faithful / Struck", "Long prosperity; Isaiah called in year of his death", "Isaiah, Hosea", false, "2 Chr 26; Isa 6:1", listOf(RefCitation("Isa 6:1", "ISA", 6, 1))),
        OtKingEntry("k_ahaz", "Ahaz", "Judah", "c. 735–715 BCE", 16, 735, 715, "Unfaithful", "Appealed to Assyria; received Immanuel sign", "Isaiah, Micah", false, "2 Kgs 16; Isa 7", listOf(RefCitation("Isa 7:10-14", "ISA", 7, 10))),
        OtKingEntry("k_hoshea", "Hoshea", "Israel", "c. 732–722 BCE", 9, 732, 722, "Unfaithful", "Final northern king; Samaria fell to Assyria (722 BCE)", "Hosea", false, "2 Kgs 17; Assyrian Annals", listOf(RefCitation("2 Kgs 17:6", "2KI", 17, 6))),
        OtKingEntry("k_hezekiah", "Hezekiah", "Judah", "c. 715–686 BCE", 29, 715, 686, "Faithful", "Major reform; Siloam Tunnel; survived Sennacherib", "Isaiah, Micah", true, "2 Kgs 18–20; Taylor Prism", listOf(RefCitation("2 Kgs 18:5", "2KI", 18, 5))),
        OtKingEntry("k_manasseh", "Manasseh", "Judah", "c. 697–642 BCE", 55, 697, 642, "Unfaithful / Repented", "Longest reign; later humbled & repented (2 Chr 33)", "Prophets", false, "2 Kgs 21; 2 Chr 33", listOf(RefCitation("2 Chr 33:12-13", "2CH", 33, 12))),
        OtKingEntry("k_josiah", "Josiah", "Judah", "c. 640–609 BCE", 31, 640, 609, "Faithful", "Discovered Book of the Law; sweeping covenant reform", "Jeremiah, Zephaniah, Huldah", false, "2 Kgs 22–23", listOf(RefCitation("2 Kgs 22:8", "2KI", 22, 8))),
        OtKingEntry("k_jehoiachin", "Jehoiachin", "Judah", "597 BCE", 1, 597, 597, "Unfaithful", "Exiled to Babylon; rations confirmed on tablets", "Jeremiah, Ezekiel", false, "2 Kgs 24; Ration Tablets", listOf(RefCitation("2 Kgs 24:12", "2KI", 24, 12))),
        OtKingEntry("k_zedekiah", "Zedekiah", "Judah", "597–586 BCE", 11, 597, 586, "Unfaithful", "Final king of Judah; Jerusalem fell in 586 BCE", "Jeremiah, Ezekiel", false, "2 Kgs 25; Babylonian Chronicle", listOf(RefCitation("2 Kgs 25:7", "2KI", 25, 7)))
    )

    val familyTrees: List<FamilyTreeBranch> = listOf(
        FamilyTreeBranch(
            id = "ft_abraham", title = "Abraham's Family", subtitle = "Genesis 11–25",
            description = "From Terah in Ur to the covenant household of Abraham, Sarah, Hagar, and Keturah.",
            note = "Covenant promise passed through Isaac; Ishmael also received a blessing of great nations.",
            source = "Genesis 11:27–25:18",
            members = listOf(
                FamilyTreeMember("ab_terah", "Terah", 0, "Father", "Root", "Led family from Ur to Haran.", listOf(RefCitation("Gen 11:31", "GEN", 11, 31))),
                FamilyTreeMember("ab_abraham", "Abraham & Sarah", 1, "Patriarch & Matriarch", "Son of Terah", "Called to bless all nations.", listOf(RefCitation("Gen 12:1-3", "GEN", 12, 1))),
                FamilyTreeMember("ab_nahor", "Nahor & Haran", 1, "Brothers", "Sons of Terah", "Ancestors of Rebekah and Lot.", listOf(RefCitation("Gen 11:27", "GEN", 11, 27))),
                FamilyTreeMember("ab_ishmael", "Ishmael", 2, "Firstborn Son", "Son via Hagar", "Blessed to become a great nation.", listOf(RefCitation("Gen 16:15", "GEN", 16, 15))),
                FamilyTreeMember("ab_isaac", "Isaac", 2, "Son of Promise", "Son via Sarah", "Born in Abraham's old age.", listOf(RefCitation("Gen 21:3", "GEN", 21, 3)))
            )
        ),
        FamilyTreeBranch(
            id = "ft_isaac", title = "Isaac's Family", subtitle = "Genesis 24–27",
            description = "Union of Isaac and Rebekah, parents of twin sons Esau and Jacob.",
            note = "Rebekah came from Nahor's branch in Paddan-aram.",
            source = "Genesis 24–27",
            members = listOf(
                FamilyTreeMember("is_isaac", "Isaac & Rebekah", 0, "Parents", "Son of Abraham", "Twenty-year prayer answered with twins.", listOf(RefCitation("Gen 25:21", "GEN", 25, 21))),
                FamilyTreeMember("is_esau", "Esau (Edom)", 1, "Firstborn Twin", "Son of Isaac", "Ancestor of the Edomites.", listOf(RefCitation("Gen 25:25", "GEN", 25, 25))),
                FamilyTreeMember("is_jacob", "Jacob (Israel)", 1, "Second Twin", "Son of Isaac", "Carried covenant blessing forward.", listOf(RefCitation("Gen 25:26", "GEN", 25, 26)))
            )
        ),
        FamilyTreeBranch(
            id = "ft_jacob", title = "Jacob's Family", subtitle = "Genesis 29–35",
            description = "Jacob's wives Leah and Rachel, their handmaids Bilhah and Zilpah, and his children.",
            note = "Jacob was renamed Israel at Peniel after wrestling with God.",
            source = "Genesis 29–35",
            members = listOf(
                FamilyTreeMember("jc_jacob", "Jacob (Israel)", 0, "Patriarch", "Renamed Israel", "Father of the twelve tribes.", listOf(RefCitation("Gen 32:28", "GEN", 32, 28))),
                FamilyTreeMember("jc_leah", "Leah", 1, "Wife", "Mother of 6 sons", "Reuben, Simeon, Levi, Judah, Issachar, Zebulun (+ Dinah).", listOf(RefCitation("Gen 29:32-35", "GEN", 29, 32))),
                FamilyTreeMember("jc_rachel", "Rachel", 1, "Wife", "Mother of 2 sons", "Joseph and Benjamin.", listOf(RefCitation("Gen 30:22-24", "GEN", 30, 22))),
                FamilyTreeMember("jc_bilhah", "Bilhah", 1, "Rachel's Maid", "Mother of 2 sons", "Dan and Naphtali.", listOf(RefCitation("Gen 30:5-8", "GEN", 30, 5))),
                FamilyTreeMember("jc_zilpah", "Zilpah", 1, "Leah's Maid", "Mother of 2 sons", "Gad and Asher.", listOf(RefCitation("Gen 30:9-13", "GEN", 30, 9)))
            )
        ),
        FamilyTreeBranch(
            id = "ft_tribes", title = "Twelve Tribes of Israel", subtitle = "Genesis 48–49; Numbers 1",
            description = "Tribal inheritances and vocational roles descending from Jacob's sons.",
            note = "Joseph received a double portion through Ephraim and Manasseh while Levi served the sanctuary.",
            source = "Genesis 49; Numbers 1–2",
            members = listOf(
                FamilyTreeMember("tr_judah", "Judah", 0, "Royal Tribe", "4th of Leah", "Line of David and the Messiah.", listOf(RefCitation("Gen 49:10", "GEN", 49, 10))),
                FamilyTreeMember("tr_levi", "Levi", 0, "Priestly Tribe", "3rd of Leah", "Aaron, Moses, and sanctuary ministers.", listOf(RefCitation("Num 3:6", "NUM", 3, 6))),
                FamilyTreeMember("tr_joseph", "Ephraim & Manasseh", 0, "Double Portion", "Sons of Joseph", "Major northern landholders.", listOf(RefCitation("Gen 48:5", "GEN", 48, 5))),
                FamilyTreeMember("tr_benjamin", "Benjamin", 0, "Youngest Tribe", "2nd of Rachel", "Tribe of King Saul and Apostle Paul.", listOf(RefCitation("Phil 3:5", "PHP", 3, 5))),
                FamilyTreeMember("tr_others1", "Reuben · Simeon · Issachar · Zebulun", 1, "Leah Tribes", "Sons of Leah", "East Jordan, south, and Jezreel/Galilee.", listOf(RefCitation("Gen 49:3-15", "GEN", 49, 3))),
                FamilyTreeMember("tr_others2", "Dan · Naphtali · Gad · Asher", 1, "Northern & East", "Bilhah & Zilpah", "Coastal, Galilean, and Transjordan allotments.", listOf(RefCitation("Gen 49:16-21", "GEN", 49, 16)))
            )
        ),
        FamilyTreeBranch(
            id = "ft_david", title = "David's Royal Lineage", subtitle = "Ruth 4; 2 Samuel 7; 1 Chronicles 3",
            description = "From Judah through Boaz and Ruth to King David, Solomon, and post-exilic Zerubbabel.",
            note = "Highlights the inclusion of faithful Gentile women like Ruth and Rahab in the royal ancestry.",
            source = "Ruth 4:18-22; Matthew 1:5-12",
            members = listOf(
                FamilyTreeMember("dv_perez", "Perez & Salmon", 0, "Judah Line", "Judah → Perez", "Salmon married Rahab of Jericho.", listOf(RefCitation("Matt 1:3-5", "MAT", 1, 3))),
                FamilyTreeMember("dv_boaz", "Boaz & Ruth", 1, "Kinsman-Redeemer", "Great-grandparents", "Moabite loyalty honored in Israel's royal line.", listOf(RefCitation("Ruth 4:13-17", "RUT", 4, 13))),
                FamilyTreeMember("dv_jesse", "Obed → Jesse", 2, "Bethlehemite", "Grandfather & Father", "Isaiah predicts a 'shoot from Jesse'.", listOf(RefCitation("Isa 11:1", "ISA", 11, 1))),
                FamilyTreeMember("dv_david", "King David", 3, "King of Israel", "Youngest son of Jesse", "Recipient of the eternal throne covenant.", listOf(RefCitation("2 Sam 7:12-16", "2SA", 7, 12))),
                FamilyTreeMember("dv_solomon", "Solomon → Hezekiah → Josiah", 4, "Judah Kings", "Legal Royal Line", "Continued through exile to Zerubbabel.", listOf(RefCitation("Matt 1:6-12", "MAT", 1, 6)))
            )
        ),
        FamilyTreeBranch(
            id = "ft_jesus", title = "Jesus' Genealogies (Matt 1 vs. Luke 3)", subtitle = "Matthew 1:1–17 & Luke 3:23–38",
            description = "Side-by-side comparison of Matthew's royal/legal lineage from Abraham and Luke's universal lineage back to Adam.",
            note = "Christian traditions commonly explain the divergence after David (Solomon vs. Nathan) as legal/Joseph line vs. biological/Mary line, or levirate marriage.",
            source = "Matthew 1; Luke 3",
            members = listOf(
                FamilyTreeMember("js_origin", "Adam → Abraham → David", 0, "Shared Anchor", "Luke starts at Adam", "Matthew emphasizes Israel's covenant; Luke emphasizes all humanity.", listOf(RefCitation("Matt 1:1-2", "MAT", 1, 1), RefCitation("Luke 3:38", "LUK", 3, 38))),
                FamilyTreeMember("js_matt", "Matthew: David → Solomon → Jacob → Joseph", 1, "Royal / Legal", "Through Solomon", "Structured in three symbolic groups of fourteen generations.", listOf(RefCitation("Matt 1:6-16", "MAT", 1, 6))),
                FamilyTreeMember("js_luke", "Luke: David → Nathan → Heli → Joseph", 1, "Alternative Branch", "Through Nathan", "Traces ascending order 'as was supposed' of Joseph.", listOf(RefCitation("Luke 3:23-31", "LUK", 3, 23))),
                FamilyTreeMember("js_jesus", "Jesus the Messiah", 2, "Fulfillment", "Born of Mary", "Unites Davidic kingship with universal humanity.", listOf(RefCitation("Luke 1:32-33", "LUK", 1, 32)))
            )
        )
    )

    val characterRelations: List<CharacterRelation> = listOf(
        CharacterRelation("cr_1", "Abraham", "Sarah", "Spouses & Co-heirs", "Patriarchs", "Walked together from Ur to Canaan awaiting the promised son Isaac.", listOf(RefCitation("Gen 17:15-16", "GEN", 17, 15))),
        CharacterRelation("cr_2", "Moses", "Aaron & Miriam", "Siblings & Co-leaders", "Exodus", "Brother and sister who partnered with Moses in leadership, worship, and intercession.", listOf(RefCitation("Mic 6:4", "MIC", 6, 4))),
        CharacterRelation("cr_3", "Moses", "Joshua", "Mentor → Successor", "Wilderness", "Joshua served as Moses' aide and later led Israel across the Jordan.", listOf(RefCitation("Deut 34:9", "DEU", 34, 9))),
        CharacterRelation("cr_4", "Ruth", "Naomi", "Mother/Daughter-in-law", "Judges", "Model of loyal hesed love: 'Where you go I will go, and your God my God.'", listOf(RefCitation("Ruth 1:16", "RUT", 1, 16))),
        CharacterRelation("cr_5", "David", "Jonathan", "Covenant Friends", "Monarchy", "Selfless loyalty protecting David even at the cost of Jonathan's royal claim.", listOf(RefCitation("1 Sam 18:3", "1SA", 18, 3))),
        CharacterRelation("cr_6", "Elijah", "Elisha", "Prophetic Mentor", "Divided Kingdom", "Elisha received a double portion of Elijah's prophetic spirit.", listOf(RefCitation("2 Kgs 2:9-15", "2KI", 2, 9))),
        CharacterRelation("cr_7", "Ezra", "Nehemiah", "Co-reformers", "Restoration", "Ezra renewed Torah instruction while Nehemiah rebuilt Jerusalem's walls.", listOf(RefCitation("Neh 8:1-2", "NEH", 8, 1))),
        CharacterRelation("cr_8", "Jesus", "Peter", "Rabbi → Apostle", "Gospels", "Fisherman renamed Cephas ('rock'), restored after denial to shepherd the flock.", listOf(RefCitation("John 21:15-17", "JHN", 21, 15))),
        CharacterRelation("cr_9", "Jesus", "Mary Magdalene", "Healed Witness", "Gospels", "Healed of seven demons; first eyewitness commissioned to proclaim the resurrection.", listOf(RefCitation("John 20:16-18", "JHN", 20, 16))),
        CharacterRelation("cr_10", "Paul", "Barnabas", "Missionary Partners", "Early Church", "Barnabas vouched for newly converted Saul and launched the first mission.", listOf(RefCitation("Acts 9:27", "ACT", 9, 27), RefCitation("Acts 13:2", "ACT", 13, 2))),
        CharacterRelation("cr_11", "Paul", "Timothy", "Mentor → Spiritual Son", "Apostolic", "Trusted co-worker serving churches in Philippi, Corinth, and Ephesus.", listOf(RefCitation("1 Tim 1:2", "1TI", 1, 2))),
        CharacterRelation("cr_12", "Paul", "Priscilla & Aquila", "Tentmaking Co-workers", "Apostolic", "Married teaching couple who risked their lives and instructed Apollos.", listOf(RefCitation("Acts 18:26", "ACT", 18, 26), RefCitation("Rom 16:3-4", "ROM", 16, 3)))
    )

    val prophecies: List<ProphecyFulfilmentItem> = listOf(
        ProphecyFulfilmentItem("p_seed", "Offspring of the Woman", "Redemption", "Promise that the woman's seed will crush the serpent's head.", "Paul sees Christ's victory fulfilling this primeval promise.", "Theological / typological reading in Christian tradition.", "Gen 3:15; Gal 4:4", listOf(RefCitation("Gen 3:15", "GEN", 3, 15)), listOf(RefCitation("Gal 4:4", "GAL", 4, 4))),
        ProphecyFulfilmentItem("p_abraham", "Blessing for All Nations", "Covenant", "Through Abraham's offspring all families on earth will be blessed.", "Applied directly to the global gospel in Galatians.", "NT treats Christ as the singular covenant seed.", "Gen 12:3; Gal 3:8,16", listOf(RefCitation("Gen 12:3", "GEN", 12, 3)), listOf(RefCitation("Gal 3:8", "GAL", 3, 8))),
        ProphecyFulfilmentItem("p_judah", "Scepter from Judah", "Kingship", "Royal authority will remain with Judah until 'Shiloh' comes.", "Revelation invokes the Lion of the tribe of Judah.", "Historic messianic expectation in Second Temple Judaism.", "Gen 49:10; Rev 5:5", listOf(RefCitation("Gen 49:10", "GEN", 49, 10)), listOf(RefCitation("Rev 5:5", "REV", 5, 5))),
        ProphecyFulfilmentItem("p_david", "Eternal Throne of David", "Davidic Covenant", "God promises David an heir whose kingdom endures forever.", "Gabriel announces Jesus will reign on David's throne.", "Direct covenant fulfillment motif in Luke 1.", "2 Sam 7:12-16; Luke 1:32", listOf(RefCitation("2 Sam 7:12-16", "2SA", 7, 12)), listOf(RefCitation("Luke 1:32-33", "LUK", 1, 32))),
        ProphecyFulfilmentItem("p_bethlehem", "Ruler from Bethlehem", "Birthplace", "From tiny Bethlehem Ephrathah will arise a ruler over Israel.", "Quoted by chief priests to Herod regarding Jesus' birth.", "Explicitly cited as messianic prediction in Matthew 2.", "Mic 5:2; Matt 2:5-6", listOf(RefCitation("Mic 5:2", "MIC", 5, 2)), listOf(RefCitation("Matt 2:6", "MAT", 2, 6))),
        ProphecyFulfilmentItem("p_emmanuel", "Immanuel Sign", "Incarnation", "Sign of a child named Immanuel ('God with us') given to Ahaz.", "Matthew cites the Greek Septuagint ('parthenos') for Jesus' birth.", "Scholars distinguish Ahaz's immediate 8th-c. context from Matthew's fuller Christological reading.", "Isa 7:14; Matt 1:22-23", listOf(RefCitation("Isa 7:14", "ISA", 7, 14)), listOf(RefCitation("Matt 1:23", "MAT", 1, 23))),
        ProphecyFulfilmentItem("p_isa9", "Prince of Peace", "Kingdom", "A child born to bring endless peace and justice upon David's throne.", "Echoed in the angels' proclamation to shepherds in Luke 2.", "Messianic hope across Jewish & Christian reading.", "Isa 9:6-7; Luke 2:11", listOf(RefCitation("Isa 9:6-7", "ISA", 9, 6)), listOf(RefCitation("Luke 2:11", "LUK", 2, 11))),
        ProphecyFulfilmentItem("p_servant", "Suffering Servant", "Atonement", "Pierced for transgressions and silent like a lamb led to slaughter.", "Applied explicitly to Jesus by Philip (Acts 8) and Peter (1 Pet 2).", "In Jewish tradition sometimes read collectively as faithful Israel; NT reads it personally of Jesus.", "Isa 53:4-7; Acts 8:32-35", listOf(RefCitation("Isa 53:4-7", "ISA", 53, 4)), listOf(RefCitation("Acts 8:32-35", "ACT", 8, 32), RefCitation("1 Pet 2:24", "1PE", 2, 24))),
        ProphecyFulfilmentItem("p_donkey", "Gentle King on a Donkey", "Humility", "Zion's righteous king enters humbly riding on a colt.", "Cited in Matthew and John during the Triumphal Entry.", "Contrasts peaceful kingship with Roman war horses.", "Zech 9:9; Matt 21:4-5", listOf(RefCitation("Zech 9:9", "ZEC", 9, 9)), listOf(RefCitation("Matt 21:4-5", "MAT", 21, 4))),
        ProphecyFulfilmentItem("p_newcov", "New Covenant on Hearts", "Forgiveness", "God promises Torah written on hearts and sins remembered no more.", "Jesus invokes it at the Last Supper; Hebrews 8 quotes it in full.", "Core bridge between OT promise and NT grace.", "Jer 31:31-34; Heb 8:8", listOf(RefCitation("Jer 31:31-34", "JER", 31, 31)), listOf(RefCitation("Heb 8:8-12", "HEB", 8, 8))),
        ProphecyFulfilmentItem("p_ps22", "Psalm of Abandonment & Praise", "Passion", "Davidic lament crying 'My God, my God' and describing divided garments.", "Quoted directly on the cross and at the foot of the cross.", "Liturgical lament reused in Gospel passion narratives.", "Ps 22:1,18; John 19:24", listOf(RefCitation("Ps 22:1", "PSA", 22, 1), RefCitation("Ps 22:18", "PSA", 22, 18)), listOf(RefCitation("Matt 27:46", "MAT", 27, 46), RefCitation("John 19:24", "JHN", 19, 24))),
        ProphecyFulfilmentItem("p_spirit", "Spirit Poured Out", "Pentecost", "God's Spirit poured out on all people—sons, daughters, young, and old.", "Peter cites Joel 2 verbatim to explain Pentecost.", "Universalizes prophetic empowerment to the whole Church.", "Joel 2:28-32; Acts 2:16", listOf(RefCitation("Joel 2:28-32", "JOL", 2, 28)), listOf(RefCitation("Acts 2:16-21", "ACT", 2, 16)))
    )

    val events: List<HistoricalEventRecord> = listOf(
        HistoricalEventRecord("ev_creation", "Creation & Noahic Covenant", "e_creation", "Pre-history / Traditional", "ur", listOf("God", "Adam", "Eve", "Noah"), "Scripture opens with God ordering a good cosmos and renewing mercy with Noah after judgment.", true, "Primeval narratives transcend fixed calendar dating.", "Genesis 1–9", listOf("ev_abraham"), listOf(RefCitation("Gen 1:1", "GEN", 1, 1), RefCitation("Gen 9:13", "GEN", 9, 13))),
        HistoricalEventRecord("ev_abraham", "Call of Abraham", "e_patriarchs", "c. 2000–1700 BCE (approx.)", "haran", listOf("Abraham", "Sarah"), "Abraham leaves Haran trusting God's promise of land, descendants, and blessing to all nations.", true, "Approximate Middle Bronze Age date.", "Genesis 12:1-4", listOf("ev_creation", "ev_joseph", "ev_council"), listOf(RefCitation("Gen 12:1-4", "GEN", 12, 1))),
        HistoricalEventRecord("ev_joseph", "Joseph in Egypt", "e_patriarchs", "c. 1870–1700 BCE (approx.)", "egypt", listOf("Joseph", "Jacob", "Judah"), "God turns betrayal into rescue as Jacob's family survives famine in Goshen.", true, "Exact Egyptian dynasty placement varies across scholarship.", "Genesis 37–50", listOf("ev_abraham", "ev_exodus"), listOf(RefCitation("Gen 50:20", "GEN", 50, 20))),
        HistoricalEventRecord("ev_exodus", "The Exodus & Passover", "e_exodus", "c. 1446 or 1260 BCE (debated)", "egypt", listOf("Moses", "Aaron", "Miriam"), "Israel is delivered from bondage in Egypt during the foundational Passover night.", true, "Exact century debated (Amenhotep II vs. Ramesses II).", "Exodus 12–14", listOf("ev_joseph", "ev_sinai", "ev_resurrection"), listOf(RefCitation("Exod 12:12-13", "EXO", 12, 12))),
        HistoricalEventRecord("ev_sinai", "Covenant at Mount Sinai", "e_wilderness", "c. 1446 or 1260 BCE (debated)", "sinai", listOf("Moses", "Israel"), "Giving of the Ten Commandments and instructions for the Tabernacle dwelling.", true, "Site of Mt. Sinai remains provisionally identified.", "Exodus 19–24", listOf("ev_exodus", "ev_pentecost"), listOf(RefCitation("Exod 20:1-17", "EXO", 20, 1))),
        HistoricalEventRecord("ev_judges", "Era of Judges & Ruth", "e_judges", "c. 1200–1050 BCE (approx.)", "bethlehem", listOf("Deborah", "Gideon", "Ruth", "Boaz"), "Decentralized tribal leadership alongside Ruth's loyalty in Bethlehem leading to David.", true, "Judges likely overlapped across different tribes.", "Judges; Ruth", listOf("ev_temple1"), listOf(RefCitation("Judg 2:16", "JDG", 2, 16), RefCitation("Ruth 4:13", "RUT", 4, 13))),
        HistoricalEventRecord("ev_temple1", "Dedication of Solomon's Temple", "e_united", "c. 960 BCE", "jerusalem", listOf("Solomon", "Priests"), "First permanent sanctuary on Mount Moriah in Jerusalem.", false, "Widely dated mid-10th century BCE.", "1 Kings 6–8", listOf("ev_fall586", "ev_cyrus", "ev_temple70"), listOf(RefCitation("1 Kgs 8:27-30", "1KI", 8, 27))),
        HistoricalEventRecord("ev_samaria722", "Fall of Samaria (Israel)", "e_divided", "722 BCE", "samaria", listOf("Hoshea", "Sargon II"), "Assyria conquers the Northern Kingdom after years of covenant unfaithfulness.", false, "Firmly verified by Assyrian royal inscriptions.", "2 Kings 17:6; Khorsabad Annals", listOf("ev_fall586"), listOf(RefCitation("2 Kgs 17:6", "2KI", 17, 6))),
        HistoricalEventRecord("ev_fall586", "Destruction of Jerusalem", "e_exile", "586 BCE", "jerusalem", listOf("Zedekiah", "Nebuchadnezzar", "Jeremiah"), "Babylon burns the First Temple and exiles Judah's leaders.", false, "Anchored in Babylonian Chronicles (587/586 BCE).", "2 Kings 25; Jeremiah 39", listOf("ev_temple1", "ev_samaria722", "ev_cyrus"), listOf(RefCitation("2 Kgs 25:8-11", "2KI", 25, 8))),
        HistoricalEventRecord("ev_cyrus", "Edict of Cyrus & Return", "e_return", "538 BCE", "babylon", listOf("Cyrus", "Zerubbabel", "Ezra"), "Persia permits exiled communities to return home and rebuild the Jerusalem Temple.", false, "Corroborated by the Cyrus Cylinder (British Museum).", "Ezra 1; Cyrus Cylinder", listOf("ev_fall586", "ev_lxx"), listOf(RefCitation("Ezra 1:1-3", "EZR", 1, 1))),
        HistoricalEventRecord("ev_lxx", "Septuagint & Dead Sea Scrolls", "e_intertestamental", "c. 250–100 BCE", "egypt", listOf("Jewish Scholars"), "Hebrew Scriptures translated into Koine Greek (LXX), preparing the linguistic world of the New Testament.", false, "Documented by the Letter of Aristeas & Qumran finds.", "Historical context (used in NT quotes)", listOf("ev_cyrus", "ev_jesus_birth"), listOf(RefCitation("Gal 4:4", "GAL", 4, 4))),
        HistoricalEventRecord("ev_jesus_birth", "Birth of Jesus in Bethlehem", "e_jesus", "c. 6–4 BCE", "bethlehem", listOf("Jesus", "Mary", "Joseph"), "The Word becomes flesh during the reign of Herod the Great.", true, "Placed prior to Herod's death in 4 BCE.", "Matthew 2; Luke 2", listOf("ev_resurrection", "ev_lxx"), listOf(RefCitation("Luke 2:4-7", "LUK", 2, 4))),
        HistoricalEventRecord("ev_resurrection", "Crucifixion & Resurrection", "e_jesus", "c. 30 or 33 CE", "jerusalem", listOf("Jesus", "Peter", "Mary Magdalene", "Pilate"), "Cornerstone event of Christian faith during Passover week under Pontius Pilate.", true, "Nisan 14/15 calendar astronomy favors 30 CE or 33 CE.", "All 4 Gospels; Tacitus Annals 15.44", listOf("ev_exodus", "ev_pentecost", "ev_jesus_birth"), listOf(RefCitation("Matt 28:6", "MAT", 28, 6), RefCitation("1 Cor 15:3-6", "1CO", 15, 3))),
        HistoricalEventRecord("ev_pentecost", "Pentecost in Jerusalem", "e_early_church", "c. 30 or 33 CE", "jerusalem", listOf("Peter", "Apostles", "Pilgrims"), "Holy Spirit empowers believers to proclaim the gospel across languages and nations.", false, "Occurs 50 days after Passover.", "Acts 2", listOf("ev_sinai", "ev_resurrection", "ev_council"), listOf(RefCitation("Acts 2:1-4", "ACT", 2, 1))),
        HistoricalEventRecord("ev_council", "Jerusalem Council", "e_early_church", "c. 48–49 CE", "jerusalem", listOf("James", "Peter", "Paul", "Barnabas"), "Historic decision affirming Gentile believers enter God's family by grace through faith.", false, "Dated between Paul's 1st and 2nd journeys.", "Acts 15; Galatians 2", listOf("ev_abraham", "ev_pentecost", "ev_gallio"), listOf(RefCitation("Acts 15:19", "ACT", 15, 19))),
        HistoricalEventRecord("ev_gallio", "Paul Before Gallio in Corinth", "e_apostolic", "c. 51–52 CE", "corinth", listOf("Paul", "Gallio"), "Key external anchor synchronizing New Testament chronology with Roman proconsular records.", false, "Fixed by the Delphi Inscription honoring Gallio.", "Acts 18:12; Delphi Inscription", listOf("ev_council", "ev_temple70"), listOf(RefCitation("Acts 18:12-17", "ACT", 18, 12))),
        HistoricalEventRecord("ev_temple70", "Second Temple Destroyed", "e_apostolic", "70 CE", "jerusalem", listOf("Titus", "Roman Legions"), "Cataclysmic historical turning point recorded by Josephus and anticipated in the Gospels.", false, "Firmly dated by Roman & Jewish records.", "Josephus (Jewish War); Luke 21:6", listOf("ev_temple1", "ev_gallio"), listOf(RefCitation("Luke 21:5-6", "LUK", 21, 5)))
    )

    val eventById: Map<String, HistoricalEventRecord> = events.associateBy { it.id }
}
