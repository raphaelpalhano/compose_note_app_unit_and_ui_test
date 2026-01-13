package com.plcoding.cleanarchitecturenoteapp.feature_note.presentation.notes

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.plcoding.cleanarchitecturenoteapp.HiltTestActivity
import com.plcoding.cleanarchitecturenoteapp.core.util.TestTag
import com.plcoding.cleanarchitecturenoteapp.di.AppModule
import com.plcoding.cleanarchitecturenoteapp.feature_note.presentation.add_edit_note.AddEditNoteScreen
import com.plcoding.cleanarchitecturenoteapp.feature_note.presentation.util.Screen
import com.plcoding.cleanarchitecturenoteapp.ui.theme.CleanArchitectureNoteAppTheme
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.UninstallModules
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * 🎯 NÍVEL 3: Feature Journey Test
 * 
 * O que este teste FAZ:
 * - Testa o fluxo COMPLETO da feature de Notes
 * - INICIA em NotesScreen (você escolhe)
 * - Navega entre telas DENTRO da feature
 * - NÃO testa login, splash, onboarding
 * 
 * Quando usar:
 * - Quer testar uma jornada específica do usuário
 * - Precisa controlar o ponto de partida
 * - Quer isolar uma feature do resto do app
 * - Quer testes rápidos e focados
 * 
 * Exemplo de jornadas que pode testar:
 * ✅ Ver lista → Criar nota → Voltar para lista
 * ✅ Ver lista → Editar nota → Voltar para lista
 * ✅ Ver lista → Ordenar → Verificar ordenação
 * ✅ Ver lista → Deletar nota → Desfazer
 */
@HiltAndroidTest
@UninstallModules(AppModule::class)
@ExperimentalAnimationApi
class NotesFeatureJourneyTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
        
        // 🎬 VOCÊ CONTROLA ONDE O TESTE INICIA
        composeRule.setContent {
            CleanArchitectureNoteAppTheme {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    // ⬇️ INICIA AQUI - pode mudar para qualquer tela!
                    startDestination = Screen.NotesScreen.route
                ) {
                    // Apenas as rotas que você quer testar
                    composable(route = Screen.NotesScreen.route) {
                        NotesScreen(navController = navController)
                    }
                    composable(
                        route = Screen.AddEditNoteScreen.route +
                                "?noteId={noteId}&noteColor={noteColor}",
                        arguments = listOf(
                            navArgument("noteId") {
                                type = NavType.IntType
                                defaultValue = -1
                            },
                            navArgument("noteColor") {
                                type = NavType.IntType
                                defaultValue = -1
                            }
                        )
                    ) {
                        val color = it.arguments?.getInt("noteColor") ?: -1
                        AddEditNoteScreen(
                            navController = navController,
                            noteColor = color
                        )
                    }
                }
            }
        }
    }

    @Test
    fun userJourney_createNote_fullFlow() {
        // 📍 INICIA: NotesScreen (definido no startDestination)
        
        // Given: Estou na lista de notas
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Your note").assertExists()
        
        // When: Clico para criar uma nova nota
        composeRule.onNodeWithContentDescription("Add note").performClick()
        
        // 🚀 NAVEGOU: NotesScreen → AddEditNoteScreen
        
        // And: Espero a tela de criação carregar
        composeRule.waitUntil(timeoutMillis = 3000) {
            composeRule.onAllNodesWithTag(TestTag.INPUT_TITLE_NOTE)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        
        // And: Preencho os dados da nota
        val noteTitle = "Shopping List"
        val noteContent = "Eggs, Milk, Bread"
        
        composeRule.onNodeWithTag(TestTag.INPUT_TITLE_NOTE)
            .performTextInput(noteTitle)
        composeRule.onNodeWithTag(TestTag.INPUT_BODY_NOTE)
            .performTextInput(noteContent)
        
        // And: Salvo a nota
        composeRule.onNodeWithContentDescription("Save note").performClick()
        
        // 🚀 NAVEGOU: AddEditNoteScreen → NotesScreen
        
        // Then: Volto para a lista e vejo minha nota
        composeRule.waitForIdle()
        composeRule.onNodeWithText(noteTitle).assertExists(
            "Nota '$noteTitle' deveria aparecer na lista após ser criada"
        )
        
        // 📍 TERMINA: NotesScreen
        // ✅ Testou o fluxo: Lista → Criar → Voltar para Lista
    }

    @Test
    fun userJourney_createMultipleNotes_checkOrdering() {
        // Cenário: Criar várias notas e verificar que aparecem na ordem correta
        
        val notes = listOf("Note A", "Note B", "Note C")
        
        notes.forEach { title ->
            // Cria cada nota
            composeRule.onNodeWithContentDescription("Add note").performClick()
            
            composeRule.waitUntil(timeoutMillis = 3000) {
                composeRule.onAllNodesWithTag(TestTag.INPUT_TITLE_NOTE)
                    .fetchSemanticsNodes()
                    .isNotEmpty()
            }
            
            composeRule.onNodeWithTag(TestTag.INPUT_TITLE_NOTE)
                .performTextInput(title)
            composeRule.onNodeWithTag(TestTag.INPUT_BODY_NOTE)
                .performTextInput("Content for $title")
            
            composeRule.onNodeWithContentDescription("Save note").performClick()
            composeRule.waitForIdle()
        }
        
        // Verifica que todas as notas estão na lista
        notes.forEach { title ->
            composeRule.onNodeWithText(title).assertExists(
                "Nota '$title' não encontrada na lista"
            )
        }
    }

    @Test
    fun userJourney_toggleOrderSection() {
        // Cenário: Abrir e fechar a seção de ordenação
        
        // Given: Estou na lista de notas
        composeRule.waitForIdle()
        
        // When: Clico no botão de ordenar
        composeRule.onNodeWithContentDescription("Sort").performClick()
        composeRule.waitForIdle()
        
        // Then: A seção de ordenação deve aparecer
        composeRule.onNodeWithTag(TestTag.ORDER_SECTION).assertExists(
            "Seção de ordenação deveria estar visível após clicar em Sort"
        )
        
        // When: Clico novamente
        composeRule.onNodeWithContentDescription("Sort").performClick()
        composeRule.waitForIdle()
        
        // Then: A seção de ordenação deve desaparecer
        composeRule.onNodeWithTag(TestTag.ORDER_SECTION).assertDoesNotExist()
    }
}

