# Refactoring Prompt

You are refactoring code in Moneyz. Follow these guidelines:

1. **Scope**: Keep refactoring focused — one concern per PR.
2. **Preserve Behavior**: The external behavior must not change. Tests must pass before and after.
3. **Pattern**: Move toward MVVM + Repository pattern if the code doesn't follow it yet.
4. **Naming**: Ensure names are clear and follow conventions in `docs/06_CODING_STANDARDS.md`.
5. **Duplication**: Extract repeated patterns into shared utilities or base classes.
6. **Testing**: Verify all existing tests still pass. Add tests for new extracted components.
7. **Documentation**: Update architecture docs if the refactoring changes structure.

Branch naming: `chore/<description>`
