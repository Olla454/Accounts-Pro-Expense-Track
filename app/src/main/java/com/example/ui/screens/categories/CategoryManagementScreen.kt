package com.example.ui.screens.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.MyApplication
import com.example.domain.model.Category
import com.example.domain.model.CategoryType
import com.example.presentation.categories.CategoryUiState
import com.example.presentation.categories.CategoryViewModel
import com.example.presentation.categories.CategoryViewModelFactory
import com.example.ui.theme.FintechTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryManagementScreen(
    onNavigateBack: () -> Unit,
    onNavigateToCreateCategory: () -> Unit,
    onNavigateToEditCategory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appContainer = (context.applicationContext as MyApplication).container
    
    val viewModel: CategoryViewModel = viewModel(
        factory = CategoryViewModelFactory(appContainer.categoryRepository)
    )

    val uiState by viewModel.uiState.collectAsState()
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Category Management",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("category_management_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            if (selectedTabIndex < 2) {
                FloatingActionButton(
                    onClick = onNavigateToCreateCategory,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("create_category_fab")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Category")
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("Expenses") },
                    modifier = Modifier.testTag("category_tab_expense")
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("Incomes") },
                    modifier = Modifier.testTag("category_tab_income")
                )
                Tab(
                    selected = selectedTabIndex == 2,
                    onClick = { selectedTabIndex = 2 },
                    text = { Text("Archived") },
                    modifier = Modifier.testTag("category_tab_archived")
                )
            }

            when (val state = uiState) {
                is CategoryUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is CategoryUiState.Success -> {
                    val categoriesToShow = when (selectedTabIndex) {
                        0 -> state.expenseCategories
                        1 -> state.incomeCategories
                        else -> state.archivedCategories
                    }

                    if (categoriesToShow.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(FintechTheme.spacing.xl),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (selectedTabIndex) {
                                    0 -> "No expense categories. Click + to add one."
                                    1 -> "No income categories. Click + to add one."
                                    else -> "No archived categories."
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                color = FintechTheme.colors.textSecondary
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(FintechTheme.spacing.md)
                        ) {
                            items(categoriesToShow) { category ->
                                CategoryItemCard(
                                    category = category,
                                    isArchivedTab = selectedTabIndex == 2,
                                    onEditClick = { onNavigateToEditCategory(category.id) },
                                    onArchiveClick = { viewModel.archiveCategory(category.id) },
                                    onRestoreClick = { viewModel.restoreCategory(category) }
                                )
                            }
                        }
                    }
                }
                is CategoryUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = state.message, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryItemCard(
    category: Category,
    isArchivedTab: Boolean,
    onEditClick: () -> Unit,
    onArchiveClick: () -> Unit,
    onRestoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = try {
        Color(android.graphics.Color.parseColor(category.colorHex))
    } catch (e: Exception) {
        MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag("category_card_${category.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(FintechTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Category,
                    contentDescription = category.name,
                    tint = color
                )
            }
            Spacer(modifier = Modifier.width(FintechTheme.spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = category.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (category.isDefault) {
                        Spacer(modifier = Modifier.width(FintechTheme.spacing.xxs))
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Default System Category",
                            tint = FintechTheme.colors.textMuted,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
                Text(
                    text = if (isArchivedTab) "${category.type.name} (Archived)" else category.type.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = FintechTheme.colors.textSecondary
                )
            }
            Spacer(modifier = Modifier.width(FintechTheme.spacing.sm))
            
            if (!category.isDefault) {
                if (!isArchivedTab) {
                    Row {
                        IconButton(
                            onClick = onEditClick,
                            modifier = Modifier.testTag("category_edit_button_${category.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Category",
                                tint = FintechTheme.colors.textMuted
                            )
                        }
                        IconButton(
                            onClick = onArchiveClick,
                            modifier = Modifier.testTag("category_archive_button_${category.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Archive,
                                contentDescription = "Archive Category",
                                tint = FintechTheme.colors.textMuted
                            )
                        }
                    }
                } else {
                    IconButton(
                        onClick = onRestoreClick,
                        modifier = Modifier.testTag("category_restore_button_${category.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Restore,
                            contentDescription = "Restore Category",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            } else {
                Text(
                    text = "System",
                    style = MaterialTheme.typography.labelSmall,
                    color = FintechTheme.colors.textMuted,
                    modifier = Modifier.padding(end = FintechTheme.spacing.xs)
                )
            }
        }
    }
}
