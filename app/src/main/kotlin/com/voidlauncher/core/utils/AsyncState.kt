package com.voidlauncher.core.utils

sealed class AsyncState<out T> {
    object Loading : AsyncState<Nothing>()
    data class Success<T>(val data: T) : AsyncState<T>()
    data class Error(val exception: Throwable) : AsyncState<Nothing>()
}