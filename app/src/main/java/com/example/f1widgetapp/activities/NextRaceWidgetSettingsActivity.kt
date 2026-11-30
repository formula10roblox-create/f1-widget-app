package com.example.f1widgetapp.activities

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.glance.appwidget.updateAll
import com.example.f1widgetapp.composables.WidgetAppearanceControls
import com.example.f1widgetapp.ui.theme.F1WidgetAppTheme
import com.example.f1widgetapp.widgets.NextRaceWidget
import com.example.f1widgetapp.widgets.NextRaceWidgetSettings
import kotlinx.coroutines.launch

class NextRaceWidgetSettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val widgetId = intent.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        setResult(RESULT_CANCELED, Intent().apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
        })

        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val savedSettings = NextRaceWidgetSettings.load(this, widgetId)
        setContent {
            var backgroundColor by remember { mutableIntStateOf(savedSettings.backgroundColor) }
            var transparency by remember { mutableFloatStateOf(savedSettings.transparency) }
            var showQualifying by remember { mutableStateOf(savedSettings.showQualifying) }
            var showSprintSessions by remember { mutableStateOf(savedSettings.showSprintSessions) }
            var use24HourTime by remember { mutableStateOf(savedSettings.use24HourTime) }

            F1WidgetAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 24.dp, vertical = 32.dp),
                            verticalArrangement = Arrangement.Top,
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = "Next race widget",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            SettingSwitch(
                                label = "Qualifying",
                                checked = showQualifying,
                                onCheckedChange = { showQualifying = it }
                            )
                            SettingSwitch(
                                label = "Sprint qualifying and sprint",
                                checked = showSprintSessions,
                                onCheckedChange = { showSprintSessions = it }
                            )
                            SettingSwitch(
                                label = "24-hour time",
                                checked = use24HourTime,
                                onCheckedChange = { use24HourTime = it }
                            )
                            WidgetAppearanceControls(
                                backgroundColor = backgroundColor,
                                onBackgroundColorChange = { backgroundColor = it },
                                transparency = transparency,
                                onTransparencyChange = { transparency = it }
                            )
                            Button(
                                onClick = {
                                    val settings = NextRaceWidgetSettings(
                                        backgroundColor = backgroundColor,
                                        transparency = transparency,
                                        showQualifying = showQualifying,
                                        showSprintSessions = showSprintSessions,
                                        use24HourTime = use24HourTime
                                    )
                                    NextRaceWidgetSettings.save(this@NextRaceWidgetSettingsActivity, widgetId, settings)
                                    lifecycleScope.launch {
                                        NextRaceWidget.updateAll(this@NextRaceWidgetSettingsActivity)
                                        setResult(RESULT_OK, Intent().apply {
                                            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                                        })
                                        finish()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 24.dp)
                            ) {
                                Text("Save")
                            }
                        }
                    }
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun SettingSwitch(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f).padding(end = 16.dp)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}