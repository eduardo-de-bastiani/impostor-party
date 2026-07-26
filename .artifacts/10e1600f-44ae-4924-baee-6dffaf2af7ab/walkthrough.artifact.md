# Walkthrough - Fix PlayerSetupScreen Reorderable Logic

A tela de configuração de jogadores agora compila corretamente com a biblioteca `sh.calvin.reorderable`.

## Alterações Realizadas

### UI Screens

#### [PlayerSetupScreen.kt](file:///C:/Users/eduar/antigravity/Impostor-Party/app/src/main/java/com/example/ui/screens/PlayerSetupScreen.kt)
- **Correção de Parâmetros**: Alterado `reorderableState` para `state` no componente `ReorderableItem`, seguindo a API da biblioteca.
- **APIs Experimentais**: Adicionada a anotação `@OptIn(ExperimentalFoundationApi::class)` necessária para o funcionamento da biblioteca de reordenação.
- **Correção de Estrutura**: Corrigido o fechamento das chaves da função `PlayerSetupScreen`. Anteriormente, uma chave faltando fazia com que a função `PlayerRowItem` fosse declarada dentro da outra, impedindo o reconhecimento de composables e gerando erros de escopo.

## Verificação Final

### Compilação do Projeto
Executei a compilação via Gradle para garantir que todos os erros foram resolvidos:
- `./gradlew :app:compileDebugKotlin` -> **SUCESSO**

### Funcionalidade
> [!NOTE]
> Com essas correções, o arrastar e soltar (drag and drop) na lista de jogadores deve funcionar usando o ícone de "handle" (as três barrinhas) via pressão longa.
