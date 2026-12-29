# Native implementation notes

## Architecture

1. `app`: companion Android application (onboarding, dashboard, setup, settings, theme/font studios, help).
2. `keyboard`: Android `InputMethodService` and native keyboard view. The keyboard must work inside third-party text fields through `InputConnection`.
3. `core`: shared settings models, theme tokens, keyboard layout definitions and persistence.

## Critical behavior

- TYPE and CODE must preserve identical QWERTY letter coordinates. CODE adds direct programming-symbol access without moving letter keys.
- CONTROL owns navigation and editing commands; duplicate editing buttons should not occupy the main typing area.
- CLIPBOARD and snippets are stored locally. Avoid collecting password fields and avoid network transmission of clipboard contents.
- Modifier states (CTRL, SHIFT, ALT, FN) must be visually clear and reset according to documented behavior.
- Emoji insertion should use Unicode text through `InputConnection`.
- Voice typing must verify actual offline recognition availability per language/device before showing an offline-ready state.
- RGB effects must be optimized, optional, and respect reduced-motion settings.

## Imported prototype caveats

The Stitch HTML is retained as design reference. It contains browser-side simulation and browser APIs; those are not substitutes for Android IME behavior, Android permissions, persistent storage, or verified offline speech recognition.
