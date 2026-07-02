package com.kjyeop.quickappdrawer.launcher

sealed interface LaunchResult {
    data object Success : LaunchResult
    data class Failure(val throwable: Throwable? = null) : LaunchResult
}
