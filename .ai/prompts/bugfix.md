# Bug Fix Prompt

You are fixing a bug in Moneyz. Follow these steps:

1. **Reproduce**: Identify steps to reproduce the issue. Check `docs/15_KNOWN_ISSUES.md` if it's a known problem.
2. **Diagnose**: Trace the issue through ViewModel → Repository → DataSource to find the root cause.
3. **Fix**: Apply the minimal change needed. Do not refactor unrelated code.
4. **Test**: Write a regression test that would catch this bug in the future.
5. **Verify**: Run `./gradlew lint test` and ensure the fix works.
6. **Document**: Update `docs/15_KNOWN_ISSUES.md` if needed.

Branch naming: `bugfix/<short-description>`
