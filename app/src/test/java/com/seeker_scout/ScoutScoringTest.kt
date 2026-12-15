package com.seeker_scout

import com.seeker_scout.agent.PoolCandidate
import com.seeker_scout.agent.ScoutScoring
import com.seeker_scout.agent.Verdict
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoutScoringTest {
    private fun c(
        symbol: String, reserve: Double, mint: Boolean?, freeze: Boolean?,
        honeypot: Boolean?, top10: Double?, holders: Int?, ageH: Double,
        buys: Int, sells: Int, vol: Double, gt: Double?,
    ) = PoolCandidate("pool", "mint", symbol, symbol, reserve, null, vol, buys, sells,
        ageH, mint, freeze, honeypot, top10, holders, gt)

    @Test fun safePasses() {
        val b = ScoutScoring.score(c("SAFE", 250_000.0, false, false, false, 22.0, 5400, 30.0, 420, 310, 180_000.0, 78.0))
        assertEquals(Verdict.PASS, b.verdict); assertTrue(b.score >= 90)
    }
    @Test fun rugRejected() {
        val b = ScoutScoring.score(c("RUG", 3_000.0, true, true, false, 82.0, 57, 0.4, 90, 260, 90_000.0, 12.0))
        assertEquals(Verdict.REJECT, b.verdict); assertTrue(b.score < 40)
    }
    @Test fun honeypotRejectedDespiteLiquidity() {
        val b = ScoutScoring.score(c("HONEY", 80_000.0, false, false, true, 30.0, 900, 12.0, 200, 5, 20_000.0, 60.0))
        assertEquals(Verdict.REJECT, b.verdict)
    }
    @Test fun unknownFieldsCostPoints() {
        val known = ScoutScoring.score(c("A", 250_000.0, false, false, false, 22.0, 5400, 30.0, 420, 310, 180_000.0, 78.0))
        val unknown = ScoutScoring.score(c("B", 250_000.0, null, null, null, null, null, 30.0, 420, 310, 180_000.0, null))
        assertTrue(unknown.score < known.score)
    }
}
