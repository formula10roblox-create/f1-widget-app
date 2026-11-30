package com.example.f1widgetapp.widgets

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.defaultWeight
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.glance.background
import androidx.glance.appwidget.updateAll
import com.example.f1widgetapp.activities.NextRaceWidgetSettingsActivity
import com.example.f1widgetapp.data.modals.Race
import com.example.f1widgetapp.data.repository.RepositoryInterface
import com.example.f1widgetapp.workers.UpdateWidgetsWorker
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class NextRaceWidgetSettings(
    val backgroundColor: Int = DEFAULT_BACKGROUND_COLOR,
    val transparency: Float = DEFAULT_TRANSPARENCY,
    val showQualifying: Boolean = true,
    val showSprintSessions: Boolean = true,
    val use24HourTime: Boolean = true
) {
    companion object {
        const val DEFAULT_BACKGROUND_COLOR = 0xFF708090.toInt()
        const val DEFAULT_TRANSPARENCY = 0.9f
        private const val PREFERENCES_NAME = "widget_next_race"

        fun load(context: Context, widgetId: Int): NextRaceWidgetSettings {
            val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            val prefix = "widget_$widgetId"
            return NextRaceWidgetSettings(
                backgroundColor = preferences.getInt("${prefix}_background", DEFAULT_BACKGROUND_COLOR),
                transparency = preferences.getFloat("${prefix}_transparency", DEFAULT_TRANSPARENCY)
                    .coerceIn(0f, 1f),
                showQualifying = preferences.getBoolean("${prefix}_qualifying", true),
                showSprintSessions = preferences.getBoolean("${prefix}_sprint", true),
                use24HourTime = preferences.getBoolean(
                    "${prefix}_24_hour",
                    DateFormat.is24HourFormat(context)
                )
            )
        }

        fun save(context: Context, widgetId: Int, settings: NextRaceWidgetSettings) {
            val prefix = "widget_$widgetId"
            context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt("${prefix}_background", settings.backgroundColor)
                .putFloat("${prefix}_transparency", settings.transparency.coerceIn(0f, 1f))
                .putBoolean("${prefix}_qualifying", settings.showQualifying)
                .putBoolean("${prefix}_sprint", settings.showSprintSessions)
                .putBoolean("${prefix}_24_hour", settings.use24HourTime)
                .apply()
        }
    }
}

fun nextRaceOnSchedule(races: List<Race>, nowMillis: Long): Race? =
    races.asSequence()
        .filter { it.getRaceStartTimeMillis() > nowMillis }
        .minByOrNull { it.getRaceStartTimeMillis() }

fun formatSessionDateTime(
    date: String?,
    time: String?,
    use24HourTime: Boolean,
    zoneId: ZoneId = ZoneId.systemDefault()
): String? {
    if (date.isNullOrBlank() || time.isNullOrBlank()) return null
    val sessionInstant = try {
        Instant.parse("${date}T$time")
    } catch (_: Exception) {
        try {
            LocalDateTime.parse("${date}T${time.removeSuffix("Z")}")
                .atZone(zoneId)
                .toInstant()
        } catch (_: Exception) {
            return null
        }
    }
    val pattern = if (use24HourTime) "EEE, d MMM, HH:mm" else "EEE, d MMM, h:mm a"
    return DateTimeFormatter.ofPattern(pattern, Locale.getDefault())
        .withZone(zoneId)
        .format(sessionInstant)
}

object NextRaceWidget : GlanceAppWidget(), KoinComponent {
    private val repository: RepositoryInterface by inject()

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(220.dp, 180.dp),
            DpSize(280.dp, 220.dp),
            DpSize(360.dp, 260.dp)
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val widgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        val races = repository.getAllRaces().getOrDefault(emptyList())
        val nextRace = nextRaceOnSchedule(races, System.currentTimeMillis())
        val settings = NextRaceWidgetSettings.load(context, widgetId)
        provideContent {
            val settingsIntent = Intent(context, NextRaceWidgetSettingsActivity::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
            }
            NextRaceWidgetContent(
                race = nextRace,
                settings = settings,
                onClick = actionStartActivity(settingsIntent)
            )
        }
    }
}

@Composable
private fun NextRaceWidgetContent(
    race: Race?,
    settings: NextRaceWidgetSettings,
    onClick: androidx.glance.action.Action
) {
    val foreground = ColorProvider(Color.White)
    val rowStyle = TextStyle(color = foreground, fontSize = 12.sp)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(
                ColorProvider(
                    Color(settings.backgroundColor).copy(alpha = settings.transparency)
                )
            )
            .clickable(onClick)
            .padding(12.dp)
    ) {
        Text(
            text = "NEXT RACE",
            style = TextStyle(color = foreground, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        )
        if (race == null) {
            Text(
                text = "No upcoming event scheduled",
                style = TextStyle(color = foreground, fontSize = 16.sp, fontWeight = FontWeight.Bold),
                modifier = GlanceModifier.padding(top = 8.dp)
            )
        } else {
            Text(
                text = race.raceName,
                style = TextStyle(color = foreground, fontSize = 17.sp, fontWeight = FontWeight.Bold),
                maxLines = 2,
                modifier = GlanceModifier.padding(top = 3.dp)
            )
            val location = listOfNotNull(race.circuitName, race.circuitLocality, race.circuitCountry)
                .filter { it.isNotBlank() }
                .distinct()
                .joinToString(", ")
            if (location.isNotEmpty()) {
                Text(
                    text = location,
                    style = rowStyle,
                    maxLines = 2,
                    modifier = GlanceModifier.padding(top = 2.dp)
                )
            }

            Spacer(modifier = GlanceModifier.height(6.dp))
            if (settings.showQualifying) {
                SessionRow("Qualifying", race.qualifyingDate, race.qualifyingTime, settings.use24HourTime, rowStyle)
            }
            if (settings.showSprintSessions) {
                SessionRow(
                    "Sprint qualifying",
                    race.sprintQualifyingDate,
                    race.sprintQualifyingTime,
                    settings.use24HourTime,
                    rowStyle
                )
                SessionRow("Sprint", race.sprintDate, race.sprintTime, settings.use24HourTime, rowStyle)
            }
            SessionRow("Race", race.date, race.time, settings.use24HourTime, rowStyle)
        }
    }
}

@Composable
private fun SessionRow(
    label: String,
    date: String?,
    time: String?,
    use24HourTime: Boolean,
    style: TextStyle
) {
    val formatted = formatSessionDateTime(date, time, use24HourTime) ?: return
    Row(
        modifier = GlanceModifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = style, maxLines = 1, modifier = GlanceModifier.defaultWeight())
        Text(text = formatted, style = style, maxLines = 1, textAlign = TextAlign.End)
    }
}

class NextRaceWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget
        get() = NextRaceWidget

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        UpdateWidgetsWorker.schedule(context)
    }
}