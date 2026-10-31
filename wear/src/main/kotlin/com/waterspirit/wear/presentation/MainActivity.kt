package com.waterspirit.wear.presentation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.waterspirit.wear.WaterSpiritApplication
import com.waterspirit.wear.health.HealthServicesManager
import com.waterspirit.wear.presentation.theme.WaterSpiritTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: HydrationViewModel by viewModels {
        val app = application as WaterSpiritApplication
        HydrationViewModel.provideFactory(app, app.repository)
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants[Manifest.permission.ACTIVITY_RECOGNITION] == true) {
            lifecycleScope.launch {
                HealthServicesManager.registerPassiveActivityListener(applicationContext)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestHealthAndNotificationPermissionsIfNeeded()

        setContent {
            WaterSpiritTheme {
                val summary by viewModel.uiState.collectAsStateWithLifecycle()
                val feedbackBanner by viewModel.feedbackBanner.collectAsStateWithLifecycle()

                HydrationHomeScreen(
                    summary = summary,
                    feedbackBanner = feedbackBanner,
                    onDrinkClick = viewModel::onDrinkClicked,
                    onUndoClick = viewModel::onUndoLastDrink,
                    onToggleStrictCaffeine = viewModel::onToggleStrictCaffeineMode,
                    onAdjustBaseGoal = viewModel::onAdjustBaseGoal,
                    onSimulateSweatActivity = viewModel::onSimulateSweatActivity
                )
            }
        }
    }

    private fun requestHealthAndNotificationPermissionsIfNeeded() {
        val needed = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            needed += Manifest.permission.ACTIVITY_RECOGNITION
        } else {
            lifecycleScope.launch {
                HealthServicesManager.registerPassiveActivityListener(applicationContext)
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            needed += Manifest.permission.POST_NOTIFICATIONS
        }

        if (needed.isNotEmpty()) {
            permissionLauncher.launch(needed.toTypedArray())
        }
    }
}

