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
  display-lg: { fontFamily: "Red Hat Display", fontSize: "36px", fontWeight: 700, lineHeight: "42px" }
  display-lg-mobile: { fontFamily: "Red Hat Display", fontSize: "28px", fontWeight: 700, lineHeight: "34px" }
  headline-lg: { fontFamily: "Red Hat Display", fontSize: "24px", fontWeight: 600, lineHeight: "30px" }
  headline-sm: { fontFamily: "Red Hat Display", fontSize: "18px", fontWeight: 600, lineHeight: "24px" }
  title-md: { fontFamily: "Commissioner", fontSize: "16px", fontWeight: 600, lineHeight: "22px" }
  body-md: { fontFamily: "Commissioner", fontSize: "14px", fontWeight: 400, lineHeight: "20px" }
  body-sm: { fontFamily: "Commissioner", fontSize: "12px", fontWeight: 400, lineHeight: "16px" }
  mono-lg: { fontFamily: "Spline Sans Mono", fontSize: "18px", fontWeight: 500, lineHeight: "22px" }
  mono-md: { fontFamily: "Spline Sans Mono", fontSize: "14px", fontWeight: 500, lineHeight: "20px" }
  mono-sm: { fontFamily: "Spline Sans Mono", fontSize: "12px", fontWeight: 500, lineHeight: "14px" }
```

## Layout and spacing

Mobile-first 390px reference frame. Spacing follows a 4px base grid: 2px, 4px, 6px, 8px, 12px, 16px, and 24px section spacing. Default page margin is 12px.

## Elevation and key geometry

The keyboard housing uses the lowest surface. Utility keys rest on the container surface; primary typing keycaps use the high surface with a subtle 1px top highlight and crisp 2px bottom lip shadow. Pressed keys move down 2px and collapse the bottom lip. Active CTRL, SHIFT, ALT, and FN keys use primary or secondary container colors with an emerald focus ring.

Default key radius is 6px. Use 4px for compact, 10px for medium cards, 14px for large cards, and pill geometry for toolbar tabs.

## Motion

Keypress downstroke: 60ms. Release: 120ms. Panel changes: 180ms. Animate only transform, opacity, background and text color. Respect Android reduced-motion preferences.

## Content labels

Use concise labels: Type, Symbols, Nav, Edit, Clip, Snippets. Empty states should explain the next action. Display line counts and shortcut hints in tabular monospace text.

## Native implementation note

The original Stitch HTML is a visual and interaction reference. Its browser-side simulations do not replace Android InputMethodService, InputConnection, persistent local storage, Android permission flows, or verified offline speech recognition.