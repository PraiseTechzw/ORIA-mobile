package com.example.core.designsystem

enum class OriaThemeMode(
    val storageKey: String,
    val displayName: String,
    val subtitle: String
) {
    LIGHT(
        storageKey = "light",
        displayName = "Ivory",
        subtitle = "Warm daylight paper"
    ),
    SEPIA(
        storageKey = "sepia",
        displayName = "Sepia",
        subtitle = "Aged parchment tone"
    ),
    DARK(
        storageKey = "dark",
        displayName = "Charcoal",
        subtitle = "Soft evening slate"
    ),
    AMOLED(
        storageKey = "amoled",
        displayName = "AMOLED",
        subtitle = "Pure black sanctuary"
    );

    val isLightSurface: Boolean
        get() = this == LIGHT || this == SEPIA

    companion object {
        fun fromKey(key: String?): OriaThemeMode =
            entries.firstOrNull { it.storageKey == key } ?: LIGHT
    }
}

enum class OriaReaderFont(
    val storageKey: String,
    val displayName: String,
    val description: String
) {
    LORA("lora", "Lora", "Warm literary serif"),
    LITERATA("literata", "Literata", "Long-form reading serif"),
    SOURCE_SERIF("source_serif", "Source Serif", "Balanced classic book"),
    CORMORANT("cormorant", "Cormorant", "Refined editorial serif"),
    PLUS_JAKARTA("plus_jakarta", "Jakarta", "Modern clean sans");

    companion object {
        fun fromKey(key: String?): OriaReaderFont =
            entries.firstOrNull { it.storageKey == key } ?: LORA
    }
}
