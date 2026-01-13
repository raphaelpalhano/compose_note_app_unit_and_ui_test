package com.plcoding.cleanarchitecturenoteapp

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.plcoding.cleanarchitecturenoteapp.core.util.TestTag
import com.plcoding.cleanarchitecturenoteapp.di.AppModule
import com.plcoding.cleanarchitecturenoteapp.feature_note.presentation.MainActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.UninstallModules
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * 🎯 NÍVEL 4: End-to-End Complete Test
 * 
 * O que este teste FAZ:
 * - Testa o app INTEIRO, exatamente como o usuário vê
 * - INICIA em MainActivity (não pode escolher)
 * - Segue o fluxo REAL do app (splash, onboarding, login, etc)
 * - Testa TODAS as integrações
 * 
 * Quando usar:
 * - Quer garantir que o app funciona end-to-end
 * - Testes críticos de aceitação
 * - Smoke tests antes de release
 * - Fluxos principais do usuário
 * 
 * Diferenças do Feature Journey:
 * ❌ NÃO pode controlar onde inicia
 * ❌ NÃO pode pular telas (splash, etc)
 * ❌ Mais lento para executar
 * ❌ Menos testes (apenas críticos)
 * ✅ Testa integração REAL
 * ✅ Detecta problemas de MainActivity
 * ✅ 100% como o usuário vê
 * 
 * Exemplo de jornadas:
 * ✅ App abre → Ver lista → Criar nota → Ver nota criada
 * ✅ App abre → Login → Criar nota → Logout
 * ✅ App abre → Onboarding → Tutorial → Criar primeira nota
 */
@HiltAndroidTest
@UninstallModules(AppModule::class)
@ExperimentalAnimationApi
class EndToEndCompleteTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    // ⬇️ USA MAINACTIVITY - Inicia como o app real
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
        // ⚠️ NÃO CHAMA setContent!
        // MainActivity já configura tudo no onCreate()
    }

    @Test
    fun completeUserJourney_appLaunch_createNote_verifyNote() {
        // 📍 INICIA: MainActivity.onCreate()
        // O app segue o fluxo REAL:
        // 1. Splash screen (se tiver)
        // 2. Onboarding (se for primeiro uso)
        // 3. Login (se precisar)
        // 4. Tela principal
        
        // Given: App foi iniciado e chegou na tela principal
        composeRule.waitForIdle()
        
        // ⏳ Se seu app tiver splash/onboarding, você esperaria aqui:
        // composeRule.waitUntil(timeoutMillis = 5000) {
        //     composeRule.onAllNodesWithText("Your note")
        //         .fetchSemanticsNodes()
        //         .isNotEmpty()
        // }
        
        // Then: Devo ver a tela de notas
        composeRule.onNodeWithText("Your note").assertExists(
            "App deveria iniciar na tela de notas"
        )
        
        // When: Crio uma nova nota (seguindo o fluxo completo)
        val noteTitle = "E2E Test Note"
        
        composeRule.onNodeWithContentDescription("Add note").performClick()
        
        // Espera navegação
        composeRule.waitUntil(timeoutMillis = 3000) {
            composeRule.onAllNodesWithTag(TestTag.INPUT_TITLE_NOTE)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        
        // Preenche dados
        composeRule.onNodeWithTag(TestTag.INPUT_TITLE_NOTE)
            .performTextInput(noteTitle)
        composeRule.onNodeWithTag(TestTag.INPUT_BODY_NOTE)
            .performTextInput("This note was created in E2E test")
        
        // Salva
        composeRule.onNodeWithContentDescription("Save note").performClick()
        
        // Then: Nota deve aparecer na lista
        composeRule.waitForIdle()
        composeRule.onNodeWithText(noteTitle).assertExists(
            "Nota deveria aparecer após ser criada no fluxo E2E completo"
        )
        
        // 📍 TERMINA: De volta na NotesScreen
        // ✅ Testou: App Launch → Tela Principal → Criar Nota → Ver Nota
    }

    @Test
    fun smokeTest_appLaunches_mainFeaturesVisible() {
        // Teste de fumaça: App abre e features principais estão lá
        
        // Given: App foi lançado
        composeRule.waitForIdle()
        
        // Then: Features essenciais devem estar visíveis
        composeRule.onNodeWithText("Your note").assertExists(
            "Título principal não encontrado"
        )
        composeRule.onNodeWithTag(TestTag.ADD_NOTE).assertExists(
            "Botão de adicionar nota não encontrado"
        )
        composeRule.onNodeWithContentDescription("Sort").assertExists(
            "Botão de ordenar não encontrado"
        )
        
        // ✅ App inicializou corretamente com todas features
    }

    /**
     * 💡 EXEMPLO: Se seu app tivesse Login
     * 
     * @Test
     * fun completeFlow_login_createNote_logout() {
     *     // 📍 App inicia na LoginScreen
     *     
     *     // When: Faço login
     *     composeRule.onNodeWithTag("EMAIL_INPUT")
     *         .performTextInput("user@test.com")
     *     composeRule.onNodeWithTag("PASSWORD_INPUT")
     *         .performTextInput("password123")
     *     composeRule.onNodeWithText("Login").performClick()
     *     
     *     // Then: Devo ver a tela de notas
     *     composeRule.waitForIdle()
     *     composeRule.onNodeWithText("Your note").assertExists()
     *     
     *     // When: Crio uma nota
     *     // ... criar nota ...
     *     
     *     // When: Faço logout
     *     composeRule.onNodeWithText("Menu").performClick()
     *     composeRule.onNodeWithText("Logout").performClick()
     *     
     *     // Then: Volto para tela de login
     *     composeRule.waitForIdle()
     *     composeRule.onNodeWithText("Login").assertExists()
     * }
     */
}

