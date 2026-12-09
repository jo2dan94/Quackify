package com.quackify.compose.screens

import androidx.compose.runtime.Composable

/** The application shell already provides loading placeholders. */
fun resetHomeSplash() = Unit

@Suppress("UNUSED_PARAMETER")
@Composable
fun HomeSplashHost(
    loading: Boolean,
    urls: List<String>,
    content: @Composable () -> Unit,
) {
    content()
}
