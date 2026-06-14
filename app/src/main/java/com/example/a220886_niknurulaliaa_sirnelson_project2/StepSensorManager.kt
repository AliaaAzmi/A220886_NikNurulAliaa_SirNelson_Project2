package com.example.a220886_niknurulaliaa_sirnelson_project2

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import kotlin.math.sqrt

class StepSensorManager(
    context: Context,
    private val onStepDetected: () -> Unit
) : SensorEventListener {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val stepCounterSensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    private val accelerometerSensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    // Hardware step counter baseline
    private var lastStepCount = -1f

    // Accelerometer fallback state
    private var lastMagnitude = 0.0
    private val stepThreshold = 6.0
    private var stepCooldown = false
    private var cooldownCounter = 0

    fun start() {
        Log.d("StepSensor", "===== start() called =====")
        Log.d("StepSensor", "stepCounterSensor   = $stepCounterSensor")
        Log.d("StepSensor", "accelerometerSensor = $accelerometerSensor")

        if (stepCounterSensor != null) {
            val registered = sensorManager.registerListener(
                this,
                stepCounterSensor,
                SensorManager.SENSOR_DELAY_NORMAL
            )
            Log.d("StepSensor", "Hardware step counter registered = $registered")

        } else if (accelerometerSensor != null) {
            val registered = sensorManager.registerListener(
                this,
                accelerometerSensor,
                SensorManager.SENSOR_DELAY_GAME
            )
            Log.d("StepSensor", "Accelerometer fallback registered = $registered")

        } else {
            Log.e("StepSensor", "NO SENSOR AVAILABLE on this device!")
        }
    }

    fun stop() {
        Log.d("StepSensor", "===== stop() called =====")
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        Log.d("StepSensor", "onSensorChanged fired! sensorType=${event.sensor.type}")

        when (event.sensor.type) {

            Sensor.TYPE_STEP_COUNTER -> {
                val currentCount = event.values[0]
                Log.d("StepSensor", "STEP_COUNTER value = $currentCount, lastStepCount = $lastStepCount")

                if (lastStepCount < 0f) {
                    // First reading — set baseline, don't count yet
                    lastStepCount = currentCount
                    Log.d("StepSensor", "Baseline set to $currentCount")
                } else {
                    val delta = (currentCount - lastStepCount).toInt()
                    Log.d("StepSensor", "Step delta = $delta")
                    if (delta > 0) {
                        repeat(delta) { onStepDetected() }
                        lastStepCount = currentCount
                        Log.d("StepSensor", "Steps added: $delta")
                    }
                }
            }

            Sensor.TYPE_ACCELEROMETER -> {
                val x = event.values[0].toDouble()
                val y = event.values[1].toDouble()
                val z = event.values[2].toDouble()
                val magnitude = sqrt(x * x + y * y + z * z)
                val delta = Math.abs(magnitude - lastMagnitude)

                Log.d("StepSensor", "ACCEL magnitude=${"%.2f".format(magnitude)} " +
                        "delta=${"%.2f".format(delta)} cooldown=$stepCooldown")

                if (!stepCooldown && delta > stepThreshold) {
                    onStepDetected()
                    stepCooldown = true
                    Log.d("StepSensor", ">>> STEP DETECTED via accelerometer <<<")
                }

                if (stepCooldown) {
                    cooldownCounter++
                    if (cooldownCounter > 15) {   // increased from 10
                        stepCooldown = false
                        cooldownCounter = 0
                    }
                }

                lastMagnitude = magnitude
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        Log.d("StepSensor", "onAccuracyChanged: sensor=${sensor?.name} accuracy=$accuracy")
    }
}