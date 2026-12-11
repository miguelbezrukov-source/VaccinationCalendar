package com.docbezrukova.vaccinationcalendar.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.docbezrukova.vaccinationcalendar.model.DateUtils
import com.docbezrukova.vaccinationcalendar.ui.AppScreen
import com.docbezrukova.vaccinationcalendar.ui.AppViewModel
import com.docbezrukova.vaccinationcalendar.ui.theme.AppColors
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WizardScreen(vm: AppViewModel) {
    val context = LocalContext.current
    val w = vm.wizardConfig
    val weeks = DateUtils.ageInWeeks(w.childDob) ?: 0L
    val rotaExpired = weeks > 12L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Шаг 1 из 2 · ~20 секунд", fontSize = 12.sp, color = AppColors.InkSoft, fontWeight = FontWeight.SemiBold)
                Text("Параметры ребёнка", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.Ink)
            }
            Text(
                text = "Нац. РБ 2025+",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.SageText,
                modifier = Modifier
                    .background(AppColors.SageBg, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }

        // Card 1: Basic patient info
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = AppColors.Card,
            border = BorderStroke(1.dp, AppColors.Line),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = w.childName,
                    onValueChange = { name -> vm.updateWizard { it.copy(childName = name) } },
                    label = { Text("Имя ребёнка") },
                    placeholder = { Text("Например: Алиса") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // DOB Picker Row
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AppColors.Bg,
                    border = BorderStroke(1.dp, AppColors.Line),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val current = DateUtils.parseLocalDate(w.childDob) ?: LocalDate.now()
                            DatePickerDialog(
                                context,
                                { _, year, month, day ->
                                    val picked = LocalDate.of(year, month + 1, day)
                                    val newWeeks = DateUtils.ageInWeeks(picked.toString()) ?: 0L
                                    vm.updateWizard {
                                        it.copy(
                                            childDob = picked.toString(),
                                            includeRota = if (newWeeks > 12L) false else it.includeRota
                                        )
                                    }
                                },
                                current.year,
                                current.monthValue - 1,
                                current.dayOfMonth
                            ).show()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Дата рождения", fontSize = 11.sp, color = AppColors.InkSoft, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${DateUtils.formatDateFull(w.childDob)}  (${DateUtils.formatAge(w.childDob)})",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.Ink
                            )
                        }
                        Icon(Icons.Default.CalendarMonth, contentDescription = "Выбрать дату", tint = AppColors.Ink)
                    }
                }

                // Sex
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Пол (авто-правило для ВПЧ)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppColors.InkSoft)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        SelectPill(
                            text = "👧 Девочка (ВПЧ нац.)",
                            selected = w.childSex == "female",
                            selectedBg = AppColors.BlushBg,
                            selectedBorder = AppColors.BlushDeep,
                            selectedText = AppColors.BlushText,
                            modifier = Modifier.weight(1f),
                            onClick = { vm.updateWizard { it.copy(childSex = "female") } }
                        )
                        SelectPill(
                            text = "👦 Мальчик (ВПЧ сверх)",
                            selected = w.childSex == "male",
                            selectedBg = AppColors.SageBg,
                            selectedBorder = AppColors.SageDeep,
                            selectedText = AppColors.SageText,
                            modifier = Modifier.weight(1f),
                            onClick = { vm.updateWizard { it.copy(childSex = "male") } }
                        )
                    }
                }

                // City
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Регион (авто-правило для Гепатита A)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppColors.InkSoft)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        SelectPill(
                            text = "🌿 г. Минск (Геп A беспл.)",
                            selected = w.childCity == "minsk",
                            selectedBg = AppColors.SageBg,
                            selectedBorder = AppColors.SageDeep,
                            selectedText = AppColors.SageText,
                            modifier = Modifier.weight(1f),
                            onClick = { vm.updateWizard { it.copy(childCity = "minsk") } }
                        )
                        SelectPill(
                            text = "✨ Регионы РБ (платно)",
                            selected = w.childCity == "rb",
                            selectedBg = AppColors.BlushBg,
                            selectedBorder = AppColors.BlushDeep,
                            selectedText = AppColors.BlushText,
                            modifier = Modifier.weight(1f),
                            onClick = { vm.updateWizard { it.copy(childCity = "rb") } }
                        )
                    }
                }
            }
        }

        // Card 2: Schedule, Payment, Extra vaccines
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = AppColors.Card,
            border = BorderStroke(1.dp, AppColors.Line),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Тип графика", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppColors.InkSoft)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        SelectPill(
                            text = "📋 Стандарт РБ",
                            selected = w.scheduleMode == "standard",
                            selectedBg = AppColors.Ink,
                            selectedBorder = AppColors.Ink,
                            selectedText = AppColors.Card,
                            modifier = Modifier.weight(1f),
                            onClick = { vm.updateWizard { it.copy(scheduleMode = "standard") } }
                        )
                        SelectPill(
                            text = "🚀 Догоняющий",
                            selected = w.scheduleMode == "catchup",
                            selectedBg = AppColors.Ink,
                            selectedBorder = AppColors.Ink,
                            selectedText = AppColors.Card,
                            modifier = Modifier.weight(1f),
                            onClick = { vm.updateWizard { it.copy(scheduleMode = "catchup") } }
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Формат оплаты по умолчанию", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppColors.InkSoft)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        SelectPill(
                            text = "🌿 Беспл.",
                            selected = w.defaultPayment == "free",
                            selectedBg = AppColors.SageBg,
                            selectedBorder = AppColors.SageDeep,
                            selectedText = AppColors.SageText,
                            modifier = Modifier.weight(1f),
                            onClick = { vm.updateWizard { it.copy(defaultPayment = "free") } }
                        )
                        SelectPill(
                            text = "🌗 На выбор",
                            selected = w.defaultPayment == "both",
                            selectedBg = AppColors.Ink,
                            selectedBorder = AppColors.Ink,
                            selectedText = AppColors.Card,
                            modifier = Modifier.weight(1f),
                            onClick = { vm.updateWizard { it.copy(defaultPayment = "both") } }
                        )
                        SelectPill(
                            text = "✨ Платно",
                            selected = w.defaultPayment == "paid",
                            selectedBg = AppColors.BlushBg,
                            selectedBorder = AppColors.BlushDeep,
                            selectedText = AppColors.BlushText,
                            modifier = Modifier.weight(1f),
                            onClick = { vm.updateWizard { it.copy(defaultPayment = "paid") } }
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Включить доп. вакцины (сверх календаря)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppColors.InkSoft)
                    if (rotaExpired) {
                        Text(
                            text = "⚠️ Ребёнку старше 12 нед. — Ротавирус (РотаТек) отключён автоматически",
                            fontSize = 11.sp,
                            color = AppColors.BlushText,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ExtraChip("Ротавирус", w.includeRota) { vm.updateWizard { it.copy(includeRota = !it.includeRota) } }
                        ExtraChip("Менингококк ACWY", w.includeMenACWY) { vm.updateWizard { it.copy(includeMenACWY = !it.includeMenACWY) } }
                        ExtraChip("Менингококк B", w.includeMenB) { vm.updateWizard { it.copy(includeMenB = !it.includeMenB) } }
                        ExtraChip("Ветрянка", w.includeVaricella) { vm.updateWizard { it.copy(includeVaricella = !it.includeVaricella) } }
                        ExtraChip(if (w.childCity == "minsk") "Гепатит A (беспл.)" else "Гепатит A", w.includeHepA) {
                            vm.updateWizard { it.copy(includeHepA = !it.includeHepA) }
                        }
                        ExtraChip("Клещ. энцефалит", w.includeTbe) { vm.updateWizard { it.copy(includeTbe = !it.includeTbe) } }
                    }
                }

                OutlinedTextField(
                    value = w.doctorNote,
                    onValueChange = { note -> vm.updateWizard { it.copy(doctorNote = note) } },
                    label = { Text("Комментарий врача (необязательно)") },
                    placeholder = { Text("Например: индивидуальный график после медотвода") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { vm.navigateTo(AppScreen.HISTORY) },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, AppColors.Ink)
            ) {
                Text("Что сделано? →", fontWeight = FontWeight.Bold, color = AppColors.Ink)
            }
            Button(
                onClick = { vm.finishWizardAndOpenEditor() },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Ink)
            ) {
                Text("Создать сразу ⚡", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun HistoryScreen(vm: AppViewModel) {
    val rows = listOf(
        Triple("bcg", "Туберкулёз (БЦЖ-М)", 1),
        Triple("hepb", "Гепатит B", 4),
        Triple("dtap", "АКДС / Пентаксим / Гексаксим", 4),
        Triple("hib", "Гемофильная b (ХИБ)", 3),
        Triple("polio", "Полиомиелит (ИПВ)", 3),
        Triple("pneumo", "Пневмококк (Превенар 13)", 3),
        Triple("mmr", "Корь, паротит, краснуха (КПК)", 2),
        Triple("rota", "Ротавирус (РотаТек)", 3),
        Triple("varicella", "Ветряная оспа (Варилрикс)", 2),
        Triple("hepa", "Гепатит A", 2)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Шаг 2 из 2 · Анамнез", fontSize = 12.sp, color = AppColors.InkSoft, fontWeight = FontWeight.SemiBold)
                Text("Что уже сделано?", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.Ink)
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = AppColors.SageBg,
                border = BorderStroke(1.dp, AppColors.SageDeep),
                onClick = { vm.autoFillHistoryByAge() }
            ) {
                Text(
                    text = "✓ По возрасту",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.SageText,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = AppColors.SurfaceAlt,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "💡 Укажите количество уже выполненных доз — приложение автоматически отметит их в календаре как «✓ Выполнено».",
                fontSize = 12.sp,
                color = AppColors.Ink,
                modifier = Modifier.padding(12.dp)
            )
        }

        rows.forEach { (id, label, maxDose) ->
            val current = vm.historyDoneCounts[id] ?: 0
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = AppColors.Card,
                border = BorderStroke(1.dp, AppColors.Line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = label,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.Ink,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (n in 0..maxDose) {
                            val selected = current == n
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) AppColors.DoneRing else AppColors.Bg,
                                border = BorderStroke(1.dp, if (selected) AppColors.DoneRing else AppColors.Line),
                                onClick = { vm.setHistoryCount(id, n) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = n.toString(),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) AppColors.Card else AppColors.Ink
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Button(
            onClick = { vm.finishWizardAndOpenEditor() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Ink)
        ) {
            Text("Построить график по визитам →", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun SelectPill(
    text: String,
    selected: Boolean,
    selectedBg: androidx.compose.ui.graphics.Color,
    selectedBorder: androidx.compose.ui.graphics.Color,
    selectedText: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) selectedBg else AppColors.Bg,
        border = BorderStroke(1.2.dp, if (selected) selectedBorder else AppColors.Line),
        onClick = onClick,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) selectedText else AppColors.InkSoft,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ExtraChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(if (selected) "✓ $label" else "+ $label", fontSize = 12.sp) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = AppColors.BlushBg,
            selectedLabelColor = AppColors.BlushText
        )
    )
}
