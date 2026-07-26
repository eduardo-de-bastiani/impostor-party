# Implementation Plan - Fix PlayerSetupScreen Reorderable Logic

The user encountered compilation errors after migrating the player reordering logic to the `sh.calvin.reorderable` library. This plan addresses the incorrect parameter names, missing experimental annotations, and a misplaced closing brace that caused functions to be treated as local.

## Proposed Changes

### UI Screens

#### [MODIFY] [PlayerSetupScreen.kt](file:///C:/Users/eduar/antigravity/Impostor-Party/app/src/main/java/com/example/ui/screens/PlayerSetupScreen.kt)
- Add `@OptIn(ExperimentalFoundationApi::class)` to handle experimental APIs used by the reorderable library.
- Correct the `ReorderableItem` parameter from `reorderableState` to `state`.
- Fix the structural issue by adding a missing closing brace to properly end the `PlayerSetupScreen` composable before `PlayerRowItem` is declared.
- Ensure all necessary imports for the library and experimental APIs are present.

## Verification Plan

### Automated Tests
- Run `./gradlew :app:compileDebugKotlin` to verify that the compilation errors are resolved.

### Manual Verification
- Deploy the app and navigate to the "Add Players" screen.
- Verify that players can be added.
- Verify that players can be reordered by long-pressing and dragging the handle.
