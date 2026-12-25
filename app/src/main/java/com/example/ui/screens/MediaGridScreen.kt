package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.SavedItemEntity
import com.example.ui.components.FalconHeaderWithSearch
import com.example.ui.components.FalconMediaCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.FalconBlue
import com.example.ui.theme.FalconCyan

@Composable
fun MediaGridScreen(
    isSocialTab: Boolean,
    items: List<SavedItemEntity>,
    totalCount: Int,
    searchQuery: String,
    isProcessing: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onAddClick: () -> Unit,
    onCardClick: (SavedItemEntity) -> Unit,
    onShareClick: (SavedItemEntity) -> Unit,
    onDeleteClick: (SavedItemEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
    ) {
        FalconHeaderWithSearch(
            searchQuery = searchQuery,
            searchPlaceholder = if (isSocialTab) strings.searchSocialPlaceholder else strings.searchMediaPlaceholder,
            onSearchQueryChange = onSearchQueryChange,
            onAddClick = onAddClick,
            addButtonDesc = if (isSocialTab) strings.actionAddLink else strings.actionImportMedia,
        )

        AnimatedVisibility(
            visible = isProcessing,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(3.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            )
        }

        if (items.isEmpty()) {
            val isSearching = searchQuery.isNotBlank() && totalCount > 0
            EmptyGridState(
                icon = when {
                    isSearching -> Icons.Rounded.SearchOff
                    isSocialTab -> Icons.Rounded.Share
                    else -> Icons.Rounded.PermMedia
                },
                title = when {
                    isSearching -> strings.emptySearchTitle
                    isSocialTab -> strings.emptySocialTitle
                    else -> strings.emptyMediaTitle
                },
                description = when {
                    isSearching -> strings.emptySearchDesc
                    isSocialTab -> strings.emptySocialDesc
                    else -> strings.emptyMediaDesc
                },
                ctaLabel = if (isSearching) null else if (isSocialTab) strings.actionAddLink else strings.actionImportMedia,
                onCtaClick = onAddClick,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
            )
        } else {
            // TWO-COLUMN REELS-STYLE GRID
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(if (isSocialTab) "social_grid" else "media_grid"),
            ) {
                items(
                    items = items,
                    key = { it.id },
                ) { item ->
                    FalconMediaCard(
                        item = item,
                        onCardClick = { onCardClick(item) },
                        onShareClick = { onShareClick(item) },
                        onDeleteClick = { onDeleteClick(item) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyGridState(
    icon: ImageVector,
    title: String,
    description: String,
    ctaLabel: String?,
    onCtaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            modifier = Modifier.size(92.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
                    .background(
                        Brush.linearGradient(listOf(FalconBlue, FalconCyan)),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 320.dp),
        )

        if (ctaLabel != null) {
            Spacer(modifier = Modifier.height(22.dp))
            Button(
                onClick = onCtaClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
                modifier = Modifier.testTag("empty_state_cta_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = ctaLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
