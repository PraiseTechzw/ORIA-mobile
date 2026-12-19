package com.example.data.local

data class DevotionalEntry(
    val id: String,
    val title: String,
    val theme: String,
    val bookName: String,
    val chapterNumber: Int,
    val verseReference: String,
    val openingQuote: String,
    val reflection: String,
    val prayerPrompt: String,
    val readMinutes: Int
)

object ScriptureSeedPlans {
    val plans: List<ReadingPlanEntity> = listOf(
        ReadingPlanEntity(
            id = "plan_stillness",
            title = "Seven Days of Stillness",
            subtitle = "Psalms & peace for busy souls",
            category = "Devotional",
            totalDays = 7,
            description = "Walk slowly through timeless passages of refuge, trust, and quiet joy to anchor each morning in Scripture.",
            isActive = true
        ),
        ReadingPlanEntity(
            id = "plan_foundations",
            title = "Foundations of Grace",
            subtitle = "Core chapters of the Gospel",
            category = "Bible Study",
            totalDays = 5,
            description = "Trace the central narrative from creation and wisdom to the light of Christ and enduring love.",
            isActive = false
        ),
        ReadingPlanEntity(
            id = "plan_leaders",
            title = "Wisdom for Calling",
            subtitle = "Discernment & steady character",
            category = "Leadership",
            totalDays = 5,
            description = "Reflect on humility, mercy, renewal of mind, and faithful endurance for teachers, students, and leaders.",
            isActive = false
        )
    )

    val planDays: List<ReadingPlanDayEntity> = listOf(
        // Seven Days of Stillness
        ReadingPlanDayEntity(id = "plan_stillness_1", planId = "plan_stillness", dayNumber = 1, title = "Beside Still Waters", bookName = "Psalms", usfmCode = "PSA", chapterNumber = 23, passageLabel = "Psalms 23", reflection = "Let the imagery of a faithful shepherd quiet hurried thoughts before the day begins."),
        ReadingPlanDayEntity(id = "plan_stillness_2", planId = "plan_stillness", dayNumber = 2, title = "Be Still and Know", bookName = "Psalms", usfmCode = "PSA", chapterNumber = 46, passageLabel = "Psalms 46", reflection = "Notice what stays immovable when everything around you shifts."),
        ReadingPlanDayEntity(id = "plan_stillness_3", planId = "plan_stillness", dayNumber = 3, title = "Shelter Under His Wings", bookName = "Psalms", usfmCode = "PSA", chapterNumber = 91, passageLabel = "Psalms 91", reflection = "Practice naming one anxiety and consciously placing it under God's protection."),
        ReadingPlanDayEntity(id = "plan_stillness_4", planId = "plan_stillness", dayNumber = 4, title = "Eyes Lifted to the Hills", bookName = "Psalms", usfmCode = "PSA", chapterNumber = 121, passageLabel = "Psalms 121", reflection = "Remember that the Keeper who watches over your path never grows drowsy."),
        ReadingPlanDayEntity(id = "plan_stillness_5", planId = "plan_stillness", dayNumber = 5, title = "Renewed Like Eagles", bookName = "Isaiah", usfmCode = "ISA", chapterNumber = 40, passageLabel = "Isaiah 40", reflection = "Waiting is not passivity; it is expectant rest in God's strength."),
        ReadingPlanDayEntity(id = "plan_stillness_6", planId = "plan_stillness", dayNumber = 6, title = "My Peace I Give You", bookName = "John", usfmCode = "JHN", chapterNumber = 14, passageLabel = "John 14", reflection = "Contrast the fleeting quiet the world offers with the steadiness of Christ's peace."),
        ReadingPlanDayEntity(id = "plan_stillness_7", planId = "plan_stillness", dayNumber = 7, title = "Guard Your Heart & Mind", bookName = "Philippians", usfmCode = "PHP", chapterNumber = 4, passageLabel = "Philippians 4", reflection = "Turn one recurring worry into a sentence of gratitude and prayer."),

        // Foundations of Grace
        ReadingPlanDayEntity(id = "plan_foundations_1", planId = "plan_foundations", dayNumber = 1, title = "Let There Be Light", bookName = "Genesis", usfmCode = "GEN", chapterNumber = 1, passageLabel = "Genesis 1", reflection = "Observe the rhythm of order, beauty, and blessing woven into creation."),
        ReadingPlanDayEntity(id = "plan_foundations_2", planId = "plan_foundations", dayNumber = 2, title = "The Word Made Flesh", bookName = "John", usfmCode = "JHN", chapterNumber = 1, passageLabel = "John 1", reflection = "See how Genesis echoes in John's portrait of grace and truth."),
        ReadingPlanDayEntity(id = "plan_foundations_3", planId = "plan_foundations", dayNumber = 3, title = "The Blessed Life", bookName = "Matthew", usfmCode = "MAT", chapterNumber = 5, passageLabel = "Matthew 5", reflection = "Read each Beatitude slowly and ask which one invites your attention today."),
        ReadingPlanDayEntity(id = "plan_foundations_4", planId = "plan_foundations", dayNumber = 4, title = "Unbreakable Love", bookName = "Romans", usfmCode = "ROM", chapterNumber = 8, passageLabel = "Romans 8", reflection = "Anchor your identity in assurance rather than striving."),
        ReadingPlanDayEntity(id = "plan_foundations_5", planId = "plan_foundations", dayNumber = 5, title = "All Things New", bookName = "Revelation", usfmCode = "REV", chapterNumber = 21, passageLabel = "Revelation 21", reflection = "Hold present hope alongside the promise of restoration."),

        // Wisdom for Calling
        ReadingPlanDayEntity(id = "plan_leaders_1", planId = "plan_leaders", dayNumber = 1, title = "Planted by Streams", bookName = "Psalms", usfmCode = "PSA", chapterNumber = 1, passageLabel = "Psalms 1", reflection = "Healthy fruitfulness grows first from deep daily roots."),
        ReadingPlanDayEntity(id = "plan_leaders_2", planId = "plan_leaders", dayNumber = 2, title = "Straight Paths", bookName = "Proverbs", usfmCode = "PRO", chapterNumber = 3, passageLabel = "Proverbs 3", reflection = "Distinguish between trusting your own certainty and seeking wisdom."),
        ReadingPlanDayEntity(id = "plan_leaders_3", planId = "plan_leaders", dayNumber = 3, title = "Seek First the Kingdom", bookName = "Matthew", usfmCode = "MAT", chapterNumber = 6, passageLabel = "Matthew 6", reflection = "Reorder one priority today toward lasting generosity."),
        ReadingPlanDayEntity(id = "plan_leaders_4", planId = "plan_leaders", dayNumber = 4, title = "A Renewed Mind", bookName = "Romans", usfmCode = "ROM", chapterNumber = 12, passageLabel = "Romans 12", reflection = "Reflect on what transforms character more than outward conformity."),
        ReadingPlanDayEntity(id = "plan_leaders_5", planId = "plan_leaders", dayNumber = 5, title = "The Way of Love", bookName = "1 Corinthians", usfmCode = "1CO", chapterNumber = 13, passageLabel = "1 Corinthians 13", reflection = "Measure strength and influence by patience and kindness.")
    )

    val devotionals: List<DevotionalEntry> = listOf(
        DevotionalEntry(
            id = "dev_1",
            title = "Quiet Roots in Noisy Seasons",
            theme = "Morning Meditation",
            bookName = "Psalms",
            chapterNumber = 1,
            verseReference = "Psalm 1:3",
            openingQuote = "He shall be like a tree planted by the rivers of water, that bringeth forth his fruit in his season.",
            reflection = "Depth rarely happens in a hurry. Just as a tree draws unseen nourishment long before blossoms appear, quiet moments with Scripture steadily shape our judgment, tenderness, and endurance. You do not need to rush through pages today—pause over a single phrase until it settles into your heart.",
            prayerPrompt = "Lord, plant my attention deeply in Your Word today, that my actions might bear quiet and lasting fruit.",
            readMinutes = 3
        ),
        DevotionalEntry(
            id = "dev_2",
            title = "An Unhurried Shepherd",
            theme = "Rest & Renewal",
            bookName = "Psalms",
            chapterNumber = 23,
            verseReference = "Psalm 23:2",
            openingQuote = "He maketh me to lie down in green pastures: he leadeth me beside the still waters.",
            reflection = "Notice the gentle initiative in this verse: the Shepherd does not drive us frantically forward; He invites us to rest where sustenance is already abundant. Still waters reflect clearly. When we stop stirring up our own urgency, we begin to recognize God's steady nearness.",
            prayerPrompt = "Good Shepherd, slow my pace today and teach me to trust Your guidance beside calm waters.",
            readMinutes = 3
        ),
        DevotionalEntry(
            id = "dev_3",
            title = "The Discipline of Stillness",
            theme = "Courage & Trust",
            bookName = "Psalms",
            chapterNumber = 46,
            verseReference = "Psalm 46:10",
            openingQuote = "Be still, and know that I am God.",
            reflection = "In its ancient setting, 'be still' carries the sense of letting go—releasing a clenched grip on outcomes we were never meant to control. Stillness is not denial of difficulty; it is the courageous posture of remembering who remains sovereign within the storm.",
            prayerPrompt = "Father, help me release what I cannot fix and rest confidently in Your faithfulness.",
            readMinutes = 4
        ),
        DevotionalEntry(
            id = "dev_4",
            title = "Light That Darkness Cannot Dim",
            theme = "Hope in Christ",
            bookName = "John",
            chapterNumber = 1,
            verseReference = "John 1:5",
            openingQuote = "And the light shineth in darkness; and the darkness comprehended it not.",
            reflection = "Even a small lamp transforms the geometry of a darkened room. John intentionally writes in the present tense—the light keeps on shining. Wherever your day holds uncertainty or fatigue, you carry a quiet witness to grace and truth.",
            prayerPrompt = "Jesus, true Light, illuminate my decisions today and make me a gentle bearer of Your peace.",
            readMinutes = 3
        )
    )
}
