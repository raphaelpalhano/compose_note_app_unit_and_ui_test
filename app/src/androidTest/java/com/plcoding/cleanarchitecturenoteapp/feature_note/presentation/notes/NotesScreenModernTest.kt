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
 * Exemplo de teste MODERNO (2024-2026) usando HiltTestActivity.
 * 
 * Vantagens desta abordagem:
 * - Controle total sobre o conteúdo e navegação
 * - Permite testar fluxos completos end-to-end
 * - Não depende da configuração da MainActivity
 * - Mais flexível para diferentes cenários de teste
 */
@HiltAndroidTest
@UninstallModules(AppModule::class)
@ExperimentalAnimationApi
class NotesScreenModernTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
        
        // Configuramos o conteúdo do teste com controle total sobre navegação
        composeRule.setContent {
            CleanArchitectureNoteAppTheme {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = Screen.NotesScreen.route
                ) {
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
    fun givenNotesScreen_whenCheckingComponents_thenAllComponentsExist() {
        // Given: Estou na tela de notas
        composeRule.waitForIdle()
        
        // Then: Todos os componentes devem estar visíveis
        composeRule.onNodeWithText("Your note")
            .assertExists("Título 'Your note' não encontrado")
        composeRule.onNodeWithTag(TestTag.ADD_NOTE)
            .assertExists("Botão adicionar não encontrado")
        composeRule.onNodeWithContentDescription("Sort")
            .assertExists("Botão de ordenação não encontrado")
    }

    @Test
    fun givenNotesScreen_whenCreatingNewNote_thenNoteAppearsInList() {
        // Given: Estou na tela de notas
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Your note").assertExists()
        
        // When: Clico em adicionar nota
        composeRule.onNodeWithContentDescription("Add note").performClick()
        
        // And: Aguardo a navegação para a tela de criação
        composeRule.waitUntil(timeoutMillis = 3000) {
            composeRule.onAllNodesWithTag(TestTag.INPUT_TITLE_NOTE)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        
        // And: Preencho os campos
        val noteTitle = "Test Note ${System.currentTimeMillis()}"
        val noteContent = "Test Content ${System.currentTimeMillis()}"
        
        composeRule.onNodeWithTag(TestTag.INPUT_TITLE_NOTE)
            .performTextInput(noteTitle)
        composeRule.onNodeWithTag(TestTag.INPUT_BODY_NOTE)
            .performTextInput(noteContent)
        
        // And: Salvo a nota
        composeRule.onNodeWithContentDescription("Save note").performClick()
        
        // Then: A nota deve aparecer na lista
        composeRule.waitForIdle()
        composeRule.onNodeWithText(noteTitle)
            .assertExists("Nota '$noteTitle' não foi criada com sucesso")
    }

    @Test
    fun givenNotesScreen_whenCreatingMultipleNotes_thenAllNotesAppear() {
        // Given: Estou na tela de notas
        composeRule.waitForIdle()
        
        val noteTitles = listOf("Nota 1", "Nota 2", "Nota 3")
        
        noteTitles.forEach { title ->
            // When: Crio uma nota
            composeRule.onNodeWithContentDescription("Add note").performClick()
            
            composeRule.waitUntil(timeoutMillis = 3000) {
                composeRule.onAllNodesWithTag(TestTag.INPUT_TITLE_NOTE)
                    .fetchSemanticsNodes()
                    .isNotEmpty()
            }
            
            composeRule.onNodeWithTag(TestTag.INPUT_TITLE_NOTE)
                .performTextInput(title)
            composeRule.onNodeWithTag(TestTag.INPUT_BODY_NOTE)
                .performTextInput("Conteúdo da $title")
            
            composeRule.onNodeWithContentDescription("Save note").performClick()
            composeRule.waitForIdle()
        }
        
        // Then: Todas as notas devem estar visíveis
        noteTitles.forEach { title ->
            composeRule.onNodeWithText(title)
                .assertExists("Nota '$title' não encontrada na lista")
        }
    }
}

