# .ai — AI-Assisted Development

This directory contains reusable prompts and context for AI-assisted development with OpenCode.

## Structure

```
.ai/
  README.md          — This file
  context/           — Current project state snapshots
    current_state.md
  prompts/           — Reusable task prompts
    feature.md
    bugfix.md
    review.md
    refactor.md
    documentation.md
    release.md
    system.md
```

## Usage

When starting a new task, load the relevant prompt from `prompts/` and combine it with context from `context/current_state.md` to give the AI full project awareness.
