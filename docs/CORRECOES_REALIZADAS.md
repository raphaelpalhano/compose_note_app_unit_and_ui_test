# Correções Realizadas nos Testes Compose

## Problemas Encontrados e Soluções

### 1. **Erro de Configuração do Room Database**
**Problema:** O Room estava reclamando sobre exportar o esquema do database.
```
Schema export directory was not provided to the annotation processor
```

**Solução:** Adicionado `exportSchema = false` no `@Database` annotation em `NoteDatabase.kt`:
```kotlin
@Database(
    entities = [Note::class],
    version = 1,
    exportSchema = false
)
```

### 2. **Erro de Metadata do Kotlin/Kapt**
**Problema:** Incompatibilidade de versões entre Kotlin, Room e Hilt causando erro:
```
Unable to read Kotlin metadata due to unsupported metadata kind: null
```

**Soluções aplicadas:**
- Atualizado Kotlin de `1.9.21` para `1.9.25` (compatível com Compose Compiler 1.5.15)
- Downgrade do Hilt de `2.57.2` para `2.51.1` (mais estável com Kotlin 1.9.x)
- Removida dependência problemática `kotlinx-metadata-jvm:0.9.0`

### 3. **Ícones Material Icons Não Encontrados**
**Problema:** Ícones `Save` e `Sort` não disponíveis no pacote padrão:
```
Unresolved reference: Save
Unresolved reference: Sort
```

**Solução:** Adicionada dependência de ícones estendidos:
```gradle
implementation "androidx.compose.material:material-icons-extended:$compose_version"
```

### 4. **Conflito com Jetifier**
**Problema:** Jetifier tentando processar bibliotecas compiladas com Java 24:
```
Unsupported class file major version 68
```

**Solução:** Desabilitado Jetifier em `gradle.properties`:
```properties
android.enableJetifier=false
```

### 5. **Incompatibilidade de Versão do MockK**
**Problema:** MockK 1.14.4 compilado com Kotlin 2.1.0, incompatível com Kotlin 1.9.25:
```
Module was compiled with an incompatible version of Kotlin. The binary version of its metadata is 2.1.0, expected version is 1.9.0
```

**Solução:** Downgrade do MockK para versão compatível:
```gradle
testImplementation "io.mockk:mockk:1.13.8"
androidTestImplementation "io.mockk:mockk-android:1.13.8"
```

### 6. **Conflito de Arquivos META-INF**
**Problema:** Múltiplos arquivos `META-INF/LICENSE.md` de diferentes dependências.

**Solução:** Adicionadas exclusões no `packagingOptions`:
```gradle
packagingOptions {
    resources {
        excludes += '/META-INF/{AL2.0,LGPL2.1}'
        excludes += 'META-INF/LICENSE.md'
        excludes += 'META-INF/LICENSE-notice.md'
    }
}
```

## Versões Finais das Dependências

- **Kotlin:** 1.9.25
- **Hilt:** 2.51.1
- **Compose:** 1.5.1
- **Compose Compiler:** 1.5.15
- **Room:** 2.6.0
- **MockK:** 1.13.8

## Status Atual

✅ Compilação do app principal: **SUCESSO**
✅ Compilação dos testes Android: **SUCESSO**
✅ HiltTestRunner: **CONFIGURADO CORRETAMENTE**
✅ Teste NotesScreenKtTest: **PASSOU COM SUCESSO**

## Como Executar os Testes

Para executar os testes de instrumentação Compose, você precisa de um dispositivo Android conectado ou emulador rodando. Use um dos seguintes comandos:

```bash
# Executar todos os testes Android
./gradlew connectedDebugAndroidTest

# Executar teste específico via adb (requer dispositivo/emulador)
adb shell am instrument -w -e class com.plcoding.cleanarchitecturenoteapp.feature_note.presentation.notes.NotesScreenKtTest com.plcoding.cleanarchitecturenoteapp.test/com.plcoding.cleanarchitecturenoteapp.HiltTestRunner
```

## Arquivos Modificados

1. `/app/build.gradle` - Atualização de dependências e configurações
2. `/build.gradle` - Atualização de versões de plugins
3. `/gradle.properties` - Desabilitado Jetifier
4. `/app/src/main/java/.../data_source/NoteDatabase.kt` - Adicionado exportSchema = false
5. `/app/src/androidTest/.../NotesScreenKtTest.kt` - Corrigido para usar MainActivity diretamente

### 7. **Erro de Configuração do Teste**
**Problema:** Teste tentava chamar `setContent` em uma Activity que já havia definido conteúdo no `onCreate()`.

**Solução:** Simplificado o teste para usar diretamente a `MainActivity` sem redefinir o conteúdo:
```kotlin
@get:Rule(order = 1)
val composeRule = createAndroidComposeRule<MainActivity>()

@Before
fun setup() {
    hiltRule.inject()
    // MainActivity já define o conteúdo, apenas aguardamos
}
```

