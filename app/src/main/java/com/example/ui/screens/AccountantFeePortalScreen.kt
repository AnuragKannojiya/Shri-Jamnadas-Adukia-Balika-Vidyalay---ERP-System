package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.FeeReceiptEntity
import com.example.data.StudentEntity
import com.example.ui.PdfExportHelper
import com.example.ui.components.BadgeVariant
import com.example.ui.components.SchoolCrestImage
import com.example.ui.components.StitchBadge
import com.example.ui.components.StitchCard
import com.example.ui.components.StitchDropdownField
import com.example.ui.components.StitchPrimaryButton
import com.example.ui.components.StitchSecondaryButton
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MonoSmallTextStyle
import com.example.ui.theme.MonoTextStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountantFeePortalScreen(
    students: List<StudentEntity>,
    selectedStudentGr: String,
    receipts: List<FeeReceiptEntity>,
    onSelectStudent: (String) -> Unit,
    onCollectFee: (StudentEntity, String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var paymentMode by remember { mutableStateOf("Counter UPI (QR Verified)") }
    var showFeeHeadsDialog by remember { mutableStateOf(false) }

    val selectedStudent = students.find { it.grNumber == selectedStudentGr } ?: students.firstOrNull()
    val latestReceipt = receipts.firstOrNull()

    val baseCollected = 1482500 + receipts.drop(1).sumOf { it.netPaid }
    val todayCollected = 84200 + receipts.drop(1).sumOf { it.netPaid }
    val pendingDues = 121800 - receipts.drop(1).sumOf { it.netPaid }.coerceAtMost(121800)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Accountant & Fee Portal",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Counter collection, Razorpay reconciliation, RTE/sibling concessions, and sequential PDF receipts.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StitchSecondaryButton(
                        text = "Fee Heads",
                        icon = Icons.Outlined.Tune,
                        onClick = { showFeeHeadsDialog = true }
                    )
                    StitchSecondaryButton(
                        text = "Tally CSV",
                        icon = Icons.Outlined.Download,
                        onClick = { onShowMessage("Exported ${receipts.size} sequential receipts to Tally CSV.") }
                    )
                }
            }
        }

        // 4 Fee KPIs
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 760.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FeeKpiCard("Term II Collected", formatInr(baseCollected), "92.4% of term target", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                        FeeKpiCard("Today (Counter + Razorpay)", formatInr(todayCollected), "${12 + receipts.size} receipts issued today", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                        FeeKpiCard("Pending Term Dues", formatInr(pendingDues), "19 students due 15 Dec", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                        FeeKpiCard("RTE & Sibling Concessions", "₹2,16,000", "Audit-logged discounts", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FeeKpiCard("Term II Collected", formatInr(baseCollected), "92.4% of term target", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                            FeeKpiCard("Today (Counter + RP)", formatInr(todayCollected), "${12 + receipts.size} receipts today", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FeeKpiCard("Pending Term Dues", formatInr(pendingDues), "19 students due 15 Dec", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                            FeeKpiCard("RTE & Sibling Conc.", "₹2,16,000", "Audit-logged discounts", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Counter Collection + Live Receipt Preview
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 860.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        CounterCollectionCard(
                            students = students,
                            selectedStudent = selectedStudent,
                            paymentMode = paymentMode,
                            onSelectStudent = onSelectStudent,
                            onPaymentModeChange = { paymentMode = it },
                            onCollectClick = { s -> onCollectFee(s, paymentMode) },
                            modifier = Modifier.weight(1.35f)
                        )
                        LiveReceiptCard(
                            receipt = latestReceipt,
                            onPrintReceipt = { r ->
                                PdfExportHelper.printDocument(
                                    context = context,
                                    jobName = "Receipt_${r.receiptNumber}",
                                    lines = listOf(
                                        "Shri Jamnadas Adukia Balika Vidyalay" to true,
                                        "Official Fee Receipt · ${r.receiptNumber}" to false,
                                        "---" to false,
                                        "Student: ${r.standardLabel}" to false,
                                        "GR Number: ${r.studentGrNumber}" to false,
                                        "Academic Year: ${r.academicYear}" to false,
                                        "Payment Mode: ${r.paymentMode}" to false,
                                        "Tuition Fee: ₹${r.tuitionAmount}" to false,
                                        "Science Lab & Computer: ₹${r.labAmount}" to false,
                                        "Library & Sports: ₹${r.libraryAmount}" to false,
                                        "Sibling Concession: -₹${r.concessionAmount}" to false,
                                        "---" to false,
                                        "Total Paid: ₹${r.netPaid}.00" to true,
                                        "Audit ID: ${r.auditId} · Date: ${r.paidDate}" to false
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        CounterCollectionCard(
                            students = students,
                            selectedStudent = selectedStudent,
                            paymentMode = paymentMode,
                            onSelectStudent = onSelectStudent,
                            onPaymentModeChange = { paymentMode = it },
                            onCollectClick = { s -> onCollectFee(s, paymentMode) }
                        )
                        LiveReceiptCard(
                            receipt = latestReceipt,
                            onPrintReceipt = { r ->
                                PdfExportHelper.printDocument(
                                    context = context,
                                    jobName = "Receipt_${r.receiptNumber}",
                                    lines = listOf(
                                        "Shri Jamnadas Adukia Balika Vidyalay" to true,
                                        "Official Fee Receipt · ${r.receiptNumber}" to false,
                                        "---" to false,
                                        "Student: ${r.standardLabel}" to false,
                                        "GR Number: ${r.studentGrNumber}" to false,
                                        "Academic Year: ${r.academicYear}" to false,
                                        "Payment Mode: ${r.paymentMode}" to false,
                                        "Total Paid: ₹${r.netPaid}.00" to true,
                                        "Audit ID: ${r.auditId} · Date: ${r.paidDate}" to false
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    if (showFeeHeadsDialog) {
        AlertDialog(
            onDismissRequest = { showFeeHeadsDialog = false },
            title = { Text("AY 2026–27 Term II Fee Heads", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• Tuition Fee (Oct 2026 – Mar 2027): ₹5,800", style = MaterialTheme.typography.bodyMedium)
                    Text("• Science Lab & Computer Fee: ₹1,200", style = MaterialTheme.typography.bodyMedium)
                    Text("• Library & Sports Activity: ₹450", style = MaterialTheme.typography.bodyMedium)
                    Text("• Sibling Concession: -₹1,000 (10%)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                    Text("• RTE 25% Quota: 100% Exemption", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                }
            },
            confirmButton = {
                TextButton(onClick = { showFeeHeadsDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun FeeKpiCard(
    label: String,
    value: String,
    subtitle: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    StitchCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = valueColor
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CounterCollectionCard(
    students: List<StudentEntity>,
    selectedStudent: StudentEntity?,
    paymentMode: String,
    onSelectStudent: (String) -> Unit,
    onPaymentModeChange: (String) -> Unit,
    onCollectClick: (StudentEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalExtendedColors.current
    if (selectedStudent == null) return

    val concession = if (selectedStudent.concessionNote.contains("10%")) 1000 else 0
    val netPayable = if (selectedStudent.term2FeeDue > 0) selectedStudent.term2FeeDue else (7450 - concession)

    StitchCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (students.isNotEmpty()) {
                val options = students.map { "${it.grNumber} · ${it.fullName}" }
                StitchDropdownField(
                    label = "Select Student Ledger",
                    selectedValue = "${selectedStudent.grNumber} · ${selectedStudent.fullName}",
                    options = options,
                    onOptionSelected = { chosen ->
                        val idx = options.indexOf(chosen)
                        if (idx in students.indices) onSelectStudent(students[idx].grNumber)
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${selectedStudent.grNumber} · ${selectedStudent.standard} (Roll ${selectedStudent.rollNumber.toString().padStart(2, '0')})",
                        style = MonoSmallTextStyle,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = selectedStudent.fullName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                StitchBadge(
                    text = selectedStudent.concessionNote,
                    variant = BadgeVariant.WARNING
                )
            }

            HorizontalDivider(color = ext.surfaceContainerHigh)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ext.surfaceContainerLow)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Fee Head (Term II · 2026–27)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Amount", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                FeeRow("Tuition Fee (Oct 2026 – Mar 2027)", "₹5,800")
                HorizontalDivider(color = ext.surfaceContainerHigh)
                FeeRow("Science Lab & Computer Fee", "₹1,200")
                HorizontalDivider(color = ext.surfaceContainerHigh)
                FeeRow("Library & Sports Activity", "₹450")
                if (concession > 0) {
                    HorizontalDivider(color = ext.surfaceContainerHigh)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ext.surfaceContainerLow)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Sibling Concession (Logged in audit_logs)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.weight(1f))
                        Text("-₹$concession", style = MonoTextStyle, color = MaterialTheme.colorScheme.secondary)
                    }
                }
                HorizontalDivider(color = ext.surfaceContainerHigh)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ext.surfaceContainer)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Net Payable", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text("₹${formatNumber(netPayable)}", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                }
            }

            StitchDropdownField(
                label = "Payment Mode",
                selectedValue = paymentMode,
                options = listOf(
                    "Counter UPI (QR Verified)",
                    "Cash",
                    "Cheque (Mumbai Clearing)",
                    "Send Razorpay Payment Link"
                ),
                onOptionSelected = onPaymentModeChange
            )

            StitchPrimaryButton(
                text = "Collect ₹${formatNumber(netPayable)}",
                icon = Icons.Outlined.ReceiptLong,
                onClick = { onCollectClick(selectedStudent) },
                modifier = Modifier.fillMaxWidth(),
                tag = "collect_fee_button"
            )
        }
    }
}

@Composable
private fun FeeRow(title: String, amount: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Text(amount, style = MonoTextStyle, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun LiveReceiptCard(
    receipt: FeeReceiptEntity?,
    onPrintReceipt: (FeeReceiptEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalExtendedColors.current
    if (receipt == null) return

    StitchCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SchoolCrestImage(size = 36.dp)
                    Column {
                        Text(
                            text = "Official Fee Receipt",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Receipt No: ${receipt.receiptNumber}",
                            style = MonoSmallTextStyle,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Surface(
                    shape = androidx.compose.foundation.shape.CircleShape,
                    color = ext.surfaceContainerLowest,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    IconButton(onClick = { onPrintReceipt(receipt) }) {
                        Icon(
                            imageVector = Icons.Outlined.Print,
                            contentDescription = "Download PDF Receipt",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            HorizontalDivider(color = ext.surfaceContainerHigh)

            Surface(
                color = ext.surfaceContainerLow,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReceiptLine("Student", receipt.standardLabel)
                    ReceiptLine("GR Number", receipt.studentGrNumber, isMono = true)
                    ReceiptLine("Academic Year", receipt.academicYear, isMono = true)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Paid", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("₹${formatNumber(receipt.netPaid)}.00", style = MonoTextStyle, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Generated via Android PdfDocument",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Audit ID ${receipt.auditId}",
                    style = MonoSmallTextStyle,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun ReceiptLine(label: String, value: String, isMono: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            style = if (isMono) MonoSmallTextStyle else MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun formatNumber(amount: Int): String {
    val s = amount.toString()
    return if (s.length <= 3) s else {
        val last3 = s.takeLast(3)
        val rest = s.dropLast(3)
        val grouped = rest.reversed().chunked(2).joinToString(",").reversed()
        "$grouped,$last3"
    }
}

private fun formatInr(amount: Int): String = "₹${formatNumber(amount)}"
