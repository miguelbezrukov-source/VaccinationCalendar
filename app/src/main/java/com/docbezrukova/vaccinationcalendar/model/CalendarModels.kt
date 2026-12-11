package com.docbezrukova.vaccinationcalendar.model

import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

data class TimelineCol(
    val key: String,
    val label: String,
    val months: Int? = null,
    val customSub: String = ""
)

data class InfectionRow(
    val id: String,
    val section: String, // "nat" or "extra"
    val name: String,
    val sub: String,
    val protects: String,
    val vaccines: String
)

data class VaccineCell(
    val code: String = "V1",
    val payment: String = "free", // "free", "paid", "both"
    val freeDrug: String = "",
    val paidDrug: String = "",
    val compat: String = "together", // "together", "separate"
    val status: String = "planned", // "planned", "done"
    val doneDate: String = "",
    val note: String = "",
    val parentNote: String = ""
)

data class DoctorProfile(
    val signature: String = "Анастасия Безрукова · педиатр · @doc_bezrukova",
    val ig: String = "doc_bezrukova",
    val tg: String = "doc_bezrukova",
    val defaultCity: String = "minsk" // "minsk" or "rb"
)

data class CalendarPlan(
    val planId: String,
    val childName: String,
    val childDob: String, // yyyy-MM-dd
    val childSex: String = "female", // "female" or "male"
    val childCity: String = "minsk", // "minsk" or "rb"
    val doctorNote: String = "Индивидуальный план на базе Нац. календаря РБ + доп. защита.",
    val doctorSig: String = "Анастасия Безрукова · педиатр · @doc_bezrukova",
    val doctorIg: String = "doc_bezrukova",
    val doctorTg: String = "doc_bezrukova",
    val cols: List<TimelineCol>,
    val infections: List<InfectionRow>,
    val cells: Map<String, VaccineCell>, // key = "infId|colKey"
    val updatedAt: Long = System.currentTimeMillis(),
    val isTemplate: Boolean = false
) {
    val doneCount: Int get() = cells.values.count { it.status == "done" }
    val totalCount: Int get() = cells.size
}

data class WizardConfig(
    val childName: String = "",
    val childDob: String = LocalDate.now().minusMonths(2).toString(),
    val childSex: String = "female",
    val childCity: String = "minsk",
    val scheduleMode: String = "standard", // "standard" or "catchup"
    val defaultPayment: String = "both", // "free", "both", "paid"
    val includeRota: Boolean = true,
    val includeMenACWY: Boolean = true,
    val includeMenB: Boolean = true,
    val includeVaricella: Boolean = true,
    val includeHepA: Boolean = true,
    val includeTbe: Boolean = false,
    val doctorNote: String = ""
)

enum class ComboPreset(
    val title: String,
    val subtitle: String,
    val badge: String,
    val payment: String,
    val freeDrug: String,
    val paidDrug: String,
    val infectionIds: List<String>
) {
    HEXAXIM(
        title = "Гексаксим (Франция)",
        subtitle = "АКДС + ХИБ + Полио + Гепатит B",
        badge = "4 строки",
        payment = "paid",
        freeDrug = "",
        paidDrug = "Гексаксим (Франция)",
        infectionIds = listOf("dtap", "hib", "polio", "hepb")
    ),
    INFANRIX_HEXA(
        title = "Инфанрикс Гекса (Бельгия)",
        subtitle = "АКДС + ХИБ + Полио + Гепатит B",
        badge = "4 строки",
        payment = "paid",
        freeDrug = "",
        paidDrug = "Инфанрикс Гекса (Бельгия)",
        infectionIds = listOf("dtap", "hib", "polio", "hepb")
    ),
    PENTAXIM(
        title = "Пентаксим (Франция)",
        subtitle = "АКДС + ХИБ + Полио",
        badge = "3 строки",
        payment = "paid",
        freeDrug = "",
        paidDrug = "Пентаксим (Франция)",
        infectionIds = listOf("dtap", "hib", "polio")
    ),
    EUPENTA_BOTH(
        title = "Эупента / Гексаксим (на выбор)",
        subtitle = "Бесплатно в поликлинике или платно",
        badge = "4 строки",
        payment = "both",
        freeDrug = "Эупента (Ю. Корея) + ИПВ",
        paidDrug = "Гексаксим (Франция)",
        infectionIds = listOf("dtap", "hib", "polio", "hepb")
    ),
    EUPENTA_FREE(
        title = "Эупента (Ю. Корея) + ИПВ",
        subtitle = "Бесплатно по Нац. календарю РБ",
        badge = "4 строки",
        payment = "free",
        freeDrug = "Эупента (Ю. Корея) + ИПВ",
        paidDrug = "",
        infectionIds = listOf("dtap", "hib", "polio", "hepb")
    )
}

object DateUtils {
    private val ruLocale = Locale("ru", "RU")
    private val shortMonthYear = DateTimeFormatter.ofPattern("LLL yy", ruLocale)
    private val ruDateFull = DateTimeFormatter.ofPattern("dd.MM.yyyy", ruLocale)
    private val ruDateShort = DateTimeFormatter.ofPattern("dd.MM.yy", ruLocale)

    fun parseLocalDate(iso: String): LocalDate? = runCatching {
        if (iso.isBlank()) null else LocalDate.parse(iso.take(10))
    }.getOrNull()

    fun ageInWeeks(dobIso: String): Long? {
        val dob = parseLocalDate(dobIso) ?: return null
        return ChronoUnit.WEEKS.between(dob, LocalDate.now()).coerceAtLeast(0)
    }

    fun ageInMonths(dobIso: String): Long? {
        val dob = parseLocalDate(dobIso) ?: return null
        return ChronoUnit.MONTHS.between(dob, LocalDate.now()).coerceAtLeast(0)
    }

    fun formatAge(dobIso: String): String {
        val dob = parseLocalDate(dobIso) ?: return "возраст не указан"
        val now = LocalDate.now()
        if (dob.isAfter(now)) return "ожидается"
        val period = Period.between(dob, now)
        return when {
            period.years >= 2 -> "${period.years} г ${period.months} мес"
            period.years == 1 -> "1 г ${period.months} мес"
            period.months >= 1 -> "${period.months} мес"
            else -> "${period.days} дн"
        }
    }

    fun colSubText(col: TimelineCol, dobIso: String): String {
        if (col.customSub.isNotBlank()) return col.customSub
        val dob = parseLocalDate(dobIso) ?: return ""
        val m = col.months ?: return ""
        return dob.plusMonths(m.toLong()).format(shortMonthYear)
    }

    fun formatDateFull(iso: String): String {
        val d = parseLocalDate(iso) ?: return "—"
        return d.format(ruDateFull)
    }

    fun formatDoneShort(iso: String): String {
        if (iso.isBlank()) return "✓ Вып."
        val d = parseLocalDate(iso) ?: return "✓ $iso"
        return "✓ ${d.format(ruDateShort)}"
    }

    fun todayIso(): String = LocalDate.now().toString()
}

fun VaccineCell.shortDrugSummary(): String = when (payment) {
    "free" -> freeDrug.ifBlank { "Бесплатно" }
    "paid" -> paidDrug.ifBlank { "Платно" }
    "both" -> when {
        freeDrug.isNotBlank() && paidDrug.isNotBlank() ->
            "${freeDrug.substringBefore(" ")} / ${paidDrug.substringBefore(" ")}"
        freeDrug.isNotBlank() -> freeDrug
        paidDrug.isNotBlank() -> paidDrug
        else -> "Беспл. / Платно"
    }
    else -> ""
}
