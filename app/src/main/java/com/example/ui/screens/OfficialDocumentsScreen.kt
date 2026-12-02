package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CceMarkEntity
import com.example.data.LeavingCertificateEntity
import com.example.data.SchoolAssets
import com.example.data.StudentEntity
import com.example.data.computeCceGrade
import com.example.ui.PdfExportHelper
import com.example.ui.components.BadgeVariant
import com.example.ui.components.SchoolCrestImage
import com.example.ui.components.StitchBadge
import com.example.ui.components.StitchPrimaryButton
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MonoSmallTextStyle
import java.util.Locale

@Composable
fun TermICceReportCardScreen(
    student: StudentEntity?,
    marks: List<CceMarkEntity>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val ext = LocalExtendedColors.current
    val targetGr = student?.grNumber ?: "GR-2026-0412"
    val studentMarks = marks.filter { it.studentGrNumber == targetGr }.ifEmpty {
        marks.filter { it.studentGrNumber == "GR-2026-0412" }
    }
    val avgPct = if (studentMarks.isNotEmpty()) {
        studentMarks.sumOf { it.totalMarks }.toDouble() / studentMarks.size
    } else 91.4
    val aggregateGrade = computeCceGrade(avgPct.toInt())

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            DocumentTopBar(
                title = "Term I CCE Report Card (A4)",
                onBack = onBack,
                onPrint = {
                    val lines = buildList {
                        add(SchoolAssets.SCHOOL_NAME to true)
                        add("Maharashtra State Board · UDISE: ${SchoolAssets.UDISE_CODE} · Term I CCE Report Card" to false)
                        add("---" to false)
                        add("Student: ${student?.fullName ?: "Aarohi Rajesh Patil"}   |   GR No: $targetGr" to false)
                        add("Standard: ${student?.standard ?: "Std VIII-A"} · Roll ${student?.rollNumber ?: 14}   |   SARAL: ${student?.saralId ?: "2026271904512345678"}" to false)
                        add("---" to false)
                        studentMarks.forEach { m ->
                            add("${m.subject}: Formative ${m.formativeMarks}/20 + Summative ${m.summativeMarks}/80 = ${m.totalMarks}/100 (${m.grade})" to false)
                        }
                        add("---" to false)
                        add("Aggregate: ${String.format(Locale.US, "%.1f", avgPct)}% · Overall Grade: $aggregateGrade" to true)
                        add("Signed: Class Teacher (Priya Sawant) · Principal (Dr. Vandana Joshi)" to false)
                    }
                    PdfExportHelper.printDocument(context, "CCE_Report_Card_$targetGr", lines)
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                color = ext.surfaceContainerLowest,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Official School Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            SchoolCrestImage(size = 52.dp)
                            Column {
                                Text(
                                    text = "Maharashtra State Board · UDISE: ${SchoolAssets.UDISE_CODE}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = SchoolAssets.SCHOOL_NAME,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "S.V. Road, Kandivali (West), Mumbai 400067 · Est. 1959",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            StitchBadge("CCE Report Card", BadgeVariant.PRIMARY)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "AY 2026-2027 · Term I",
                                style = MonoSmallTextStyle,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.primary)

                    // Student Compliance Metadata
                    Surface(
                        color = ext.surfaceContainerLow,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MetaPair("Student Name", student?.fullName ?: "Aarohi Rajesh Patil")
                            MetaPair("GR Number", targetGr, isMono = true)
                            MetaPair("Standard & Roll", "${student?.standard ?: "Std VIII-A"} · Roll ${student?.rollNumber ?: 14}")
                            MetaPair("SARAL Student ID", student?.saralId ?: "2026271904512345678", isMono = true)
                        }
                    }

                    // Scholastic CCE Marks Table
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(6.dp))
                            .horizontalScroll(rememberScrollState())
                    ) {
                        Row(
                            modifier = Modifier
                                .background(ext.surfaceContainerLow)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Subject", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(170.dp))
                            Text("Formative (/20)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(96.dp), textAlign = TextAlign.End)
                            Text("Summative (/80)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(102.dp), textAlign = TextAlign.End)
                            Text("Total (/100)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(82.dp), textAlign = TextAlign.End)
                            Text("CCE Grade", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(74.dp), textAlign = TextAlign.Center)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        studentMarks.forEach { m ->
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(m.subject, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(170.dp))
                                Text(m.formativeMarks.toString(), style = MonoSmallTextStyle, modifier = Modifier.width(96.dp), textAlign = TextAlign.End)
                                Text(m.summativeMarks.toString(), style = MonoSmallTextStyle, modifier = Modifier.width(102.dp), textAlign = TextAlign.End)
                                Text(m.totalMarks.toString(), style = MonoSmallTextStyle.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.width(82.dp), textAlign = TextAlign.End)
                                Text(m.grade, style = MonoSmallTextStyle.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.secondary, modifier = Modifier.width(74.dp), textAlign = TextAlign.Center)
                            }
                            HorizontalDivider(color = ext.surfaceContainerHigh)
                        }
                        Row(
                            modifier = Modifier
                                .background(ext.surfaceContainerLow)
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Aggregate Percentage & Grade", style = MaterialTheme.typography.titleMedium, modifier = Modifier.width(170.dp))
                            Text("Attendance: ${student?.attendanceDaysPresent ?: 102} / ${student?.attendanceDaysTotal ?: 106} Days", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(210.dp), textAlign = TextAlign.End)
                            Text("${String.format(Locale.US, "%.1f", avgPct)}%", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(82.dp), textAlign = TextAlign.End)
                            Text(aggregateGrade, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.width(74.dp), textAlign = TextAlign.Center)
                        }
                    }

                    // Signatures
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SignatureLine("Class Teacher (Priya Sawant)", Modifier.weight(1f))
                        SignatureLine("Parent / Guardian", Modifier.weight(1f))
                        SignatureLine("Principal (Dr. Vandana Joshi)", Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun SchoolLeavingCertificateScreen(
    lc: LeavingCertificateEntity?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val ext = LocalExtendedColors.current
    val cert = lc ?: LeavingCertificateEntity(
        lcNumber = "LC-2026-0029",
        grNumber = "GR-2025-0198",
        saralId = "2025261904500112233",
        udiseCode = "27230401208",
        pupilName = "Deshmukh Sneha Prakash",
        motherName = "Sunita Prakash Deshmukh",
        nationalityAndBirthPlace = "Indian · Mumbai, Maharashtra",
        dobFiguresAndWords = "14/08/2010 (Fourteenth August Two Thousand Ten)",
        admissionDateAndStandard = "12 Jun 2020 · Admitted in Std V",
        progressAndConduct = "Good · Good",
        standardAndLeavingDate = "Std X (SSC) · 30 May 2026",
        reasonForLeaving = "Passed SSC Board Examination (Higher Studies)",
        isApproved = true
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            DocumentTopBar(
                title = "School Leaving Certificate (A4)",
                onBack = onBack,
                onPrint = {
                    PdfExportHelper.printDocument(
                        context = context,
                        jobName = "Leaving_Certificate_${cert.lcNumber}",
                        lines = listOf(
                            SchoolAssets.SCHOOL_NAME to true,
                            "Rule 17 & 32 of Maharashtra Secondary School Code · ${cert.lcNumber}" to false,
                            "S.V. Road, Kandivali (W), Mumbai 400067 · Index: ${SchoolAssets.BOARD_INDEX}" to false,
                            "---" to false,
                            "GR No: ${cert.grNumber}   |   SARAL ID: ${cert.saralId}   |   UDISE: ${cert.udiseCode}" to false,
                            "1. Name of the Pupil: ${cert.pupilName}" to false,
                            "2. Mother's Name: ${cert.motherName}" to false,
                            "3. Nationality & Birth Place: ${cert.nationalityAndBirthPlace}" to false,
                            "4. Date of Birth: ${cert.dobFiguresAndWords}" to false,
                            "5. Date of Admission & Standard: ${cert.admissionDateAndStandard}" to false,
                            "6. Progress & Conduct: ${cert.progressAndConduct}" to false,
                            "7. Standard & Date of Leaving: ${cert.standardAndLeavingDate}" to false,
                            "8. Reason for Leaving: ${cert.reasonForLeaving}" to false,
                            "---" to false,
                            "Certified that the above information is in accordance with the School General Register (GR)." to false,
                            "Prepared By (Head Clerk)   |   School Seal   |   Principal (Dr. Vandana Joshi)" to false
                        )
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                color = ext.surfaceContainerLowest,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Official Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            SchoolCrestImage(size = 52.dp)
                            Column {
                                Text(
                                    text = "Rule 17 & 32 of Maharashtra Secondary School Code",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = SchoolAssets.SCHOOL_NAME,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "S.V. Road, Kandivali (West), Mumbai 400067 · Index: ${SchoolAssets.BOARD_INDEX}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            StitchBadge("Leaving Certificate", BadgeVariant.PRIMARY)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "LC No: ${cert.lcNumber}",
                                style = MonoSmallTextStyle,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.primary)

                    // Compliance IDs
                    Surface(
                        color = ext.surfaceContainerLow,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetaPair("General Register (GR) No.", cert.grNumber, isMono = true)
                            MetaPair("SARAL Student ID", cert.saralId, isMono = true)
                            MetaPair("UDISE Code", cert.udiseCode, isMono = true)
                        }
                    }

                    // Official LC Fields
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(6.dp))
                    ) {
                        LcFieldRow("1. Name of the Pupil (in full)", cert.pupilName, isBold = true)
                        HorizontalDivider(color = ext.surfaceContainerHigh)
                        LcFieldRow("2. Mother's Name", cert.motherName)
                        HorizontalDivider(color = ext.surfaceContainerHigh)
                        LcFieldRow("3. Nationality & Birth Place", cert.nationalityAndBirthPlace)
                        HorizontalDivider(color = ext.surfaceContainerHigh)
                        LcFieldRow("4. Date of Birth (Figures & Words)", cert.dobFiguresAndWords, isMono = true)
                        HorizontalDivider(color = ext.surfaceContainerHigh)
                        LcFieldRow("5. Date of Admission & Standard", cert.admissionDateAndStandard)
                        HorizontalDivider(color = ext.surfaceContainerHigh)
                        LcFieldRow("6. Progress & Conduct", cert.progressAndConduct, valueColor = MaterialTheme.colorScheme.secondary, isBold = true)
                        HorizontalDivider(color = ext.surfaceContainerHigh)
                        LcFieldRow("7. Standard Studying & Date of Leaving", cert.standardAndLeavingDate)
                        HorizontalDivider(color = ext.surfaceContainerHigh)
                        LcFieldRow("8. Reason for Leaving School", cert.reasonForLeaving)
                    }

                    Text(
                        text = "Certified that the above information is in accordance with the School General Register (GR).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Signatures
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SignatureLine("Prepared By (Head Clerk)", Modifier.weight(1f))
                        SignatureLine("School Seal", Modifier.weight(1f))
                        SignatureLine("Principal (Dr. Vandana Joshi)", Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DocumentTopBar(
    title: String,
    onBack: () -> Unit,
    onPrint: () -> Unit
) {
    val ext = LocalExtendedColors.current
    Surface(
        color = ext.surfaceContainerLowest,
        shadowElevation = 1.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                StitchPrimaryButton(
                    text = "Print / PDF",
                    icon = Icons.Outlined.Print,
                    onClick = onPrint
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun MetaPair(label: String, value: String, isMono: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            style = if (isMono) MonoSmallTextStyle else MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun LcFieldRow(
    label: String,
    value: String,
    isBold: Boolean = false,
    isMono: Boolean = false,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value,
            style = if (isMono) MonoSmallTextStyle else MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (isBold) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = valueColor
        )
    }
}

@Composable
private fun SignatureLine(label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
