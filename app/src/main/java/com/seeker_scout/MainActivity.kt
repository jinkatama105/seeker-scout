package com.seeker_scout

import android.os.Bundle
import android.os.Build
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.seeker_scout.ui.theme.SeekerScoutTheme
import com.solanamobile.seekerconnect.compose.SeekerConnectButton
import com.solanamobile.seekerconnect.compose.SeekerConnectDialogs

class MainActivity : ComponentActivity() {
    private var pendingScan: (() -> Unit)? = null
    private val notifications = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        pendingScan?.invoke()
        pendingScan = null
    }

    private fun scan(action: () -> Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            pendingScan = action
            notifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else action()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SeekerScoutTheme {
                val viewModel: MainViewModel = viewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    WalletScreen(
                        state = state,
                        onConnect = { viewModel.connect(this) },
                        onSignMessage = { viewModel.signMessage(this, "Hello from Seeker Scout!") },
                        onDisconnect = { viewModel.disconnect() },
                        onScout = { key -> scan { viewModel.scout(key) } },
                        onSample = { scan { viewModel.sample() } },
                        modifier = Modifier.padding(innerPadding),
                    )
                }
                SeekerConnectDialogs(viewModel.dialogs)
            }
        }
    }
}

@Composable
fun WalletScreen(
    state: WalletUiState,
    onConnect: () -> Unit,
    onSignMessage: () -> Unit,
    onDisconnect: () -> Unit,
    onScout: (String) -> Unit = {},
    onSample: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var key by remember { mutableStateOf("") }
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item { ScoutHero(state.scouting, state.briefs.size, state.sample) }
        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (state.address == null) {
                    SeekerConnectButton(onClick = onConnect, enabled = !state.isLoading)
                } else {
                    Text(
                        text = "Connected: ${state.address.take(4)}…${state.address.takeLast(4)}",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Button(onClick = onSignMessage, enabled = !state.isLoading) {
                        Text("Sign message")
                    }
                    OutlinedButton(onClick = onDisconnect, enabled = !state.isLoading) {
                        Text("Disconnect")
                    }
                }
                if (BuildConfig.COINGECKO_API_KEY.isBlank()) {
                    OutlinedTextField(
                        value = key, onValueChange = { key = it.trim() }, singleLine = true,
                        label = { Text("CoinGecko key · session only") },
                        visualTransformation = PasswordVisualTransformation(),
                    )
                }
                Button(onClick = { onScout(key) }, enabled = !state.scouting &&
                    (key.isNotBlank() || BuildConfig.COINGECKO_API_KEY.isNotBlank() ||
                        BuildConfig.COINGECKO_PROXY.isNotBlank())) {
                    Text(if (state.scouting) "Scouting new Solana pools…" else "Scout new pools")
                }
                if (BuildConfig.DEBUG) {
                    OutlinedButton(onClick = onSample, enabled = !state.scouting) {
                        Text("Try sample pools · offline")
                    }
                }
            }
        }
        itemsIndexed(state.briefs) { index, brief ->
            androidx.compose.runtime.key(brief, state.sample) {
                PoolEntrance(index) {
                    Card {
                        Column(Modifier.padding(12.dp)) {
                            Text(brief.headline(), style = MaterialTheme.typography.titleMedium)
                            Text(brief.body(), style = MaterialTheme.typography.bodySmall)
                            Text(if (state.sample) "Sample data · offline" else "Data by CoinGecko API", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
        state.message?.let { message -> item {
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
            )
        } }
    }
}

@Preview(showBackground = true)
@Composable
fun WalletScreenDisconnectedPreview() {
    SeekerScoutTheme {
        WalletScreen(
            state = WalletUiState(),
            onConnect = {},
            onSignMessage = {},
            onDisconnect = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun WalletScreenConnectedPreview() {
    SeekerScoutTheme {
        WalletScreen(
            state = WalletUiState(address = "Ho5vmods3ZvjAegHJ8mZTnDa1zbp2Rw4HDNy8Ni2bjfU"),
            onConnect = {},
            onSignMessage = {},
            onDisconnect = {},
        )
    }
}
