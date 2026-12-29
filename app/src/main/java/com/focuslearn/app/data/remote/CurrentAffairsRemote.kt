package com.focuslearn.app.data.remote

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
 *   1. Configured JSON backend URL (Firebase Hosting / Cloud Functions / GitHub Actions pipeline)
 *      which produces grounded English+Hindi summaries, key facts, and MCQs from verified sources.
 *   2. Safe fallback: Official Press Information Bureau (PIB) RSS XML feed (headline + link + date only;
 *      never fabricates facts or AI summaries client-side).
 */
class CurrentAffairsRemote {

    data class FetchResult(
        val items: List<CurrentAffairsEntity>,
        val sourceDescription: String,
        val errorMessage: String? = null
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

        // Fallback to official PIB RSS feed (India Government Press Release)
        runCatching { fetchPibRss() }
            .onSuccess { list ->
                if (list.isNotEmpty()) {
                    return@withContext FetchResult(list, "PIB Official RSS Feed")
                }
            }
            .onFailure { ex ->
                return@withContext FetchResult(
                    items = emptyList(),
                    sourceDescription = "Offline Cache",
                    errorMessage = ex.localizedMessage ?: "Network unavailable"
                )
            }

        FetchResult(emptyList(), "Offline Cache", "No new items available right now.")
    }

    private fun fetchFromJsonBackend(urlString: String): List<CurrentAffairsEntity> {
        val body = httpGet(urlString)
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

    private fun fetchPibRss(): List<CurrentAffairsEntity> {
        val xml = httpGet("https://pib.gov.in/RssMain.aspx?ModId=6&Lang=1&Regid=3")
        val parser = Xml.newPullParser()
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
        while (eventType != XmlPullParser.END_DOCUMENT && items.size < 10) {
            when (eventType) {
                XmlPullParser.START_TAG -> when (parser.name.lowercase()) {
                    "item" -> {
                        insideItem = true
                        title = ""
                        link = ""
                        description = ""
                        pubDate = ""
                    }
                    "title" -> if (insideItem) title = parser.nextText().trim()
                    "link" -> if (insideItem) link = parser.nextText().trim()
                    "description" -> if (insideItem) description = parser.nextText().replace(Regex("<[^>]*>"), "").trim()
                    "pubdate" -> if (insideItem) pubDate = parser.nextText().trim()
                }
                XmlPullParser.END_TAG -> if (parser.name.equals("item", ignoreCase = true) && insideItem) {
                    insideItem = false
                    if (title.isNotEmpty() && link.isNotEmpty()) {
                        val summary = if (description.isNotBlank()) description else title
                        val category = classifyCategory(title)
                        items.add(
                            CurrentAffairsEntity(
                                dedupeHash = SeedData.hashKey("$title|$link"),
                                title = title,
                                category = category.name,
                                examTags = "SSC CGL|SSC CHSL|Railway|Banking|Bihar Govt",
                                summaryEn = summary,
                                summaryHi = "हिंदी सारांश के लिए सत्यापित बैकएंड API कनेक्ट करें; मूल आधिकारिक विज्ञप्ति नीचे लिंक पर उपलब्ध है।",
                                keyFacts = "• Source: Press Information Bureau (Govt. of India)\n• Published: ${pubDate.ifBlank { today }}\n• Read full verified release via the source link below.",
                                mcqQuestion = "Which official source published the release titled \"$title\"?",
                                mcqOptions = "Press Information Bureau (PIB)|Private Blog|Unverified Forum|Anonymous Feed",
                                mcqCorrectIndex = 0,
                                mcqExplanation = "This release was fetched directly from the official Press Information Bureau (PIB) RSS feed.",
                                sourceName = "PIB (Official)",
                                sourceUrl = link,
                                publishedDate = today,
                                updatedAt = now
                            )
                        )
                    }
                }
            }
            eventType = parser.next()
        }
        return items
    }

    private fun classifyCategory(title: String): AffairsCategory {
        val t = title.lowercase()
        return when {
            listOf("isro", "drdo", "space", "ai", "cyber", "satellite", "research", "science").any { it in t } ->
                AffairsCategory.SCIENCE_TECH
            listOf("rbi", "gdp", "bank", "economy", "export", "tax", "gst", "budget", "finance", "inflation").any { it in t } ->
                AffairsCategory.ECONOMY
            listOf("yojana", "scheme", "mission", "pradhan mantri", "pm-", "cabinet approves").any { it in t } ->
                AffairsCategory.GOVT_SCHEMES
            listOf("sport", "cricket", "olympic", "hockey", "medal", "championship", "athlete").any { it in t } ->
                AffairsCategory.SPORTS
            listOf("award", "padma", "prize", "honour", "honor", "ratna").any { it in t } ->
                AffairsCategory.AWARDS
            listOf("appoint", "takes charge", "ceo", "director general", "governor", "chairman").any { it in t } ->
                AffairsCategory.APPOINTMENTS
            listOf("un", "bilateral", "summit", "treaty", "embassy", "foreign", "international", "global").any { it in t } ->
                AffairsCategory.INTERNATIONAL
            else -> AffairsCategory.NATIONAL
        }
    }

    private fun httpGet(urlString: String): String {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Accept", "application/json, application/xml, text/xml")
            setRequestProperty("User-Agent", "FocusLearn-Android/1.0")
        }
        return try {
            val code = connection.responseCode
            if (code in 200..299) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                throw IllegalStateException("HTTP $code")
            }
        } finally {
            connection.disconnect()
        }
    }
}
