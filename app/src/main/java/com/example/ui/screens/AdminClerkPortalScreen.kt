package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SyncProblem
import androidx.compose.material.icons.outlined.Upgrade
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AdmissionInquiryEntity
import com.example.data.StudentEntity
import com.example.ui.components.BadgeVariant
import com.example.ui.components.StitchBadge
import com.example.ui.components.StitchCard
import com.example.ui.components.StitchDropdownField
import com.example.ui.components.StitchPrimaryButton
import com.example.ui.components.StitchSecondaryButton
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MonoSmallTextStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminClerkPortalScreen(
    students: List<StudentEntity>,
    inquiries: List<AdmissionInquiryEntity>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onAdmitStudent: (String, String, String, String, String, String) -> Unit,
    onPublishNotice: (String, String, String, Boolean, Boolean, Boolean) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val ext = LocalExtendedColors.current
    var showAdmitDialog by remember { mutableStateOf(false) }

    var circularTitle by remember { mutableStateOf("") }
    var circularMessage by remember { mutableStateOf("") }
    var showWebsite by remember { mutableStateOf(true) }
    var showParent by remember { mutableStateOf(true) }
    var showTeacher by remember { mutableStateOf(false) }

    val totalEnrolled = 1834 + students.size
    val pendingSaral = 13 + students.count { it.statusBadge == "SARAL Due" }
    val inquiryCount = 38 + inquiries.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header + Action Buttons
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Admin & Clerk Portal",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "GR Register, SARAL ID compliance, class allocation, and circular publishing for AY 2026–2027.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StitchSecondaryButton(
                        text = "Bulk CSV Import",
                        icon = Icons.Outlined.UploadFile,
                        onClick = { onShowMessage("CSV template validated. Ready for batch student import.") }
                    )
                    StitchSecondaryButton(
                        text = "Promote Class 2026→27",
                        icon = Icons.Outlined.Upgrade,
                        onClick = { onShowMessage("Class promotion queued for Std I–XI annual rollover.") }
                    )
                    StitchPrimaryButton(
                        text = "Admit New Student",
                        icon = Icons.Outlined.PersonAdd,
                        onClick = { showAdmitDialog = true },
                        tag = "admit_student_button"
                    )
                }
            }
        }

        // 4 KPI Cards
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 760.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AdminKpiCard(
                            label = "Total Enrolled (2026–27)",
                            value = totalEnrolled.toString(),
                            subtitle = "+124 new admissions this term",
                            subtitleColor = MaterialTheme.colorScheme.secondary,
                            icon = Icons.Outlined.Groups,
                            iconTint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        AdminKpiCard(
                            label = "Pending SARAL Sync",
                            value = pendingSaral.toString(),
                            subtitle = "Awaiting 19-digit ID verification",
                            subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            icon = Icons.Outlined.SyncProblem,
                            iconTint = ext.warning,
                            modifier = Modifier.weight(1f)
                        )
                        AdminKpiCard(
                            label = "Admission Inquiries",
                            value = inquiryCount.toString(),
                            subtitle = "From public website form",
                            subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            icon = Icons.Outlined.Inbox,
                            iconTint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(1f)
                        )
                        AdminKpiCard(
                            label = "LCs Issued (YTD)",
                            value = "29",
                            subtitle = "All archived in 2025–26",
                            subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            icon = Icons.Outlined.Description,
                            iconTint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AdminKpiCard(
                                label = "Total Enrolled (2026–27)",
                                value = totalEnrolled.toString(),
                                subtitle = "+124 new admissions",
                                subtitleColor = MaterialTheme.colorScheme.secondary,
                                icon = Icons.Outlined.Groups,
                                iconTint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            AdminKpiCard(
                                label = "Pending SARAL Sync",
                                value = pendingSaral.toString(),
                                subtitle = "19-digit ID pending",
                                subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                icon = Icons.Outlined.SyncProblem,
                                iconTint = ext.warning,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AdminKpiCard(
                                label = "Admission Inquiries",
                                value = inquiryCount.toString(),
                                subtitle = "Public website form",
                                subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                icon = Icons.Outlined.Inbox,
                                iconTint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.weight(1f)
                            )
                            AdminKpiCard(
                                label = "LCs Issued (YTD)",
                                value = "29",
                                subtitle = "Archived in 2025–26",
                                subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                icon = Icons.Outlined.Description,
                                iconTint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Student GR Register Table + Notice Publisher
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 900.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        GrRegisterSection(
                            students = students,
                            searchQuery = searchQuery,
                            onSearchChange = onSearchChange,
                            modifier = Modifier.weight(1.7f)
                        )
                        PublishCircularCard(
                            title = circularTitle,
                            onTitleChange = { circularTitle = it },
                            message = circularMessage,
                            onMessageChange = { circularMessage = it },
                            showWebsite = showWebsite,
                            onShowWebsiteChange = { showWebsite = it },
                            showParent = showParent,
                            onShowParentChange = { showParent = it },
                            showTeacher = showTeacher,
                            onShowTeacherChange = { showTeacher = it },
                            onPublish = {
                                onPublishNotice(
                                    circularTitle,
                                    circularMessage,
                                    "General",
                                    showWebsite,
                                    showParent,
                                    showTeacher
                                )
                                circularTitle = ""
                                circularMessage = ""
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        GrRegisterSection(
                            students = students,
                            searchQuery = searchQuery,
                            onSearchChange = onSearchChange
                        )
                        PublishCircularCard(
                            title = circularTitle,
                            onTitleChange = { circularTitle = it },
                            message = circularMessage,
                            onMessageChange = { circularMessage = it },
                            showWebsite = showWebsite,
                            onShowWebsiteChange = { showWebsite = it },
                            showParent = showParent,
                            onShowParentChange = { showParent = it },
                            showTeacher = showTeacher,
                            onShowTeacherChange = { showTeacher = it },
                            onPublish = {
                                onPublishNotice(
                                    circularTitle,
                                    circularMessage,
                                    "General",
                                    showWebsite,
                                    showParent,
                                    showTeacher
                                )
                                circularTitle = ""
                                circularMessage = ""
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAdmitDialog) {
        AdmitStudentDialog(
            onDismiss = { showAdmitDialog = false },
            onConfirm = { name, mother, std, saral, mobile, status ->
                onAdmitStudent(name, mother, std, saral, mobile, status)
                showAdmitDialog = false
            }
        )
    }
}

@Composable
private fun AdminKpiCard(
    label: String,
    value: String,
    subtitle: String,
    subtitleColor: Color,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    StitchCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = subtitleColor
            )
        }
    }
}

@Composable
private fun GrRegisterSection(
    students: List<StudentEntity>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalExtendedColors.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "General Register (GR) & Class Allocation",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search") },
            placeholder = { Text("Search GR No., SARAL ID, or name...") },
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_gr_search")
        )

        StitchCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(0.dp)
        ) {
            Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                Row(
                    modifier = Modifier
                        .background(ext.surfaceContainerLow)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("GR No.", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(110.dp))
                    Text("Student", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(175.dp))
                    Text("SARAL ID", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(170.dp))
                    Text("Class", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(115.dp))
                    Text("Status", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(110.dp))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                students.forEachIndexed { index, student ->
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(student.grNumber, style = MonoSmallTextStyle, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.width(110.dp))
                        Text(student.fullName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.width(175.dp))
                        Text(student.saralId, style = MonoSmallTextStyle, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(170.dp))
                        Text("${student.standard} · #${student.rollNumber.toString().padStart(2, '0')}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.width(115.dp))
                        Box(modifier = Modifier.width(110.dp)) {
                            StitchBadge(
                                text = student.statusBadge,
                                variant = when (student.statusBadge) {
                                    "Verified" -> BadgeVariant.SUCCESS
                                    "SARAL Due" -> BadgeVariant.ERROR
                                    else -> BadgeVariant.WARNING
                                }
                            )
                        }
                    }
                    if (index < students.lastIndex) {
                        HorizontalDivider(color = ext.surfaceContainerHigh)
                    }
                }
            }
        }
    }
}

@Composable
fun PublishCircularCard(
    title: String,
    onTitleChange: (String) -> Unit,
    message: String,
    onMessageChange: (String) -> Unit,
    showWebsite: Boolean,
    onShowWebsiteChange: (Boolean) -> Unit,
    showParent: Boolean,
    onShowParentChange: (Boolean) -> Unit,
    showTeacher: Boolean,
    onShowTeacherChange: (Boolean) -> Unit,
    onPublish: () -> Unit,
    modifier: Modifier = Modifier
) {
    StitchCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Publish Notice / Circular",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    imageVector = Icons.Outlined.Campaign,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            OutlinedTextField(
                value = title,
                onValueChange = onTitleChange,
                label = { Text("Circular Title") },
                placeholder = { Text("e.g. Winter Uniform Mandatory from 10 Dec") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("circular_title_input")
            )

            OutlinedTextField(
                value = message,
                onValueChange = onMessageChange,
                label = { Text("Message") },
                placeholder = { Text("Write circular details for parents, teachers, or public website...") },
                minLines = 3,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("circular_message_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Target Audience Visibility",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                AudienceCheckbox("Public Website Notice Board", showWebsite, onShowWebsiteChange)
                AudienceCheckbox("Parent Mobile App (Push + WhatsApp)", showParent, onShowParentChange)
                AudienceCheckbox("Teachers Portal Only", showTeacher, onShowTeacherChange)
            }

            StitchPrimaryButton(
                text = "Publish Circular",
                onClick = onPublish,
                enabled = title.isNotBlank() && message.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                tag = "publish_circular_button"
            )
        }
    }
}

@Composable
private fun AudienceCheckbox(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun AdmitStudentDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String, String) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var motherName by remember { mutableStateOf("") }
    var standard by remember { mutableStateOf("Std VIII-A") }
    var saralId by remember { mutableStateOf("") }
    var parentMobile by remember { mutableStateOf("98201") }
    var statusBadge by remember { mutableStateOf("Verified") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Admit New Student", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Student Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = motherName,
                    onValueChange = { motherName = it },
                    label = { Text("Mother's Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                StitchDropdownField(
                    label = "Class Allocation",
                    selectedValue = standard,
                    options = listOf("Std I-A", "Std V-B", "Std VI-A", "Std VIII-A", "Std X-A", "Std XI-Com"),
                    onOptionSelected = { standard = it }
                )
                OutlinedTextField(
                    value = saralId,
                    onValueChange = { saralId = it.take(19) },
                    label = { Text("19-Digit SARAL ID (Optional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = parentMobile,
                    onValueChange = { parentMobile = it.take(10) },
                    label = { Text("Parent Mobile") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                StitchDropdownField(
                    label = "Category / Compliance",
                    selectedValue = statusBadge,
                    options = listOf("Verified", "Sibling Link", "RTE 25%"),
                    onOptionSelected = { statusBadge = it }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(fullName, motherName, standard, saralId, parentMobile, statusBadge) },
                enabled = fullName.isNotBlank()
            ) {
                Text("Admit & Assign GR")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
