package com.example.presentation.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.model.Category
import com.example.domain.model.CategoryType
import com.example.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface CategoryUiState {
    object Loading : CategoryUiState
    data class Success(
        val expenseCategories: List<Category>,
        val incomeCategories: List<Category>,
        val archivedCategories: List<Category>
    ) : CategoryUiState
    data class Error(val message: String) : CategoryUiState
}

class CategoryViewModel(
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    val uiState: StateFlow<CategoryUiState> = categoryRepository.observeAllCategories()
        .map { categories ->
            val active = categories.filter { it.isActive }
            val archived = categories.filter { !it.isActive }
            
            CategoryUiState.Success(
                expenseCategories = active.filter { it.type == CategoryType.EXPENSE },
                incomeCategories = active.filter { it.type == CategoryType.INCOME },
                archivedCategories = archived
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CategoryUiState.Loading
        )

    private val _operationStatus = MutableStateFlow<CategoryOperationStatus>(CategoryOperationStatus.Idle)
    val operationStatus: StateFlow<CategoryOperationStatus> = _operationStatus.asStateFlow()

    fun createCategory(name: String, type: CategoryType, colorHex: String = "#4CAF50", iconName: String = "category") {
        if (name.isBlank()) {
            _operationStatus.value = CategoryOperationStatus.Error("Category name cannot be blank.")
            return
        }

        viewModelScope.launch {
            _operationStatus.value = CategoryOperationStatus.Loading
            
            val allCategories = categoryRepository.observeAllCategories().first()
            
            // Uniqueness constraint: (type + name) must remain unique among active categories
            val isDuplicate = allCategories.any { 
                it.isActive && it.type == type && it.name.trim().lowercase() == name.trim().lowercase() 
            }
            if (isDuplicate) {
                _operationStatus.value = CategoryOperationStatus.Error("An active category with this name already exists for ${type.name.lowercase()}s.")
                return@launch
            }

            val newCategory = Category(
                id = UUID.randomUUID().toString(),
                name = name.trim(),
                type = type,
                iconName = iconName,
                colorHex = colorHex,
                isDefault = false,
                isActive = true,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            categoryRepository.createCategory(newCategory).fold(
                onSuccess = {
                    _operationStatus.value = CategoryOperationStatus.Success
                },
                onFailure = {
                    _operationStatus.value = CategoryOperationStatus.Error(it.message ?: "Failed to create category.")
                }
            )
        }
    }

    fun renameCategory(categoryId: String, newName: String) {
        if (newName.isBlank()) {
            _operationStatus.value = CategoryOperationStatus.Error("Category name cannot be blank.")
            return
        }

        viewModelScope.launch {
            _operationStatus.value = CategoryOperationStatus.Loading
            
            val allCategories = categoryRepository.observeAllCategories().first()
            
            val existing = allCategories.find { it.id == categoryId }
            if (existing == null) {
                _operationStatus.value = CategoryOperationStatus.Error("Category not found.")
                return@launch
            }

            if (existing.isDefault) {
                _operationStatus.value = CategoryOperationStatus.Error("System default categories cannot be renamed.")
                return@launch
            }

            // Uniqueness constraint check (ignoring itself)
            val isDuplicate = allCategories.any { 
                it.isActive && it.id != categoryId && it.type == existing.type && it.name.trim().lowercase() == newName.trim().lowercase() 
            }
            if (isDuplicate) {
                _operationStatus.value = CategoryOperationStatus.Error("An active category with this name already exists.")
                return@launch
            }

            val updatedCategory = existing.copy(
                name = newName.trim(),
                updatedAt = System.currentTimeMillis()
            )

            categoryRepository.updateCategory(updatedCategory).fold(
                onSuccess = {
                    _operationStatus.value = CategoryOperationStatus.Success
                },
                onFailure = {
                    _operationStatus.value = CategoryOperationStatus.Error(it.message ?: "Failed to rename category.")
                }
            )
        }
    }

    fun archiveCategory(categoryId: String) {
        viewModelScope.launch {
            _operationStatus.value = CategoryOperationStatus.Loading
            
            val allCategories = categoryRepository.observeAllCategories().first()
            
            val existing = allCategories.find { it.id == categoryId }
            if (existing == null) {
                _operationStatus.value = CategoryOperationStatus.Error("Category not found.")
                return@launch
            }

            if (existing.isDefault) {
                _operationStatus.value = CategoryOperationStatus.Error("System default categories cannot be archived.")
                return@launch
            }

            val updatedCategory = existing.copy(
                isActive = false,
                updatedAt = System.currentTimeMillis()
            )

            categoryRepository.updateCategory(updatedCategory).fold(
                onSuccess = {
                    _operationStatus.value = CategoryOperationStatus.Success
                },
                onFailure = {
                    _operationStatus.value = CategoryOperationStatus.Error(it.message ?: "Failed to archive category.")
                }
            )
        }
    }

    fun restoreCategory(category: Category) {
        viewModelScope.launch {
            _operationStatus.value = CategoryOperationStatus.Loading
            
            val allCategories = categoryRepository.observeAllCategories().first()
            
            // Uniqueness check when restoring
            val isDuplicate = allCategories.any { 
                it.isActive && it.type == category.type && it.name.trim().lowercase() == category.name.trim().lowercase() 
            }
            if (isDuplicate) {
                _operationStatus.value = CategoryOperationStatus.Error("Cannot restore: an active category with the name '${category.name}' already exists.")
                return@launch
            }

            val restoredCategory = category.copy(
                isActive = true,
                updatedAt = System.currentTimeMillis()
            )

            categoryRepository.updateCategory(restoredCategory).fold(
                onSuccess = {
                    _operationStatus.value = CategoryOperationStatus.Success
                },
                onFailure = {
                    _operationStatus.value = CategoryOperationStatus.Error(it.message ?: "Failed to restore category.")
                }
            )
        }
    }

    fun resetOperationStatus() {
        _operationStatus.value = CategoryOperationStatus.Idle
    }
}

sealed interface CategoryOperationStatus {
    object Idle : CategoryOperationStatus
    object Loading : CategoryOperationStatus
    object Success : CategoryOperationStatus
    data class Error(val message: String) : CategoryOperationStatus
}

class CategoryViewModelFactory(
    private val categoryRepository: CategoryRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CategoryViewModel::class.java)) {
            return CategoryViewModel(categoryRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
