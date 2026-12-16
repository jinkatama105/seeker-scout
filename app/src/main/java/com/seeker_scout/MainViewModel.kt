package com.seeker_scout

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import com.funkatronics.encoders.Base58
import com.solanamobile.seekerconnect.DappIdentity
import com.solanamobile.seekerconnect.SeekerConnect
import com.solanamobile.seekerconnect.SeekerConnectConfig
import com.solanamobile.seekerconnect.SeekerConnectException
import com.solanamobile.seekerconnect.android.MwaSeekerLink
import com.solanamobile.seekerconnect.android.SharedPreferencesAuthorizationCache
import com.solanamobile.seekerconnect.compose.SeekerConnectDialogState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.seeker_scout.agent.CoinGeckoClient
import com.seeker_scout.agent.ScoutBrief
import com.seeker_scout.agent.ScoutNotifier
import com.seeker_scout.agent.ScoutScoring

data class WalletUiState(
    val address: String? = null,
    val isLoading: Boolean = false,
    val message: String? = null,
    val briefs: List<ScoutBrief> = emptyList(),
    val scouting: Boolean = false,
    val sample: Boolean = false,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val dialogs = SeekerConnectDialogState()

    // Replace with your app's own domain and host a Digital Asset Links file there so
    // wallets can verify your app identity: https://docs.solanamobile.com/android-native/using_mobile_wallet_adapter
    private val seekerConnect = SeekerConnect(
        SeekerConnectConfig(
            identity = DappIdentity("Seeker Scout", "https://seeker-scout-proxy.mwhy74138.workers.dev", "favicon.ico"),
            chain = "solana:devnet",
        ),
        MwaSeekerLink(application),
        SharedPreferencesAuthorizationCache(application),
        dialogs,
    )

    private val _uiState = MutableStateFlow(WalletUiState())
    val uiState: StateFlow<WalletUiState> = _uiState.asStateFlow()

    init {
        seekerConnect.authorization
            .onEach { authorization -> _uiState.update { it.copy(address = authorization?.accounts?.first()?.address) } }
            .launchIn(viewModelScope)
        viewModelScope.launch { seekerConnect.restore() }
    }

    fun connect(host: ComponentActivity) = host.lifecycleScope.launch {
        perform { seekerConnect.connect(host); null }
    }

    fun signMessage(host: ComponentActivity, message: String) = host.lifecycleScope.launch {
        perform {
            val address = checkNotNull(_uiState.value.address)
            val signature = seekerConnect.signMessages(host, listOf(address), listOf(message.encodeToByteArray())).single()
            "Signature: ${Base58.encodeToString(signature)}"
        }
    }

    /** Run one scout cycle: new Solana pools -> risk screen -> briefs + notification for PASS. */
    fun scout(key: String) = viewModelScope.launch {
        _uiState.update { it.copy(scouting = true, message = null, briefs = emptyList(), sample = false) }
        try {
            val briefs = withContext(Dispatchers.IO) {
                val client = CoinGeckoClient(key.ifBlank { BuildConfig.COINGECKO_API_KEY }, BuildConfig.COINGECKO_PRO)
                ScoutScoring.rank(client.scoutNewPools(limit = 10))
            }
            _uiState.update { it.copy(briefs = briefs, scouting = false) }
            briefs.firstOrNull { it.verdict.name == "PASS" }?.let {
                ScoutNotifier.notifyBrief(getApplication(), it)
            }
        } catch (e: Exception) {
            _uiState.update { it.copy(scouting = false, message = "Scout failed: ${e.message}") }
        }
    }

    fun sample() {
        if (!BuildConfig.DEBUG || _uiState.value.scouting) return
        val demo = com.seeker_scout.agent.PoolCandidate(
            "sample", "sample", "DEMO", "Offline example", 250000.0, null, 180000.0,
            420, 310, 30.0, false, false, false, 22.0, 5400, 78.0
        )
        val briefs = ScoutScoring.rank(listOf(demo,
            demo.copy(symbol = "DEMO-B", poolAddress = "sample-b", freezeAuthorityAlive = true,
                reserveUsd = 15000.0, top10HolderPct = 48.0, poolAgeHours = 3.0),
            demo.copy(symbol = "DEMO-C", poolAddress = "sample-c", honeypot = true)))
        _uiState.update { it.copy(briefs = briefs, sample = true, message = null) }
        briefs.firstOrNull { it.verdict.name == "PASS" }?.let { ScoutNotifier.notifyBrief(getApplication(), it) }
    }

    fun disconnect() = viewModelScope.launch {
        perform { seekerConnect.disconnect(); null }
    }

    private suspend fun perform(action: suspend () -> String?) {
        _uiState.update { it.copy(isLoading = true, message = null) }
        try {
            val message = action()
            _uiState.update { it.copy(message = message) }
        } catch (e: SeekerConnectException) {
            _uiState.update { it.copy(message = "Failed: ${e.code}") }
        } finally {
            _uiState.update { it.copy(isLoading = false) }
        }
    }
}
