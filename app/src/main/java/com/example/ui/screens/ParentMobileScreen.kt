package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.FeeReceiptEntity
import com.example.data.HomeworkEntity
import com.example.data.NoticeEntity
import com.example.data.StudentEntity
import com.example.ui.components.BadgeVariant
import com.example.ui.components.SchoolCrestImage
import com.example.ui.components.StitchBadge
import com.example.ui.components.StitchCard
import com.example.ui.components.StitchDropdownField
import com.example.ui.components.StitchPrimaryButton
import com.example.ui.components.StitchSecondaryButton
import com.example.ui.navigation.AppRoutes
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MonoSmallTextStyle
import java.util.Locale

@Composable
fun ParentMobileScreen(
    students: List<StudentEntity>,
    selectedSiblingGr: String,
    homework: List<HomeworkEntity>,
    receipts: List<FeeReceiptEntity>,
    notices: List<NoticeEntity>,
    statusMessage: String?,
    onClearStatus: () -> Unit,
    onSelectSibling: (String) -> Unit,
    onPayViaRazorpay: (StudentEntity) -> Unit,
    onOpenReportCard: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val ext = LocalExtendedColors.current
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            snackbarHostState.showSnackbar(statusMessage)
            onClearStatus()
        }
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    // Patil family siblings as in Parent_Mobile_App.html
    val siblings = students.filter { it.parentMobile == "9820144512" }.ifEmpty { students.take(2) }
    val activeChild = siblings.find { it.grNumber == selectedSiblingGr } ?: siblings.firstOrNull()
    val childHomework = if (activeChild != null) {
        homework.filter { it.standard == activeChild.standard }.ifEmpty { homework }
    } else homework
    val parentNotices = notices.filter { it.showOnParentApp }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(
                color = ext.surfaceContainerLowest,
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SchoolCrestImage(size = 38.dp)
                            Column {
                                Text(
                                    text = "Adukia Vidyalay",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "AY 2026-2027",
                                    style = MonoSmallTextStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StitchBadge(text = "OTP Verified", variant = BadgeVariant.SUCCESS)
                            IconButton(
                                onClick = { onNavigate(AppRoutes.LOGIN) },
                                modifier = Modifier.testTag("parent_switch_role_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.SwapHoriz,
                                    contentDescription = "Switch Portal",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (siblings.isNotEmpty()) {
                        val siblingOptions = siblings.map { s ->
                            "${s.fullName.substringBeforeLast(" ")} ${s.fullName.substringAfterLast(" ")} · ${s.standard} (Roll ${s.rollNumber.toString().padStart(2, '0')})"
                        }
                        val activeLabel = activeChild?.let { s ->
                            "${s.fullName.substringBeforeLast(" ")} ${s.fullName.substringAfterLast(" ")} · ${s.standard} (Roll ${s.rollNumber.toString().padStart(2, '0')})"
                        } ?: siblingOptions.first()

                        StitchDropdownField(
                            label = "Active Child (Sibling Switcher)",
                            selectedValue = activeLabel,
                            options = siblingOptions,
                            onOptionSelected = { chosen ->
                                val idx = siblingOptions.indexOf(chosen)
                                if (idx in siblings.indices) {
                                    onSelectSibling(siblings[idx].grNumber)
                                }
                            }
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = ext.surfaceContainerLowest,
                tonalElevation = 0.dp,
                modifier = Modifier.navigationBarsPadding()
            ) {
                val items = listOf(
                    Triple("Home", Icons.Outlined.Home, 0),
                    Triple("Homework", Icons.AutoMirrored.Outlined.MenuBook, 1),
                    Triple("Fees", Icons.Outlined.Payments, 2),
                    Triple("Notices", Icons.Outlined.Campaign, 3)
                )
                items.forEach { (label, icon, idx) ->
                    NavigationBarItem(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        icon = { Icon(imageVector = icon, contentDescription = label) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (selectedTab == 0) {
                    // Live Attendance Summary
                    if (activeChild != null) {
                        item {
                            StitchCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = if (activeChild.isPresentToday) {
                                                "Today: Marked Present (${activeChild.markedTime})"
                                            } else {
                                                "Today: Marked Absent"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (activeChild.isPresentToday) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                                        )
                                        Text(
                                            text = "${String.format(Locale.US, "%.1f", activeChild.attendancePercentage)}% Attendance",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${activeChild.attendanceDaysPresent} of ${activeChild.attendanceDaysTotal} school days · Term II",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.secondaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CheckCircle,
                                            contentDescription = "Attendance Status",
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // 1-Click Razorpay Fee Due Card
                        item {
                            FeeDueCard(
                                child = activeChild,
                                onPayClick = { onPayViaRazorpay(activeChild) },
                                onPdfClick = onOpenReportCard
                            )
                        }
                    }

                    // Daily Homework Feed
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Daily Homework",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "02 Dec 2026",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    items(childHomework) { hw ->
                        HomeworkItemCard(hw = hw)
                    }

                    // CCE Report Card Banner
                    item {
                        StitchCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = ext.surfaceContainerLow
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Term I CCE Report Card",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Overall Grade: A1 · Signed by Principal",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                StitchSecondaryButton(
                                    text = "PDF",
                                    icon = Icons.Outlined.Download,
                                    contentColor = MaterialTheme.colorScheme.primary,
                                    onClick = onOpenReportCard,
                                    tag = "open_cce_pdf_button"
                                )
                            }
                        }
                    }
                } else if (selectedTab == 1) {
                    item {
                        Text(
                            text = "All Daily Homework (${activeChild?.standard ?: "Std VIII-A"})",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    items(childHomework) { hw ->
                        HomeworkItemCard(hw = hw)
                    }
                } else if (selectedTab == 2) {
                    if (activeChild != null) {
                        item {
                            FeeDueCard(
                                child = activeChild,
                                onPayClick = { onPayViaRazorpay(activeChild) },
                                onPdfClick = onOpenReportCard
                            )
                        }
                    }
                    item {
                        Text(
                            text = "Paid Fee Receipts",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    items(receipts) { receipt ->
                        StitchCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = receipt.receiptNumber,
                                        style = MonoSmallTextStyle,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    StitchBadge(text = "Paid", variant = BadgeVariant.SUCCESS)
                                }
                                Text(
                                    text = receipt.standardLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${receipt.academicYear} · ${receipt.paymentMode}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "₹${receipt.netPaid}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Text(
                            text = "School Circulars & Notices",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    items(parentNotices) { notice ->
                        StitchCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StitchBadge(
                                        text = notice.category,
                                        variant = when (notice.category) {
                                            "Admissions" -> BadgeVariant.SUCCESS
                                            "Examinations" -> BadgeVariant.WARNING
                                            else -> BadgeVariant.NEUTRAL
                                        }
                                    )
                                    Text(
                                        text = notice.publishedDate,
                                        style = MonoSmallTextStyle,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = notice.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = notice.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeeDueCard(
    child: StudentEntity,
    onPayClick: () -> Unit,
    onPdfClick: () -> Unit
) {
    val ext = LocalExtendedColors.current
    StitchCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Term II Tuition Fee",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Due 15 Dec 2026 · ${child.concessionNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = if (child.term2FeeDue > 0) "₹${child.term2FeeDue}" else "Paid",
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (child.term2FeeDue > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                )
            }
            HorizontalDivider(color = ext.surfaceContainerHigh)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StitchPrimaryButton(
                    text = if (child.term2FeeDue > 0) "Pay via Razorpay" else "Fee Paid ✓",
                    onClick = onPayClick,
                    enabled = child.term2FeeDue > 0,
                    modifier = Modifier.weight(1f),
                    tag = "pay_razorpay_button"
                )
                StitchSecondaryButton(
                    text = "Term I PDF",
                    icon = Icons.Outlined.Download,
                    onClick = onPdfClick,
                    tag = "term1_pdf_button"
                )
            }
        }
    }
}

@Composable
private fun HomeworkItemCard(hw: HomeworkEntity) {
    StitchCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = hw.subject,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = hw.dueDateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (hw.dueDateLabel.contains("Tomorrow", ignoreCase = true)) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            Text(
                text = hw.instructions,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (hw.attachmentName != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PictureAsPdf,
                        contentDescription = "PDF Attachment",
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = hw.attachmentName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }
    }
}
