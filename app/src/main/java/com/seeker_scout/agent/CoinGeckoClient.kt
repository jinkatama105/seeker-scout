package com.seeker_scout.agent

import com.seeker_scout.BuildConfig
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant

/**
 * CoinGecko onchain client (network: solana).
 *
 * Normal builds ship NO API key. They talk to our own proxy
 * (`BuildConfig.COINGECKO_PROXY`), which adds the key server-side. The proxy
 * is a Cloudflare Tunnel in front of `proxy/server.js`:
 *   EXPOSED_DOMAIN -> http://127.0.0.1:8788 -> https://api.coingecko.com/api/v3
 *
 * Leaving COINGECKO_PROXY unset falls back to a direct CoinGecko call with
 * a key supplied at runtime (debug/dev only) or via BuildConfig.
 *
 * Endpoints (proxied 1:1):
 *  GET /onchain/networks/solana/new_pools?include=base_token,dex
 *  GET /onchain/networks/solana/tokens/{address}/info
 */
class CoinGeckoClient(private val apiKey: String, private val pro: Boolean = false) {
    private val proxy: String? = BuildConfig.COINGECKO_PROXY.takeIf { it.isNotBlank() }
    private val base = when {
        proxy != null -> proxy
        pro -> "https://pro-api.coingecko.com/api/v3"
        else -> "https://api.coingecko.com/api/v3"
    }

    private fun get(path: String): JSONObject {
        val conn = URL(base + path).openConnection() as HttpURLConnection
        conn.setRequestProperty("accept", "application/json")
        // When going through the proxy the key lives on the server; never send
        // it from the phone.
        if (proxy == null && apiKey.isNotBlank()) {
            conn.setRequestProperty(if (pro) "x-cg-pro-api-key" else "x-cg-demo-api-key", apiKey)
        }
        conn.connectTimeout = 15_000; conn.readTimeout = 15_000
        val text = conn.inputStream.bufferedReader().readText()
        return JSONObject(text)
    }

    /** Newest Solana pools, enriched with token/info risk flags. */
    fun scoutNewPools(limit: Int = 10): List<PoolCandidate> {
        val root = get("/onchain/networks/solana/new_pools?include=base_token,dex")
        val data = root.optJSONArray("data") ?: return emptyList()
        val included = root.optJSONArray("included")
        val tokens = mutableMapOf<String, JSONObject>()
        if (included != null) for (i in 0 until included.length()) {
            val o = included.getJSONObject(i)
            if (o.optString("type") == "token") tokens[o.optString("id")] = o
        }
        val out = mutableListOf<PoolCandidate>()
        for (i in 0 until minOf(data.length(), limit)) {
            val pool = data.getJSONObject(i)
            val a = pool.getJSONObject("attributes")
            val rel = pool.optJSONObject("relationships")
            val baseId = rel?.optJSONObject("base_token")?.optJSONObject("data")?.optString("id") ?: ""
            val token = tokens[baseId]?.optJSONObject("attributes")
            val mint = baseId.removePrefix("solana_")
            val info = runCatching { tokenInfo(mint) }.getOrNull()
            val created = a.optString("pool_created_at")
            val ageH = runCatching {
                (Instant.now().epochSecond - Instant.parse(created).epochSecond) / 3600.0
            }.getOrDefault(0.0)
            val tx = a.optJSONObject("transactions")?.optJSONObject("h24")
            out += PoolCandidate(
                poolAddress = a.optString("address"),
                tokenAddress = mint,
                symbol = token?.optString("symbol") ?: a.optString("name").substringBefore(" /"),
                name = token?.optString("name") ?: a.optString("name"),
                reserveUsd = a.optString("reserve_in_usd").toDoubleOrNull() ?: 0.0,
                fdvUsd = a.optString("fdv_usd").toDoubleOrNull(),
                volume24hUsd = a.optJSONObject("volume_usd")?.optString("h24")?.toDoubleOrNull() ?: 0.0,
                buys24h = tx?.optInt("buys") ?: 0,
                sells24h = tx?.optInt("sells") ?: 0,
                poolAgeHours = ageH,
                mintAuthorityAlive = info?.mintAuthorityAlive,
                freezeAuthorityAlive = info?.freezeAuthorityAlive,
                honeypot = info?.honeypot,
                top10HolderPct = info?.top10HolderPct,
                holderCount = info?.holderCount,
                gtScore = info?.gtScore,
            )
        }
        return out
    }

    data class TokenInfo(
        val mintAuthorityAlive: Boolean?, val freezeAuthorityAlive: Boolean?,
        val honeypot: Boolean?, val top10HolderPct: Double?,
        val holderCount: Int?, val gtScore: Double?,
    )

    fun tokenInfo(mint: String): TokenInfo {
        val a = get("/onchain/networks/solana/tokens/$mint/info")
            .getJSONObject("data").getJSONObject("attributes")
        val holders = a.optJSONObject("holders")
        val dist = holders?.optJSONObject("distribution_percentage")
        return TokenInfo(
            mintAuthorityAlive = if (a.has("mint_authority")) !a.isNull("mint_authority") else null,
            freezeAuthorityAlive = if (a.has("freeze_authority")) !a.isNull("freeze_authority") else null,
            honeypot = if (a.has("is_honeypot")) a.optBoolean("is_honeypot") else null,
            top10HolderPct = dist?.optString("top_10")?.toDoubleOrNull(),
            holderCount = holders?.optInt("count"),
            gtScore = a.optDouble("gt_score").takeIf { !it.isNaN() },
        )
    }
}
