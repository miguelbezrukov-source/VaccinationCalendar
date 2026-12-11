package com.docbezrukova.vaccinationcalendar.ui.screens

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.docbezrukova.vaccinationcalendar.data.HtmlExporter
import com.docbezrukova.vaccinationcalendar.ui.AppViewModel
import com.docbezrukova.vaccinationcalendar.ui.theme.AppColors

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ExportScreen(vm: AppViewModel) {
    val context = LocalContext.current
    val plan = vm.activePlan

    if (plan == null) {
        Box(modifier = Modifier.fillMaxSize().background(AppColors.Bg), contentAlignment = Alignment.Center) {
            Text("Сначала выберите или создайте календарь", color = AppColors.InkSoft)
        }
        return
    }

    val htmlContent = remember(plan) {
        HtmlExporter.generateParentHtml(context, plan)
    }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Предпросмотр глазами родителей", fontSize = 12.sp, color = AppColors.InkSoft, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "Календарь: ${plan.childName}",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AppColors.Ink
                )
            }
            Text(
                text = "✓ ${plan.doneCount}/${plan.totalCount}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.SageText
            )
        }

        // Live WebView rendering the exact parent index.html!
        Surface(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, AppColors.Line),
            color = AppColors.Card,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
        ) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        loadDataWithBaseURL("https://local.vaccinationcalendar/", htmlContent, "text/html", "UTF-8", null)
                        webViewRef = this
                    }
                },
                update = { wv ->
                    wv.loadDataWithBaseURL("https://local.vaccinationcalendar/", htmlContent, "text/html", "UTF-8", null)
                    webViewRef = wv
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Export action panel
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    runCatching {
                        context.startActivity(HtmlExporter.buildShareHtmlIntent(context, plan))
                    }.onFailure {
                        vm.showToast("Ошибка отправки HTML: ${it.message}")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.SageText)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Отправить интерактивный HTML", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val wv = webViewRef
                        if (wv == null) {
                            vm.showToast("Подождите загрузки превью")
                        } else {
                            val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
                            val jobName = "Календарь_вакцинации_${plan.childName}"
                            val adapter = wv.createPrintDocumentAdapter(jobName)
                            val attrs = PrintAttributes.Builder()
                                .setMediaSize(PrintAttributes.MediaSize.ISO_A4.asLandscape())
                                .build()
                            printManager.print(jobName, adapter, attrs)
                        }
                    },
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AppColors.Line)
                ) {
                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Печать / PDF", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        val summary = HtmlExporter.buildChatSummary(plan)
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Календарь вакцинации", summary))
                        vm.showToast("Текст-памятка для чата скопирован ✓")
                    },
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AppColors.Line)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Текст для чата", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
