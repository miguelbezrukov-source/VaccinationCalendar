package com.docbezrukova.vaccinationcalendar.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.docbezrukova.vaccinationcalendar.model.CalendarPlan
import com.docbezrukova.vaccinationcalendar.model.DateUtils
import com.docbezrukova.vaccinationcalendar.model.shortDrugSummary
import org.json.JSONObject
import java.io.File

object HtmlExporter {

    private const val PLACEHOLDER = "window.__LOCKED_PARENT_PLAN__ = null;"

    fun generateParentHtml(context: Context, plan: CalendarPlan): String {
        val template = context.assets.open("parent_template.html").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val safeJson = JsonCodec.planToParentJson(plan).toString().replace("</", "<\\/")
        return template.replace(
            PLACEHOLDER,
            "window.__LOCKED_PARENT_PLAN__ = $safeJson;"
        )
    }

    fun writeParentHtmlFile(context: Context, plan: CalendarPlan): File {
        val html = generateParentHtml(context, plan)
        val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val cleanName = plan.childName
            .ifBlank { "ребенка" }
            .replace(Regex("[^a-zA-Zа-яА-ЯёЁ0-9_-]"), "_")
        val file = File(exportsDir, "Календарь_вакцинации_${cleanName}.html")
        file.writeText(html, Charsets.UTF_8)
        return file
    }

    fun buildShareHtmlIntent(context: Context, plan: CalendarPlan): Intent {
        val file = writeParentHtmlFile(context, plan)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/html"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Индивидуальный календарь вакцинации — ${plan.childName}")
            putExtra(Intent.EXTRA_TEXT, buildChatSummary(plan))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, "Отправить календарь родителю")
    }

    fun buildChatSummary(plan: CalendarPlan): String {
        val nextVisit = plan.cols.firstOrNull { col ->
            plan.cells.any { (k, cell) -> k.endsWith("|${col.key}") && cell.status != "done" }
        }
        val nextItems = if (nextVisit != null) {
            plan.infections.mapNotNull { inf ->
                val cell = plan.cells["${inf.id}|${nextVisit.key}"]
                if (cell != null && cell.status != "done") {
                    "• ${inf.name} (${cell.code}) — ${cell.shortDrugSummary()}"
                } else null
            }
        } else emptyList()

        return buildString {
            appendLine("Здравствуйте! Отправляю индивидуальный календарь вакцинации для ${plan.childName} 🌿")
            if (nextVisit != null && nextItems.isNotEmpty()) {
                val sub = DateUtils.colSubText(nextVisit, plan.childDob)
                appendLine()
                appendLine("Ближайший визит: ${nextVisit.label}${if (sub.isNotBlank()) " ($sub)" else ""}")
                nextItems.forEach { appendLine(it) }
            }
            appendLine()
            append("💡 Совет: откройте прикреплённый HTML-файл в Chrome или Safari, чтобы можно было отмечать выполненные прививки с датой и смотреть справочник вакцин.")
        }
    }

    fun extractPlanFromHtml(htmlContent: String): CalendarPlan? {
        val marker = "window.__LOCKED_PARENT_PLAN__ ="
        val start = htmlContent.indexOf(marker)
        if (start == -1) return null
        val jsonStart = htmlContent.indexOf('{', start + marker.length)
        if (jsonStart == -1) return null
        val scriptEnd = htmlContent.indexOf("</script>", jsonStart)
        if (scriptEnd == -1) return null
        var raw = htmlContent.substring(jsonStart, scriptEnd).trim()
        if (raw.endsWith(";")) raw = raw.dropLast(1).trim()
        raw = raw.replace("<\\/", "</")
        return runCatching {
            val obj = JSONObject(raw)
            JsonCodec.planFromJson(obj).copy(
                planId = "plan_${System.currentTimeMillis()}",
                updatedAt = System.currentTimeMillis()
            )
        }.getOrNull()
    }
}
