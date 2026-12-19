package com.example.domain.reference

/**
 * Verifiable Prophecies Directory (OT promises paired with NT citations as interpreted in the NT),
 * Genealogy Explorer (Matthew 1 / Luke 3 lineages + Twelve Tribes), and Gospel Harmony.
 */
object BibleReferenceDataC {

    val prophecies: List<ReferenceEntry> = listOf(
        ReferenceEntry("pf_seed", "Offspring of the Woman", "Genesis Promise", "Early promise of victory over the serpent.", "Cited in Gal 4:4", listOf(RefCitation("Gen 3:15", "GEN", 3, 15), RefCitation("Gal 4:4", "GAL", 4, 4))),
        ReferenceEntry("pf_abraham", "All Nations Blessed", "Abrahamic Covenant", "Promise that all families of the earth will be blessed through Abraham's offspring.", "Cited in Gal 3:8,16", listOf(RefCitation("Gen 12:3", "GEN", 12, 3), RefCitation("Gal 3:8", "GAL", 3, 8))),
        ReferenceEntry("pf_judah", "Scepter from Judah", "Tribal Blessing", "Jacob's blessing declares lasting royal authority arising from Judah.", "Cited in Rev 5:5", listOf(RefCitation("Gen 49:10", "GEN", 49, 10), RefCitation("Rev 5:5", "REV", 5, 5))),
        ReferenceEntry("pf_david", "Eternal Throne of David", "Davidic Covenant", "Promise to David of a descendant whose kingdom endures forever.", "Cited in Luke 1:32-33", listOf(RefCitation("2 Sam 7:12-16", "2SA", 7, 12), RefCitation("Luke 1:32", "LUK", 1, 32))),
        ReferenceEntry("pf_bethlehem", "Ruler from Bethlehem", "Micah", "Micah identifies Bethlehem Ephrathah as the origin of the coming ruler.", "Cited in Matt 2:5-6", listOf(RefCitation("Mic 5:2", "MIC", 5, 2), RefCitation("Matt 2:6", "MAT", 2, 6))),
        ReferenceEntry("pf_emmanuel", "Immanuel Sign", "Isaiah", "Sign given to Ahaz of a child named Immanuel ('God with us').", "Cited in Matt 1:22-23", listOf(RefCitation("Isa 7:14", "ISA", 7, 14), RefCitation("Matt 1:23", "MAT", 1, 23))),
        ReferenceEntry("pf_wonderful", "Child Born, Prince of Peace", "Isaiah", "Proclaims a righteous king bringing peace without end upon David's throne.", "Isaianic hope", listOf(RefCitation("Isa 9:6-7", "ISA", 9, 6), RefCitation("Luke 2:11", "LUK", 2, 11))),
        ReferenceEntry("pf_servant", "Suffering Servant", "Isaiah 53", "Describes the Servant wounded for transgressions and bringing peace and justification.", "Cited in Acts 8:32-35", listOf(RefCitation("Isa 53:4-7", "ISA", 53, 4), RefCitation("1 Pet 2:24", "1PE", 2, 24))),
        ReferenceEntry("pf_donkey", "Gentle King Entering Zion", "Zechariah", "Zion's king comes righteous and humble, riding on a donkey's colt.", "Cited in Matt 21:4-5", listOf(RefCitation("Zech 9:9", "ZEC", 9, 9), RefCitation("John 12:15", "JHN", 12, 15))),
        ReferenceEntry("pf_new_cov", "The New Covenant", "Jeremiah", "Promise of a covenant written on human hearts with full forgiveness of sins.", "Cited in Heb 8:8-12", listOf(RefCitation("Jer 31:31-34", "JER", 31, 31), RefCitation("Heb 8:8", "HEB", 8, 8))),
        ReferenceEntry("pf_ps22", "Pierced & Divided Garments", "Psalm 22", "Davidic lament quoted directly in the Gospel passion narratives.", "Cited in Matt 27 / John 19", listOf(RefCitation("Ps 22:1", "PSA", 22, 1), RefCitation("Ps 22:18", "PSA", 22, 18), RefCitation("John 19:24", "JHN", 19, 24))),
        ReferenceEntry("pf_spirit", "Spirit Poured Out", "Joel", "Promise of God's Spirit poured out on all flesh; quoted by Peter at Pentecost.", "Cited in Acts 2:16-21", listOf(RefCitation("Joel 2:28-32", "JOL", 2, 28), RefCitation("Acts 2:16", "ACT", 2, 16)))
    )

    val genealogies: List<GenealogyNode> = listOf(
        // Line of Promise: Adam -> Jesus
        GenealogyNode("gn_1", "Line of Promise", "Adam", "First Generation", "Father of Seth; starting point of Luke 3 genealogy.", listOf(RefCitation("Gen 5:3", "GEN", 5, 3), RefCitation("Luke 3:38", "LUK", 3, 38))),
        GenealogyNode("gn_2", "Line of Promise", "Noah", "10th from Adam", "Preserved through the flood with Shem, Ham, and Japheth.", listOf(RefCitation("Gen 5:28-32", "GEN", 5, 28))),
        GenealogyNode("gn_3", "Line of Promise", "Shem", "Son of Noah", "Ancestor of the Semitic line leading to Eber and Abraham.", listOf(RefCitation("Gen 11:10", "GEN", 11, 10))),
        GenealogyNode("gn_4", "Line of Promise", "Abraham", "Father of Faith", "Patriarch with whom God established the covenant of blessing.", listOf(RefCitation("Gen 11:26", "GEN", 11, 26), RefCitation("Matt 1:2", "MAT", 1, 2))),
        GenealogyNode("gn_5", "Line of Promise", "Isaac", "Son of Abraham & Sarah", "Child of promise born in Abraham's old age.", listOf(RefCitation("Gen 21:3", "GEN", 21, 3))),
        GenealogyNode("gn_6", "Line of Promise", "Jacob (Israel)", "Son of Isaac & Rebekah", "Father of the twelve sons forming the Tribes of Israel.", listOf(RefCitation("Gen 32:28", "GEN", 32, 28))),
        GenealogyNode("gn_7", "Line of Promise", "Judah", "4th Son of Jacob", "Royal tribe ancestor through Perez to Boaz and David.", listOf(RefCitation("Gen 49:10", "GEN", 49, 10))),
        GenealogyNode("gn_8", "Line of Promise", "Boaz & Ruth", "Great-grandparents of David", "Kinsman-redeemer union celebrated in the Book of Ruth.", listOf(RefCitation("Ruth 4:13-17", "RUT", 4, 13))),
        GenealogyNode("gn_9", "Line of Promise", "Jesse", "Father of David", "Bethlehemite from whom Isaiah predicts a 'shoot'.", listOf(RefCitation("Isa 11:1", "ISA", 11, 1))),
        GenealogyNode("gn_10", "Line of Promise", "David", "King of Israel", "Royal anchor of both Matthew's (via Solomon) and Luke's (via Nathan) genealogies.", listOf(RefCitation("Matt 1:6", "MAT", 1, 6), RefCitation("Luke 3:31", "LUK", 3, 31))),
        GenealogyNode("gn_11", "Line of Promise", "Zerubbabel", "Post-Exilic Governor", "Davidic leader who returned from Babylon and rebuilt the altar/Temple.", listOf(RefCitation("Ezra 3:2", "EZR", 3, 2), RefCitation("Matt 1:12", "MAT", 1, 12))),
        GenealogyNode("gn_12", "Line of Promise", "Jesus Christ", "Son of David, Son of Abraham", "Culmination of both Matthew 1 and Luke 3 genealogies.", listOf(RefCitation("Matt 1:16", "MAT", 1, 16), RefCitation("Luke 3:23", "LUK", 3, 23))),
        // Twelve Tribes of Israel
        GenealogyNode("tr_1", "12 Tribes of Israel", "Reuben, Simeon, Levi, Judah", "Sons of Leah (1–4)", "First four sons born to Jacob and Leah; Levi serves the priesthood, Judah holds kingship.", listOf(RefCitation("Gen 29:32-35", "GEN", 29, 32))),
        GenealogyNode("tr_2", "12 Tribes of Israel", "Dan & Naphtali", "Sons of Bilhah", "Fifth and sixth sons born via Rachel's maidservant Bilhah.", listOf(RefCitation("Gen 30:5-8", "GEN", 30, 5))),
        GenealogyNode("tr_3", "12 Tribes of Israel", "Gad & Asher", "Sons of Zilpah", "Seventh and eighth sons born via Leah's maidservant Zilpah.", listOf(RefCitation("Gen 30:9-13", "GEN", 30, 9))),
        GenealogyNode("tr_4", "12 Tribes of Israel", "Issachar & Zebulun", "Sons of Leah (5–6)", "Ninth and tenth sons of Jacob.", listOf(RefCitation("Gen 30:17-20", "GEN", 30, 17))),
        GenealogyNode("tr_5", "12 Tribes of Israel", "Joseph (Ephraim & Manasseh)", "Son of Rachel", "Received a double portion through his two sons Ephraim and Manasseh.", listOf(RefCitation("Gen 48:5", "GEN", 48, 5))),
        GenealogyNode("tr_6", "12 Tribes of Israel", "Benjamin", "Son of Rachel", "Youngest son of Jacob; tribe of King Saul and Apostle Paul.", listOf(RefCitation("Gen 35:18", "GEN", 35, 18), RefCitation("Phil 3:5", "PHP", 3, 5)))
    )

    val gospelHarmony: List<HarmonyEntry> = listOf(
        HarmonyEntry("h_pre", "Prologue / Pre-existence of the Word", "Opening", john = RefCitation("John 1:1-18", "JHN", 1, 1), luke = RefCitation("Luke 1:1-4", "LUK", 1, 1)),
        HarmonyEntry("h_genealogy", "Genealogies of Jesus", "Infancy", matthew = RefCitation("Matt 1:1-17", "MAT", 1, 1), luke = RefCitation("Luke 3:23-38", "LUK", 3, 23)),
        HarmonyEntry("h_birth", "Birth of Jesus in Bethlehem", "Infancy", matthew = RefCitation("Matt 1:18-25", "MAT", 1, 18), luke = RefCitation("Luke 2:1-7", "LUK", 2, 1)),
        HarmonyEntry("h_baptism", "Baptism of Jesus", "Beginning", matthew = RefCitation("Matt 3:13-17", "MAT", 3, 13), mark = RefCitation("Mark 1:9-11", "MRK", 1, 9), luke = RefCitation("Luke 3:21-22", "LUK", 3, 21), john = RefCitation("John 1:29-34", "JHN", 1, 29)),
        HarmonyEntry("h_tempt", "Temptation in the Wilderness", "Beginning", matthew = RefCitation("Matt 4:1-11", "MAT", 4, 1), mark = RefCitation("Mark 1:12-13", "MRK", 1, 12), luke = RefCitation("Luke 4:1-13", "LUK", 4, 1)),
        HarmonyEntry("h_sermon", "Sermon on the Mount / Plain", "Galilee", matthew = RefCitation("Matt 5:1", "MAT", 5, 1), luke = RefCitation("Luke 6:20", "LUK", 6, 20)),
        HarmonyEntry("h_5000", "Feeding of the 5,000", "Galilee", matthew = RefCitation("Matt 14:13-21", "MAT", 14, 13), mark = RefCitation("Mark 6:30-44", "MRK", 6, 30), luke = RefCitation("Luke 9:10-17", "LUK", 9, 10), john = RefCitation("John 6:1-14", "JHN", 6, 1)),
        HarmonyEntry("h_conf", "Peter's Confession of Christ", "Galilee", matthew = RefCitation("Matt 16:13-20", "MAT", 16, 13), mark = RefCitation("Mark 8:27-30", "MRK", 8, 27), luke = RefCitation("Luke 9:18-20", "LUK", 9, 18), john = RefCitation("John 6:68-69", "JHN", 6, 68)),
        HarmonyEntry("h_transfig", "The Transfiguration", "Galilee", matthew = RefCitation("Matt 17:1-8", "MAT", 17, 1), mark = RefCitation("Mark 9:2-8", "MRK", 9, 2), luke = RefCitation("Luke 9:28-36", "LUK", 9, 28)),
        HarmonyEntry("h_entry", "Triumphal Entry into Jerusalem", "Passion Week", matthew = RefCitation("Matt 21:1-11", "MAT", 21, 1), mark = RefCitation("Mark 11:1-11", "MRK", 11, 1), luke = RefCitation("Luke 19:28-40", "LUK", 19, 28), john = RefCitation("John 12:12-19", "JHN", 12, 12)),
        HarmonyEntry("h_supper", "The Last Supper", "Passion Week", matthew = RefCitation("Matt 26:20-29", "MAT", 26, 20), mark = RefCitation("Mark 14:17-25", "MRK", 14, 17), luke = RefCitation("Luke 22:14-23", "LUK", 22, 14), john = RefCitation("John 13:1-30", "JHN", 13, 1)),
        HarmonyEntry("h_geths", "Gethsemane Prayer", "Passion Week", matthew = RefCitation("Matt 26:36-46", "MAT", 26, 36), mark = RefCitation("Mark 14:32-42", "MRK", 14, 32), luke = RefCitation("Luke 22:39-46", "LUK", 22, 39), john = RefCitation("John 18:1", "JHN", 18, 1)),
        HarmonyEntry("h_crucifixion", "The Crucifixion", "Passion Week", matthew = RefCitation("Matt 27:32-56", "MAT", 27, 32), mark = RefCitation("Mark 15:21-41", "MRK", 15, 21), luke = RefCitation("Luke 23:26-49", "LUK", 23, 26), john = RefCitation("John 19:16-37", "JHN", 19, 16)),
        HarmonyEntry("h_res", "The Empty Tomb & Resurrection", "Victory", matthew = RefCitation("Matt 28:1-10", "MAT", 28, 1), mark = RefCitation("Mark 16:1-8", "MRK", 16, 1), luke = RefCitation("Luke 24:1-12", "LUK", 24, 1), john = RefCitation("John 20:1-18", "JHN", 20, 1)),
        HarmonyEntry("h_comm", "The Great Commission", "Sending", matthew = RefCitation("Matt 28:16-20", "MAT", 28, 16), mark = RefCitation("Mark 16:15", "MRK", 16, 15), luke = RefCitation("Luke 24:46-49", "LUK", 24, 46), john = RefCitation("John 20:21", "JHN", 20, 21))
    )
}
