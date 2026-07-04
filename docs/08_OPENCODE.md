# OpenCode Configuration

## Overview

This project uses [OpenCode](https://opencode.ai) for AI-assisted development. The following sections describe the configuration and commands available.

## Setup

OpenCode is configured via `opencode.json` (or `.opencode/` directory). The AI context file (`docs/09_AI_CONTEXT.md`) provides the project context for the AI assistant.

## Recommended Commands

**Build:**
```bash
./gradlew assembleDebug
```

**Run tests:**
```bash
./gradlew test
```

**Run lint:**
```bash
./gradlew lint
```

**Run specific module tests:**
```bash
./gradlew :app:testDebugUnitTest
```

## Rules for AI Development

Refer to `docs/07_DEVELOPMENT_RULES.md` and `docs/06_CODING_STANDARDS.md` for conventions the AI should follow.

## Project Context File

`docs/09_AI_CONTEXT.md` contains a compact summary of the project for LLM context windows.
