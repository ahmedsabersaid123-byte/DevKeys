# Stitch design import status

The original Stitch export is committed at the repository root as
`DevKeys-Stitch-Original.zip` on `feature/stitch-design-import`.

The archive contains nine original HTML screen exports, nine PNG previews, the shared
design-system document, and source notes. The files remain unmodified inside the archive.

## Screens

1. Keyboard Studio
2. Onboarding
3. Home Dashboard
4. Setup & Activation
5. Customize Hub
6. Font Studio
7. Voice Typing Studio
8. Tools & Data
9. Settings & Support

## Implementation rules

- Use the original HTML and PNG files as the visual source of truth.
- The system keyboard must be implemented as a native Android InputMethodService.
- Only the keyboard dock belongs inside the IME. The editor/scratchpad shown above it
  in the Stitch Keyboard Studio preview is a host-app preview surface, not part of an IME.
- Preserve the original graphite/emerald palette, compact keycap geometry, toolbar,
  persistent modifier row, symbol strips, QWERTY geometry, and bottom action row.
- Do not replace the Stitch design with an independently invented keyboard theme.

## Current progress

The first native keyboard pass now follows the Keyboard Studio dock structure:
workspace tabs, voice/emoji/settings affordances, modifier strip, direct programming
symbols, QWERTY rows, and the bottom language/space/shortcut/enter row. This is an
initial implementation pass; it still needs build verification and visual/behavioral
refinement against the original preview.

Other companion-app screens and advanced functions remain to be implemented.
