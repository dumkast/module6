package com.example.module6.presentation.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.module6.presentation.ui.component.DeviceItem
import com.example.module6.presentation.viewmodel.HeartRateViewModel

@Composable
fun HeartRateScreen(
    viewModel: HeartRateViewModel,
    onRequestPermissions: () -> Unit
) {
    val devices by viewModel.devices.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()
    val heartRate by viewModel.heartRate.collectAsState()
    val permissionsGranted by viewModel.permissionsGranted.collectAsState()

    LaunchedEffect(permissionsGranted) {
        if (!permissionsGranted) {
            onRequestPermissions()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp)
            .padding(bottom = 32.dp)
    ) {
        Text(
            text = "BLE Scanner",
            fontSize = 28.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Button(
            onClick = { viewModel.toggleScan() },
            enabled = !isConnected,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isScanning) "Остановить сканирование" else "Начать сканирование")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Heart Rate: ${heartRate?.toString() ?: "---"} bpm",
                    fontSize = 28.sp,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Статус: ${if (isConnected) "Connected" else "Disconnected"}",
                    fontSize = 16.sp,
                    color = if (isConnected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (devices.isEmpty() && !isScanning) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Нажмите 'Начать сканирование' для поиска устройств",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 16.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(devices) { device ->
                    DeviceItem(
                        device = device,
                        onClick = { viewModel.connectToDevice(device) }
                    )
                }
            }
        }

        if (isConnected) {
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { viewModel.refreshData() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Обновить данные")
                }

                Button(
                    onClick = { viewModel.disconnect() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Отключиться")
                }
            }
        }
    }
}