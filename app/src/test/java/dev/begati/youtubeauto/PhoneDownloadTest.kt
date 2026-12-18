package dev.begati.youtubeauto

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** PD-01..19 (spec phone-download). */
class PhoneDownloadTest {
    @Test
    fun `PD-18 the phone download labels exist in every language`() {
        val pt = File("src/main/res/values-pt/strings.xml").readText()
        for ((key, words) in listOf(
            "group_downloads" to "Downloads", "flag_wifi_only" to "Baixar só no Wi-Fi",
            "dl_waiting_wifi" to "Aguardando Wi-Fi", "dl_search_hint" to "Buscar ou colar link", "dl_download" to "Baixar",
            "dl_search_failed" to "Não foi possível buscar. Tente de novo.", "dl_search_empty" to "Nenhum vídeo encontrado",
        )) assertTrue(key, pt.contains("<string name=\"$key\">$words</string>"))
        val keys = listOf("group_downloads", "flag_wifi_only", "summary_wifi_only", "dl_waiting_wifi", "dl_search_hint",
            "dl_download", "dl_searching", "dl_search_failed", "dl_search_empty")
        val dirs = File("src/main/res").listFiles()!!.filter { it.name.startsWith("values") && File(it, "strings.xml").exists() }
        assertTrue(dirs.size >= 11)
        for (dir in dirs) {
            val s = File(dir, "strings.xml").readText()
            for (k in keys) assertTrue("${dir.name} $k", Regex("<string name=\"$k\">[^<]+</string>").containsMatchIn(s))
        }
    }

    @Test
    fun `PD-11 the Wi-Fi only switch is off in a Downloads group after the car group`() {
        val flag = FLAGS.single { it.key == "wifiOnly" }
        assertEquals(R.string.flag_wifi_only, flag.title)
        assertFalse(flag.default)
        val groups = PHONE_GROUPS.map { it.first }
        assertEquals(groups.indexOf(R.string.group_car) + 1, groups.indexOf(R.string.group_downloads))
        assertEquals(listOf("wifiOnly"), PHONE_GROUPS.single { it.first == R.string.group_downloads }.second)
        assertEquals(R.string.summary_wifi_only, SWITCH_SUMMARIES["wifiOnly"])
        assertTrue("wifiOnly" in SETTING_ICONS)
    }

    @Test
    fun `PD-12 the car settings leave out Wi-Fi only`() {
        assertFalse(CAR_SETTINGS.any { it.first == "wifiOnly" })
    }

    @Test
    fun `PD-13 with the switch off any network downloads`() {
        assertTrue(downloadAllowed(wifiOnly = false, onWifi = true))
        assertTrue(downloadAllowed(wifiOnly = false, onWifi = false))
    }

    @Test
    fun `PD-14 with the switch on only Wi-Fi downloads`() {
        assertTrue(downloadAllowed(wifiOnly = true, onWifi = true))
        assertFalse(downloadAllowed(wifiOnly = true, onWifi = false))
    }

    @Test
    fun `PD-19 a download waiting for Wi-Fi reads Aguardando Wi-Fi`() {
        val str = { id: Int, arg: Any? -> pt(id, arg) }
        val id = "aaaaaaaaaaa"
        assertEquals("Aguardando Wi-Fi", statusLabel(Download(id, state = State.QUEUED, waitingWifi = true), str))
        assertEquals("Aguardando Wi-Fi", statusLabel(Download(id, state = State.RUNNING, progress = 40, waitingWifi = true), str))
        assertEquals("Na fila", statusLabel(Download(id, state = State.QUEUED), str))
        assertEquals("Baixando 40%", statusLabel(Download(id, state = State.RUNNING, progress = 40), str))
        // The flag survives the stored list, so the phone screen reads it from what the service wrote.
        assertTrue(fromJson(toJson(listOf(Download(id, waitingWifi = true)))).single().waitingWifi)
        assertFalse(fromJson(toJson(listOf(Download(id)))).single().waitingWifi)
    }
}
