# Code Review Prompt

You are reviewing a pull request for Moneyz. Check the following:

1. **Correctness**: Does the code do what it's supposed to?
2. **Architecture**: Does it follow MVVM + Repository pattern?
3. **Coding Standards**: See `docs/06_CODING_STANDARDS.md`:
   - Proper naming conventions (PascalCase for classes, camelCase for functions/properties)
   - StateFlow usage for ViewModel state exposure
   - Compose best practices (state hoisting, side effects)
4. **Testing**: Are there unit tests? UI tests? Do they cover edge cases?
5. **Performance**: Any obvious performance issues (unnecessary recomposition, blocking main thread)?
6. **Security**: Are user inputs validated? Is Firestore security considered?
7. **Documentation**: Are relevant docs updated (API contract, changelog)?
