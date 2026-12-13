package com.pinned.app

import android.text.format.DateFormat
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
internal fun BoardHeader(onSearch: () -> Unit, onAppearance: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        PinnedLogo(Modifier.size(36.dp))
        Spacer(Modifier.size(8.dp))
        Text("Pinned", Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium)
        IconButton(onClick = onSearch) { Icon(Icons.Rounded.Search, "Search pins") }
        IconButton(onClick = onAppearance) {
            Icon(painterResource(R.drawable.ic_appearance), "Appearance")
        }
    }
}

@Composable
internal fun PinSearch(query: String, onQuery: (String) -> Unit, onClose: () -> Unit) {
    val focus = remember { FocusRequester() }
    var focusedOnce by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!focusedOnce) {
            focus.requestFocus()
            focusedOnce = true
        }
    }
    TextField(
        value = query, onValueChange = onQuery, singleLine = true,
        modifier = Modifier.fillMaxWidth().focusRequester(focus),
        shape = RoundedCornerShape(20.dp),
        placeholder = { Text("Search titles and notes") },
        leadingIcon = { Icon(Icons.Rounded.Search, null) },
        trailingIcon = {
            IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, "Close search") }
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}

@Composable
internal fun DailySummary(now: Long, count: Int, completed: Int, onHistory: () -> Unit) {
    val pattern = remember { DateFormat.getBestDateTimePattern(Locale.getDefault(), "EEEEdMMM") }
    val date = DateFormat.format(pattern, now).toString()
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
            .background(stackBackground())
            .clickable(onClickLabel = "View history", onClick = onHistory)
            .padding(start = 22.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(vertical = 14.dp)) {
            Text(date, style = MaterialTheme.typography.labelMedium, color = Color(0xFFE0DDD4))
            Spacer(Modifier.height(6.dp))
            Text(
                when (count) {
                    0 -> "All clear"
                    1 -> "1 active pin"
                    else -> "$count active pins"
                },
                style = MaterialTheme.typography.headlineLarge, color = Paper,
            )
            Spacer(Modifier.height(13.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Check, null, Modifier.size(17.dp).background(Coral, CircleShape)
                    .padding(2.dp), tint = Charcoal)
                Spacer(Modifier.size(7.dp))
                Text("$completed done today", color = Coral, style = MaterialTheme.typography.labelLarge)
            }
        }
        Image(
            painterResource(R.drawable.ic_notes), contentDescription = null,
            modifier = Modifier.fillMaxWidth(0.37f).heightIn(max = 155.dp).aspectRatio(1f),
        )
    }
}

@Composable
private fun stackBackground() = Brush.linearGradient(
    listOf(colorResource(R.color.stack_background_start), colorResource(R.color.stack_background_end))
)

@Composable
internal fun PinnedLogo(modifier: Modifier) {
    Image(
        painterResource(R.drawable.ic_notes), contentDescription = null,
        modifier = modifier.background(stackBackground(), CircleShape),
    )
}

@Composable
internal fun BoardTabs(timed: Boolean, count: Int, onTimed: (Boolean) -> Unit, onHistory: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(false, true).forEach { reminders ->
                val active = timed == reminders
                val ink = if (active) colors.onSurface else colors.onSurfaceVariant
                Box(Modifier.heightIn(min = 48.dp).clip(CircleShape).selectable(
                    selected = active, role = Role.Tab, onClick = { onTimed(reminders) }
                ), contentAlignment = Alignment.Center) {
                    Row(Modifier.background(if (active) colors.surfaceContainerHighest else Color.Transparent,
                        CircleShape).padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(if (reminders) "Timed" else "All pins", color = ink,
                            style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        if (reminders) {
                            Spacer(Modifier.size(6.dp))
                            Text(count.toString(), color = if (count == 0) ink else colors.primary,
                                fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        TextButton(onClick = onHistory) {
            Icon(painterResource(R.drawable.ic_history), null, Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text("History")
        }
    }
}
