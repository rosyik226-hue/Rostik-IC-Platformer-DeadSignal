package com.ic.platformer

import com.ic.platformer.data.net.ResultsFormatException
import com.ic.platformer.data.net.ResultsParser
import com.ic.platformer.data.net.SendResultRequest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ResultsParserTest {
    @Test
    fun parsesArrayOfObjects() {
        val r = ResultsParser.parse("""[{"userName":"A","project":"p","userResult":41},{"userName":"A","userResult":30}]""")
        assertEquals(2, r.size)
        assertEquals("41", r[0].result)
        assertEquals("A", r[0].userName)
        assertEquals("p", r[0].project)
    }

    @Test
    fun parsesObjectWithNestedArray() {
        val r = ResultsParser.parse("""{"status":"ok","data":[{"name":"B","score":7}]}""")
        assertEquals(1, r.size)
        assertEquals("7", r[0].result)
        assertEquals("B", r[0].userName)
    }

    @Test
    fun parsesSingleObjectAndNumbers() {
        assertEquals("41", ResultsParser.parse("""{"userResult":41}""").single().result)
        assertEquals(listOf("41", "30"), ResultsParser.parse("[41, 30]").map { it.result })
    }

    @Test
    fun keyMatchingIgnoresCase() {
        assertEquals("5", ResultsParser.parse("""[{"USERRESULT":5}]""").single().result)
    }

    @Test
    fun emptyAnswersGiveEmptyList() {
        assertTrue(ResultsParser.parse("").isEmpty())
        assertTrue(ResultsParser.parse("[]").isEmpty())
        assertTrue(ResultsParser.parse("null").isEmpty())
    }

    @Test(expected = ResultsFormatException::class)
    fun notJsonThrows() {
        ResultsParser.parse("<html>502 Bad Gateway</html>")
    }

    @Test
    fun sendRequestMatchesPostmanBody() {
        val text = Json.encodeToString(SendResultRequest("testProject", "TestName", 41))
        assertEquals("""{"project":"testProject","userName":"TestName","userResult":41}""", text)
    }
}
