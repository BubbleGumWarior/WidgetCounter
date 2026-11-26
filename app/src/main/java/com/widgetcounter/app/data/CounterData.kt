package com.widgetcounter.app.data

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/** One labelled tally. */
data class Counter(
    val id: String = UUID.randomUUID().toString().take(8),
    val label: String,
    val count: Int = 0,
    val swatch: Int = 0,
)

/**
 * Everything one placed widget knows. A single-counter widget holds exactly one
 * counter; a group widget holds up to [MAX_GROUP] of them.
 */
data class WidgetData(
    val title: String = "",
    val counters: List<Counter> = emptyList(),
    val lastTouchedId: String? = null,
) {
    val isConfigured: Boolean get() = counters.isNotEmpty()

    fun step(counterId: String, delta: Int): WidgetData = copy(
        counters = counters.map {
            if (it.id == counterId) it.copy(count = (it.count + delta).coerceIn(0, MAX_COUNT)) else it
        },
        lastTouchedId = counterId,
    )

    fun encode(): String = JSONObject().apply {
        put("title", title)
        put("last", lastTouchedId ?: JSONObject.NULL)
        put("counters", JSONArray().apply {
            counters.forEach { c ->
                put(
                    JSONObject().put("id", c.id).put("label", c.label)
                        .put("count", c.count).put("swatch", c.swatch)
                )
            }
        })
    }.toString()

    companion object {
        const val MAX_GROUP = 6
        const val MAX_COUNT = 99_999
        const val MAX_LABEL = 24

        fun decode(raw: String?): WidgetData {
            if (raw.isNullOrBlank()) return WidgetData()
            return runCatching {
                val o = JSONObject(raw)
                val arr = o.optJSONArray("counters") ?: JSONArray()
                WidgetData(
                    title = o.optString("title", ""),
                    lastTouchedId = if (o.isNull("last")) null else o.optString("last"),
                    counters = (0 until arr.length()).map { i ->
                        val c = arr.getJSONObject(i)
                        Counter(
                            id = c.getString("id"),
                            label = c.getString("label"),
                            count = c.optInt("count", 0),
                            swatch = c.optInt("swatch", 0),
                        )
                    },
                )
            }.getOrDefault(WidgetData())
        }
    }
}
