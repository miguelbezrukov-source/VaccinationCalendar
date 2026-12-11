package com.docbezrukova.vaccinationcalendar.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.docbezrukova.vaccinationcalendar.data.HtmlExporter
import com.docbezrukova.vaccinationcalendar.model.CalendarPlan
import com.docbezrukova.vaccinationcalendar.model.DateUtils
import com.docbezrukova.vaccinationcalendar.model.DoctorProfile
import com.docbezrukova.vaccinationcalendar.ui.AppViewModel
import com.docbezrukova.vaccinationcalendar.ui.theme.AppColors

@Composable
fun HomeScreen(
    vm: AppViewModel,
    onImportHtmlClick: () -> Unit
) {
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var filterTemplates by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }

    val filtered = remember(vm.plans, search, filterTemplates) {
        val q = search.trim().lowercase()
        vm.plans.filter { p ->
            (!filterTemplates || p.isTemplate) &&
                (q.isBlank() || p.childName.lowercase().contains(q) || p.doctorNote.lowercase().contains(q))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "@${vm.doctorProfile.ig.ifBlank { "doc_bezrukova" }} · Педиатр",
                    fontSize = 12.sp,
                    color = AppColors.InkSoft,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Календари детей",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AppColors.Ink
                )
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = AppColors.Card,
                border = BorderStroke(1.dp, AppColors.Line),
                onClick = { showProfileDialog = true }
            ) {
                Box(modifier = Modifier.padding(10.dp)) {
                    Icon(Icons.Default.Settings, contentDescription = "Профиль врача", tint = AppColors.Ink)
                }
            }
        }

        // Search
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Поиск по имени ребёнка или заметке...", fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = AppColors.InkSoft) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        // Filter row + Import HTML
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = !filterTemplates,
                onClick = { filterTemplates = false },
                label = { Text("Все (${vm.plans.size})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AppColors.Ink,
                    selectedLabelColor = AppColors.Card
                )
            )
            FilterChip(
                selected = filterTemplates,
                onClick = { filterTemplates = true },
                label = { Text("Шаблоны (${vm.plans.count { it.isTemplate }})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AppColors.Ink,
                    selectedLabelColor = AppColors.Card
                )
            )
            Spacer(modifier = Modifier.weight(1f))
            OutlinedButton(
                onClick = onImportHtmlClick,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AppColors.Line)
            ) {
                Icon(Icons.Default.FileOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Импорт HTML", fontSize = 12.sp)
            }
        }

        // Patient list
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = AppColors.Card,
                        border = BorderStroke(1.dp, AppColors.Line),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Список пуст", fontWeight = FontWeight.Bold, color = AppColors.Ink)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Нажмите «Новый календарь» ниже, чтобы создать план за 20 секунд",
                                fontSize = 13.sp,
                                color = AppColors.InkSoft
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.planId }) { plan ->
                    PatientCard(
                        plan = plan,
                        onOpen = { vm.openPlan(plan.planId) },
                        onShare = {
                            runCatching {
                                context.startActivity(HtmlExporter.buildShareHtmlIntent(context, plan))
                            }.onFailure {
                                vm.showToast("Ошибка экспорта: ${it.message}")
                            }
                        },
                        onDuplicate = { vm.duplicatePlan(plan.planId) },
                        onToggleTemplate = { vm.toggleTemplate(plan.planId) },
                        onDelete = { vm.deletePlan(plan.planId) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = { vm.startNewWizard() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Ink)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Новый индивидуальный календарь", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showProfileDialog) {
        DoctorProfileDialog(
            initial = vm.doctorProfile,
            onDismiss = { showProfileDialog = false },
            onSave = {
                vm.saveDoctorProfile(it)
                showProfileDialog = false
            }
        )
    }
}

@Composable
private fun PatientCard(
    plan: CalendarPlan,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onDuplicate: () -> Unit,
    onToggleTemplate: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val progress = if (plan.totalCount > 0) plan.doneCount.toFloat() / plan.totalCount.toFloat() else 0f

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = AppColors.Card,
        border = BorderStroke(1.dp, AppColors.Line),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (plan.childSex == "female") AppColors.BlushBg else AppColors.SageBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (plan.childSex == "female") "👧" else "👦",
                        fontSize = 22.sp
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = plan.childName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = AppColors.Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (plan.isTemplate) {
                            Text(
                                text = "Шаблон",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.BlushText,
                                modifier = Modifier
                                    .background(AppColors.BlushBg, CircleShape)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "${DateUtils.formatAge(plan.childDob)} · ${if (plan.childCity == "minsk") "Минск" else "РБ"} · ${plan.cols.size} визитов",
                        fontSize = 12.sp,
                        color = AppColors.InkSoft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Quick share HTML button
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AppColors.SageBg,
                    border = BorderStroke(1.dp, AppColors.SageDeep),
                    onClick = onShare
                ) {
                    Box(modifier = Modifier.padding(8.dp)) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "Отправить HTML",
                            tint = AppColors.SageText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Box {
                    IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Меню", tint = AppColors.InkSoft)
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Дублировать") },
                            onClick = { menuExpanded = false; onDuplicate() }
                        )
                        DropdownMenuItem(
                            text = { Text(if (plan.isTemplate) "Убрать из шаблонов" else "Сохранить как шаблон") },
                            onClick = { menuExpanded = false; onToggleTemplate() }
                        )
                        DropdownMenuItem(
                            text = { Text("Удалить", color = AppColors.BlushText) },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = AppColors.BlushText) },
                            onClick = { menuExpanded = false; onDelete() }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(CircleShape),
                    color = AppColors.DoneRing,
                    trackColor = AppColors.SurfaceAlt
                )
                Text(
                    text = "✓ ${plan.doneCount}/${plan.totalCount}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.SageText
                )
            }
        }
    }
}

@Composable
private fun DoctorProfileDialog(
    initial: DoctorProfile,
    onDismiss: () -> Unit,
    onSave: (DoctorProfile) -> Unit
) {
    var sig by remember { mutableStateOf(initial.signature) }
    var ig by remember { mutableStateOf(initial.ig) }
    var tg by remember { mutableStateOf(initial.tg) }
    var city by remember { mutableStateOf(initial.defaultCity) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.Card,
        title = { Text("Профиль врача", fontWeight = FontWeight.Bold, color = AppColors.Ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = sig,
                    onValueChange = { sig = it },
                    label = { Text("Подпись врача") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ig,
                    onValueChange = { ig = it.removePrefix("@") },
                    label = { Text("Instagram (без @)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tg,
                    onValueChange = { tg = it.removePrefix("@") },
                    label = { Text("Telegram (без @)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Город по умолчанию (для Гепатита A):", fontSize = 12.sp, color = AppColors.InkSoft)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = city == "minsk",
                        onClick = { city = "minsk" },
                        label = { Text("г. Минск") }
                    )
                    FilterChip(
                        selected = city == "rb",
                        onClick = { city = "rb" },
                        label = { Text("Другой регион РБ") }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(DoctorProfile(sig.trim(), ig.trim(), tg.trim(), city)) },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Ink)
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}
