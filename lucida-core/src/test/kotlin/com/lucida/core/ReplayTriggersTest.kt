package com.lucida.core

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** testdata/replay/trigger_groups.json, the same vectors the browser SDK runs. */
class ReplayTriggersTest {
    @Test fun sharedVectors() {
        val j = Json.decodeObj(File("${System.getenv("LUCIDA_TESTDATA") ?: "../../../testdata"}/replay/trigger_groups.json").readText())
        val cases = (j["cases"] as List<*>).filterIsInstance<Map<*, *>>()
        assertTrue(cases.isNotEmpty())
        for (c in cases) {
            val name = c["name"] as String
            val t = ReplayTriggers((c["groups"] as List<*>).filterIsInstance<Map<*, *>>().mapNotNull { ReplayTriggerGroup.parse(it) })
            for (s in (c["steps"] as List<*>).filterIsInstance<Map<*, *>>()) {
                (s["screen"] as? String)?.let { t.screen(it) }

                @Suppress("UNCHECKED_CAST")
                (s["event"] as? String)?.let { t.event(it, (s["properties"] as? Obj) ?: emptyMap()) }

                @Suppress("UNCHECKED_CAST")
                (s["flags"] as? Map<String, Any?>)?.let { t.flags(it) }
            }
            val fired = t.decide(c["session_id"] as String)
            assertEquals(c["fired"] as String?, fired?.id, name)
            (c["min_duration_ms"] as? Number)?.let { assertEquals(it.toLong(), fired?.minDurationMs, name) }
        }
    }

    @Test fun samplingMatchesTheSharedHash() {
        assertEquals(0xbf9cf968L, ReplaySampling.fnv1a32("foobar"))
        assertEquals(582717382L, ReplaySampling.fnv1a32("0190a1b2-c3d4-7e5f-8a9b-0c1d2e3f4a5b:checkout"))
    }

    @Test fun remoteConfigParsesTriggerGroups() {
        val rc = RemoteReplayConfig.parse(
            """{"replay_trigger_groups":[{"id":"co","match":"all","events":["checkout_failed"],"url_patterns":["^Cart"],"flag":{"key":"x","variant":"b"},"sample_rate":0.5,"min_duration_ms":2000},{"name":"no id"}]}""",
        )!!
        assertEquals(1, rc.triggerGroups.size)
        val g = rc.triggerGroups[0]
        assertEquals("co", g.id)
        assertTrue(g.matchAll)
        assertEquals(listOf("^Cart"), g.screenPatterns)
        assertEquals("b", g.flagVariant)
        assertEquals(2000L, g.minDurationMs)
    }

    @Test fun aNewSessionStartsOver() {
        val t = ReplayTriggers(listOf(ReplayTriggerGroup(id = "co", events = listOf("checkout_failed"))))
        t.event("checkout_failed", emptyMap())
        assertEquals("co", t.decide("s-1")?.id)
        assertNull(t.decide("s-2"))
    }
}
