package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.NoticeEntity
import com.example.ui.components.BadgeVariant
import com.example.ui.components.StitchBadge
import com.example.ui.components.StitchCard
import com.example.ui.components.StitchDropdownField
import com.example.ui.theme.MonoSmallTextStyle

@Composable
fun NoticePublisherScreen(
    notices: List<NoticeEntity>,
    onPublishNotice: (String, String, String, Boolean, Boolean, Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("PTA Circular") }
    var showWebsite by remember { mutableStateOf(true) }
    var showParent by remember { mutableStateOf(true) }
    var showTeacher by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Notice & Circular Publisher",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Broadcast official circulars across the Public Website, Parent App, and Teacher Portal.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            StitchCard(modifier = Modifier.fillMaxWidth()) {
                StitchDropdownField(
                    label = "Circular Category",
                    selectedValue = category,
                    options = listOf("Admissions", "Examinations", "PTA Circular", "General"),
                    onOptionSelected = { category = it }
                )
            }
        }

        item {
            PublishCircularCard(
                title = title,
                onTitleChange = { title = it },
                message = message,
                onMessageChange = { message = it },
                showWebsite = showWebsite,
                onShowWebsiteChange = { showWebsite = it },
                showParent = showParent,
                onShowParentChange = { showParent = it },
                showTeacher = showTeacher,
                onShowTeacherChange = { showTeacher = it },
                onPublish = {
                    onPublishNotice(title, message, category, showWebsite, showParent, showTeacher)
                    title = ""
                    message = ""
                }
            )
        }

        item {
            Text(
                text = "Published Circulars (${notices.size})",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        items(notices, key = { it.id }) { notice ->
            StitchCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    val targets = buildList {
                        if (notice.showOnPublicWebsite) add("Website")
                        if (notice.showOnParentApp) add("Parent App")
                        if (notice.showOnTeacherPortal) add("Teachers")
                    }.joinToString(" · ")
                    Text(
                        text = "Visible on: $targets",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}
