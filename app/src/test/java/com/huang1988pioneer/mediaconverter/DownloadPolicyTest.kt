package com.huang1988pioneer.mediaconverter

import com.huang1988pioneer.mediaconverter.engine.DownloadPolicy
import com.huang1988pioneer.mediaconverter.engine.FailureText
import com.huang1988pioneer.mediaconverter.engine.SearchRank
import com.huang1988pioneer.mediaconverter.model.DownloadTask
import com.huang1988pioneer.mediaconverter.model.UiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DownloadPolicyTest {
    @Test
    fun pasteExplainsSkippedLinksAndPreservesCurrentPreview() {
        val before = Session.state.value
        val first = "https://youtu.be/abc"
        val second = "https://b23.tv/BV123"
        val current = UiState(urlText = first, parsing = true, previewFailures = mapOf(first to "解析失敗"))
        try {
            Session.state.value = current
            assertEquals("剪貼簿沒有文字", Session.pasteLinks("  "))
            assertEquals("剪貼簿沒有有效的影片網址", Session.pasteLinks("https://"))
            assertEquals("這些連結都已在清單中", Session.pasteLinks("「$first」"))
            assertEquals(current, Session.state.value)
            assertEquals("已貼上新連結", Session.pasteLinks("$first，$second。"))
            assertEquals("$first\n$second", Session.state.value.urlText)
            assertFalse(Session.state.value.parsing)
            assertTrue(Session.state.value.previewFailures.isEmpty())
        } finally {
            Session.state.value = before
        }
    }

    @Test
    fun platformLabelsUseOnlyTheActualHost() {
        assertEquals("其他網站", DownloadPolicy.platformOf("https://example.org/bilibili.com"))
        assertEquals("YouTube", DownloadPolicy.platformOf("https://youtu.be/abc?ref=b23.tv"))
        assertEquals("Bilibili", DownloadPolicy.platformOf("https://b23.tv/abc"))
    }

    @Test
    fun extractsLinksFromChineseShareTextWithoutLosingQueryOrOrder() {
        val first = "https://youtu.be/abc?list=PL123&index=2"
        val second = "https://b23.tv/BV123"
        val shared = "影片：$first，$second。\n「$first」"
        assertEquals(listOf(first, second), DownloadPolicy.splitUrls(shared))
        assertEquals("$first\n$second", DownloadPolicy.appendLinks(first, shared))
        val query = "https://example.org/watch?q=甲，乙&url=https://youtu.be/abc"
        assertEquals(listOf(query), DownloadPolicy.splitUrls(query))
        val path = "https://example.org/影片（上）"
        assertEquals(listOf(path), DownloadPolicy.splitUrls("影片：「$path」。"))
        assertTrue(DownloadPolicy.splitUrls("badhttps://youtu.be/a ftp://bad.test").isEmpty())
    }

    @Test
    fun keepsEncodedVideoPathsIntactWhenRemovingTracking() {
        val url = "https://www.youtube.com/shorts/a%2Fb%20c?list=PL123"
        assertEquals(url, DownloadPolicy.normalizeMediaUrl("$url&si=track", true))
    }

    @Test
    fun unrelatedHostsKeepTheirQueryParametersAndDefaultSettings() {
        for (host in listOf("notyoutube.com", "youtube.com.example.org", "notbilibili.com", "youtube-nocookie.com.test")) {
            val url = "https://$host/video/abc?list=123&si=keep"
            assertEquals(url, DownloadPolicy.normalizeMediaUrl(url, false))
            assertEquals(8, DownloadPolicy.concurrentFragments(url))
        }
        assertTrue(DownloadPolicy.isYouTubeUrl("https://Music.YouTube.com/watch?v=123"))
        assertTrue(DownloadPolicy.isBilibiliUrl("https://m.bilibili.com/video/abc"))
    }

    @Test
    fun invalidInputShowsFeedbackAndEditingClearsIt() {
        val before = Session.state.value
        try {
            Session.setUrl("  ")
            assertFalse(Session.hasValidInput())
            assertEquals("請貼上影片網址", Session.state.value.previewError)
            Session.setUrl("https://")
            assertFalse(Session.hasValidInput())
            assertTrue(Session.state.value.previewError.orEmpty().contains("HTTPS"))
            Session.setUrl("https://youtu.be/abc")
            assertTrue(Session.hasValidInput())
            assertEquals(null, Session.state.value.previewError)
            for (format in listOf("MP4", "MP3", "MP4")) {
                Session.setFormat(format, "4K")
                assertEquals(format, Session.state.value.format)
                assertEquals("4K", Session.state.value.quality)
                assertEquals("https://youtu.be/abc", Session.state.value.urlText)
            }
        } finally {
            Session.state.value = before
        }
    }

    @Test
    fun rejectsMalformedLinksBeforePreviewAndConversion() {
        for (input in listOf("   ", "錯誤網址", "https://", "http:///video", "https://bad_host/x", "https://example.org:99999/a")) {
            assertTrue(input, DownloadPolicy.splitUrls(input).isEmpty())
            assertEquals("", DownloadPolicy.appendLinks("", input))
        }
        val valid = "HTTPS://youtu.be/abc"
        assertEquals(listOf(valid), DownloadPolicy.splitUrls("https:// $valid $valid"))
    }

    @Test
    fun clearHistoryPreservesActiveWorkAndPreferences() {
        val tasks = listOf("running", "done", "failed", "queued", "canceled").map {
            DownloadTask(it, "https://youtu.be/$it", it, "MP4", "4K", false, false, it)
        }
        val before = UiState(tasks = tasks, recentLinks = listOf("sample"), theme = "dark")
        val after = before.withoutHistory()
        assertEquals(listOf("running", "queued"), after.tasks.map { it.status })
        assertTrue(after.recentLinks.isEmpty())
        assertEquals("dark", after.theme)
    }

    @Test
    fun appendPreservesOrderAndIgnoresDuplicates() {
        val first = "https://youtu.be/abc"
        val second = "https://www.bilibili.com/video/BV123"
        assertEquals("$first\n$second", DownloadPolicy.appendLinks(first, "$first $second $second"))
        assertEquals(first, DownloadPolicy.appendLinks(first, "no link"))
    }

    @Test
    fun recentLinksMoveToFrontAndKeepTwentyGroups() {
        val old = (1..21).map { "https://youtu.be/$it" }
        val recent = DownloadPolicy.recentGroups(old, listOf(old[10]))
        assertEquals(20, recent.size)
        assertEquals(old[10], recent.first())
        assertEquals(1, recent.count { it == old[10] })
        assertEquals("a\nb", DownloadPolicy.recentGroups(recent, listOf("a", "b")).first())
    }

    @Test
    fun parsesDownloadSpeedAndRemainingTime() {
        assertEquals("8.30MiB/s  剩餘 00:12",
            DownloadPolicy.transferDetail("[download] 54.3% of ~47MiB at 8.30MiB/s ETA 00:12"))
        assertEquals("下載中", DownloadPolicy.transferDetail("[download]   0.0% of 5MiB at Unknown ETA Unknown"))
        assertEquals(null, DownloadPolicy.transferDetail("[Merger] Merging formats"))
    }

    @Test
    fun youtubeUsesFewerFragmentsThanBilibili() {
        assertEquals(4, DownloadPolicy.concurrentFragments("https://www.youtube.com/watch?v=abc"))
        assertEquals(16, DownloadPolicy.concurrentFragments("https://www.bilibili.com/video/BV1xx/"))
        assertEquals(8, DownloadPolicy.concurrentFragments("https://vimeo.com/1"))
    }

    @Test
    fun uhdPrecedesLowerResolutionAvc() {
        val selector = DownloadPolicy.mp4FormatSelector("4K")
        assertTrue(selector.startsWith("bestvideo[height=2160][ext=mp4]"))
        assertTrue(selector.contains("bestvideo[height=2160]+bestaudio/"))
        assertTrue(selector.contains("bestvideo[height<=2160][vcodec^=avc1]"))
    }

    @Test
    fun mp4SelectorCapsHeightAndPrefersAvc() {
        val selector = DownloadPolicy.mp4FormatSelector("1080P")
        assertTrue(selector.startsWith("bestvideo[height<=1080][vcodec^=avc1]"))
        assertEquals(2160, DownloadPolicy.parseMaxHeight("4K"))
        assertEquals("720P", DownloadPolicy.normalizeQuality("720"))
    }

    @Test
    fun stripsTrackingAndPlaylistWhenSingleVideo() {
        val cleaned = DownloadPolicy.normalizeMediaUrl(
            "https://www.youtube.com/watch?v=abc&list=PLxx&si=track",
            preservePlaylistParams = false
        )
        assertTrue(cleaned.contains("v=abc"))
        assertFalse(cleaned.contains("list="))
        assertFalse(cleaned.contains("si="))
        val playlist = DownloadPolicy.normalizeMediaUrl(
            "https://www.youtube.com/watch?v=abc&list=PLxx",
            preservePlaylistParams = true
        )
        assertTrue(playlist.contains("list=PLxx"))
    }

    @Test
    fun splitsSeveralUrls() {
        val urls = DownloadPolicy.splitUrls("https://youtu.be/a\nhttps://www.bilibili.com/video/BV1/\nnot-a-url")
        assertEquals(2, urls.size)
    }

    @Test
    fun searchKeepsOnlyFullKeyword() {
        assertTrue(SearchRank.matchesKeyword("煙とブルー live", "desc", "煙とブルー"))
        assertFalse(SearchRank.matchesKeyword("只提到煙", "藍色天空", "煙とブルー"))
        val ordered = SearchRank.interleave(listOf("y1", "y2"), listOf("b1"))
        assertEquals(listOf("y1", "b1", "y2"), ordered)
    }

    @Test
    fun forbiddenLogBecomesCookieHint() {
        val text = FailureText.summarize("ERROR: unable to download video data: HTTP Error 403: Forbidden")
        assertTrue(text.contains("403"))
        assertTrue(text.contains("cookies"))
    }
}
