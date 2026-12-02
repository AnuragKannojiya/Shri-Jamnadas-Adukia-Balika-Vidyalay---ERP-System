package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.NoticeEntity
import com.example.data.SchoolAssets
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
import com.example.ui.theme.MonoTextStyle
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PublicWebsiteScreen(
    notices: List<NoticeEntity>,
    onSubmitInquiry: (studentName: String, mobile: String, standard: String, medium: String, onRecorded: (String) -> Unit) -> Unit,
    onNavigate: (String) -> Unit
) {
    val ext = LocalExtendedColors.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var studentName by remember { mutableStateOf("") }
    var parentMobile by remember { mutableStateOf("") }
    var seekingStandard by remember { mutableStateOf("Std I (Primary)") }
    var medium by remember { mutableStateOf("English Medium") }
    var recordedCode by remember { mutableStateOf<String?>(null) }

    val publicNotices = notices.filter { it.showOnPublicWebsite }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 0.dp)
    ) {
        // 1. Top Institutional Strip
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Maharashtra State Board (SSC & HSC) · Est. 1959 · Kandivali West",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "UDISE: ${SchoolAssets.UDISE_CODE} · Admissions 2026–27 Open",
                        style = MonoSmallTextStyle,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        // 2. Main Site Header
        item {
            Surface(
                color = ext.surfaceContainerLowest,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            SchoolCrestImage(size = 44.dp)
                            Column {
                                Text(
                                    text = SchoolAssets.SCHOOL_NAME,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "High School & Junior College of Commerce",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.widthIn(min = 8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StitchSecondaryButton(
                                text = "ERP Login",
                                onClick = { onNavigate(AppRoutes.LOGIN) },
                                tag = "public_erp_login_button"
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }

        // 3. Hero Section
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ext.surfaceContainerLow)
                    .padding(horizontal = 16.dp, vertical = 24.dp)
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val isWide = maxWidth >= 760.dp
                    if (isWide) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HeroTextColumn(
                                modifier = Modifier.weight(1f),
                                onApplyClick = { scope.launch { listState.animateScrollToItem(6) } },
                                onNoticesClick = { scope.launch { listState.animateScrollToItem(4) } }
                            )
                            HeroImageCard(modifier = Modifier.weight(1f))
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                            HeroTextColumn(
                                onApplyClick = { scope.launch { listState.animateScrollToItem(6) } },
                                onNoticesClick = { scope.launch { listState.animateScrollToItem(4) } }
                            )
                            HeroImageCard()
                        }
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }

        // 4. Academic Divisions
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Academic Divisions",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Maharashtra State Board pathways with Continuous & Comprehensive Evaluation (CCE).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "SARAL & RTE 25% Compliant",
                            style = MonoSmallTextStyle,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val isWide = maxWidth >= 760.dp
                    if (isWide) {
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            DivisionCard(
                                icon = Icons.AutoMirrored.Outlined.MenuBook,
                                stdBadge = "Std I – IV",
                                title = "Primary Section",
                                description = "Foundational literacy in English & Marathi, joyful mathematics, and CCE formative assessments.",
                                shift = "Morning Shift · 7:30 AM – 12:30 PM",
                                modifier = Modifier.weight(1f)
                            )
                            DivisionCard(
                                icon = Icons.Outlined.Science,
                                stdBadge = "Std V – X (SSC)",
                                title = "Secondary High School",
                                description = "State Board SSC curriculum with dedicated science laboratories, computer literacy, and board mentoring.",
                                shift = "Afternoon Shift · 12:45 PM – 5:45 PM",
                                modifier = Modifier.weight(1f)
                            )
                            DivisionCard(
                                icon = Icons.Outlined.AccountBalance,
                                stdBadge = "Std XI – XII (HSC)",
                                title = "Junior College of Commerce",
                                description = "Accountancy, Economics, Secretarial Practice, and IT preparing students for university & CA tracks.",
                                shift = "Morning Shift · 7:15 AM – 12:15 PM",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            DivisionCard(
                                icon = Icons.AutoMirrored.Outlined.MenuBook,
                                stdBadge = "Std I – IV",
                                title = "Primary Section",
                                description = "Foundational literacy in English & Marathi, joyful mathematics, and CCE formative assessments.",
                                shift = "Morning Shift · 7:30 AM – 12:30 PM"
                            )
                            DivisionCard(
                                icon = Icons.Outlined.Science,
                                stdBadge = "Std V – X (SSC)",
                                title = "Secondary High School",
                                description = "State Board SSC curriculum with dedicated science laboratories, computer literacy, and board mentoring.",
                                shift = "Afternoon Shift · 12:45 PM – 5:45 PM"
                            )
                            DivisionCard(
                                icon = Icons.Outlined.AccountBalance,
                                stdBadge = "Std XI – XII (HSC)",
                                title = "Junior College of Commerce",
                                description = "Accountancy, Economics, Secretarial Practice, and IT preparing students for university & CA tracks.",
                                shift = "Morning Shift · 7:15 AM – 12:15 PM"
                            )
                        }
                    }
                }
            }
        }

        // 5. Public Notice Board & Campus Gallery
        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ext.surfaceContainerLow)
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Public Notice Board
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Public Notice Board",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Live Circulars",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    publicNotices.forEach { notice ->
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
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Campus Gallery
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Campus Gallery",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Kandivali West",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GalleryCard(
                            imageUrl = SchoolAssets.SCIENCE_LAB_URL,
                            caption = "SSC Science & Biology Laboratory",
                            modifier = Modifier.weight(1f)
                        )
                        GalleryCard(
                            imageUrl = SchoolAssets.LIBRARY_STUDY_URL,
                            caption = "Central Reference Library (12,000+ Volumes)",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }

        // 6. Admission Inquiry Form + Campus Contact
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StitchCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Online Admission Inquiry (2026–2027)",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Saves directly to our admissions desk. Our clerk office will call you within 2 working days.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        OutlinedTextField(
                            value = studentName,
                            onValueChange = { studentName = it },
                            label = { Text("Student Full Name") },
                            placeholder = { Text("e.g. Ananya Vikas Sawant") },
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("inquiry_student_name")
                        )

                        OutlinedTextField(
                            value = parentMobile,
                            onValueChange = { parentMobile = it.take(13) },
                            label = { Text("Parent Mobile (WhatsApp / OTP)") },
                            placeholder = { Text("+91 98201 44512") },
                            singleLine = true,
                            textStyle = MonoTextStyle,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("inquiry_parent_mobile")
                        )

                        StitchDropdownField(
                            label = "Seeking Standard",
                            selectedValue = seekingStandard,
                            options = listOf(
                                "Std I (Primary)",
                                "Std V (Secondary)",
                                "Std VIII (Secondary)",
                                "Std XI Commerce (Junior College)"
                            ),
                            onOptionSelected = { seekingStandard = it }
                        )

                        StitchDropdownField(
                            label = "Medium of Instruction",
                            selectedValue = medium,
                            options = listOf(
                                "English Medium",
                                "Semi-English (Marathi Medium)"
                            ),
                            onOptionSelected = { medium = it }
                        )

                        if (recordedCode != null) {
                            Text(
                                text = "Inquiry recorded ($recordedCode). Our office will contact you shortly.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        StitchPrimaryButton(
                            text = "Submit Inquiry",
                            onClick = {
                                onSubmitInquiry(studentName, parentMobile, seekingStandard, medium) { code ->
                                    recordedCode = code
                                    studentName = ""
                                    parentMobile = ""
                                }
                            },
                            enabled = studentName.isNotBlank() && parentMobile.isNotBlank(),
                            modifier = Modifier.fillMaxWidth(),
                            tag = "submit_inquiry_button"
                        )
                    }
                }

                // Kandivali West Campus Contact Card
                StitchCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Kandivali West Campus",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            color = ext.surfaceContainerLow,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.LocationOn,
                                        contentDescription = "Address",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "S.V. Road, Near Kandivali Railway Station (West), Mumbai 400067",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Call,
                                        contentDescription = "Phone",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "+91 22 2807 4192",
                                        style = MonoTextStyle,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Schedule,
                                        contentDescription = "Office Hours",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Mon–Sat · 8:30 AM – 3:30 PM",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Surface(
                            color = ext.surfaceContainer,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "2 min walk from Kandivali (W) Station",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "BEST Bus Stop: Station Road / S.V. Road",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Outlined.Directions,
                                    contentDescription = "Directions",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 7. Inverse Footer
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.inverseSurface)
                    .padding(horizontal = 16.dp, vertical = 20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SchoolCrestImage(size = 34.dp)
                        Text(
                            text = "© 2026 Shri Jamnadas Adukia Balika Vidyalay, Kandivali West. Est. 1959.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.inverseOnSurface
                        )
                    }
                    Text(
                        text = "Maharashtra State Board Index: ${SchoolAssets.BOARD_INDEX}",
                        style = MonoSmallTextStyle,
                        color = MaterialTheme.colorScheme.inverseOnSurface
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroTextColumn(
    onApplyClick: () -> Unit,
    onNoticesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        StitchBadge(
            text = "Admissions Open · AY 2026–2027",
            variant = BadgeVariant.WARNING
        )
        Text(
            text = "Educating Young Women of Purpose Since 1959",
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "A trusted Maharashtra State Board institution in Kandivali West, Mumbai—nurturing academic rigour, Marathi & English medium fluency, and commerce leadership from Primary through Junior College.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StitchPrimaryButton(
                text = "Submit Admission Inquiry",
                icon = Icons.Outlined.EditNote,
                onClick = onApplyClick
            )
            StitchSecondaryButton(
                text = "View Circulars",
                onClick = onNoticesClick
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatBlock("67+ Yrs", "Founded in 1959", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            StatBlock("98.4%", "SSC Board Pass Rate", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
            StatBlock("1,840", "Students Enrolled", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatBlock(
    value: String,
    label: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = valueColor
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun HeroImageCard(modifier: Modifier = Modifier) {
    StitchCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(0.dp)
    ) {
        AsyncImage(
            model = SchoolAssets.CAMPUS_HERO_URL,
            contentDescription = "Shri Jamnadas Adukia Balika Vidyalay campus building in Kandivali West",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(MaterialTheme.shapes.large)
        )
    }
}

@Composable
private fun DivisionCard(
    icon: ImageVector,
    stdBadge: String,
    title: String,
    description: String,
    shift: String,
    modifier: Modifier = Modifier
) {
    val ext = LocalExtendedColors.current
    StitchCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ext.surfaceContainer)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = stdBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = shift,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun GalleryCard(
    imageUrl: String,
    caption: String,
    modifier: Modifier = Modifier
) {
    StitchCard(
        modifier = modifier,
        contentPadding = PaddingValues(0.dp)
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = caption,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        )
        Text(
            text = caption,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(10.dp)
        )
    }
}
