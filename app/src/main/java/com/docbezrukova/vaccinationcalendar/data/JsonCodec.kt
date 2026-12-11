package com.docbezrukova.vaccinationcalendar.data

import com.docbezrukova.vaccinationcalendar.model.CalendarPlan
import com.docbezrukova.vaccinationcalendar.model.DoctorProfile
import com.docbezrukova.vaccinationcalendar.model.InfectionRow
import com.docbezrukova.vaccinationcalendar.model.TimelineCol
import com.docbezrukova.vaccinationcalendar.model.VaccineCell
import org.json.JSONArray
import org.json.JSONObject

object JsonCodec {

    fun planToParentJson(plan: CalendarPlan): JSONObject {
        val root = JSONObject()
        root.put("planId", plan.planId)
        root.put("childName", plan.childName)
        root.put("childDob", plan.childDob)
        root.put("childSex", plan.childSex)
        root.put("doctorNote", plan.doctorNote)
        root.put("doctorSig", plan.doctorSig)
        root.put("doctorIg", plan.doctorIg)
        root.put("doctorTg", plan.doctorTg)

        val colsArr = JSONArray()
        plan.cols.forEach { c ->
            colsArr.put(JSONObject().apply {
                put("key", c.key)
                put("label", c.label)
                if (c.months == null) put("months", JSONObject.NULL) else put("months", c.months)
                put("customSub", c.customSub)
            })
        }
        root.put("cols", colsArr)

        val infArr = JSONArray()
        plan.infections.forEach { inf ->
            infArr.put(JSONObject().apply {
                put("id", inf.id)
                put("section", inf.section)
                put("name", inf.name)
                put("sub", inf.sub)
                put("protects", inf.protects)
                put("vaccines", inf.vaccines)
            })
        }
        root.put("infections", infArr)

        val cellsObj = JSONObject()
        plan.cells.forEach { (k, cell) ->
            cellsObj.put(k, JSONObject().apply {
                put("code", cell.code)
                put("payment", cell.payment)
                put("freeDrug", cell.freeDrug)
                put("paidDrug", cell.paidDrug)
                put("compat", cell.compat)
                put("status", cell.status)
                put("doneDate", cell.doneDate)
                put("note", cell.note)
                if (cell.parentNote.isNotBlank()) put("parentNote", cell.parentNote)
            })
        }
        root.put("cells", cellsObj)
        return root
    }

    fun planToStorageJson(plan: CalendarPlan): JSONObject {
        return planToParentJson(plan).apply {
            put("childCity", plan.childCity)
            put("updatedAt", plan.updatedAt)
            put("isTemplate", plan.isTemplate)
        }
    }

    fun planFromJson(obj: JSONObject): CalendarPlan {
        val colsArr = obj.optJSONArray("cols") ?: JSONArray()
        val cols = buildList {
            for (i in 0 until colsArr.length()) {
                val c = colsArr.getJSONObject(i)
                val months = if (c.isNull("months")) null else c.optInt("months")
                add(
                    TimelineCol(
                        key = c.optString("key", "c_$i"),
                        label = c.optString("label", "Визит"),
                        months = months,
                        customSub = c.optString("customSub", "")
                    )
                )
            }
        }

        val infArr = obj.optJSONArray("infections") ?: JSONArray()
        val infections = buildList {
            for (i in 0 until infArr.length()) {
                val inf = infArr.getJSONObject(i)
                add(
                    InfectionRow(
                        id = inf.optString("id", "inf_$i"),
                        section = inf.optString("section", "extra"),
                        name = inf.optString("name", "Вакцина"),
                        sub = inf.optString("sub", ""),
                        protects = inf.optString("protects", ""),
                        vaccines = inf.optString("vaccines", "")
                    )
                )
            }
        }

        val cellsObj = obj.optJSONObject("cells") ?: JSONObject()
        val cells = linkedMapOf<String, VaccineCell>()
        val keys = cellsObj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val c = cellsObj.optJSONObject(k) ?: continue
            cells[k] = VaccineCell(
                code = c.optString("code", "V1"),
                payment = c.optString("payment", "free"),
                freeDrug = c.optString("freeDrug", ""),
                paidDrug = c.optString("paidDrug", ""),
                compat = c.optString("compat", "together"),
                status = c.optString("status", "planned"),
                doneDate = c.optString("doneDate", ""),
                note = c.optString("note", ""),
                parentNote = c.optString("parentNote", "")
            )
        }

        return CalendarPlan(
            planId = obj.optString("planId", "plan_${System.currentTimeMillis()}"),
            childName = obj.optString("childName", "Без имени"),
            childDob = obj.optString("childDob", ""),
            childSex = obj.optString("childSex", "female"),
            childCity = obj.optString("childCity", "minsk"),
            doctorNote = obj.optString("doctorNote", ""),
            doctorSig = obj.optString("doctorSig", "Анастасия Безрукова · педиатр · @doc_bezrukova"),
            doctorIg = obj.optString("doctorIg", "doc_bezrukova"),
            doctorTg = obj.optString("doctorTg", "doc_bezrukova"),
            cols = cols.ifEmpty { DefaultTemplates.getStandardCols() },
            infections = infections.ifEmpty { DefaultTemplates.getDefaultInfections() },
            cells = cells,
            updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()),
            isTemplate = obj.optBoolean("isTemplate", false)
        )
    }

    fun doctorToJson(d: DoctorProfile): JSONObject = JSONObject().apply {
        put("signature", d.signature)
        put("ig", d.ig)
        put("tg", d.tg)
        put("defaultCity", d.defaultCity)
    }

    fun doctorFromJson(obj: JSONObject): DoctorProfile = DoctorProfile(
        signature = obj.optString("signature", "Анастасия Безрукова · педиатр · @doc_bezrukova"),
        ig = obj.optString("ig", "doc_bezrukova"),
        tg = obj.optString("tg", "doc_bezrukova"),
        defaultCity = obj.optString("defaultCity", "minsk")
    )
}
