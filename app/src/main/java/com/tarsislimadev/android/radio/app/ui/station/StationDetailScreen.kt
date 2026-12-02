package com.tarsislimadev.android.radio.app.ui.station

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tarsislimadev.android.radio.app.R
import com.tarsislimadev.android.radio.app.data.station.Band
import com.tarsislimadev.android.radio.app.data.station.Station
import com.tarsislimadev.android.radio.app.player.PlaybackState
import androidx.compose.material3.ExperimentalMaterial3Api

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationDetailScreen(
    stationId: String,
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: StationDetailViewModel = viewModel(
        factory = StationDetailViewModel.Factory(LocalContext.current, stationId)
    )
) {
    val station by viewModel.station.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState()
    val playbackState by viewModel.playbackState.collectAsState()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            station?.let {
                StationHeader(
                    station = it,
                    isFavorite = isFavorite,
                    onFavoriteClick = { viewModel.toggleFavorite() },
                    onNavigateBack = onNavigateBack
                )
                PlaybackControls(
                    playbackState = playbackState,
                    onPlay = { viewModel.play() },
                    onPause = { viewModel.pause() },
                    onStop = { viewModel.stop() }
                )
            } ?: EmptyState(
                message = stringResource(R.string.search_no_results),
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StationHeader(
    station: Station,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(onClick = onNavigateBack) {
            Text(
                text = "\u2190",
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        TunerDial(frequency = station.frequency, band = station.band)

        Text(
            text = station.name,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 16.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        station.callSign?.let {
            Text(
                text = it,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }

        Row(
            modifier = Modifier.padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DetailChip(label = station.frequencyDisplay)
            station.genre?.let { DetailChip(label = it) }
            station.location?.let { DetailChip(label = it) }
        }

        IconButton(onClick = onFavoriteClick) {
            Text(
                text = if (isFavorite) "\u2605" else "\u2606",
                fontSize = 24.sp,
                color = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TunerDial(frequency: Double, band: Band, modifier: Modifier = Modifier) {
    val intValue = frequency.toInt()
    val fraction = if (frequency == intValue.toDouble()) 0.0 else (frequency - intValue) * 100

    Box(
        modifier = modifier
            .size(140.dp)
            .background(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = intValue.toString(),
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = if (fraction == 0.0) ".0" else ".${fraction.coerceIn(0.0, 99.0).toInt()}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
            )
            Text(
                text = band.label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailChip(label: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaybackControls(
    playbackState: PlaybackState,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPlaying = playbackState == PlaybackState.Playing
    val canPauseOrStop = playbackState != PlaybackState.Stopped

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            PlayButton(
                onClick = onPlay,
                enabled = true,
                active = false,
                tint = MaterialTheme.colorScheme.primary
            )
            PauseButton(
                onClick = onPause,
                enabled = canPauseOrStop,
                active = isPlaying,
                tint = MaterialTheme.colorScheme.primary
            )
            StopButton(
                onClick = onStop,
                enabled = canPauseOrStop,
                active = !canPauseOrStop,
                tint = Color.Red
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayButton(
    onClick: () -> Unit,
    enabled: Boolean,
    active: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val buttonTint = if (!enabled) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f) else tint
    Column(
        modifier = modifier
            .size(72.dp)
            .clickable(enabled = enabled, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(
            onClick = onClick,
            enabled = enabled,
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = Color.Transparent,
                contentColor = buttonTint
            )
        ) {
            Text(
                text = "\u25B6",
                fontSize = 28.sp,
                color = buttonTint
            )
        }
        Text(
            text = stringResource(R.string.playback_play),
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PauseButton(
    onClick: () -> Unit,
    enabled: Boolean,
    active: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val buttonTint = if (!enabled) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f) else tint
    Column(
        modifier = modifier
            .size(72.dp)
            .clickable(enabled = enabled, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(
            onClick = onClick,
            enabled = enabled,
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = if (active) buttonTint.copy(alpha = 0.15f) else Color.Transparent,
                contentColor = buttonTint
            )
        ) {
            Text(
                text = "\u23F8",
                fontSize = 24.sp,
                color = buttonTint,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = stringResource(R.string.playback_pause),
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StopButton(
    onClick: () -> Unit,
    enabled: Boolean,
    active: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val buttonTint = if (!enabled) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f) else tint
    Column(
        modifier = modifier
            .size(72.dp)
            .clickable(enabled = enabled, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(
            onClick = onClick,
            enabled = enabled,
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = Color.Transparent,
                contentColor = buttonTint
            )
        ) {
            Text(
                text = "\u25A0",
                fontSize = 24.sp,
                color = buttonTint
            )
        }
        Text(
            text = stringResource(R.string.playback_stop),
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun EmptyState(
    message: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            fontSize = 16.sp
        )
    }
}
