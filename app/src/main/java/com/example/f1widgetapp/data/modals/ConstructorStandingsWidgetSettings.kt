package com.example.f1widgetapp.data.modals

data class ConstructorStandingsWidgetSettings(
    val displayCount: Int = DEFAULT_DISPLAY_COUNT,
    val backgroundColor: Int = DEFAULT_BACKGROUND_COLOR,
    val transparency: Float = DEFAULT_TRANSPARENCY
) {
    val normalizedDisplayCount: Int
        get() = if (displayCount == TOP_10) TOP_10 else TOP_5

    val normalizedBackgroundColor: Int
        get() = if (backgroundColor == 0) DEFAULT_BACKGROUND_COLOR else backgroundColor

    val normalizedTransparency: Float
        get() = if (backgroundColor == 0 || !transparency.isFinite()) {
            DEFAULT_TRANSPARENCY
        } else {
            transparency.coerceIn(0f, 1f)
        }

    companion object {
        const val TOP_5 = 5
        const val TOP_10 = 10
        const val DEFAULT_DISPLAY_COUNT = TOP_5
        const val DEFAULT_BACKGROUND_COLOR = 0xFF708090.toInt()
        const val DEFAULT_TRANSPARENCY = 0.9f
    }
}
