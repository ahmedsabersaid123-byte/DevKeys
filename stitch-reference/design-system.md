---
name: "DevKeys"
description: "A precision-crafted dark graphite and emerald-accented design system for the DevKeys modular Android developer keyboard studio."
---

## Overview

DevKeys is an interactive Android virtual keyboard studio engineered for software engineers, bilingual Arabic/English communicators, and power mobile users. The visual language is **Tactile & Precision Technical**: deep graphite and charcoal surfaces establish a calm, glare-free workspace, while restrained emerald-green highlights signal active modifiers, selected panels, and confirmed keystrokes. Every keycap is treated as a physical, responsive instrument with clear elevation, crisp key legends, and zero decorative clutter.

## Colors

The palette pairs deep charcoal-graphite neutrals with a restrained emerald-green accent (`#10B981` / `#4EDEA3`). Surface tiers step outward from the recessed keyboard bed (`surface-container-lowest`) to raised keycaps (`surface-container-high`) and active modifier keys (`primary-container`).

```yaml
colors:
  primary: "#4EDEA3"
  on-primary: "#003824"
  primary-container: "#10B981"
  on-primary-container: "#002113"
  secondary: "#9ED2B5"
  on-secondary: "#013824"
  secondary-container: "#21523C"
  on-secondary-container: "#C8FDDE"
  tertiary: "#FFB3AF"
  on-tertiary: "#650911"
  tertiary-container: "#A43A3A"
  on-tertiary-container: "#FFDAD7"
  error: "#FFB4AB"
  on-error: "#690005"
  error-container: "#93000A"
  on-error-container: "#FFDAD6"
  background: "#0E1511"
  on-background: "#DDE4DD"
  surface: "#0E1511"
  surface-dim: "#09100C"
  surface-bright: "#343B36"
  surface-container-lowest: "#09100C"
  surface-container-low: "#161D19"
  surface-container: "#1A211D"
  surface-container-high: "#242C27"
  surface-container-highest: "#2F3632"
  on-surface: "#DDE4DD"
  on-surface-variant: "#BBCABF"
  outline: "#86948A"
  outline-variant: "#3C4A42"
  inverse-surface: "#DDE4DD"
  inverse-on-surface: "#2B322D"
  inverse-primary: "#006C49"
```

## Typography

A three-role typographic system built for instant keycap legibility and code clarity: **Red Hat Display** for studio headers, **Commissioner** for UI controls and panel labels, and **Spline Sans Mono** for keycap legends, code editor text, shortcuts, and snippet previews.

```yaml
typography:
  display-lg:
    fontFamily: "Red Hat Display"
    fontSize: 36px
    fontWeight: 700
    lineHeight: 42px
    letterSpacing: -0.5px
  display-lg-mobile:
    fontFamily: "Red Hat Display"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 34px
    letterSpacing: -0.25px
  headline-lg:
    fontFamily: "Red Hat Display"
    fontSize: 24px
    fontWeight: 600
    lineHeight: 30px
    letterSpacing: -0.25px
  headline-sm:
    fontFamily: "Red Hat Display"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: 0px
  title-md:
    fontFamily: "Commissioner"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
    letterSpacing: 0px
  body-md:
    fontFamily: "Commissioner"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  body-sm:
    fontFamily: "Commissioner"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 16px
    letterSpacing: 0.1px
  label-lg:
    fontFamily: "Commissioner"
    fontSize: 13px
    fontWeight: 600
    lineHeight: 18px
    letterSpacing: 0.1px
  label-sm:
    fontFamily: "Commissioner"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 14px
    letterSpacing: 0.2px
  mono-lg:
    fontFamily: "Spline Sans Mono"
    fontSize: 18px
    fontWeight: 500
    lineHeight: 22px
    letterSpacing: 0px
  mono-md:
    fontFamily: "Spline Sans Mono"
    fontSize: 14px
    fontWeight: 500
    lineHeight: 20px
    letterSpacing: 0px
  mono-sm:
    fontFamily: "Spline Sans Mono"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 14px
    letterSpacing: 0px
```

## Layout & Spacing

A mobile-first 390px Android studio frame divided into two coordinated zones: a live code/text editor viewport above and the modular DevKeys keyboard dock below. Spacing follows a strict 4px base grid so keycaps, toolbar pills, and panel cards align with zero visual drift.

```yaml
spacing:
  gutter-2xs: 2px
  gutter-xs: 4px
  gutter-sm: 6px
  gutter-md: 8px
  gutter-lg: 12px
  gutter-xl: 16px
  section: 24px
  page-margin: 12px
```

## Elevation & Depth

Depth is achieved through **Tactile Keycap Layering**: the keyboard housing sits on `surface-container-lowest`, utility keys rest on `surface-container`, and primary typing keycaps rise on `surface-container-high` with a subtle 1px top highlight and a crisp 2px bottom lip shadow. Pressed keys translate downward (`translateY(2px)`), collapsing the bottom lip shadow for authentic mechanical feedback. Active modifier keys (`CTRL`, `SHIFT`, `ALT`, `FN`) illuminate with `primary-container` or `secondary-container` and an emerald focus ring.

## Shapes

Keycaps use a compact, ergonomic `6px` (`DEFAULT`) corner radius for comfortable thumb targets, while toolbar pills and mode switches use `full` pill geometry and floating long-press popovers use `12px` (`md`) corners.

```yaml
rounded:
  xs: 4px
  DEFAULT: 6px
  md: 10px
  lg: 14px
  xl: 20px
  full: 9999px
```

## Motion & Micro-interaction

Keypress feedback is instantaneous (`60ms` down-stroke, `120ms` release) so rapid typing feels crisp and responsive. Panel transitions between Typing, Symbols, Navigation, Editing, Clipboard, and Snippets use a smooth `180ms` decelerating curve. Only `transform`, `opacity`, and `background-color` / `color` are animated.

```yaml
motion:
  key-press:
    duration: 60ms
    delay: 0ms
    timingFunction: ease-out
  key-release:
    duration: 120ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  panel-switch:
    duration: 180ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
```

## Voice & Content Strategy

Copy is concise, technical, and action-oriented. Toolbar tabs and keycaps use crisp 1–2 word labels (`Type`, `Symbols`, `Nav`, `Edit`, `Clip`, `Snippets`). Empty states in Clipboard or Snippet search offer a clear next step (`No matching clips — try another keyword`). Line counts and shortcut hints use `tabular-nums` monospace formatting.

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Chip** → `@components/chip.html` — `chip-action`, `chip-input`, `chip-with-icon`
- **Searchbar** → `@components/searchbar.html` — `searchbar-standard`, `searchbar-with-suggestions`
- **Tabs** → `@components/tabs.html` — `tabs-horizontal`, `tabs-with-icon`
