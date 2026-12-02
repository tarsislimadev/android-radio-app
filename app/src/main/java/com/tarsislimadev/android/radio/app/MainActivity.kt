package com.tarsislimadev.android.radio.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import com.tarsislimadev.android.radio.app.ui.favorites.FavoritesScreen
import com.tarsislimadev.android.radio.app.ui.home.HomeScreen
import com.tarsislimadev.android.radio.app.ui.station.StationDetailScreen
import com.tarsislimadev.android.radio.app.ui.theme.AndroidRadioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidRadioTheme {
                AndroidRadioApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AndroidRadioApp() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.HOME) }
    var stationId by rememberSaveable { mutableStateOf<String?>(null) }

    val title = when (currentDestination) {
        AppDestinations.HOME -> "Home"
        AppDestinations.FAVORITES -> "Favorites"
        AppDestinations.SETTINGS -> "Settings"
        AppDestinations.STATION -> "Station"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) }
            )
        }
    ) { innerPadding ->
        when (currentDestination) {
            AppDestinations.HOME -> HomeScreen(
                modifier = Modifier.padding(innerPadding).fillMaxSize(),
                onStationClick = { id ->
                    stationId = id
                    currentDestination = AppDestinations.STATION
                }
            )
            AppDestinations.FAVORITES -> FavoritesScreen(
                modifier = Modifier.padding(innerPadding).fillMaxSize(),
                onStationClick = { id ->
                    stationId = id
                    currentDestination = AppDestinations.STATION
                }
            )
            AppDestinations.SETTINGS -> SettingsScreen(modifier = Modifier.padding(innerPadding).fillMaxSize())
            AppDestinations.STATION -> StationDetailScreen(
                stationId = stationId ?: "",
                modifier = Modifier.padding(innerPadding).fillMaxSize(),
                onNavigateBack = {
                    stationId = null
                    currentDestination = AppDestinations.HOME
                }
            )
        }
    }
}

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    Text(
        text = "Settings",
        modifier = modifier
    )
}

enum class AppDestinations(
    val label: String,
) {
    HOME("Home"),
    FAVORITES("Favorites"),
    SETTINGS("Settings"),
    STATION("Station"),
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    AndroidRadioTheme {
        HomeScreen()
    }
}
