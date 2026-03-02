package com.verillete.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.res.painterResource
import com.verillete.R
import com.verillete.ui.camera.CameraScannerView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerilleteScreen(
    viewModel: VerilleteViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    var isScanning by rememberSaveable { mutableStateOf(false) }
    var hasPermission by remember {
        mutableStateOf(context.hasCameraPermission())
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        isScanning = granted
    }

    LaunchedEffect(uiState.validationStatus) {
        if (uiState.validationStatus == ValidationStatus.INHABILITADO) {
            context.vibrateWarning()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Verillete") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Verificador local de series inhabilitadas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            DenominationSelector(
                selected = uiState.denomination,
                onSelected = viewModel::onDenominationSelected
            )

            OutlinedTextField(
                value = uiState.serialInput,
                onValueChange = viewModel::onManualSerialChanged,
                label = { Text("Número de serie (8 a 9 dígitos)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Detectado en tiempo real: ${uiState.detectedLiveText.ifBlank { "-" }}",
                style = MaterialTheme.typography.bodyMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        if (hasPermission || context.hasCameraPermission()) {
                            hasPermission = true
                            isScanning = true
                        } else {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Escanear billete")
                }

                Button(
                    onClick = { isScanning = false },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Ingresar manualmente")
                }
            }

            if (isScanning && hasPermission) {
                CameraScannerView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp),
                    onSerialDetected = viewModel::onSerialDetectedByOcr
                )

                Button(
                    onClick = { isScanning = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Detener escaneo")
                }
            }

            ValidationCard(uiState = uiState)

            Text(
                text = "Procesamiento 100% local: no se envían datos ni se guardan imágenes.",
                style = MaterialTheme.typography.bodySmall
            )

            DisabledRangesImage(denomination = uiState.denomination)

            Text(
                text = "Hecho por Chiplex",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                textAlign = TextAlign.Center
            )

            Text(
                text = "https://github.com/Chiplex",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { uriHandler.openUri("https://github.com/Chiplex") },
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DisabledRangesImage(denomination: String) {
    val imageRes = getDisabledRangesImageRes(denomination)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Rangos inhabilitados Bs$denomination",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            Image(
                painter = painterResource(id = imageRes),
                contentDescription = "Rangos inhabilitados para Bs$denomination",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentScale = ContentScale.Fit
            )
        }
    }
}

@DrawableRes
private fun getDisabledRangesImageRes(denomination: String): Int {
    return when (denomination) {
        "10" -> R.drawable.rangos_bs10
        "20" -> R.drawable.rangos_bs20
        "50" -> R.drawable.rangos_bs50
        else -> R.drawable.rangos_bs10
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DenominationSelector(
    selected: String,
    onSelected: (String) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("10", "20", "50").forEach { denomination ->
            FilterChip(
                selected = selected == denomination,
                onClick = { onSelected(denomination) },
                label = { Text("Bs$denomination") }
            )
        }
    }
}

@Composable
private fun ValidationCard(uiState: VerilleteUiState) {
    val (containerColor, contentColor) = when (uiState.validationStatus) {
        ValidationStatus.VALIDO -> Color(0xFFDFF5E1) to Color(0xFF1B5E20)
        ValidationStatus.INHABILITADO -> Color(0xFFFFE1E1) to Color(0xFFB71C1C)
        ValidationStatus.NO_DETECTADO_O_INVALIDO -> Color(0xFFFFF8E1) to Color(0xFFE65100)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Resultado",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = uiState.statusText,
                style = MaterialTheme.typography.bodyLarge,
                color = contentColor,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Serial normalizado: ${uiState.normalizedSerial ?: "-"}",
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor
            )
        }
    }
}

private fun Context.hasCameraPermission(): Boolean {
    return ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED
}

private fun Context.vibrateWarning() {
    val durationMs = 90L
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = getSystemService(VibratorManager::class.java)
        manager?.defaultVibrator?.vibrate(
            VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
        )
    } else {
        @Suppress("DEPRECATION")
        val vibrator = getSystemService(Vibrator::class.java)
        vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
    }
}
