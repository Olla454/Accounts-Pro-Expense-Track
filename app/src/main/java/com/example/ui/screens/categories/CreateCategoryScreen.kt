package com.example.ui.screens.categories

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.MyApplication
import com.example.domain.model.CategoryType
import com.example.presentation.categories.CategoryOperationStatus
import com.example.presentation.categories.CategoryUiState
import com.example.presentation.categories.CategoryViewModel
import com.example.presentation.categories.CategoryViewModelFactory
import com.example.ui.theme.FintechTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCategoryScreen(
    categoryId: String?,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appContainer = (context.applicationContext as MyApplication).container
    
    val viewModel: CategoryViewModel = viewModel(
        factory = CategoryViewModelFactory(appContainer.categoryRepository)
    )

    val uiState by viewModel.uiState.collectAsState()
    val operationStatus by viewModel.operationStatus.collectAsState()

    var name by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(CategoryType.EXPENSE) }
    var isEditMode by remember { mutableStateOf(false) }
    var initialized by remember { mutableStateOf(false) }

    if (categoryId != null && !initialized) {
        isEditMode = true
        when (val state = uiState) {
            is CategoryUiState.Success -> {
                val existing = (state.expenseCategories + state.incomeCategories + state.archivedCategories)
                    .find { it.id == categoryId }
                if (existing != null) {
                    name = existing.name
                    selectedType = existing.type
                    initialized = true
                }
            }
            else -> {}
        }
    }

    LaunchedEffect(operationStatus) {
        when (val status = operationStatus) {
            is CategoryOperationStatus.Success -> {
                Toast.makeText(context, if (isEditMode) "Category updated!" else "Category created!", Toast.LENGTH_SHORT).show()
                viewModel.resetOperationStatus()
                onNavigateBack()
            }
            is CategoryOperationStatus.Error -> {
                Toast.makeText(context, status.message, Toast.LENGTH_LONG).show()
                viewModel.resetOperationStatus()
            }
            else -> {}
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "Edit Category" else "Create Category",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("create_category_back_button")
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
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        if (isEditMode && !initialized) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(FintechTheme.spacing.md)
            ) {
                Text(
                    text = "CATEGORY INFORMATION",
                    style = MaterialTheme.typography.labelMedium,
                    color = FintechTheme.colors.textMuted,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = FintechTheme.spacing.sm)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Category Name") },
                    placeholder = { Text("e.g. Health, Subscriptions") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = FintechTheme.spacing.lg)
                        .testTag("category_name_input")
                )

                if (!isEditMode) {
                    Text(
                        text = "CATEGORY TYPE",
                        style = MaterialTheme.typography.labelMedium,
                        color = FintechTheme.colors.textMuted,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = FintechTheme.spacing.sm)
                    )

                    val types = listOf(
                        CategoryType.EXPENSE to "Expense Spending",
                        CategoryType.INCOME to "Income Earnings"
                    )

                    types.forEach { (type, label) ->
                        val isSelected = selectedType == type
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { selectedType = type }
                                .testTag("category_type_option_${type.name}"),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                else MaterialTheme.colorScheme.surface
                            ),
                            border = if (isSelected) {
                                androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                            } else null
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(FintechTheme.spacing.md),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = "Category Type: ${selectedType.name}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FintechTheme.colors.textSecondary,
                        modifier = Modifier.padding(bottom = FintechTheme.spacing.lg)
                    )
                }

                Spacer(modifier = Modifier.height(FintechTheme.spacing.lg))

                Button(
                    onClick = {
                        if (isEditMode && categoryId != null) {
                            viewModel.renameCategory(categoryId, name)
                        } else {
                            viewModel.createCategory(name, selectedType)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("category_save_button"),
                    enabled = operationStatus !is CategoryOperationStatus.Loading
                ) {
                    if (operationStatus is CategoryOperationStatus.Loading) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text(text = if (isEditMode) "Save Changes" else "Create Category", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
