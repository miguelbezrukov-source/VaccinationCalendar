package com.docbezrukova.vaccinationcalendar.data

import android.content.Context
import com.docbezrukova.vaccinationcalendar.model.CalendarPlan
import com.docbezrukova.vaccinationcalendar.model.DoctorProfile
import com.docbezrukova.vaccinationcalendar.model.WizardConfig
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate

class PatientRepository(private val context: Context) {

    private val plansFile get() = File(context.filesDir, "plans_v1.json")
    private val doctorFile get() = File(context.filesDir, "doctor_profile_v1.json")

    fun loadDoctorProfile(): DoctorProfile {
        if (!doctorFile.exists()) return DoctorProfile()
        return runCatching {
            JsonCodec.doctorFromJson(JSONObject(doctorFile.readText(Charsets.UTF_8)))
        }.getOrDefault(DoctorProfile())
    }

    fun saveDoctorProfile(profile: DoctorProfile) {
        doctorFile.writeText(JsonCodec.doctorToJson(profile).toString(), Charsets.UTF_8)
    }

    fun loadPlans(): List<CalendarPlan> {
        if (!plansFile.exists()) {
            val seeded = seedInitialPlans(loadDoctorProfile())
            savePlans(seeded)
            return seeded
        }
        return runCatching {
            val arr = JSONArray(plansFile.readText(Charsets.UTF_8))
            buildList {
                for (i in 0 until arr.length()) {
                    add(JsonCodec.planFromJson(arr.getJSONObject(i)))
                }
            }.sortedByDescending { it.updatedAt }
        }.getOrElse {
            seedInitialPlans(loadDoctorProfile())
        }
    }

    fun savePlans(plans: List<CalendarPlan>) {
        val arr = JSONArray()
        plans.forEach { arr.put(JsonCodec.planToStorageJson(it)) }
        plansFile.writeText(arr.toString(), Charsets.UTF_8)
    }

    private fun seedInitialPlans(doctor: DoctorProfile): List<CalendarPlan> {
        val alisa = DefaultTemplates.buildPlanFromWizard(
            config = WizardConfig(
                childName = "Алиса",
                childDob = LocalDate.now().minusMonths(4).toString(),
                childSex = "female",
                childCity = "minsk",
                scheduleMode = "standard",
                defaultPayment = "both"
            ),
            doneCounts = mapOf("bcg" to 1, "hepb" to 2, "dtap" to 1, "hib" to 1, "polio" to 1, "pneumo" to 1, "rota" to 1),
            doctor = doctor
        ).copy(planId = "plan_seed_alisa", updatedAt = System.currentTimeMillis())

        val timur = DefaultTemplates.buildPlanFromWizard(
            config = WizardConfig(
                childName = "Тимур",
                childDob = LocalDate.now().minusYears(2).minusMonths(3).toString(),
                childSex = "male",
                childCity = "rb",
                scheduleMode = "catchup",
                defaultPayment = "both",
                includeRota = false
            ),
            doneCounts = mapOf("dtap" to 1, "hepb" to 1, "pneumo" to 1, "mmr" to 1),
            doctor = doctor
        ).copy(planId = "plan_seed_timur", updatedAt = System.currentTimeMillis() - 10_000)

        return listOf(alisa, timur)
    }
}
