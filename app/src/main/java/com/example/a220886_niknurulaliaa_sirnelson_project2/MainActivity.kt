package com.example.a220886_niknurulaliaa_sirnelson_project2

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.a220886_niknurulaliaa_sirnelson_project2.ui.theme.A220886_NikNurulAliaa_SirNelson_Project2Theme

class MainActivity : ComponentActivity() {

    private var stepSensorManager: StepSensorManager? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            requestPermissions(arrayOf(Manifest.permission.ACTIVITY_RECOGNITION), 100)
        }

        setContent {
            val viewModel: SwiftBiteViewModel = viewModel()

            // ✅ Init + start sensor AFTER viewModel is ready
            DisposableEffect(Unit) {
                stepSensorManager = StepSensorManager(this@MainActivity) {
                    viewModel.addStep()
                }
                stepSensorManager?.start()

                onDispose {
                    stepSensorManager?.stop()
                }
            }

            A220886_NikNurulAliaa_SirNelson_Project2Theme(
                darkTheme = viewModel.isDarkMode
            ) {
                AppNavigation(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        stepSensorManager?.start()
    }

    override fun onPause() {
        super.onPause()
        stepSensorManager?.stop()
    }
}