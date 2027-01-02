package com.focuslearn.app.data.remote

import android.text.Html
import android.util.Xml
import com.focuslearn.app.BuildConfig
import com.focuslearn.app.data.local.entity.CurrentAffairsEntity
import com.focuslearn.app.data.local.seed.SeedData
import com.focuslearn.app.domain.model.AffairsCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate

/**
 * Fetches verified current affairs from:
 *   1. Configured JSON backend URL (BuildConfig.CURRENT_AFFAIRS_API_URL), if provided.
 *   2. Multi-source official/reputable Indian RSS fallback chain:
 *      - The Hindu (National RSS)
 *      - Indian Express (India RSS)
 *      - PIB Official Press Releases RSS
 *      - RBI Official Press Releases RSS
 *
 * Sanitizes BOM, HTML error pages, and malformed XML so refresh never crashes with "unexpected token".
 */
class CurrentAffairsRemote {

    data class FetchResult(
        val items: List<CurrentAffairsEntity>,
        val sourceDescription: String,
        val errorMessage: String? = null
    )

    private data class RssSource(
        val name: String,
        val url: String
    )

    private val rssSources = listOf(
        RssSource("The Hindu (National)", "https://www.thehindu.com/news/national/feeder/default.rss"),
        RssSource("Indian Express (India)", "https://indianexpress.com/section/india/feed/"),
        RssSource("PIB (Official)", "https://pib.gov.in/RssMain.aspx?ModId=6&Lang=1&Regid=3"),
        RssSource("RBI (Official)", "https://www.rbi.org.in/pressreleases_rss.xml")
    )

    suspend fun fetchDailyAffairs(): FetchResult = withContext(Dispatchers.IO) {
        val apiUrl = BuildConfig.CURRENT_AFFAIRS_API_URL.trim()
        if (apiUrl.isNotEmpty()) {
            runCatching { fetchFromJsonBackend(apiUrl) }
                .onSuccess { list ->
                    if (list.isNotEmpty()) {
                        return@withContext FetchResult(list, "Verified Backend Feed")
                    }
                }
        }

        val combinedItems = mutableListOf<CurrentAffairsEntity>()
        val succeededSources = mutableListOf<String>()
        var lastError: String? = null

        for (source in rssSources) {
            if (combinedItems.size >= 10) break
            val parsed = runCatching { fetchRssFeed(source, limit = 6) }
            parsed.onSuccess { items ->
                if (items.isNotEmpty()) {
                    combinedItems.addAll(items)
                    succeededSources.add(source.name)
                }
            }.onFailure { ex ->
                lastError = "${source.name}: ${ex.message ?: "Parse/network error"}"
            }
        }

        if (combinedItems.isNotEmpty()) {
            FetchResult(
                items = combinedItems.take(10),
                sourceDescription = succeededSources.joinToString(" + ")
            )
        } else {
            FetchResult(
                items = emptyList(),
                sourceDescription = "Offline Cache",
                errorMessage = lastError ?: "Could not reach news feeds. Check internet and try again."
            )
        }
    }

    private fun fetchFromJsonBackend(urlString: String): List<CurrentAffairsEntity> {
        val body = httpGet(urlString).trimStart('\uFEFF').trim()
        val root = JSONObject(body)
        val array: JSONArray = root.optJSONArray("items") ?: JSONArray()
        val now = System.currentTimeMillis()
        val today = LocalDate.now().toString()
        val results = mutableListOf<CurrentAffairsEntity>()

        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val title = obj.optString("title").trim()
            val sourceUrl = obj.optString("sourceUrl").trim()
            if (title.isEmpty() || sourceUrl.isEmpty()) continue

            val optionsArr = obj.optJSONArray("mcqOptions")
            val options = buildList {
                if (optionsArr != null) {
                    for (j in 0 until optionsArr.length()) {
                        add(optionsArr.optString(j))
                    }
                }
            }.joinToString("|")

            results.add(
                CurrentAffairsEntity(
                    dedupeHash = SeedData.hashKey("$title|$sourceUrl"),
                    title = title,
                    category = obj.optString("category", AffairsCategory.NATIONAL.name),
                    examTags = obj.optString("examTags", "SSC CGL|Banking|Railway"),
                    summaryEn = obj.optString("summaryEn"),
                    summaryHi = obj.optString("summaryHi"),
                    keyFacts = obj.optString("keyFacts"),
                    mcqQuestion = obj.optString("mcqQuestion"),
                    mcqOptions = options,
                    mcqCorrectIndex = obj.optInt("mcqCorrectIndex", 0),
                    mcqExplanation = obj.optString("mcqExplanation"),
                    sourceName = obj.optString("sourceName", "Verified Source"),
                    sourceUrl = sourceUrl,
                    publishedDate = obj.optString("publishedDate", today),
                    updatedAt = now
                )
            )
        }
        return results
    }

    private fun fetchRssFeed(source: RssSource, limit: Int): List<CurrentAffairsEntity> {
        val raw = httpGet(source.url)
        val cleaned = raw
            .replace("\uFEFF", "")
            .trim()

        // Guard against HTML challenge / error pages returning "unexpected token"
        val xmlStartIndex = cleaned.indexOf("<rss").takeIf { it >= 0 }
            ?: cleaned.indexOf("<?xml").takeIf { it >= 0 }
            ?: throw IllegalStateException("Feed did not return valid RSS XML")

        val xml = cleaned.substring(xmlStartIndex)
        if (!xml.contains("<item", ignoreCase = true)) {
            return emptyList()
        }

        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xml))

        val items = mutableListOf<CurrentAffairsEntity>()
        val now = System.currentTimeMillis()
        val today = LocalDate.now().toString()

        var insideItem = false
        var title = ""
        var link = ""
        var description = ""
        var pubDate = ""

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT && items.size < limit) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name?.lowercase().orEmpty()
                    when (tag) {
                        "item" -> {
                            insideItem = true
                            title = ""
                            link = ""
                            description = ""
                            pubDate = ""
                        }
                        "title" -> if (insideItem) title = safeText(parser)
                        "link" -> if (insideItem) link = safeText(parser)
                        "description" -> if (insideItem) description = cleanHtml(safeText(parser))
                        "pubdate" -> if (insideItem) pubDate = safeText(parser)
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name.equals("item", ignoreCase = true) && insideItem) {
                        insideItem = false
                        val cleanTitle = cleanHtml(title)
                        val cleanLink = link.trim()
                        if (cleanTitle.isNotEmpty() && cleanLink.startsWith("http")) {
                            val summary = description.ifBlank { cleanTitle }
                            val category = classifyCategory(cleanTitle)
                            items.add(
                                CurrentAffairsEntity(
                                    dedupeHash = SeedData.hashKey("$cleanTitle|$cleanLink"),
                                    title = cleanTitle,
                                    category = category.name,
                                    examTags = "SSC CGL|SSC CHSL|Railway|Banking|Bihar Govt",
                                    summaryEn = summary,
                                    summaryHi = "हिंदी सारांश के लिए सत्यापित बैकएंड API जोड़ें; पूर्ण मूल समाचार नीचे स्रोत लिंक पर पढ़ें।",
                                    keyFacts = "• Source: ${source.name}\n• Published: ${pubDate.ifBlank { today }}\n• Tap the source link below to read the full verified article.",
                                    mcqQuestion = "Which news source reported: \"$cleanTitle\"?",
                                    mcqOptions = "${source.name}|Unverified Blog|Private Forum|Unknown Feed",
                                    mcqCorrectIndex = 0,
                                    mcqExplanation = "Fetched directly from ${source.name} RSS feed.",
                                    sourceName = source.name,
                                    sourceUrl = cleanLink,
                                    publishedDate = today,
                                    updatedAt = now
                                )
                            )
                        }
                    }
                }
            }
            eventType = runCatching { parser.next() }.getOrDefault(XmlPullParser.END_DOCUMENT)
        }
        return items
    }

    private fun safeText(parser: XmlPullParser): String {
        return runCatching { parser.nextText().trim() }.getOrDefault("")
    }

    private fun cleanHtml(input: String): String {
        val noTags = input.replace(Regex("<[^>]*>"), " ")
        return runCatching {
            Html.fromHtml(noTags, Html.FROM_HTML_MODE_LEGACY).toString()
        }.getOrDefault(noTags)
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun classifyCategory(title: String): AffairsCategory {
        val t = title.lowercase()
        return when {
            listOf("isro", "drdo", "space", "ai", "cyber", "satellite", "research", "science", "tech").any { it in t } ->
                AffairsCategory.SCIENCE_TECH
            listOf("rbi", "gdp", "bank", "economy", "export", "tax", "gst", "budget", "finance", "inflation", "rupee").any { it in t } ->
                AffairsCategory.ECONOMY
            listOf("yojana", "scheme", "mission", "pradhan mantri", "pm-", "cabinet approves", "bill", "act").any { it in t } ->
                AffairsCategory.GOVT_SCHEMES
            listOf("sport", "cricket", "olympic", "hockey", "medal", "championship", "athlete", "match", "test").any { it in t } ->
                AffairsCategory.SPORTS
            listOf("award", "padma", "prize", "honour", "honor", "ratna", "nobel").any { it in t } ->
                AffairsCategory.AWARDS
            listOf("appoint", "takes charge", "ceo", "director general", "governor", "chairman", "chief justice").any { it in t } ->
                AffairsCategory.APPOINTMENTS
            listOf("un", "bilateral", "summit", "treaty", "embassy", "foreign", "international", "global", "us ", "china", "russia").any { it in t } ->
                AffairsCategory.INTERNATIONAL
            else -> AffairsCategory.NATIONAL
        }
    }

    private fun httpGet(urlString: String): String {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = true
            connectTimeout = 10000
            readTimeout = 10000
            setRequestProperty("Accept", "application/rss+xml, application/xml, text/xml, application/json;q=0.9, */*;q=0.8")
            setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15) FocusLearn/1.0")
        }
        return try {
            val code = connection.responseCode
            if (code in 200..299) {
                connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } else {
                throw IllegalStateException("HTTP $code")
            }
        } finally {
            connection.disconnect()
        }
    }
}
