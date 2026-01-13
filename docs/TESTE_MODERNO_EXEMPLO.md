# Exemplo de Teste Moderno com Compose + Hilt (2024-2026)

## 🎯 Estrutura Recomendada

```kotlin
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
    fun createAndVerifyNote_fullFlow() {
        // Dado que estou na tela principal
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Your note").assertExists()
        
        // Quando clico em adicionar nota
        composeRule.onNodeWithContentDescription("Add note").performClick()
        
        // Aguardo navegação
        composeRule.waitUntil(timeoutMillis = 3000) {
            composeRule.onAllNodesWithTag(TestTag.INPUT_TITLE_NOTE)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        
        // E preencho os campos
        val noteTitle = "Test Note ${System.currentTimeMillis()}"
        composeRule.onNodeWithTag(TestTag.INPUT_TITLE_NOTE)
            .performTextInput(noteTitle)
        composeRule.onNodeWithTag(TestTag.INPUT_BODY_NOTE)
            .performTextInput("Test Content")
        
        // E salvo a nota
        composeRule.onNodeWithContentDescription("Save note").performClick()
        
        // Então a nota deve aparecer na lista
        composeRule.waitForIdle()
        composeRule.onNodeWithText(noteTitle)
            .assertExists("Nota não foi criada com sucesso")
    }
}
```

## 🔑 Pontos-Chave das Versões Modernas

### 1. **Testes Declarativos**
Use BDD (Given-When-Then) nos comentários para clareza:
```kotlin
// Dado (Given) - Estado inicial
// Quando (When) - Ação do usuário
// Então (Then) - Resultado esperado
```

### 2. **Espera Inteligente**
Use `waitUntil` ao invés de `Thread.sleep`:
```kotlin
composeRule.waitUntil(timeoutMillis = 3000) {
    composeRule.onNodeWithTag(tag)
        .fetchSemanticsNodes()
        .isNotEmpty()
}
```

### 3. **Timestamps em Dados de Teste**
Evite conflitos entre testes:
```kotlin
val noteTitle = "Test Note ${System.currentTimeMillis()}"
```

### 4. **Mensagens de Erro Descritivas**
Ajudam a debugar falhas:
```kotlin
.assertExists("Nota não foi criada com sucesso")
```

### 5. **Activity de Teste Dedicada**
- Criada em `src/debug/` (apenas para debug/testes)
- Não afeta o build de produção
- Anotada com `@AndroidEntryPoint` para Hilt
- Vazia, sem lógica própria

## 📊 Comparação: Antes vs Agora

### ❌ Abordagem Antiga (2021-2023)
```kotlin
@get:Rule
val composeRule = createAndroidComposeRule<MainActivity>()

@Before
fun setUp() {
    // Tenta chamar setContent novamente - ERRO!
    composeRule.setContent { ... }
}
```

### ✅ Abordagem Moderna (2024-2026)
```kotlin
@get:Rule
val composeRule = createAndroidComposeRule<HiltTestActivity>()

@Before
fun setUp() {
    hiltRule.inject()
    // OK - Activity está vazia, podemos configurar
    composeRule.setContent { ... }
}
```

## 🎨 Alternativas Válidas

### Para Testes Unitários de UI
```kotlin
@get:Rule
val composeRule = createComposeRule()

@Test
fun testSingleScreen() {
    composeRule.setContent {
        NotesScreen(navController = rememberNavController())
    }
    // Testa apenas uma tela
}
```

### Para Testes E2E
```kotlin
@get:Rule
val composeRule = createAndroidComposeRule<MainActivity>()

@Test
fun testRealApp() {
    // Não chama setContent
    // Testa o app como o usuário vê
}
```

## 🚀 Benefícios da Abordagem Moderna

1. ✅ **Controle Total**: Você decide o estado inicial
2. ✅ **Reutilizável**: Mesma Activity para todos os testes
3. ✅ **Isolado**: Não interfere com código de produção
4. ✅ **Flexível**: Pode testar diferentes fluxos
5. ✅ **Rápido**: Não precisa iniciar MainActivity completa
6. ✅ **Limpo**: Sem hacks ou workarounds

## 📝 Checklist para Migrar

- [ ] Criar `HiltTestActivity` em `src/debug/`
- [ ] Adicionar manifest em `src/debug/AndroidManifest.xml`
- [ ] Mudar `createAndroidComposeRule` para usar `HiltTestActivity`
- [ ] Mover setup da UI para `setUp()`
- [ ] Usar `waitUntil` ao invés de `Thread.sleep`
- [ ] Adicionar mensagens descritivas em assertions
- [ ] Seguir padrão Given-When-Then

