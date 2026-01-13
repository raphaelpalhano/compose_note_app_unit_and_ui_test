package com.plcoding.cleanarchitecturenoteapp

import androidx.activity.ComponentActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * Activity vazia usada apenas para testes instrumentados com Compose.
 * Permite controle total sobre o conteúdo do teste sem interferir com a MainActivity.
 */
@AndroidEntryPoint
class HiltTestActivity : ComponentActivity()

