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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.seeker_scout.agent.ScoutBrief
import com.seeker_scout.agent.Verdict
import com.seeker_scout.ui.theme.Accent
import com.seeker_scout.ui.theme.Bg
import com.seeker_scout.ui.theme.CardWhite
import com.seeker_scout.ui.theme.Faint
import com.seeker_scout.ui.theme.GreenInk
import com.seeker_scout.ui.theme.GreenTint
import com.seeker_scout.ui.theme.Ink
import com.seeker_scout.ui.theme.Line
import com.seeker_scout.ui.theme.PinkInk
import com.seeker_scout.ui.theme.PinkTint
import com.seeker_scout.ui.theme.RedInk
import com.seeker_scout.ui.theme.RedTint
import com.seeker_scout.ui.theme.SeekerScoutTheme
import com.seeker_scout.ui.theme.Slate
import com.seeker_scout.ui.theme.Tint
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

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Bg,
                ) { innerPadding ->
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
        modifier = modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { ScoutHero(state.scouting, state.briefs.size, state.sample) }

        // Primary CTA in the thumb zone.
        item {
            Button(
                onClick = { onScout(key) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = !state.scouting && (
                    key.isNotBlank() || BuildConfig.COINGECKO_API_KEY.isNotBlank() ||
                        BuildConfig.COINGECKO_PROXY.isNotBlank()
                    ),
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.White),
            ) {
                Text(
                    if (state.scouting) "Scouting new pools…" else "Scout new pools",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                )
            }
        }

        // Wallet identity, explained straight.
        item {
            WhitePanel {
                if (state.address == null) {
                    SeekerConnectButton(onClick = onConnect, enabled = !state.isLoading)
                } else {
                    Text(
                        "Connected · ${state.address.take(4)}…${state.address.takeLast(4)}",
                        color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onSignMessage,
                            enabled = !state.isLoading,
                            shape = RoundedCornerShape(10.dp),
                        ) { Text("Sign message") }
                        OutlinedButton(
                            onClick = onDisconnect,
                            enabled = !state.isLoading,
                            shape = RoundedCornerShape(10.dp),
                        ) { Text("Disconnect") }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "No custody. Scout never signs a transaction or moves funds.",
                    color = Slate, fontSize = 11.5.sp, lineHeight = 16.sp,
                )
            }
        }

        // How it works — 4 numbered steps.
        item { Steps() }

        // Debug-only controls + local dev key field.
        if (BuildConfig.DEBUG) {
            item {
                OutlinedButton(
                    onClick = onSample,
                    enabled = !state.scouting,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                ) { Text("Try sample pools · offline") }
            }
        }
        if (BuildConfig.COINGECKO_API_KEY.isBlank()) {
            item {
                OutlinedTextField(
                    value = key, onValueChange = { key = it.trim() }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    label = { Text("CoinGecko key · session only") },
                    visualTransformation = PasswordVisualTransformation(),
                )
            }
        }

        // Briefs.
        itemsIndexed(state.briefs) { index, brief ->
            androidx.compose.runtime.key(brief, state.sample) {
                PoolEntrance(index) {
                    BriefCard(brief, state.sample)
                }
            }
        }

        state.message?.let { message ->
            item {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        item { Faq() }
    }
}

@Composable
private fun WhitePanel(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardWhite)
            .border(1.dp, Line, RoundedCornerShape(16.dp))
            .padding(14.dp),
    ) { content() }
}

@Composable
private fun BriefCard(brief: ScoutBrief, sample: Boolean) {
    val (chipBg, chipInk) = when (brief.verdict) {
        Verdict.PASS -> GreenTint to GreenInk
        Verdict.WATCH -> PinkTint to PinkInk
        Verdict.REJECT -> RedTint to RedInk
    }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardWhite)
            .border(1.dp, Line, RoundedCornerShape(16.dp))
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(brief.candidate.symbol, color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            Spacer(Modifier.width(8.dp))
            Text("${brief.score}/100", color = Slate, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.weight(1f))
            Text(
                brief.verdict.name,
                color = chipInk,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(chipBg).padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(brief.body(), color = Slate, fontSize = 12.sp, lineHeight = 17.sp)
        Spacer(Modifier.height(6.dp))
        Text(
            if (sample) "Sample data · offline" else "Data by CoinGecko API",
            color = Faint, fontSize = 10.sp,
        )
    }
}

@Composable
private fun Steps() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("HOW IT WORKS", color = Accent, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Text(
            "From a fresh pool to a verdict in one tap.",
            color = Ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 24.sp,
        )
        val steps = listOf(
            "1" to ("Connect" to "Link a wallet with Seeker Connect — or skip it and just scout."),
            "2" to ("Scout" to "Pull the newest Solana pools from live onchain data."),
            "3" to ("Read the brief" to "Score out of 100, a verdict, and the exact reasons."),
            "4" to ("Verify" to "Every point maps to a field you can check yourself."),
        )
        for ((n, p) in steps) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardWhite)
                    .border(1.dp, Line, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(30.dp).clip(RoundedCornerShape(9.dp)).background(Tint),
                    contentAlignment = Alignment.Center,
                ) { Text(n, color = Accent, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(p.first, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(p.second, color = Slate, fontSize = 12.sp, lineHeight = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun Faq() {
    var open by remember { mutableStateOf(-1) }
    val qa = listOf(
        "Does Scout hold my funds?" to "No. It never signs, never sends, never custodies. Your wallet stays yours.",
        "Where does the score come from?" to "Deterministic rules over CoinGecko fields. Unknown fields cost points instead of being assumed safe.",
        "Can I trust a PASS?" to "A PASS means no red flags were found — it is not a guarantee of safety.",
        "Do I need an API key?" to "No. The proxy injects the key server-side; the APK ships no key.",
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("FAQ", color = Accent, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Text("Straight answers.", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        qa.forEachIndexed { i, (q, a) ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardWhite)
                    .border(1.dp, Line, RoundedCornerShape(14.dp))
                    .clickable { open = if (open == i) -1 else i }
                    .padding(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(q, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Text(if (open == i) "−" else "+", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                if (open == i) {
                    Spacer(Modifier.height(8.dp))
                    Text(a, color = Slate, fontSize = 12.sp, lineHeight = 17.sp)
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F6FB)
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

@Preview(showBackground = true, backgroundColor = 0xFFF7F6FB)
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
