package com.example.ia6_1

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import kotlin.math.pow
import com.example.ia6_1.ui.theme.Ia6_1Theme

class MainActivity : ComponentActivity(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private var pressureSensor: Sensor? = null

    private val _realPressure = mutableStateOf(0f)
    val realPressure: State<Float> get() = _realPressure

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE)

        setContent {
            AltimeterUI(realPressure = realPressure.value)
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            _realPressure.value = it.values[0]
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onResume() {
        super.onResume()
        pressureSensor?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }
}

@Composable
fun AltimeterUI(realPressure: Float) {
    var useSimulated by remember { mutableStateOf(true) }
    var simulatedPressure by remember { mutableStateOf(1013.25f) }
    val pressure = if (useSimulated) simulatedPressure else realPressure
    val altitude = 44330 * (1.0 - (pressure / 1013.25).pow(1.0 / 5.255))

    val fraction = ((pressure - 700f) / 800f).coerceIn(0f, 1f)
    val bgColor = lerp(Color(0xFFb4daed), Color(0xFF03324a), 1-fraction)

    Surface(
        modifier = Modifier.fillMaxSize().background(bgColor),
        color = bgColor
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Altitude: ${"%.2f".format(altitude)} m",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Pressure: ${"%.2f".format(pressure)} hPa"
            )
            Spacer(modifier = Modifier.height(30.dp))
            Button(
                onClick = {
                    useSimulated = true
                    simulatedPressure -= 20f
                }
            ) {
                Text("Decrease Pressure")
            }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {
                    useSimulated = true
                    simulatedPressure += 20f
                }
            ) {
                Text("Increase Pressure")
            }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {
                    useSimulated = true
                    simulatedPressure = 1013.25f
                }
            ) {
                Text("Reset Pressure")
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = if (useSimulated) "Simulated Mode ON" else "Real Sensor Mode ON"
            )
        }
    }
}