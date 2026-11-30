package com.maison.dining.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.maison.dining.AppContainer
import com.maison.dining.MaisonApplication
import com.maison.dining.data.AiClient
import com.maison.dining.data.MaisonRepository

@Composable
fun rememberRepository(): MaisonRepository {
    val context = LocalContext.current
    return remember(context) {
        (context.applicationContext as MaisonApplication).container.repository
    }
}

@Composable
fun rememberAiClient(): AiClient {
    val context = LocalContext.current
    return remember(context) {
        (context.applicationContext as MaisonApplication).container.aiClient
    }
}

@Composable
inline fun <reified VM : ViewModel> appViewModel(
    crossinline create: (AppContainer) -> VM
): VM {
    val context = LocalContext.current
    return viewModel(
        factory = viewModelFactory {
            initializer {
                create((context.applicationContext as MaisonApplication).container)
            }
        }
    )
}
