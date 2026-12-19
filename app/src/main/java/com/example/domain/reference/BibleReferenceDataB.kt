package com.example.domain.reference

/**
 * Verifiable Biblical Timeline, Miracles Directory, and Parables Directory.
 * Note: Earlier ancient dates are marked as approximate/traditional per standard scholarship.
 */
object BibleReferenceDataB {

    val timeline: List<TimelineEntry> = listOf(
        TimelineEntry("t_creation", "Primeval History", "Traditional / Pre-history", "Creation & The Flood", "Genesis opens with the creation of heaven and earth, human beginnings, and the covenant with Noah.", listOf(RefCitation("Gen 1:1", "GEN", 1, 1), RefCitation("Gen 9:13", "GEN", 9, 13))),
        TimelineEntry("t_patriarchs", "Patriarchal Era", "c. 2000–1700 BCE (approx.)", "Abraham, Isaac, Jacob & Joseph", "Promise of land and blessing given to Abraham; family settles in Egypt under Joseph.", listOf(RefCitation("Gen 12:1-3", "GEN", 12, 1), RefCitation("Gen 46:6", "GEN", 46, 6))),
        TimelineEntry("t_exodus", "Exodus & Wilderness", "c. 1446 or 1260 BCE (debated)", "Liberation & Sinai Covenant", "Israel departs Egypt under Moses, receives the Torah at Sinai, and journeys toward Canaan.", listOf(RefCitation("Exod 12:41", "EXO", 12, 41), RefCitation("Exod 20:1-17", "EXO", 20, 1))),
        TimelineEntry("t_judges", "Settlement & Judges", "c. 1200–1050 BCE (approx.)", "Canaan & Period of Judges", "Joshua leads Israel into Canaan; cyclical period of judges from Othniel through Samuel.", listOf(RefCitation("Josh 1:1-9", "JOS", 1, 1), RefCitation("Judg 2:16", "JDG", 2, 16))),
        TimelineEntry("t_united", "United Monarchy", "c. 1050–930 BCE", "Saul, David & Solomon", "Establishment of the monarchy, capture of Jerusalem (~1000 BCE), and construction of Solomon's Temple (~960 BCE).", listOf(RefCitation("2 Sam 5:4", "2SA", 5, 4), RefCitation("1 Kgs 6:1", "1KI", 6, 1))),
        TimelineEntry("t_divided", "Divided Kingdom", "c. 930–586 BCE", "Israel (North) & Judah (South)", "Kingdom splits; Assyria destroys Samaria (722 BCE); Babylon destroys Jerusalem & Temple (586 BCE).", listOf(RefCitation("1 Kgs 12:16", "1KI", 12, 16), RefCitation("2 Kgs 17:6", "2KI", 17, 6), RefCitation("2 Kgs 25:9", "2KI", 25, 9))),
        TimelineEntry("t_return", "Exile & Restoration", "538–c. 430 BCE", "Return & Second Temple", "Edict of Cyrus (538 BCE) allows return; Temple rebuilt (516 BCE); Nehemiah rebuilds Jerusalem's walls (c. 445 BCE).", listOf(RefCitation("Ezra 1:1-3", "EZR", 1, 1), RefCitation("Ezra 6:15", "EZR", 6, 15), RefCitation("Neh 6:15", "NEH", 6, 15))),
        TimelineEntry("t_jesus", "Life of Jesus", "c. 6/4 BCE – 30/33 CE", "Incarnation, Ministry & Resurrection", "Birth in Bethlehem, Galilean ministry, crucifixion under Pontius Pilate, and resurrection.", listOf(RefCitation("Luke 2:1-7", "LUK", 2, 1), RefCitation("Matt 28:6", "MAT", 28, 6))),
        TimelineEntry("t_acts", "Early Church & Epistles", "c. 30–68 CE", "Pentecost & Apostolic Mission", "Birth of the church in Jerusalem, Paul's missionary journeys across Asia Minor, Greece, and Rome.", listOf(RefCitation("Acts 2:1-4", "ACT", 2, 1), RefCitation("Acts 28:30", "ACT", 28, 30))),
        TimelineEntry("t_rev", "Late Apostolic Era", "c. 70–96 CE", "John's Writings & Revelation", "Jerusalem Temple destroyed (70 CE); traditional dating of John's Gospel, letters, and Revelation on Patmos.", listOf(RefCitation("Rev 1:9", "REV", 1, 9), RefCitation("Rev 21:1", "REV", 21, 1)))
    )

    val miracles: List<ReferenceEntry> = listOf(
        ReferenceEntry("m_red_sea", "Parting of the Red Sea", "Old Testament", "God parts the waters so Israel crosses on dry ground from Egypt.", "Exodus", listOf(RefCitation("Exod 14:21-22", "EXO", 14, 21))),
        ReferenceEntry("m_manna", "Manna & Quail in Wilderness", "Old Testament", "Sustaining provision during Israel's desert journey.", "Exodus", listOf(RefCitation("Exod 16:13-15", "EXO", 16, 13))),
        ReferenceEntry("m_carmel", "Fire on Mount Carmel", "Old Testament", "Fire falls in response to Elijah's prayer, vindicating the Lord before Israel.", "1 Kings", listOf(RefCitation("1 Kgs 18:38", "1KI", 18, 38))),
        ReferenceEntry("m_naaman", "Healing of Naaman", "Old Testament", "Syrian commander healed of leprosy after washing seven times in the Jordan per Elisha's word.", "2 Kings", listOf(RefCitation("2 Kgs 5:14", "2KI", 5, 14))),
        ReferenceEntry("m_cana", "Water Turned into Wine", "Jesus · Nature", "First recorded sign in John's Gospel at the wedding in Cana.", "John", listOf(RefCitation("John 2:1-11", "JHN", 2, 1))),
        ReferenceEntry("m_official", "Healing the Official's Son", "Jesus · Healing", "Jesus heals a royal official's dying son from a distance.", "John", listOf(RefCitation("John 4:46-54", "JHN", 4, 46))),
        ReferenceEntry("m_catch", "Miraculous Catch of Fish", "Jesus · Nature", "Peter obeys Jesus' command to cast nets in deep water and hauls in an overflowing catch.", "Luke", listOf(RefCitation("Luke 5:1-11", "LUK", 5, 1))),
        ReferenceEntry("m_paralytic", "Healing of the Paralytic", "Jesus · Healing", "Lowered through a roof in Capernaum; Jesus forgives his sins and restores his walk.", "Synoptics", listOf(RefCitation("Mark 2:1-12", "MRK", 2, 1), RefCitation("Matt 9:2", "MAT", 9, 2))),
        ReferenceEntry("m_storm", "Calming the Storm", "Jesus · Nature", "Jesus rebukes wind and waves on the Sea of Galilee, bringing immediate calm.", "Synoptics", listOf(RefCitation("Mark 4:35-41", "MRK", 4, 35), RefCitation("Luke 8:22-25", "LUK", 8, 22))),
        ReferenceEntry("m_jairus", "Raising Jairus' Daughter", "Jesus · Resurrection", "Jesus restores the 12-year-old daughter of a synagogue leader to life.", "Synoptics", listOf(RefCitation("Mark 5:35-43", "MRK", 5, 35))),
        ReferenceEntry("m_woman", "Healing the Bleeding Woman", "Jesus · Healing", "A woman suffering for twelve years is instantly healed upon touching Jesus' cloak in faith.", "Synoptics", listOf(RefCitation("Mark 5:25-34", "MRK", 5, 25))),
        ReferenceEntry("m_5000", "Feeding of the 5,000", "Jesus · Provision", "Five loaves and two fish multiplied to feed five thousand men besides women and children. Recorded in all four Gospels.", "All 4 Gospels", listOf(RefCitation("Matt 14:13-21", "MAT", 14, 13), RefCitation("Mark 6:30-44", "MRK", 6, 30), RefCitation("Luke 9:10-17", "LUK", 9, 10), RefCitation("John 6:1-14", "JHN", 6, 1))),
        ReferenceEntry("m_walk", "Walking on Water", "Jesus · Nature", "Jesus approaches the disciples across the stormy Sea of Galilee during the fourth watch.", "Matt/Mark/John", listOf(RefCitation("Matt 14:22-33", "MAT", 14, 22), RefCitation("John 6:16-21", "JHN", 6, 16))),
        ReferenceEntry("m_blind_born", "Healing the Man Born Blind", "Jesus · Healing", "Jesus restores sight at the Pool of Siloam, sparking a debate over spiritual sight.", "John", listOf(RefCitation("John 9:1-12", "JHN", 9, 1))),
        ReferenceEntry("m_lazarus", "Raising of Lazarus", "Jesus · Resurrection", "Jesus calls Lazarus forth after four days in the tomb at Bethany.", "John", listOf(RefCitation("John 11:38-44", "JHN", 11, 38))),
        ReferenceEntry("m_bartimaeus", "Healing of Bartimaeus", "Jesus · Healing", "Blind beggar outside Jericho cries out 'Son of David' and receives his sight.", "Synoptics", listOf(RefCitation("Mark 10:46-52", "MRK", 10, 46))),
        ReferenceEntry("m_lame_gate", "Lame Man at Beautiful Gate", "Acts · Apostolic", "Healed in the name of Jesus Christ by Peter and John entering the Temple.", "Acts", listOf(RefCitation("Acts 3:1-10", "ACT", 3, 1)))
    )

    val parables: List<ReferenceEntry> = listOf(
        ReferenceEntry("pr_sower", "The Sower & the Soils", "Kingdom Growth", "Four soils illustrate varied heart responses to the word of the kingdom.", "Synoptics", listOf(RefCitation("Matt 13:1-23", "MAT", 13, 1), RefCitation("Mark 4:1-20", "MRK", 4, 1), RefCitation("Luke 8:4-15", "LUK", 8, 4))),
        ReferenceEntry("pr_mustard", "The Mustard Seed", "Kingdom Growth", "The smallest seed becomes a sheltering tree, portraying God's expanding reign.", "Synoptics", listOf(RefCitation("Matt 13:31-32", "MAT", 13, 31), RefCitation("Mark 4:30-32", "MRK", 4, 30))),
        ReferenceEntry("pr_treasure", "Hidden Treasure & Pearl", "Kingdom Value", "A person joyfully gives up everything to gain what is supremely priceless.", "Matthew", listOf(RefCitation("Matt 13:44-46", "MAT", 13, 44))),
        ReferenceEntry("pr_samaritan", "The Good Samaritan", "Mercy & Love", "An outsider exemplifies true neighborly mercy toward a wounded traveler.", "Luke", listOf(RefCitation("Luke 10:25-37", "LUK", 10, 25))),
        ReferenceEntry("pr_sheep", "The Lost Sheep", "God's Grace", "A shepherd leaves ninety-nine to recover one lost sheep, rejoicing over repentance.", "Matt / Luke", listOf(RefCitation("Luke 15:1-7", "LUK", 15, 1), RefCitation("Matt 18:12-14", "MAT", 18, 12))),
        ReferenceEntry("pr_coin", "The Lost Coin", "God's Grace", "A woman sweeps her home diligently until she finds a single lost silver coin.", "Luke", listOf(RefCitation("Luke 15:8-10", "LUK", 15, 8))),
        ReferenceEntry("pr_prodigal", "The Prodigal Son", "God's Grace", "A father runs to embrace his returning younger son and urges the older brother to rejoice.", "Luke", listOf(RefCitation("Luke 15:11-32", "LUK", 15, 11))),
        ReferenceEntry("pr_servant", "The Unforgiving Servant", "Forgiveness", "Warns those forgiven an enormous debt to extend mercy to others.", "Matthew", listOf(RefCitation("Matt 18:21-35", "MAT", 18, 21))),
        ReferenceEntry("pr_workers", "Workers in the Vineyard", "Grace & Generosity", "Illustrates God's sovereign generosity rather than human merit.", "Matthew", listOf(RefCitation("Matt 20:1-16", "MAT", 20, 1))),
        ReferenceEntry("pr_pharisee", "Pharisee & Tax Collector", "Humility & Prayer", "The humble tax collector pleading for mercy goes home justified.", "Luke", listOf(RefCitation("Luke 18:9-14", "LUK", 18, 9))),
        ReferenceEntry("pr_virgins", "The Ten Virgins", "Watchfulness", "Urges readiness and enduring faithfulness ahead of the bridegroom's arrival.", "Matthew", listOf(RefCitation("Matt 25:1-13", "MAT", 25, 1))),
        ReferenceEntry("pr_talents", "The Talents", "Stewardship", "Encourages faithful investment of the gifts and responsibilities God entrusts.", "Matthew", listOf(RefCitation("Matt 25:14-30", "MAT", 25, 14))),
        ReferenceEntry("pr_builders", "Two House Builders", "Obedience", "Contrasts building one's life on rock (hearing and doing Jesus' words) versus sand.", "Matt / Luke", listOf(RefCitation("Matt 7:24-27", "MAT", 7, 24), RefCitation("Luke 6:47-49", "LUK", 6, 47)))
    )
}
