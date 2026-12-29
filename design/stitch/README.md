# DevKeys Stitch design reference

The original Stitch archive was inspected in this conversation. It contains nine screen prototypes and PNG previews. The native app should use this material as a visual specification, not embed the browser prototypes as the production app.

## Screens

1. Onboarding — welcome and initial introduction.
2. Home dashboard — entry point to keyboard setup and studios.
3. Setup & activation — Android IME enable/select flow.
4. Keyboard studio — live keyboard preview and layout controls.
5. Customize hub — access to customization areas.
6. Theme & RGB studio — themes and lighting effects.
7. Font studio — font family, size, and weight preview.
8. Voice typing studio — speech input settings and status.
9. Settings & support — grouped settings and help.

## Design direction

- Visual language: tactile, precise, technical.
- Primary surfaces: deep graphite and charcoal.
- Accent: emerald green (#4EDEA3), with #10B981 as the primary container.
- Background: #0E1511; low surface: #161D19; surface: #1A211D; raised keys: #242C27.
- Text: #DDE4DD; secondary text: #BBCABF.
- Keycaps: compact 6px radius, clear elevation and crisp legends.
- Base spacing grid: 4px; mobile page margin: 12px.
- Typography roles: Red Hat Display for headings, Commissioner for controls, Spline Sans Mono for key legends and code.
- Motion: brief press feedback and restrained 180ms panel transitions. Respect reduced-motion settings.

## Native implementation constraints

- The Android InputMethodService and InputConnection are authoritative for real keyboard behavior.
- Browser-side simulations in the Stitch HTML are visual references only.
- TYPE and CODE must keep identical QWERTY letter positions; CODE adds direct symbol access without shifting letters.
- CONTROL owns navigation and editing controls; avoid duplicating these in the main typing area.
- Clipboard and snippets remain local. Do not collect password-field content or transmit clipboard contents.
- Voice offline status must only be shown after verifying actual on-device recognition support for the selected language.
- RGB effects are optional and should be efficient and respect reduced-motion preferences.

## Import status

This repository currently contains this written design reference. The original HTML prototypes and PNG previews are not yet committed. Keep that distinction explicit until those assets are actually added.
