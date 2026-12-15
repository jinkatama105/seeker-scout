package com.seeker_scout.agent

/** One Solana pool candidate, fields mapped from CoinGecko onchain API. */
data class PoolCandidate(
    val poolAddress: String,
    val tokenAddress: String,
    val symbol: String,
    val name: String,
    val reserveUsd: Double,          // attributes.reserve_in_usd
    val fdvUsd: Double?,             // attributes.fdv_usd
    val volume24hUsd: Double,        // attributes.volume_usd.h24
    val buys24h: Int,                // attributes.transactions.h24.buys
    val sells24h: Int,               // attributes.transactions.h24.sells
    val poolAgeHours: Double,        // from attributes.pool_created_at
    val mintAuthorityAlive: Boolean?,   // token/info: mint_authority != null
    val freezeAuthorityAlive: Boolean?, // token/info: freeze_authority != null
    val honeypot: Boolean?,             // token/info: is_honeypot
    val top10HolderPct: Double?,        // token/info holder distribution top_10
    val holderCount: Int?,              // token/info holders.count
    val gtScore: Double?,               // token/info gt_score
)

enum class Verdict { PASS, WATCH, REJECT }

data class ScoutBrief(
    val candidate: PoolCandidate,
    val score: Int, // 0..100, higher = safer
    val verdict: Verdict,
    val reasons: List<String>,
) {
    fun headline(): String = "${candidate.symbol} · $score/100 · $verdict"
    fun body(): String = reasons.joinToString(" · ")
}

/**
 * Deterministic risk screen. Every point is traceable to a CoinGecko field;
 * unknown fields cost points instead of being assumed safe.
 */
object ScoutScoring {
    fun score(c: PoolCandidate): ScoutBrief {
        var s = 100
        val r = mutableListOf<String>()

        if (c.honeypot == true) { s -= 60; r += "honeypot flag" }
        if (c.mintAuthorityAlive == true) { s -= 25; r += "mint authority still live" }
        else if (c.mintAuthorityAlive == null) { s -= 8; r += "mint authority unknown" }
        else r += "mint authority revoked"

        if (c.freezeAuthorityAlive == true) { s -= 15; r += "freeze authority still live" }

        when {
            c.reserveUsd < 5_000 -> { s -= 30; r += "thin liquidity \$${c.reserveUsd.toInt()}" }
            c.reserveUsd < 20_000 -> { s -= 15; r += "low liquidity \$${c.reserveUsd.toInt()}" }
            c.reserveUsd < 100_000 -> { s -= 5; r += "liquidity \$${c.reserveUsd.toInt()}" }
            else -> r += "deep liquidity \$${c.reserveUsd.toInt()}"
        }

        when {
            c.top10HolderPct == null -> { s -= 8; r += "holder concentration unknown" }
            c.top10HolderPct > 60 -> { s -= 25; r += "top-10 holders ${c.top10HolderPct.toInt()}%" }
            c.top10HolderPct > 40 -> { s -= 12; r += "top-10 holders ${c.top10HolderPct.toInt()}%" }
            else -> r += "holders spread (top-10 ${c.top10HolderPct.toInt()}%)"
        }

        if (c.holderCount != null && c.holderCount < 100) { s -= 10; r += "only ${c.holderCount} holders" }
        if (c.poolAgeHours < 1) { s -= 10; r += "pool <1h old" }
        else if (c.poolAgeHours < 6) { s -= 4; r += "pool ${c.poolAgeHours.toInt()}h old" }

        val trades = c.buys24h + c.sells24h
        if (trades > 0 && c.sells24h > c.buys24h * 2) { s -= 10; r += "sell pressure ${c.sells24h} sells vs ${c.buys24h} buys" }
        if (c.volume24hUsd > 0 && c.reserveUsd > 0 && c.volume24hUsd / c.reserveUsd > 10) {
            s -= 8; r += "volume/liquidity churn x${(c.volume24hUsd / c.reserveUsd).toInt()}"
        }
        c.gtScore?.let { if (it < 30) { s -= 10; r += "GT score ${it.toInt()}" } }

        s = s.coerceIn(0, 100)
        val verdict = when {
            c.honeypot == true || s < 40 -> Verdict.REJECT
            s < 70 -> Verdict.WATCH
            else -> Verdict.PASS
        }
        return ScoutBrief(c, s, verdict, r)
    }

    fun rank(candidates: List<PoolCandidate>): List<ScoutBrief> =
        candidates.map(::score).sortedByDescending { it.score }
}
