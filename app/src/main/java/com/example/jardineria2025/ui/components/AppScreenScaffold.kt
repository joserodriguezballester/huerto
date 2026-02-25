package com.example.jardineria2025.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScreenScaffold(
    title: String, // Título para la TopAppBar
    mainScaffoldPadding: PaddingValues, // El padding que viene del MainAppScaffold (para la BottomNav)
    showNavigationIcon: Boolean = false, // Para mostrar el icono de "atrás" si es necesario
    onNavigationIconClick: () -> Unit = {},
    floatingActionButton: @Composable (() -> Unit)? = null, // FAB es opcional
    topBarActions: @Composable RowScope.() -> Unit = {}, // Acciones en la TopAppBar (opcional)
    content: @Composable (contentPadding: PaddingValues) -> Unit // Contenido principal de la pantalla
) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .consumeWindowInsets(mainScaffoldPadding) // Consume los insets que ya maneja MainScaffold
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only( // Aplica padding para la bottom nav/system bars
                    WindowInsetsSides.Bottom
                )
            ),
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    if (showNavigationIcon) {
                        IconButton(onClick = onNavigationIconClick) {
                            // Asume que siempre será el icono de atrás, puedes hacerlo un parámetro si necesitas variedad
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Atrás"
                            )
                        }
                    }
                },
                actions = topBarActions,
                windowInsets = TopAppBarDefaults.windowInsets // Importante para el edge-to-edge de la TopAppBar
            )
        },
        floatingActionButton = {
            floatingActionButton?.invoke() // Llama al FAB solo si se proporciona
        }
    ) { innerPadding -> // Este innerPadding es del Scaffold de AppScreenScaffold (para TopAppBar y FAB)
        content(innerPadding) // Pasa este padding al contenido de la pantalla
    }
}


