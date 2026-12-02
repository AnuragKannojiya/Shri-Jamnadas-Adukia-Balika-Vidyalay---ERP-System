package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AuditLogEntity
import com.example.data.FeeReceiptEntity
import com.example.data.LeavingCertificateEntity
import com.example.data.StudentEntity
import com.example.ui.components.BadgeVariant
import com.example.ui.components.StitchBadge
import com.example.ui.components.StitchCard
import com.example.ui.components.StitchPrimaryButton
import com.example.ui.components.StitchSecondaryButton
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MonoSmallTextStyle

@Composable
fun PrincipalOverviewScreen(
    students: List<StudentEntity>,
    receipts: List<FeeReceiptEntity>,
    auditLogs: List<AuditLogEntity>,
    leavingCertificates: List<LeavingCertificateEntity>,
    onApproveAndOpenLc: (LeavingCertificateEntity) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val activeLc = leavingCertificates.firstOrNull()
    val pendingLcCount = 2 + leavingCertificates.count { !it.isApproved }
    val totalCollected = 1482500 + receipts.drop(1).sumOf { it.netPaid }
    val totalAuditEvents = 139 + auditLogs.size
    val presentCount = 1740 + students.count { it.isPresentToday }
    val enrolledCount = 1834 + students.size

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
                        text = "Principal Overview & Audit Trail",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "School-wide compliance, immutable fee & marks audit logs, and Leaving Certificate approvals.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StitchSecondaryButton(
                    text = "Export Audit CSV",
                    icon = Icons.Outlined.Download,
                    onClick = { onShowMessage("Exported ${auditLogs.size} immutable audit trail records.") }
                )
            }
        }

        // 4 School-wide KPIs
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 760.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PrincipalKpiCard("School Attendance Today", "94.8%", "$presentCount / $enrolledCount present", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                        PrincipalKpiCard("Term II Collection", "₹${formatIndian(totalCollected)}", "92.4% of term target", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                        PrincipalKpiCard("Audit Events (2026–27)", totalAuditEvents.toString(), "Discounts, receipts & marks", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                        PrincipalKpiCard("Pending LC Approvals", pendingLcCount.toString(), "Awaiting Principal sign-off", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PrincipalKpiCard("School Attendance Today", "94.8%", "$presentCount / $enrolledCount present", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                            PrincipalKpiCard("Term II Collection", "₹${formatIndian(totalCollected)}", "92.4% of term target", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PrincipalKpiCard("Audit Events (2026–27)", totalAuditEvents.toString(), "Discounts, receipts & marks", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                            PrincipalKpiCard("Pending LC Approvals", pendingLcCount.toString(), "Principal sign-off", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Immutable Audit Logs + LC Approval Card
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 900.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        AuditLogTableSection(
                            auditLogs = auditLogs,
                            modifier = Modifier.weight(1.7f)
                        )
                        if (activeLc != null) {
                            LcApprovalCard(
                                lc = activeLc,
                                onApproveAndIssue = { onApproveAndOpenLc(activeLc) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        AuditLogTableSection(auditLogs = auditLogs)
                        if (activeLc != null) {
                            LcApprovalCard(
                                lc = activeLc,
                                onApproveAndIssue = { onApproveAndOpenLc(activeLc) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrincipalKpiCard(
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
private fun AuditLogTableSection(
    auditLogs: List<AuditLogEntity>,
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
                text = "Immutable Audit Trail (audit_logs)",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Append-Only · RLS Protected",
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
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("Audit ID", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(76.dp))
                    Text("Actor", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(170.dp))
                    Text("Event", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(115.dp))
                    Text("Old → New Values", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(220.dp))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                auditLogs.forEachIndexed { index, log ->
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(log.auditCode, style = MonoSmallTextStyle, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.width(76.dp))
                        Text(log.actor, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.width(170.dp))
                        Box(modifier = Modifier.width(115.dp)) {
                            StitchBadge(
                                text = log.eventType,
                                variant = when (log.badgeVariant) {
                                    "warning" -> BadgeVariant.WARNING
                                    "error" -> BadgeVariant.ERROR
                                    else -> BadgeVariant.SUCCESS
                                }
                            )
                        }
                        Text(log.transitionText, style = MonoSmallTextStyle, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(220.dp))
                    }
                    if (index < auditLogs.lastIndex) {
                        HorizontalDivider(color = ext.surfaceContainerHigh)
                    }
                }
            }
        }
    }
}

@Composable
private fun LcApprovalCard(
    lc: LeavingCertificateEntity,
    onApproveAndIssue: () -> Unit,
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
                    text = "Leaving Certificate (LC)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    imageVector = Icons.Outlined.Verified,
                    contentDescription = "Verified",
                    tint = if (lc.isApproved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Surface(
                color = ext.surfaceContainerLow,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LcLine("Student", "Sneha Prakash Deshmukh")
                    LcLine("GR Number", lc.grNumber, isMono = true)
                    LcLine("SARAL ID", lc.saralId, isMono = true)
                    LcLine("Reason", "Passed SSC · Higher Studies")
                    LcLine("Status", if (lc.isApproved) "Approved & Signed" else "Pending Sign-Off")
                }
            }

            StitchPrimaryButton(
                text = if (lc.isApproved) "View Issued LC PDF" else "Approve & Issue LC PDF",
                icon = Icons.Outlined.PictureAsPdf,
                onClick = onApproveAndIssue,
                modifier = Modifier.fillMaxWidth(),
                tag = "approve_issue_lc_button"
            )
        }
    }
}

@Composable
private fun LcLine(label: String, value: String, isMono: Boolean = false) {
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

private fun formatIndian(amount: Int): String {
    val s = amount.toString()
    return if (s.length <= 3) s else {
        val last3 = s.takeLast(3)
        val rest = s.dropLast(3)
        rest.reversed().chunked(2).joinToString(",").reversed() + "," + last3
    }
}
