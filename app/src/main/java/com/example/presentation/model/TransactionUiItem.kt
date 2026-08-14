package com.example.presentation.model

import com.example.domain.model.Transaction

data class TransactionUiItem(
    val transaction: Transaction,
    val fromWalletName: String?,
    val toWalletName: String?,
    val categoryName: String?,
    val dateGroup: String
)
