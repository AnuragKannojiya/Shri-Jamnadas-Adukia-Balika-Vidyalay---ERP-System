package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.PostAdd
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CceMarkEntity
import com.example.data.computeCceGrade
import com.example.ui.components.BadgeVariant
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
fun TeacherCcePortalScreen(
    cceMarks: List<CceMarkEntity>,
    selectedClass: String,
    selectedSubject: String,
    selectedTerm: String,
    onFilterChange: (String?, String?, String?) -> Unit,
    onSaveMarks: (List<CceMarkEntity>) -> Unit,
    onExportCceSheet: () -> Unit,
    onPostHomework: (String, String, String, String, String?) -> Unit
) {
    val gridMarks = cceMarks.filter {
        it.subject.equals("Marathi Kumarbharati", ignoreCase = true) ||
            it.subject.contains(selectedSubject.substringBefore(" "), ignoreCase = true)
    }.distinctBy { it.studentGrNumber }.ifEmpty { cceMarks.take(4) }

    val formativeInputs = remember(gridMarks) {
        mutableStateMapOf<Int, String>().apply {
            gridMarks.forEach { put(it.id, it.formativeMarks.toString()) }
        }
    }
    val summativeInputs = remember(gridMarks) {
        mutableStateMapOf<Int, String>().apply {
            gridMarks.forEach { put(it.id, it.summativeMarks.toString()) }
        }
    }

    var dueDate by remember { mutableStateOf("03 Dec 2026") }
    var instructions by remember { mutableStateOf("") }
    var attachmentAttached by remember { mutableStateOf(false) }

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
                        text = "Teacher CCE & Homework Portal",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Maharashtra State Board CCE marks entry (A1–E2) and daily homework assignments for Std VIII-A.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StitchSecondaryButton(
                        text = "Export CCE Sheet",
                        icon = Icons.Outlined.PictureAsPdf,
                        onClick = onExportCceSheet,
                        tag = "export_cce_sheet_button"
                    )
                    StitchPrimaryButton(
                        text = "Save & Audit Marks",
                        icon = Icons.Outlined.Save,
                        onClick = {
                            val updated = gridMarks.mapNotNull { row ->
                                val f = formativeInputs[row.id]?.toIntOrNull()
                                val s = summativeInputs[row.id]?.toIntOrNull()
                                if (f != null && f in 0..20 && s != null && s in 0..80) {
                                    row.copy(formativeMarks = f, summativeMarks = s)
                                } else null
                            }
                            if (updated.isNotEmpty()) onSaveMarks(updated)
                        },
                        tag = "save_cce_marks_button"
                    )
                }
            }
        }

        // Filters Bar
        item {
            StitchCard(modifier = Modifier.fillMaxWidth()) {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val isWide = maxWidth >= 700.dp
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StitchDropdownField(
                                label = "Class & Division",
                                selectedValue = selectedClass,
                                options = listOf(
                                    "Std VIII — Division A (40 Students)",
                                    "Std VIII — Division B (38 Students)",
                                    "Std IX — Division A (42 Students)"
                                ),
                                onOptionSelected = { onFilterChange(it, null, null) },
                                modifier = Modifier.weight(1f)
                            )
                            StitchDropdownField(
                                label = "Subject",
                                selectedValue = selectedSubject,
                                options = listOf(
                                    "Marathi Kumarbharati",
                                    "Mathematics (Algebra & Geometry)",
                                    "General Science"
                                ),
                                onOptionSelected = { onFilterChange(null, it, null) },
                                modifier = Modifier.weight(1f)
                            )
                            StitchDropdownField(
                                label = "Examination Term",
                                selectedValue = selectedTerm,
                                options = listOf(
                                    "Term I — First Semester (100 Marks)",
                                    "Term II — Annual Exam (100 Marks)"
                                ),
                                onOptionSelected = { onFilterChange(null, null, it) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            StitchDropdownField(
                                label = "Class & Division",
                                selectedValue = selectedClass,
                                options = listOf(
                                    "Std VIII — Division A (40 Students)",
                                    "Std VIII — Division B (38 Students)",
                                    "Std IX — Division A (42 Students)"
                                ),
                                onOptionSelected = { onFilterChange(it, null, null) }
                            )
                            StitchDropdownField(
                                label = "Subject",
                                selectedValue = selectedSubject,
                                options = listOf(
                                    "Marathi Kumarbharati",
                                    "Mathematics (Algebra & Geometry)",
                                    "General Science"
                                ),
                                onOptionSelected = { onFilterChange(null, it, null) }
                            )
                            StitchDropdownField(
                                label = "Examination Term",
                                selectedValue = selectedTerm,
                                options = listOf(
                                    "Term I — First Semester (100 Marks)",
                                    "Term II — Annual Exam (100 Marks)"
                                ),
                                onOptionSelected = { onFilterChange(null, null, it) }
                            )
                        }
                    }
                }
            }
        }

        // Split: CCE Marks Grid + Homework Uploader
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 900.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        CceMarksGridSection(
                            gridMarks = gridMarks,
                            formativeInputs = formativeInputs,
                            summativeInputs = summativeInputs,
                            modifier = Modifier.weight(1.7f)
                        )
                        HomeworkUploaderCard(
                            dueDate = dueDate,
                            onDueDateChange = { dueDate = it },
                            instructions = instructions,
                            onInstructionsChange = { instructions = it },
                            attachmentAttached = attachmentAttached,
                            onToggleAttachment = { attachmentAttached = !attachmentAttached },
                            onPostHomework = {
                                onPostHomework(
                                    "Std VIII-A",
                                    selectedSubject,
                                    instructions,
                                    dueDate,
                                    if (attachmentAttached) "Worksheet_VIII_A.pdf" else null
                                )
                                instructions = ""
                                attachmentAttached = false
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        CceMarksGridSection(
                            gridMarks = gridMarks,
                            formativeInputs = formativeInputs,
                            summativeInputs = summativeInputs
                        )
                        HomeworkUploaderCard(
                            dueDate = dueDate,
                            onDueDateChange = { dueDate = it },
                            instructions = instructions,
                            onInstructionsChange = { instructions = it },
                            attachmentAttached = attachmentAttached,
                            onToggleAttachment = { attachmentAttached = !attachmentAttached },
                            onPostHomework = {
                                onPostHomework(
                                    "Std VIII-A",
                                    selectedSubject,
                                    instructions,
                                    dueDate,
                                    if (attachmentAttached) "Worksheet_VIII_A.pdf" else null
                                )
                                instructions = ""
                                attachmentAttached = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CceMarksGridSection(
    gridMarks: List<CceMarkEntity>,
    formativeInputs: MutableMap<Int, String>,
    summativeInputs: MutableMap<Int, String>,
    modifier: Modifier = Modifier
) {
    val ext = LocalExtendedColors.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "CCE Marks & Grade Entry Grid",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Auto-graded A1–E2 · Audit Logged",
                style = MonoSmallTextStyle,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        StitchCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(0.dp)
        ) {
            Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                Row(
                    modifier = Modifier
                        .background(ext.surfaceContainerLow)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("Roll", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(44.dp))
                    Text("Student", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(165.dp))
                    Text("Formative (/20)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(105.dp))
                    Text("Summative (/80)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(105.dp))
                    Text("Total", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(56.dp))
                    Text("CCE Grade", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(86.dp))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                gridMarks.forEachIndexed { index, row ->
                    val fStr = formativeInputs[row.id] ?: row.formativeMarks.toString()
                    val sStr = summativeInputs[row.id] ?: row.summativeMarks.toString()
                    val fVal = fStr.toIntOrNull()
                    val sVal = sStr.toIntOrNull()
                    val fInvalid = fVal == null || fVal !in 0..20
                    val sInvalid = sVal == null || sVal !in 0..80
                    val total = if (!fInvalid && !sInvalid) fVal!! + sVal!! else null
                    val grade = total?.let { computeCceGrade(it) }

                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(row.rollNumber.toString().padStart(2, '0'), style = MonoSmallTextStyle, modifier = Modifier.width(44.dp))
                        Text(row.studentName, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(165.dp))
                        OutlinedTextField(
                            value = fStr,
                            onValueChange = { formativeInputs[row.id] = it.filter { ch -> ch.isDigit() }.take(2) },
                            isError = fInvalid,
                            singleLine = true,
                            textStyle = MonoTextStyle,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.width(105.dp)
                        )
                        OutlinedTextField(
                            value = sStr,
                            onValueChange = { summativeInputs[row.id] = it.filter { ch -> ch.isDigit() }.take(2) },
                            isError = sInvalid,
                            singleLine = true,
                            textStyle = MonoTextStyle,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.width(105.dp)
                        )
                        Text(
                            text = total?.toString() ?: "—",
                            style = MonoTextStyle,
                            color = if (total == null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.width(56.dp)
                        )
                        Box(modifier = Modifier.width(86.dp)) {
                            when {
                                fInvalid -> StitchBadge("Max 20", BadgeVariant.ERROR)
                                sInvalid -> StitchBadge("Max 80", BadgeVariant.ERROR)
                                grade != null -> StitchBadge(
                                    text = grade,
                                    variant = if (grade.startsWith("A")) BadgeVariant.SUCCESS else BadgeVariant.WARNING
                                )
                            }
                        }
                    }
                    if (index < gridMarks.lastIndex) {
                        HorizontalDivider(color = ext.surfaceContainerHigh)
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeworkUploaderCard(
    dueDate: String,
    onDueDateChange: (String) -> Unit,
    instructions: String,
    onInstructionsChange: (String) -> Unit,
    attachmentAttached: Boolean,
    onToggleAttachment: () -> Unit,
    onPostHomework: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalExtendedColors.current
    StitchCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Assign Daily Homework",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    imageVector = Icons.Outlined.PostAdd,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            OutlinedTextField(
                value = dueDate,
                onValueChange = onDueDateChange,
                label = { Text("Due Date") },
                singleLine = true,
                textStyle = MonoSmallTextStyle,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = instructions,
                onValueChange = onInstructionsChange,
                label = { Text("Instructions") },
                placeholder = { Text("Complete Q.3 & Q.4 from Lesson 7 in your homework notebook.") },
                minLines = 3,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("homework_instructions_input")
            )

            Surface(
                color = if (attachmentAttached) MaterialTheme.colorScheme.secondaryContainer else ext.surfaceContainerLow,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    1.dp,
                    if (attachmentAttached) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onToggleAttachment)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AttachFile,
                        contentDescription = "Attach Worksheet",
                        tint = if (attachmentAttached) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = if (attachmentAttached) "Attached: Worksheet_VIII_A.pdf" else "Attach Worksheet PDF or Photo",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Tap to ${if (attachmentAttached) "remove" else "attach"} · Max 10 MB",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            StitchPrimaryButton(
                text = "Post Homework to Parents",
                onClick = onPostHomework,
                enabled = instructions.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                tag = "post_homework_button"
            )
        }
    }
}
