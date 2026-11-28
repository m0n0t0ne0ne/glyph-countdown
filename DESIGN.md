---
name: Parallax
description: A countdown timer drawn like a technical plate. One foundation, three user-selectable themes (Instrument, Reference, Quiet), each in Paper and Plate.
colors:
  paper: "#E5E0D2"
  sheet: "#D4D3CC"
  graphite: "#272727"
  graphite-soft: "#37353B"
  graphite-muted: "#55534E"
  plate: "#161616"
  plate-raised: "#272727"
  plate-line: "#E2E2E2"
  plate-soft: "#6E6E6E"
  plate-muted: "#909090"
  signal-green: "#7BAE40"
  alarm-magenta: "#DC31CA"
  alarm-magenta-ink: "#B02199"
  b-grid-paper: "rgba(55, 53, 59, 0.13)"
  b-grid-plate: "rgba(226, 226, 226, 0.07)"
  b-construction-plate: "#DC31CA"
typography:
  display:
    fontFamily: "Parallax Compass"
    fontSize: "88sp"
    fontWeight: 100
    lineHeight: 1
    letterSpacing: "0em"
  display-b:
    fontFamily: "Parallax Compass"
    fontSize: "64sp"
    fontWeight: 300
    lineHeight: 1
  display-c:
    fontFamily: "Parallax Compass"
    fontSize: "80sp"
    fontWeight: 100
    lineHeight: 1
  headline:
    fontFamily: "Parallax Compass"
    fontSize: "32sp"
    fontWeight: 300
    lineHeight: 1.1
    letterSpacing: "0.02em"
  title:
    fontFamily: "Parallax Compass"
    fontSize: "18sp"
    fontWeight: 400
    lineHeight: 1.3
    letterSpacing: "0.12em"
  label:
    fontFamily: "Parallax Compass"
    fontSize: "12sp"
    fontWeight: 400
    lineHeight: 1.3
    letterSpacing: "0.16em"
  caption-b:
    fontFamily: "Parallax Compass"
    fontSize: "11sp"
    fontWeight: 400
    lineHeight: 1.2
    letterSpacing: "0.14em"
  body:
    fontFamily: "sans-serif"
    fontSize: "14sp"
    fontWeight: 400
    lineHeight: 1.45
rounded:
  none: "0dp"
  chamfer-sm: "6dp"
  chamfer-md: "10dp"
  chamfer-lg: "16dp"
  pill: "999dp"
spacing:
  xxs: "4dp"
  xs: "8dp"
  sm: "12dp"
  md: "16dp"
  lg: "24dp"
  xl: "32dp"
  xxl: "48dp"
  margin: "24dp"
  margin-c: "32dp"
components:
  tab-label:
    backgroundColor: "{colors.graphite}"
    textColor: "{colors.paper}"
    typography: "{typography.label}"
    rounded: "{rounded.chamfer-md}"
    padding: "5dp 16dp"
  chip-node:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.graphite}"
    typography: "{typography.label}"
    rounded: "{rounded.pill}"
    height: "48dp"
    padding: "0 16dp"
  chip-node-selected:
    backgroundColor: "{colors.graphite}"
    textColor: "{colors.paper}"
    rounded: "{rounded.pill}"
  chip-text-c:
    textColor: "{colors.graphite-muted}"
    typography: "{typography.label}"
    height: "48dp"
    padding: "0 4dp"
  button-primary:
    backgroundColor: "{colors.signal-green}"
    textColor: "{colors.graphite}"
    typography: "{typography.title}"
    rounded: "{rounded.pill}"
    height: "56dp"
    padding: "0 32dp"
  button-outline-c:
    textColor: "{colors.graphite}"
    typography: "{typography.label}"
    rounded: "{rounded.pill}"
    height: "48dp"
    padding: "0 28dp"
  caption-bracket-b:
    textColor: "{colors.graphite-muted}"
    typography: "{typography.caption-b}"
  folder-card:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.graphite}"
    rounded: "{rounded.chamfer-lg}"
    padding: "24dp"
  folder-card-dark:
    backgroundColor: "{colors.plate-raised}"
    textColor: "{colors.plate-line}"
    rounded: "{rounded.chamfer-lg}"
    padding: "24dp"
---

# Design System: Parallax

Status: **seed** (2026-11-28, revised the same day for themes). It was written before any redesigned screen existed, from the owner's reference images (`docs/design/widgets/`, `docs/design/fonts/`, `docs/design/app-icons/`), the Parallax Compass typeface (`tools/make_font.py`) and the comparison pages `docs/design/directions.html` and `docs/design/matrix-styles.html`. Once screens are built, re-derive it from the shipped result (`/impeccable document`). Where a rule here and a built screen disagree, settle it with the owner. Don't quietly let either one win.

## Overview

**Creative North Star: "The Instrument Plate"**

Parallax looks like a plate from an engineering handbook that keeps time. The time is the specimen, drawn in Parallax Compass, and everything around it is the apparatus of a technical drawing: hairline rules, tick-marked dials, guide circles, node-and-pill flow lines, small tracked labels on cut-corner folder tabs. Every line carries real data. A tick is a second, a third or a minute, a guide circle is the set duration, and a node is a state.

**One foundation, three themes.** The user chooses a theme in Settings, and the choice applies to the app, the widgets and the default Glyph Matrix styles. The theme says how much apparatus is drawn around the time; the foundation (layout, type roles, spacing, components, colour roles, motion) stays the same in all three.

| Theme | Name in Settings | In one line |
| --- | --- | --- |
| **A** | Instrument | The baseline. A measured dial, a few tabs, one signal colour. |
| **B** | Reference | Pushed into the reference sheets: graph paper, scales, crosshairs, captions in brackets, two-ink plates. |
| **C** | Quiet | Stripped back: one ring, almost no labels, green as a dot. |

Light and dark stay a separate choice, as they are today. Each theme comes in **Paper** (light) and **Plate** (dark), so there are six combinations. Paper is cream drafting paper with graphite ink. Plate is a black plate with white line.

**Key characteristics (all themes):**
- Line, not mass. Strokes run 1–2 dp. The one large solid is the app icon.
- Built geometry: circles, ellipses, straight lines, 45° chamfers. No freehand curves.
- One accent per state: signal green for ready and running, alarm magenta for time's up.
- Labels are tracked capitals in Parallax Compass.
- Flat. No shadows, gradients, glow or texture.

## Colors

The palette is shared. Themes differ in which roles they switch on and how much of each they use, not in new hues. Values were sampled from the reference images and adjusted only where text contrast required it.

### Primary
- **Signal Green** (#7BAE40): go and running, in every theme. On Paper it measures 2.0:1, so it's a fill and line colour there, never text. Graphite on green is 5.7:1, and green on Plate is 6.9:1. When the owner picks a wallpaper colour for widgets, that colour replaces Signal Green and nothing else.

### Secondary
- **Alarm Magenta** (#DC31CA): time's up, in every theme. 4.6:1 on Plate.
- **Alarm Magenta Ink** (#B02199): magenta on Paper (4.5:1). On Paper only; never on Sheet.

### Neutral
- **Paper** (#E5E0D2), light background.
- **Sheet** (#D4D3CC), the second layer in light: back folders and the keypad well. Theme B also uses it as its light background.
- **Graphite** (#272727), light ink (11.3:1 on Paper).
- **Graphite Soft** (#37353B), secondary line work in light: ticks and guides.
- **Graphite Muted** (#55534E), secondary text on Paper (5.8:1) and Sheet (5.1:1).
- **Plate** (#161616), dark background.
- **Plate Raised** (#272727), dark cards, front folder and keypad well.
- **Plate Line** (#E2E2E2), dark ink (14:1 on Plate).
- **Plate Soft** (#6E6E6E), secondary line work in dark. Lines only, never text.
- **Plate Muted** (#909090), secondary text in dark (5.7:1 on Plate).

### Theme-only tokens
- **B Grid** (`b-grid-paper`, `b-grid-plate`): the graph-paper rule, 1 dp every 16 dp, at 13% graphite on Sheet and 7% white on Plate.
- **B Construction (Plate)** (#DC31CA): magenta construction lines on Plate in theme B. See *The Two-Ink Rule*.

### Named Rules
**The One Signal Rule.** Green means ready or running, and magenta means time's up. A surface never shows both as signals. Theme B's magenta construction lines aren't a signal; the Two-Ink Rule keeps them from being read as one.

**The Two-Ink Rule (theme B, Plate only).** Magenta can draw construction (guides, crosshairs, radial lines) only at 1 dp or less, dashed or at most 70% opacity, never filled and never moving. Time's up in B makes magenta solid, 2 dp, filled and moving, and the white construction steps back to Plate Soft. Hairline magenta means drawing; bold moving magenta means alarm.

**The Ink Budget Rule.** Accent covers at most about 10% of a surface in A, 15% in B and 3% in C.

**The No-Green-Text Rule.** Green is never text on Paper or Sheet.

## Typography

**Display, headline, title, label and caption font:** Parallax Compass (`app/assets/fonts/ParallaxCompass-*.otf` once wired in; see CLAUDE.md). It comes in Thin, Light, Regular, Bold and Black. It has capitals, tabular figures and `: . - / ' · × [ ] →`, and lowercase renders as capitals.
**Body font:** not chosen yet. Until it is, use the system `sans-serif` (Roboto) for sentences.

### Foundation roles
- **Display**: the time on the timer screen and the Time's up page. Its size and weight depend on the theme (below).
- **Headline** (Light 300, 32 sp, 1.1): page titles such as TIME'S UP and SETTINGS.
- **Title** (Regular 400, 18 sp, 1.3, tracking 0.12 em): settings row titles and button text.
- **Label** (Regular 400, 12 sp, tracking 0.16 em, capitals): units, LEFT and SET, tab labels, the notification title. The minimum is 11 sp.
- **Body** (sans-serif 400, 14 sp, 1.45, at most 60 characters a line): setting descriptions and any sentence.

### Display by theme
| Theme | Time on the timer screen | Why |
| --- | --- | --- |
| A | Thin 100, 88 sp | The time is the thinnest, largest line on the plate. |
| B | Light 300, 64 sp, on a knocked-out box (Plate or Sheet fill, 6 dp padding) | It sits over a crosshair and scales; Light keeps it readable through the line work, and the box stops lines crossing the digits. |
| C | Thin 100, 80 sp | Slightly smaller so the empty space around it can grow. |

The widget sizes the time to fit the card in every theme, using Light weight at about 38% of the card's height on 2×2. B's 2×2 is the exception: it uses 34% because the gauge takes the top half.

### Named Rules
**The Tabular Rule.** Times use the tabular figures and never move as they count.
**The Weight Ladder Rule.** The bigger the text, the thinner the weight. Bold and Black are for the icon wordmark and single-glyph emphasis only.
**The Tab Label Rule.** Sections are named on folder tabs as `- LABEL -` in A and B. C names sections with a plain Label and a hairline instead.
**The Bracket Caption Rule (B only).** Captions in brackets carry live values, like `[ SET 35:00 ]`, `[ LEFT 0.71 ]` or `[ THIRD 3 / 3 ]`. They are never decoration, and never serial numbers or coordinates that mean nothing.

## Layout

### The slot model
Every screen in every theme is built from the same named **slots**. A theme decides what fills each slot, or leaves it empty. An empty slot takes no space. This is what lets B add apparatus without A and C needing a different layout.

**Timer screen, top to bottom:**
1. **Ground**: the background layer behind everything. A and C: flat. B: graph-paper grid.
2. **Frame**: marks drawn on the screen edges. A and C: none. B: registration corners, 14 dp, 1 dp, inset 8 dp from the safe area.
3. **Header**: section tab on the left, status on the right. A: `- TIMER -` tab plus RUNNING and its node. B: stacked tabs (`- TIMER -` plus a back tab) plus `[ SET … ]`. C: only the running node, top right.
4. **Dial**: the dial with the time in its centre. Its parts are listed below.
5. **Caption row**: a row under the dial. A and C: empty. B: `[ LEFT … ]` and `[ THIRD … ]`.
6. **Rule**: a horizontal tick rule for the time left. A and C: empty. B: a 36-tick ruler, solid for the time left and faded behind.
7. **Unit picker**: A: three node chips. B: the same chips joined by a flow line with nodes between them. C: plain text with an underline on the chosen unit.
8. **Actions**: A and B: a 00 button plus a filled green pill. C: one outline pill.
9. **Rows**: settings shortcuts. A: two. B: one, plus the caption `→ [ ALERT ]`. C: one.

**Dial parts** (each can be switched on per theme): outer ring · 60 ticks · longer ticks at thirds · numbered minute scale · 120 fine ticks · set-duration guide · time-left arc · end node · needle · crosshair · radial guides every 30°.

| Dial part | A | B | C |
| --- | --- | --- | --- |
| Outer ring, 1.5 dp | on | on | on, 1 dp at 60% |
| 60 ticks, long at thirds | on | on, long every 5 | off |
| Numbered scale | off | on | off |
| 120 fine ticks | off | on | off |
| Set guide, dashed | on | on, plus an inner dotted ring | off |
| Time-left arc, 2 dp | on | on | on |
| End node | on | on | off |
| Needle | off | on | off |
| Crosshair and 30° radial guides | off | on, construction ink | off |

### Foundation spacing
- A 4 dp base: 4, 8, 12, 16, 24, 32, 48.
- Screen margins are 24 dp in A and B, and 32 dp in C.
- Gaps between slots are 16 dp in A and B, and 24 dp in C.
- Every touch target is at least 48 × 48 dp, with 8 dp between targets, in every theme. Thin elements like nodes and ticks get an invisible 48 dp target.
- Go edge to edge and apply system-bar, cutout and IME insets. The Frame sits inside the safe area.

## Elevation & Depth

Flat in every theme, with no shadows anywhere. Depth comes from **folder stacks** (up to three cut-corner sheets offset by 8 dp, the front in Paper or Plate Raised) and from **tone** (Paper over Sheet, Plate Raised over Plate), never more than two tones on one surface. B's grid lies under everything and never on top of a raised sheet.

## Shapes

- **Chamfer:** a 45° cut. 10 dp on tabs, 16 dp on cards, 6 dp on badges. A card chamfers one or two corners at the tab end.
- **Pills and nodes:** chips are full pills with a 1.5 dp outline. Nodes are open circles of 8–12 dp with a 1.5 dp stroke, filled when active.
- **Widgets** use the launcher's corner radius (`system_app_widget_background_radius`). The chamfer appears inside the widget, on its tab.
- **Line weights:** 1 dp hairline (rules, guides, ticks, grid), 1.5 dp structure (chips, nodes, icons, ring), 2 dp emphasis (the time-left arc, a focused outline).
- **Guides:** dashed 1 dp. A and B mark a guide's centre with a small +; C never draws guides.

## Components

The foundation components are the same in every theme. Themes change their parts and their density, never their behaviour or touch targets.

- **Dial**: the dial parts above, switched on per theme. Time left is always the 2 dp arc, stepping once a second.
- **Unit picker (HR / MIN / SEC)**: always three 48 dp targets, with the chosen unit marked and the unit being typed showing a green node. Shown as node chips in A, chips on a flow line in B, and underlined text in C.
- **Primary action**: Start, Pause and Resume. Filled Signal Green pill (56 dp) in A and B; 48 dp outline pill in C, with the running state shown by the green dot in the header. Disabled: Graphite Soft outline with muted text.
- **Zero (00)**: a 56 dp round outline button in A and B. In C it moves to the keypad and is hidden from the main row.
- **Keypad**: Compass Light 28 sp digits in a 3 × 4 grid of 64 dp cells on Sheet or Plate Raised, separated by hairlines. Same in every theme; B adds the grid behind it.
- **Settings rows**: a Title, Body text in muted ink, and a Material switch themed to graphite and green, with a hairline between rows. Grouped under folder tabs in A and B, and under plain labels in C.
- **Time's up page**: on Plate in every theme and every light/dark setting.
  - **A:** the time in Display, a solid magenta ring, three rings pulsing outward, TIME'S UP in Headline, and PICK UP TO DISMISS.
  - **B:** a scale ring with ticks, magenta range rings and radials, a spinning sweep, pulses, a magenta tab, and captions with live values.
  - **C:** the time and one magenta ring breathing slowly, with only PICK UP TO DISMISS.
- **Widgets**: tap zones are the same in every theme (the time toggles, the rest opens the app, the 1×1 toggles anywhere). They follow Paper or Plate like the app.
  - **A:** a LEFT tab, the time, a tick rule, SET and a node.
  - **B:** registration corners, a grid, a half-dial gauge with a needle above the time, and captions in brackets.
  - **C:** the time, one 2 dp line, SET and a dot.
- **Theme picker (Settings)**: a new row, Theme, opening a page of three cards drawn in the real theme (a small dial and the time), named Instrument, Reference and Quiet. Picking one applies it at once; the matrix defaults follow unless the user has chosen a matrix style by hand (see Glyph Matrix).

### Iconography
- **UI icons:** monoline, 1.5 dp on a 24 dp grid with a 2 dp safe margin, flat ends, round joins, built from circles, arcs and straight lines. The set is the same in every theme. B may end a stroke in an open node.
- **App icon:** one icon for all themes, so the launcher doesn't change with the setting. It's a single solid geometric mark in Graphite Soft (#37353B) on Signal Green, built from circles and 30° or 45° divisions, readable at 48 px, with a monochrome layer for Android's themed icons. No dot-matrix motifs.
- **Notification icon:** the icon's silhouette in flat white, with no detail thinner than 2 dp at 24 dp.

## Themes

Each theme is a set of variations on the foundation above. Anything not listed is the foundation.

### A · Instrument (baseline)
- **Ground and frame:** flat Paper or Plate, no frame.
- **Dial:** ring, 60 ticks with longer ticks at thirds, set guide, time-left arc and end node.
- **Type:** Display Thin 88 sp.
- **Labels:** one folder tab per surface.
- **Accent:** green Pause and a running node. Magenta only on time's up.
- **Matrix defaults:** countdown `AC01` Plate, time's up `AT01` Rings out. Any style in any group can still be picked.

### B · Reference
- **Ground:** Sheet (light) or Plate (dark) with the 16 dp graph-paper grid.
- **Frame:** registration corners on every surface, including widgets and time's up.
- **Dial:** everything in A plus a numbered minute scale, 120 fine ticks, an inner dotted ring, a needle, a crosshair and 30° radial guides. Construction is drawn in Graphite Soft on Sheet and in magenta on Plate (the Two-Ink Rule).
- **Type:** Display Light 64 sp on a knocked-out box. Captions in brackets in `caption-b`.
- **Extra slots:** stacked header tabs, the caption row and the rule.
- **Unit picker:** chips on a flow line with nodes.
- **Widget:** a half-dial gauge with a needle; the time below at 34%.
- **Time's up:** a radar plate (above).
- **Matrix defaults:** countdown `BC01` Radar, time's up `BT01` Radar ping. Any style in any group can still be picked.

### C · Quiet
- **Ground and frame:** flat, no frame. Margins 32 dp, slot gaps 24 dp.
- **Dial:** a 1 dp ring at 60% plus the 2 dp time-left arc. Nothing else.
- **Type:** Display Thin 80 sp. No folder tabs on the timer; sections use plain labels.
- **Unit picker:** underlined text. **Actions:** one outline pill; Zero moves to the keypad.
- **Accent:** green as one 9 dp running dot only (at most 3% of a surface).
- **Rows:** one shortcut row on the timer screen.
- **Widget:** the time, one line, SET and a dot.
- **Time's up:** one breathing magenta ring.
- **Matrix defaults:** countdown `CC09` Changing digit, time's up `CT09` Fading zeros. Any style in any group can still be picked.

### Where B differs structurally, and how to handle it
A and C are mostly the same structure with parts switched off: C is a subset of A. B is a superset that adds things A and C don't have. There are six places where that matters:

1. **Extra slots (Frame, Caption row, Rule, stacked tabs, flow line).** *Handle it* with the slot model. The screen layout always declares every slot, and A and C leave B's slots empty at zero height. One layout, three fillings, so B doesn't need its own screen file.
2. **A background layer (the grid) and edge marks (corners).** A and C have nothing behind or around the content. *Handle it* by giving every surface a Ground and a Frame drawn by the theme: a no-op in A and C, and a grid painter and corner painter in B. Widgets use the same painters on their bitmap.
3. **A different time treatment** (Light 64 sp on a knocked-out box). *Handle it* as a theme token (display style plus "knockout: on/off"), not a different component. The dial always centres the time; B just asks for a box behind it.
4. **The widget layout changes** (a gauge above the time instead of a tab and a rule). This is the one real layout difference. *Handle it* by giving the widget renderer one layout per theme behind a shared interface, with the same tap zones, the same sizes and the same data in. Keep the gauge's tap area inside the time zone so B's widget behaves like A's.
5. **A second meaning for magenta** (construction on Plate). *Handle it* with the Two-Ink Rule: hairline, dashed and still in the countdown; solid and moving only at time's up.
6. **Busier matrix defaults.** B's styles light more LEDs. *Handle it* by keeping matrix style a separate setting, which it is today (`countdown_style`, `times_up_animation`). The theme only sets the default and never overrides a style the user picked. B's defaults must still keep the digits at 4095 and everything else at 1400 or lower, so the time stays readable.

Smaller differences:
- B has more text on every surface, so check the label sizes at a font scale of 1.3. If a caption row doesn't fit, the captions drop before anything else does.
- B's Sheet background makes Graphite Muted text 5.1:1 instead of 5.8:1, which still passes.

### Build order
**Build A first, then C, then B.**
- **A** is the foundation in its plainest complete form. Building it sets up everything the others reuse: the slot layout, the dial with switchable parts, the Compass font in the build, the theme tokens and the theme setting. Build those with B's empty slots and painters already declared, so B later only fills them in.
- **C** comes next because it's almost entirely switches and spacing on A. It's a cheap second theme that proves the theme setting works end to end, from Settings to the app, the widgets and the matrix.
- **B** comes last. It's the most new drawing (grid, corners, numbered scale, needle, captions, flow line, gauge widget, radar time's up), and it's the only theme with a different widget layout. By then, the slot system is tested on two themes.

## Motion

Motion is the same in every theme, unless a line here says otherwise. It works like a pen plotter: lines draw on, values step, and nothing bounces.
- **Draw-on:** guides, rings and dividers stroke along their path in 240–360 ms (`cubic-bezier(0.0, 0.0, 0.2, 1)`), staggered 40 ms in drawing order. In B, construction draws first, then the scales, then the arc.
- **Counting:** digits swap instantly each second. The arc and the needle step once a second (a 120 ms linear step).
- **State changes:** a 150 ms crossfade. Page transitions use Material shared-axis X (300 ms). **Changing theme:** a 300 ms crossfade of the whole screen, with no per-element animation.
- **Time's up:** synced to the alarm sound through `SoundSync`. A pulses rings outward, B spins a sweep and pings range rings, and C breathes one ring over 3.6 s.
- **Reduced motion:** when Android's animator duration scale is 0, draw-ons and pulses become instant cuts, B's sweep stops, and time's up shows a static magenta ring.

## Glyph Matrix

The rear matrix is a monochrome LED grid with values from 0 to 4095: 25 × 25 masked to a circle on the Phone (3), and 13 × 13 on the Phone (4a) Pro. Colour roles become brightness levels, the same in every theme:

| Role | Brightness |
| --- | --- |
| Ink (time, active stroke) | 4095 |
| Structure (ring, ticks, axes) | 1400 (the existing `DIM`) |
| Guides and construction | 500, often every other LED |
| Ground | 0 |

### Style picker

Settings keeps two pickers, **Countdown style** and **Time's up animation**, as it does today. Both list the same four groups in this order. **Any theme can use any style.** The theme only sets the default, and a style the user picked by hand stays when the theme changes. Previews of every style are in `docs/design/matrix-styles.html`.

**Classic** keeps twelve 2.3 styles for their behaviour and redraws them in the new style. Each keeps the same motion, the same shape and the same loop length as 2.3 (4 s, or 6 s for Totem, before sound sync). Their saved values stay the 2.3 names, so a user on one of them keeps it.

| Group | Countdown | Time's up |
| --- | --- | --- |
| **Classic** (from 2.3, redrawn) | Ring, Pie, Iris, Tide, Radar | Tide, Totem, Lattice, Moiré, Weave, Glyph, Knot |
| **Instrument** | `AC01` Plate, `AC02` Second hand, `AC05` Rule, `AC07` Closing guide, `AC08` Side scale | `AT01` Rings out, `AT05` Negative, `AT09` Heartbeat |
| **Reference** | `BC01` Radar, `BC05` Bar chart, `BC06` Oscilloscope, `BC09` Radar star, `BC10` Twin ladders | `BT01` Radar ping, `BT05` Equalizer, `BT07` Globe spin |
| **Quiet** | `CC09` Changing digit | `CT09` Fading zeros |

That's 16 countdown styles and 14 time's-up animations. Dropped: the 2.3 countdowns Spokes, Ticks, Orbit, Big, Spiral and Rings; the 2.3 time's-up animations Default, Contour, Kaleido and Pulse; and the 42 new candidates that weren't picked. A few names repeat (Radar is both Classic and `BC01`, and Tide is both a Classic countdown and a Classic time's-up animation), so the picker always shows the group with the name, and new styles save their ID (`BC01`), not their name.

**How Classic is redrawn:**
- **Countdowns:** Compass digits instead of the 2.3 square digits. Ring and Radar show MM:SS in 3 × 5 Compass digits with the time at 4095, Ring's draining band at 1400, and Radar's hand at 1400 over a field at 500. Pie, Iris and Tide fill their shape at 1400 and use 6 × 9 Compass digits: the digits are cut out (off) inside the shape and lit at 4095 outside it, which keeps 2.3's "numbers invert" behaviour.
- **Time's up:** the 2.3 shape maths is unchanged (`MorphEngine`). Only the drawing changes: shape edges at 4095, shape interiors at 1400, and a dashed guide ring at 500 behind everything.

**Defaults by theme:**

| Theme | Countdown | Time's up |
| --- | --- | --- |
| A · Instrument | `AC01` Plate | `AT01` Rings out |
| B · Reference | `BC01` Radar | `BT01` Radar ping |
| C · Quiet | `CC09` Changing digit | `CT09` Fading zeros |

A new install starts with its theme's defaults. Someone updating from 2.3 keeps their style if it's one of the twelve Classic ones. If it was dropped (for example Spokes or the old Default), they move to their theme's default.

### Drawing rules
- **Type:** new styles draw digits as Compass skeletons rasterised to one-LED strokes: 6 × 9 on the Phone (3), shown as MM over SS, and 3 × 5 for small layouts. They're hand-corrected, stored as fixed tables, and never anti-aliased. This applies to Classic too.
- **Readability floor:** in new styles, the time is always at 4095 and everything else at 1400 or lower whenever the time is shown. There are two deliberate exceptions. `CC09`'s digits rest at 500, and the digit that just changed flashes to 4095. In Classic Pie, Iris and Tide, the digits are cut out of the lit shape, so they read as dark one-LED strokes on 1400 while time remains. That's the 2.3 behaviour and it's weaker to read, so check it on the phone first.
- **Phone (4a) Pro (13 × 13):** each style needs a 13 × 13 version. Until one is drawn, a style falls back to one 2-digit number 7 LEDs tall (minutes, or seconds in the last minute).
- **Frame rate:** update only on change: once a second while counting, or at the animation's rhythm during time's up.

## Do's and Don'ts

### Do
- Make every line mean something: seconds, thirds, the set time, the time left, or a state.
- Build every screen from the shared slots, and let themes fill or empty them.
- Keep behaviour, tap zones and touch targets identical across themes.
- Check all six combinations (three themes, Paper and Plate) and the wallpaper-colour widget for every surface.
- Use the same Compass skeletons on screen, in widgets and on the matrix.

### Avoid
- **A separate screen or activity per theme.** Themes are data and painters on one layout.
- **Copying the reference packs:** their marks, labels ("SHAPES BUNDLE", "GOD ctrl", serial strings like `0-9-98P-18-76`), specific diagrams or paper scans. B borrows the kinds of elements, drawn new.
- **Decorative fake data:** captions, charts, serial numbers or coordinates that mean nothing.
- **Magenta as a signal outside time's up**, or B's magenta construction drawn solid, bold or moving.
- **Nothing's branding:** dot-matrix display type (NDot, Doto) on screen, Nothing's red, their wordmark style.
- **Leftovers from 2.3:** the isometric extrusion, the red Z dimension, seven-segment lettering, Space Mono labels, the half-and-half icon.
- **Shadows, gradients, glow, blur, glassmorphism, or paper grain textures.** B's grid is a ruled line, not a texture.
- **Uniform rounded-rectangle cards.** In-app cards chamfer; only pills and nodes are round.
- **Heavy type for the time**, condensed or italic styles, or lowercase.
- **A plain progress ring or filled progress bar as the main visual.**
- **Bouncy, springy or rolling-digit motion.**
- **Fill icons, emoji, or mixed icon sets.**
- **A theme that changes the app icon**, or one that overrides a matrix style the user picked by hand.
