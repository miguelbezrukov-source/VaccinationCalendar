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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.docbezrukova.vaccinationcalendar.data.DefaultTemplates
import com.docbezrukova.vaccinationcalendar.model.CalendarPlan
import com.docbezrukova.vaccinationcalendar.model.ComboPreset
import com.docbezrukova.vaccinationcalendar.model.DateUtils
import com.docbezrukova.vaccinationcalendar.model.InfectionRow
import com.docbezrukova.vaccinationcalendar.model.TimelineCol
import com.docbezrukova.vaccinationcalendar.model.VaccineCell
import com.docbezrukova.vaccinationcalendar.model.shortDrugSummary
import com.docbezrukova.vaccinationcalendar.ui.AppScreen
import com.docbezrukova.vaccinationcalendar.ui.AppViewModel
import com.docbezrukova.vaccinationcalendar.ui.theme.AppColors
import com.docbezrukova.vaccinationcalendar.ui.theme.PaymentPillBox
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditorScreen(vm: AppViewModel) {
    val plan = vm.activePlan
    if (plan == null) {
        Box(modifier = Modifier.fillMaxSize().background(AppColors.Bg), contentAlignment = Alignment.Center) {
            Text("Нет открытого календаря", color = AppColors.InkSoft)
        }
        return
    }

    var viewByInfections by remember { mutableStateOf(false) }
    var editingCellTarget by remember { mutableStateOf<Pair<String, String>?>(null) } // infId to colKey
    var comboVisitKey by remember { mutableStateOf<String?>(null) }
    var addSingleVisitKey by remember { mutableStateOf<String?>(null) }
    var editingColumn by remember { mutableStateOf<TimelineCol?>(null) }
    var showAddColumnDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${if (plan.childSex == "female") "👧" else "👦"} ${plan.childName} · ${DateUtils.formatAge(plan.childDob)}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AppColors.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Выполнено ${plan.doneCount} из ${plan.totalCount} · тап по прививке для правки",
                    fontSize = 12.sp,
                    color = AppColors.InkSoft
                )
            }
            Button(
                onClick = { vm.navigateTo(AppScreen.EXPORT) },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Ink)
            ) {
                Text("👁️ HTML", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        // Mode switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !viewByInfections,
                onClick = { viewByInfections = false },
                label = { Text("По визитам (${plan.cols.size})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AppColors.Ink,
                    selectedLabelColor = AppColors.Card
                )
            )
            FilterChip(
                selected = viewByInfections,
                onClick = { viewByInfections = true },
                label = { Text("По инфекциям (${plan.infections.size})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AppColors.Ink,
                    selectedLabelColor = AppColors.Card
                )
            )
        }

        if (!viewByInfections) {
            // BY VISITS TIMELINE
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(plan.cols, key = { it.key }) { col ->
                    VisitCard(
                        plan = plan,
                        col = col,
                        onEditCol = { editingColumn = col },
                        onCellClick = { infId -> editingCellTarget = infId to col.key },
                        onToggleDone = { infId -> vm.quickToggleCellDone(infId, col.key) },
                        onOpenCombo = { comboVisitKey = col.key },
                        onOpenAddSingle = { addSingleVisitKey = col.key }
                    )
                }

                item {
                    OutlinedButton(
                        onClick = { showAddColumnDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.2.dp, AppColors.Line)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Добавить новый визит / возраст", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        } else {
            // BY INFECTIONS VIEW
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(plan.infections, key = { it.id }) { inf ->
                    InfectionSummaryCard(
                        plan = plan,
                        inf = inf,
                        onDoseClick = { colKey -> editingCellTarget = inf.id to colKey }
                    )
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }

    // Bottom Sheet: Cell Editor
    editingCellTarget?.let { (infId, colKey) ->
        val inf = plan.infections.firstOrNull { it.id == infId }
        val cell = plan.cells["$infId|$colKey"]
        if (inf != null && cell != null) {
            CellEditorSheet(
                plan = plan,
                inf = inf,
                colKey = colKey,
                initialCell = cell,
                onDismiss = { editingCellTarget = null },
                onSave = { newCol, updatedCell, cascade ->
                    vm.saveCell(infId, colKey, newCol, updatedCell, cascade)
                    editingCellTarget = null
                },
                onDelete = {
                    vm.deleteCell(infId, colKey)
                    editingCellTarget = null
                }
            )
        }
    }

    // Bottom Sheet: Combo Vaccine Picker
    comboVisitKey?.let { colKey ->
        val col = plan.cols.firstOrNull { it.key == colKey }
        ModalBottomSheet(
            onDismissRequest = { comboVisitKey = null },
            containerColor = AppColors.Card,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("⚡ Добавить комбо-вакцину", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.Ink)
                Text(
                    text = "Визит «${col?.label.orEmpty()}» · 1 нажатие обновит сразу 3–4 строки матрицы",
                    fontSize = 12.sp,
                    color = AppColors.InkSoft
                )
                ComboPreset.entries.forEach { preset ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (preset.payment == "free") AppColors.SageBg else AppColors.Bg,
                        border = BorderStroke(1.dp, if (preset.payment == "free") AppColors.SageDeep else AppColors.BlushDeep),
                        onClick = {
                            vm.applyCombo(colKey, preset)
                            comboVisitKey = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(preset.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AppColors.Ink)
                                Text(
                                    text = preset.badge,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (preset.payment == "free") AppColors.SageText else AppColors.BlushText,
                                    modifier = Modifier
                                        .background(if (preset.payment == "free") AppColors.Card else AppColors.BlushBg, CircleShape)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(preset.subtitle, fontSize = 12.sp, color = AppColors.InkSoft)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // Bottom Sheet: Add Single Vaccine
    addSingleVisitKey?.let { colKey ->
        val available = plan.infections.filter { !plan.cells.containsKey("${it.id}|$colKey") }
        ModalBottomSheet(
            onDismissRequest = { addSingleVisitKey = null },
            containerColor = AppColors.Card
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Добавить прививку в визит", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.Ink)
                available.forEach { inf ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = AppColors.Bg,
                        border = BorderStroke(1.dp, AppColors.Line),
                        onClick = {
                            vm.addSingleVaccineToVisit(colKey, inf.id)
                            addSingleVisitKey = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(inf.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AppColors.Ink)
                                Text(inf.sub, fontSize = 11.sp, color = AppColors.InkSoft)
                            }
                            Text(
                                text = if (inf.section == "nat") "Нац. РБ" else "Сверх",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (inf.section == "nat") AppColors.SageText else AppColors.BlushText,
                                modifier = Modifier
                                    .background(if (inf.section == "nat") AppColors.SageBg else AppColors.BlushBg, CircleShape)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // Dialog: Edit Column
    editingColumn?.let { col ->
        ColumnEditDialog(
            title = "Редактировать визит",
            initialLabel = col.label,
            initialSub = col.customSub,
            canDelete = plan.cols.size > 1,
            onDismiss = { editingColumn = null },
            onSave = { lbl, sub ->
                vm.renameVisitColumn(col.key, lbl, sub)
                editingColumn = null
            },
            onDelete = {
                vm.deleteVisitColumn(col.key)
                editingColumn = null
            }
        )
    }

    // Dialog: Add Column
    if (showAddColumnDialog) {
        ColumnEditDialog(
            title = "Новый визит / возраст",
            initialLabel = "",
            initialSub = "",
            canDelete = false,
            onDismiss = { showAddColumnDialog = false },
            onSave = { lbl, sub ->
                vm.addVisitColumn(lbl, sub, null)
                showAddColumnDialog = false
            },
            onDelete = {}
        )
    }
}

@Composable
private fun VisitCard(
    plan: CalendarPlan,
    col: TimelineCol,
    onEditCol: () -> Unit,
    onCellClick: (String) -> Unit,
    onToggleDone: (String) -> Unit,
    onOpenCombo: () -> Unit,
    onOpenAddSingle: () -> Unit
) {
    val visitItems = plan.infections.mapNotNull { inf ->
        plan.cells["${inf.id}|${col.key}"]?.let { cell -> inf to cell }
    }
    val subText = DateUtils.colSubText(col, plan.childDob)
    val dropsCount = visitItems.count { it.first.id == "rota" }
    val nonDropItems = visitItems.filter { it.first.id != "rota" }
    // Estimate real injections (grouped combo vaccines count as 1 shot)
    val hasCombo = nonDropItems.any { it.second.paidDrug.contains("Гексаксим") || it.second.paidDrug.contains("Пентаксим") || it.second.freeDrug.contains("Эупента") }
    val comboInfIds = setOf("dtap", "hib", "polio", "hepb")
    val comboCountInVisit = nonDropItems.count { it.first.id in comboInfIds }
    val estimatedShots = if (hasCombo && comboCountInVisit >= 2) {
        (nonDropItems.size - comboCountInVisit + 1).coerceAtLeast(1)
    } else nonDropItems.size

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = AppColors.Card,
        border = BorderStroke(1.dp, AppColors.Line),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Visit Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppColors.HeaderBg)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(col.label, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = AppColors.Ink)
                    if (subText.isNotBlank()) {
                        Text(subText, fontSize = 12.sp, color = AppColors.InkSoft)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (visitItems.isNotEmpty()) {
                        Text(
                            text = "💉 $estimatedShots${if (dropsCount > 0) " · 💧 $dropsCount" else ""}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.Ink,
                            modifier = Modifier
                                .background(AppColors.Card, CircleShape)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    IconButton(onClick = onEditCol, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Изменить визит", tint = AppColors.InkSoft, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (visitItems.isEmpty()) {
                    Text(
                        text = "В этом визите пока нет прививок",
                        fontSize = 12.sp,
                        color = AppColors.InkSoft,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                } else {
                    visitItems.forEach { (inf, cell) ->
                        val isDone = cell.status == "done"
                        PaymentPillBox(
                            payment = cell.payment,
                            isDone = isDone,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onCellClick(inf.id) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = cell.code,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = AppColors.Ink,
                                            modifier = Modifier
                                                .background(Color(0xE8FFFDF9), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                        Text(
                                            text = inf.name,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AppColors.Ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        val drugText = cell.shortDrugSummary()
                                        if (drugText.isNotBlank()) {
                                            Text(
                                                text = drugText,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = AppColors.Ink,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier
                                                    .background(Color(0xD9FFFDF9), RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = if (cell.compat == "together") "🤝" else "🗓️",
                                            fontSize = 12.sp
                                        )
                                        if (isDone) {
                                            Text(
                                                text = DateUtils.formatDoneShort(cell.doneDate),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = AppColors.Card,
                                                modifier = Modifier
                                                    .background(AppColors.DoneRing, RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                // 1-tap Done button
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isDone) AppColors.DoneRing else Color(0xEBFFFDF9),
                                    border = BorderStroke(1.dp, if (isDone) AppColors.DoneRing else AppColors.BothBorder),
                                    onClick = { onToggleDone(inf.id) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = "Отметить",
                                            tint = if (isDone) AppColors.Card else AppColors.Ink,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick add buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AppColors.Bg,
                        border = BorderStroke(1.dp, AppColors.BlushDeep),
                        onClick = onOpenCombo,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text("⚡ + Комбо (Гекса/Пента)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppColors.BlushText)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AppColors.Bg,
                        border = BorderStroke(1.dp, AppColors.Line),
                        onClick = onOpenAddSingle
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text("+ Прививка", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InfectionSummaryCard(
    plan: CalendarPlan,
    inf: InfectionRow,
    onDoseClick: (String) -> Unit
) {
    val doses = plan.cols.mapNotNull { col ->
        plan.cells["${inf.id}|${col.key}"]?.let { cell -> col to cell }
    }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = AppColors.Card,
        border = BorderStroke(1.dp, if (inf.section == "nat") AppColors.SageDeep else AppColors.BlushDeep),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(inf.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AppColors.Ink)
                    Text(inf.sub, fontSize = 11.sp, color = AppColors.InkSoft)
                }
                Text(
                    text = if (inf.section == "nat") "Нац. РБ" else "Сверх",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (inf.section == "nat") AppColors.SageText else AppColors.BlushText,
                    modifier = Modifier
                        .background(if (inf.section == "nat") AppColors.SageBg else AppColors.BlushBg, CircleShape)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            if (doses.isEmpty()) {
                Text("Не запланировано", fontSize = 12.sp, color = AppColors.InkSoft)
            } else {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    doses.forEach { (col, cell) ->
                        PaymentPillBox(
                            payment = cell.payment,
                            isDone = cell.status == "done",
                            modifier = Modifier.clickable { onDoseClick(col.key) }
                        ) {
                            Text(
                                text = "${col.label}: ${cell.code}${if (cell.status == "done") " ✓" else ""}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.Ink,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CellEditorSheet(
    plan: CalendarPlan,
    inf: InfectionRow,
    colKey: String,
    initialCell: VaccineCell,
    onDismiss: () -> Unit,
    onSave: (String, VaccineCell, Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    var code by remember { mutableStateOf(initialCell.code) }
    var payment by remember { mutableStateOf(initialCell.payment) }
    var freeDrug by remember { mutableStateOf(initialCell.freeDrug) }
    var paidDrug by remember { mutableStateOf(initialCell.paidDrug) }
    var compat by remember { mutableStateOf(initialCell.compat) }
    var isDone by remember { mutableStateOf(initialCell.status == "done") }
    var doneDate by remember { mutableStateOf(initialCell.doneDate) }
    var note by remember { mutableStateOf(initialCell.note) }
    var targetColKey by remember { mutableStateOf(colKey) }
    var cascadeShift by remember { mutableStateOf(true) }
    var colMenuExpanded by remember { mutableStateOf(false) }

    val (freeSuggestions, paidSuggestions) = remember(inf.id) { DefaultTemplates.drugSuggestionsFor(inf.id) }
    val stages = listOf("V1", "V2", "V3", "V4", "RV", "RV1", "RV2", "V1+V2", "Ежег.")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = AppColors.Card,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(inf.name, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.Ink)

            // Stage chips
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Этап (1 тап)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppColors.InkSoft)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    stages.forEach { st ->
                        FilterChip(
                            selected = code == st,
                            onClick = { code = st },
                            label = { Text(st, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AppColors.Ink,
                                selectedLabelColor = AppColors.Card
                            )
                        )
                    }
                }
            }

            // Payment
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Оплата и цвет ячейки", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppColors.InkSoft)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("free" to "🌿 Беспл.", "both" to "🌗 Оба", "paid" to "✨ Платно").forEach { (k, label) ->
                        FilterChip(
                            selected = payment == k,
                            onClick = { payment = k },
                            label = { Text(label, fontSize = 12.sp) },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AppColors.Ink,
                                selectedLabelColor = AppColors.Card
                            )
                        )
                    }
                }
            }

            // Free drug chips + input
            if (payment == "free" || payment == "both") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("🌿 Бесплатный препарат (поликлиника)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppColors.SageText)
                    if (freeSuggestions.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            freeSuggestions.forEach { d ->
                                FilterChip(
                                    selected = freeDrug == d,
                                    onClick = { freeDrug = d },
                                    label = { Text(d, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AppColors.SageBg,
                                        selectedLabelColor = AppColors.SageText
                                    )
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = freeDrug,
                        onValueChange = { freeDrug = it },
                        placeholder = { Text("Название бесплатного препарата") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Paid drug chips + input
            if (payment == "paid" || payment == "both") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("✨ Платный препарат", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppColors.BlushText)
                    if (paidSuggestions.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            paidSuggestions.forEach { d ->
                                FilterChip(
                                    selected = paidDrug == d,
                                    onClick = { paidDrug = d },
                                    label = { Text(d, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AppColors.BlushBg,
                                        selectedLabelColor = AppColors.BlushText
                                    )
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = paidDrug,
                        onValueChange = { paidDrug = it },
                        placeholder = { Text("Название платного препарата") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Compat & Done
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { compat = if (compat == "together") "separate" else "together" },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (compat == "together") "🤝 В 1 день" else "🗓️ Отдельно", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        isDone = !isDone
                        if (isDone && doneDate.isBlank()) doneDate = DateUtils.todayIso()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDone) AppColors.DoneRing else AppColors.SurfaceAlt,
                        contentColor = if (isDone) AppColors.Card else AppColors.Ink
                    )
                ) {
                    Text(if (isDone) "✓ Выполнено" else "Запланировано", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (isDone) {
                OutlinedButton(
                    onClick = {
                        val cur = DateUtils.parseLocalDate(doneDate) ?: LocalDate.now()
                        DatePickerDialog(
                            context,
                            { _, y, m, d -> doneDate = LocalDate.of(y, m + 1, d).toString() },
                            cur.year, cur.monthValue - 1, cur.dayOfMonth
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Дата выполнения: ${DateUtils.formatDateFull(doneDate.ifBlank { DateUtils.todayIso() })}")
                }
            }

            // Move to visit + Cascade shift
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = AppColors.Bg,
                border = BorderStroke(1.dp, AppColors.Line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Визит:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Box {
                            OutlinedButton(onClick = { colMenuExpanded = true }, shape = RoundedCornerShape(10.dp)) {
                                val selLabel = plan.cols.firstOrNull { it.key == targetColKey }?.label ?: targetColKey
                                Text(selLabel, fontWeight = FontWeight.Bold)
                            }
                            DropdownMenu(expanded = colMenuExpanded, onDismissRequest = { colMenuExpanded = false }) {
                                plan.cols.forEach { c ->
                                    DropdownMenuItem(
                                        text = { Text(c.label) },
                                        onClick = { targetColKey = c.key; colMenuExpanded = false }
                                    )
                                }
                            }
                        }
                    }
                    if (targetColKey != colKey) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = cascadeShift,
                                onCheckedChange = { cascadeShift = it },
                                colors = CheckboxDefaults.colors(checkedColor = AppColors.Ink)
                            )
                            Text("Сдвинуть последующие дозы этой инфекции", fontSize = 12.sp, color = AppColors.InkSoft)
                        }
                    }
                }
            }

            // Quick note chips + field
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Комментарий к визиту", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppColors.InkSoft)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    DefaultTemplates.quickNotes.forEach { qn ->
                        FilterChip(
                            selected = note == qn,
                            onClick = { note = qn },
                            label = { Text(qn, fontSize = 11.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    placeholder = { Text("Свой комментарий...") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Footer actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AppColors.BlushDeep)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = AppColors.BlushText, modifier = Modifier.size(18.dp))
                }
                Button(
                    onClick = {
                        val updated = VaccineCell(
                            code = code.trim().ifBlank { "V1" },
                            payment = payment,
                            freeDrug = if (payment == "free" || payment == "both") freeDrug.trim() else "",
                            paidDrug = if (payment == "paid" || payment == "both") paidDrug.trim() else "",
                            compat = compat,
                            status = if (isDone) "done" else "planned",
                            doneDate = if (isDone) doneDate.ifBlank { DateUtils.todayIso() } else "",
                            note = note.trim(),
                            parentNote = initialCell.parentNote
                        )
                        onSave(targetColKey, updated, cascadeShift)
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Ink)
                ) {
                    Text("Сохранить", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}

@Composable
private fun ColumnEditDialog(
    title: String,
    initialLabel: String,
    initialSub: String,
    canDelete: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
    onDelete: () -> Unit
) {
    var label by remember { mutableStateOf(initialLabel) }
    var sub by remember { mutableStateOf(initialSub) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.Card,
        title = { Text(title, fontWeight = FontWeight.Bold, color = AppColors.Ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Название (напр. 3 года / Визит 1)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sub,
                    onValueChange = { sub = it },
                    label = { Text("Подпись / дата (напр. Янв 2027)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(label, sub) },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Ink)
            ) { Text("Сохранить") }
        },
        dismissButton = {
            Row {
                if (canDelete) {
                    TextButton(onClick = onDelete) { Text("Удалить", color = AppColors.BlushText) }
                }
                TextButton(onClick = onDismiss) { Text("Отмена") }
            }
        }
    )
}
