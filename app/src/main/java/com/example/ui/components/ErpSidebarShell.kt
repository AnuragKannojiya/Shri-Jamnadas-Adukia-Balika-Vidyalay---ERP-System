package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.navigation.AppRoutes
import com.example.ui.navigation.StaffRole
import com.example.ui.theme.LocalExtendedColors
import kotlinx.coroutines.launch

private data class ErpNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val erpNavItems = listOf(
    ErpNavItem(AppRoutes.ERP_ADMIN, "Admin & GR Register", Icons.Outlined.Badge),
    ErpNavItem(AppRoutes.ERP_ACCOUNTANT, "Accountant & Fees", Icons.Outlined.Payments),
    ErpNavItem(AppRoutes.ERP_TEACHER_CCE, "Attendance & CCE", Icons.Outlined.FactCheck),
    ErpNavItem(AppRoutes.ERP_NOTICES, "Notice Publisher", Icons.Outlined.Campaign),
    ErpNavItem(AppRoutes.ERP_PRINCIPAL, "Audit Logs", Icons.Outlined.History)
)

@Composable
fun ErpSidebarShell(
    currentRoute: String,
    selectedAcademicYear: String,
    staffRole: StaffRole,
    statusMessage: String?,
    onClearStatus: () -> Unit,
    onAcademicYearChange: (String) -> Unit,
    onNavigate: (String) -> Unit,
    content: @Composable () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            snackbarHostState.showSnackbar(statusMessage)
            onClearStatus()
        }
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        val isWide = maxWidth >= 840.dp

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                Surface(
                    modifier = Modifier
                        .width(248.dp)
                        .fillMaxHeight(),
                    color = LocalExtendedColors.current.surfaceContainerLowest
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        SidebarContent(
                            currentRoute = currentRoute,
                            selectedAcademicYear = selectedAcademicYear,
                            staffRole = staffRole,
                            onAcademicYearChange = onAcademicYearChange,
                            onNavigate = onNavigate,
                            modifier = Modifier
                                .weight(1f)
                                .statusBarsPadding()
                                .navigationBarsPadding()
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )
                    }
                }
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.surface,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    modifier = Modifier.weight(1f)
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .statusBarsPadding()
                    ) {
                        content()
                    }
                }
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = LocalExtendedColors.current.surfaceContainerLowest,
                        modifier = Modifier.width(280.dp)
                    ) {
                        SidebarContent(
                            currentRoute = currentRoute,
                            selectedAcademicYear = selectedAcademicYear,
                            staffRole = staffRole,
                            onAcademicYearChange = onAcademicYearChange,
                            onNavigate = { route ->
                                scope.launch { drawerState.close() }
                                onNavigate(route)
                            }
                        )
                    }
                }
            ) {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.surface,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        Surface(
                            color = LocalExtendedColors.current.surfaceContainerLowest,
                            shadowElevation = 1.dp
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .statusBarsPadding()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        IconButton(
                                            onClick = { scope.launch { drawerState.open() } },
                                            modifier = Modifier.testTag("erp_menu_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Menu,
                                                contentDescription = "Open ERP Menu"
                                            )
                                        }
                                        SchoolCrestImage(size = 34.dp)
                                        Column {
                                            Text(
                                                text = "Adukia ERP",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = staffRole.designation,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    StitchBadge(
                                        text = selectedAcademicYear.substringBefore(" "),
                                        variant = BadgeVariant.NEUTRAL
                                    )
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        content()
                    }
                }
            }
        }
    }
}

@Composable
private fun SidebarContent(
    currentRoute: String,
    selectedAcademicYear: String,
    staffRole: StaffRole,
    onAcademicYearChange: (String) -> Unit,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalExtendedColors.current
    Column(
        modifier = modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                SchoolCrestImage(size = 40.dp)
                Column {
                    Text(
                        text = "Adukia ERP",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Kandivali West",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            HorizontalDivider(color = ext.surfaceContainerHigh)

            StitchDropdownField(
                label = "Academic Year",
                selectedValue = selectedAcademicYear,
                options = listOf(
                    "2026-2027 (Active)",
                    "2025-2026 (Archived)",
                    "2024-2025 (Archived)"
                ),
                onOptionSelected = onAcademicYearChange,
                useMonoText = true
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                erpNavItems.forEach { item ->
                    val selected = currentRoute == item.route
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.surfaceVariant
                                else androidx.compose.ui.graphics.Color.Transparent
                            )
                            .clickable { onNavigate(item.route) }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("nav_${item.route}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(color = ext.surfaceContainerHigh)

            // Quick switchers to Mobile & Public screens
            Text(
                text = "PORTAL APPS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                QuickNavRow("Teacher Mobile Roll Call", Icons.Outlined.FactCheck) {
                    onNavigate(AppRoutes.TEACHER_MOBILE)
                }
                QuickNavRow("Parent Mobile App", Icons.Outlined.Smartphone) {
                    onNavigate(AppRoutes.PARENT_APP)
                }
                QuickNavRow("Public School Website", Icons.Outlined.Public) {
                    onNavigate(AppRoutes.PUBLIC_WEBSITE)
                }
                QuickNavRow("Switch Role / Login", Icons.AutoMirrored.Outlined.Logout) {
                    onNavigate(AppRoutes.LOGIN)
                }
            }
        }

        Column(modifier = Modifier.padding(top = 16.dp)) {
            HorizontalDivider(color = ext.surfaceContainerHigh)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            when (staffRole) {
                                StaffRole.ACCOUNTANT -> MaterialTheme.colorScheme.secondary
                                StaffRole.TEACHER -> MaterialTheme.colorScheme.tertiary
                                else -> MaterialTheme.colorScheme.primary
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = staffRole.initials,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Column {
                    Text(
                        text = staffRole.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = staffRole.designation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickNavRow(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
