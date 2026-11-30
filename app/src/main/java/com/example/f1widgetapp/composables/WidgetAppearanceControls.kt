package com.example.f1widgetapp.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.github.skydoves.colorpicker.compose.BrightnessSlider
import com.github.skydoves.colorpicker.compose.ColorEnvelope
import com.github.skydoves.colorpicker.compose.HsvColorPicker
import com.github.skydoves.colorpicker.compose.rememberColorPickerController

@Composable
fun WidgetAppearanceControls(
    backgroundColor: Int,
    onBackgroundColorChange: (Int) -> Unit,
    transparency: Float,
    onTransparencyChange: (Float) -> Unit
) {
    val colorPickerController = rememberColorPickerController()

    Column {
        Text(
            text = "Background color",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
        )

        Box(
            modifier = Modifier
                .size(40.dp)
                .background(Color(backgroundColor), CircleShape)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    shape = CircleShape
                )
        )

        HsvColorPicker(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .height(180.dp),
            controller = colorPickerController,
            onColorChanged = { colorEnvelope: ColorEnvelope ->
                onBackgroundColorChange(colorEnvelope.color.toArgb())
            }
        )

        BrightnessSlider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            controller = colorPickerController
        )

        Text(
            text = "Transparency: ${(transparency * 100).toInt()}%",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
        )
        Slider(
            value = transparency,
            onValueChange = onTransparencyChange,
            valueRange = 0f..1f,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
    }
}