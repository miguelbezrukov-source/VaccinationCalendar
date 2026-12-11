package com.docbezrukova.vaccinationcalendar.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.docbezrukova.vaccinationcalendar.data.DefaultTemplates
import com.docbezrukova.vaccinationcalendar.data.HtmlExporter
import com.docbezrukova.vaccinationcalendar.data.PatientRepository
import com.docbezrukova.vaccinationcalendar.model.CalendarPlan
import com.docbezrukova.vaccinationcalendar.model.ComboPreset
import com.docbezrukova.vaccinationcalendar.model.DateUtils
import com.docbezrukova.vaccinationcalendar.model.DoctorProfile
import com.docbezrukova.vaccinationcalendar.model.TimelineCol
import com.docbezrukova.vaccinationcalendar.model.VaccineCell
import com.docbezrukova.vaccinationcalendar.model.WizardConfig

enum class AppScreen { HOME, WIZARD, HISTORY, EDITOR, EXPORT }

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = PatientRepository(application.applicationContext)

    var plans by mutableStateOf(repo.loadPlans())
        private set

    var doctorProfile by mutableStateOf(repo.loadDoctorProfile())
        private set

    var currentScreen by mutableStateOf(AppScreen.HOME)
        private set

    var activePlanId by mutableStateOf(plans.firstOrNull()?.planId)
        private set

    var wizardConfig by mutableStateOf(WizardConfig(childCity = doctorProfile.defaultCity))
        private set

    var historyDoneCounts by mutableStateOf<Map<String, Int>>(emptyMap())
        private set

    var snackbarMessage by mutableStateOf<String?>(null)
        private set

    val activePlan: CalendarPlan?
        get() = plans.firstOrNull { it.planId == activePlanId } ?: plans.firstOrNull()

    fun navigateTo(screen: AppScreen) {
        currentScreen = screen
    }

    fun startNewWizard() {
        wizardConfig = WizardConfig(childCity = doctorProfile.defaultCity)
        historyDoneCounts = emptyMap()
        currentScreen = AppScreen.WIZARD
    }

    fun updateWizard(transform: (WizardConfig) -> WizardConfig) {
        wizardConfig = transform(wizardConfig)
    }

    fun setHistoryCount(infId: String, count: Int) {
        historyDoneCounts = historyDoneCounts.toMutableMap().apply { put(infId, count) }
    }

    fun autoFillHistoryByAge() {
        val months = DateUtils.ageInMonths(wizardConfig.childDob) ?: 0L
        val map = mutableMapOf<String, Int>()
        if (months >= 0) map["bcg"] = 1
        if (months >= 1) map["hepb"] = 1
        if (months >= 3) { map["dtap"] = 1; map["hib"] = 1; map["polio"] = 1; map["pneumo"] = 1; map["hepb"] = 2 }
        if (months >= 4) { map["dtap"] = 2; map["hib"] = 2; map["polio"] = 2; map["hepb"] = 3 }
        if (months >= 5) { map["dtap"] = 3; map["hib"] = 3; map["polio"] = 3; map["pneumo"] = 2; map["hepb"] = 4 }
        if (months >= 13) { map["mmr"] = 1; map["pneumo"] = 3 }
        if (months >= 19) { map["dtap"] = 4 }
        historyDoneCounts = map
        showToast("Отмечены дозы до текущего возраста ✓")
    }

    fun finishWizardAndOpenEditor() {
        val plan = DefaultTemplates.buildPlanFromWizard(wizardConfig, historyDoneCounts, doctorProfile)
        plans = listOf(plan) + plans
        repo.savePlans(plans)
        activePlanId = plan.planId
        currentScreen = AppScreen.EDITOR
        showToast("Календарь для ${plan.childName} создан!")
    }

    fun openPlan(planId: String, screen: AppScreen = AppScreen.EDITOR) {
        activePlanId = planId
        currentScreen = screen
    }

    fun duplicatePlan(planId: String) {
        val src = plans.firstOrNull { it.planId == planId } ?: return
        val copy = src.copy(
            planId = "plan_${System.currentTimeMillis()}",
            childName = "${src.childName} (копия)",
            isTemplate = false,
            updatedAt = System.currentTimeMillis()
        )
        plans = listOf(copy) + plans
        repo.savePlans(plans)
        showToast("Создана копия: ${copy.childName}")
    }

    fun toggleTemplate(planId: String) {
        updatePlanById(planId) { it.copy(isTemplate = !it.isTemplate) }
        showToast("Статус шаблона обновлён")
    }

    fun deletePlan(planId: String) {
        plans = plans.filterNot { it.planId == planId }
        repo.savePlans(plans)
        if (activePlanId == planId) {
            activePlanId = plans.firstOrNull()?.planId
        }
        showToast("Календарь удалён")
    }

    fun importHtmlContent(htmlText: String) {
        val imported = HtmlExporter.extractPlanFromHtml(htmlText)
        if (imported == null) {
            showToast("Не удалось найти план в этом HTML-файле")
            return
        }
        plans = listOf(imported) + plans
        repo.savePlans(plans)
        activePlanId = imported.planId
        currentScreen = AppScreen.EDITOR
        showToast("Импортирован календарь: ${imported.childName} ✓")
    }

    fun saveDoctorProfile(profile: DoctorProfile) {
        doctorProfile = profile
        repo.saveDoctorProfile(profile)
        showToast("Профиль врача сохранён ✓")
    }

    fun updateActivePlan(transform: (CalendarPlan) -> CalendarPlan) {
        val id = activePlan?.planId ?: return
        updatePlanById(id, transform)
    }

    private fun updatePlanById(id: String, transform: (CalendarPlan) -> CalendarPlan) {
        plans = plans.map { p ->
            if (p.planId == id) transform(p).copy(updatedAt = System.currentTimeMillis()) else p
        }.sortedByDescending { it.updatedAt }
        repo.savePlans(plans)
    }

    fun quickToggleCellDone(infId: String, colKey: String) {
        val key = "$infId|$colKey"
        updateActivePlan { plan ->
            val cell = plan.cells[key] ?: return@updateActivePlan plan
            val nowDone = cell.status != "done"
            val updated = cell.copy(
                status = if (nowDone) "done" else "planned",
                doneDate = if (nowDone) cell.doneDate.ifBlank { DateUtils.todayIso() } else ""
            )
            val map = plan.cells.toMutableMap().apply { put(key, updated) }
            showToast(if (nowDone) "Отмечено выполненным ✓" else "Отметка снята")
            plan.copy(cells = map)
        }
    }

    fun saveCell(
        infId: String,
        oldColKey: String,
        newColKey: String,
        cell: VaccineCell,
        cascadeShift: Boolean
    ) {
        updateActivePlan { plan ->
            DefaultTemplates.moveCell(plan, infId, oldColKey, newColKey, cell, cascadeShift)
        }
        showToast(if (oldColKey != newColKey) "Прививка перенесена ✓" else "Ячейка сохранена ✓")
    }

    fun deleteCell(infId: String, colKey: String) {
        updateActivePlan { plan ->
            val map = plan.cells.toMutableMap().apply { remove("$infId|$colKey") }
            plan.copy(cells = map)
        }
        showToast("Прививка удалена из визита")
    }

    fun applyCombo(colKey: String, combo: ComboPreset) {
        updateActivePlan { plan ->
            DefaultTemplates.applyComboToVisit(plan, colKey, combo)
        }
        showToast("Комбо применено: ${combo.title}")
    }

    fun addSingleVaccineToVisit(colKey: String, infId: String) {
        updateActivePlan { plan ->
            val inf = plan.infections.firstOrNull { it.id == infId } ?: return@updateActivePlan plan
            val key = "$infId|$colKey"
            if (plan.cells.containsKey(key)) return@updateActivePlan plan
            val existingCount = plan.cells.keys.count { it.startsWith("$infId|") }
            val code = when (existingCount) {
                0 -> "V1"
                1 -> "V2"
                2 -> "V3"
                else -> "RV"
            }
            val (freeList, paidList) = DefaultTemplates.drugSuggestionsFor(infId)
            val pay = if (inf.section == "nat") "both" else "paid"
            val cell = VaccineCell(
                code = code,
                payment = pay,
                freeDrug = if (pay != "paid") freeList.firstOrNull().orEmpty() else "",
                paidDrug = if (pay != "free") paidList.firstOrNull().orEmpty() else "",
                compat = "together"
            )
            val map = plan.cells.toMutableMap().apply { put(key, cell) }
            plan.copy(cells = map)
        }
        showToast("Прививка добавлена в визит ✓")
    }

    fun addVisitColumn(label: String, customSub: String, months: Int?) {
        val cleanLabel = label.trim().ifBlank { "Новый визит" }
        updateActivePlan { plan ->
            val newCol = TimelineCol(
                key = "c_${System.currentTimeMillis()}",
                label = cleanLabel,
                months = months,
                customSub = customSub.trim()
            )
            plan.copy(cols = plan.cols + newCol)
        }
        showToast("Визит «$cleanLabel» добавлен")
    }

    fun renameVisitColumn(colKey: String, newLabel: String, newCustomSub: String) {
        updateActivePlan { plan ->
            plan.copy(cols = plan.cols.map { c ->
                if (c.key == colKey) c.copy(label = newLabel.trim().ifBlank { c.label }, customSub = newCustomSub.trim())
                else c
            })
        }
        showToast("Визит обновлён")
    }

    fun deleteVisitColumn(colKey: String) {
        updateActivePlan { plan ->
            if (plan.cols.size <= 1) return@updateActivePlan plan
            val newCols = plan.cols.filterNot { it.key == colKey }
            val newCells = plan.cells.filterKeys { !it.endsWith("|$colKey") }
            plan.copy(cols = newCols, cells = newCells)
        }
        showToast("Визит удалён")
    }

    fun showToast(msg: String) {
        snackbarMessage = msg
    }

    fun clearToast() {
        snackbarMessage = null
    }
}
