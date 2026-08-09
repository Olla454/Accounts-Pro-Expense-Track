package com.example.domain.engine

sealed class FinancialResult<out T> {
    data class Success<T>(val data: T) : FinancialResult<T>()
    data class Failure(val error: FinancialError) : FinancialResult<Nothing>()
}
