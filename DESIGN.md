---
name: Parallax
description: A countdown timer drawn like a technical plate. Compass-built type, hairline diagrams, one signal colour.
colors:
  paper: "#E5E0D2"
  sheet: "#D4D3CC"
  graphite: "#272727"
  graphite-soft: "#37353B"
  graphite-muted: "#55534E"
  plate: "#161616"
  plate-raised: "#272727"
  plate-line: "#E2E2E2"
  plate-muted: "#909090"
  signal-green: "#7BAE40"
  alarm-magenta: "#DC31CA"
  alarm-magenta-ink: "#B02199"
typography:
  display:
    fontFamily: "Parallax Compass"
    fontSize: "88sp"
    fontWeight: 100
    lineHeight: 1
    letterSpacing: "0em"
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
  button-primary:
    backgroundColor: "{colors.signal-green}"
    textColor: "{colors.graphite}"
    typography: "{typography.title}"
    rounded: "{rounded.pill}"
    height: "56dp"
    padding: "0 32dp"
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

Status: **seed** (2026-11-28). It's written before any redesigned screen exists, from the owner's reference images (`docs/design/widgets/`, `docs/design/fonts/`, `docs/design/app-icons/`) and the Parallax Compass typeface (`tools/make_font.py`). Once the first screens are built, re-derive it from the shipped result (`/impeccable document`). Where a rule here and a built screen disagree, settle it with the owner. Don't quietly let either one win.

## Overview

**Creative North Star: "The Instrument Plate"**

Parallax looks like a plate from an engineering handbook that keeps time. The time is the specimen, drawn in Parallax Compass, and everything around it is the apparatus of a technical drawing: hairline rules, tick-marked dials, guide circles, node-and-pill flow lines, small tracked labels on cut-corner folder tabs. The sheets are calm and sparse, with flat paper, one ink and a single signal colour. Density comes from fine line work, never from fills or effects.

Every diagram element carries real data. A tick is a second, a third or a minute, a guide circle is the set duration, and a node is a state. The references are full of decorative serial numbers and fake charts, and Parallax doesn't copy that habit. It borrows only the drawing language.

The system has two sheets, the same drawing on two media. **Paper** (light) is cream drafting paper with graphite ink, from the font and diagram sheets. **Plate** (dark) is a black plate with white line, from the engineering plates. Magenta, the plates' second ink, is kept for the one urgent moment: time's up.

**Key characteristics:**
- Line, not mass. Strokes run 1–2 dp. The one large solid is the app icon.
- Built geometry: circles, ellipses, straight lines, 45° chamfers. No freehand curves and no blobs.
- One accent per screen: signal green for go, alarm magenta for time's up, never both.
- Labels are small, tracked capitals in Parallax Compass, often sitting on a folder tab.
- Flat. No shadows, no gradients, no glow, no texture.

## Colors

Two neutral grounds with one ink each, plus one working accent and one alarm accent. All values were sampled from the reference images, then adjusted only where text contrast required it.

### Primary
- **Signal Green** (#7BAE40): the go colour, sampled from the tabs and dots in the font sheets. Use it for the Start button fill, the running-state node, the selected dial unit, and the app icon's background. It's a fill and line colour only: on paper it measures 2.0:1, so **never put green text on paper**. Graphite on green is 5.7:1 and fine. On plate, green lines and text read at 6.9:1. When the owner picks a wallpaper colour for widgets, that colour replaces Signal Green and nothing else.

### Secondary
- **Alarm Magenta** (#DC31CA): the engineering plates' second ink. Use it only for time's up: the alert page, the alarm notification accent, and the widget while it's ringing. On plate it's 4.6:1, fine for text and lines.
- **Alarm Magenta Ink** (#B02199): the same magenta deepened for paper, where it's 4.5:1. Use it on paper only, not on Sheet (4.0:1).

### Neutral
- **Paper** (#E5E0D2): light-theme background, from the cream of the font sheets.
- **Sheet** (#D4D3CC): the cooler grey paper of the diagram sheets. Use it for the second layer in light theme: the back folder of a stack, inset panels, the keypad well.
- **Graphite** (#272727): light-theme ink for text, lines, tabs and selected chips (11.3:1 on Paper). It's also the raised surface in dark theme (see Plate Raised).
- **Graphite Soft** (#37353B): the charcoal of the icon sheets. Use it for secondary line work in light theme, like dial ticks and guide circles, when Graphite would be too loud.
- **Graphite Muted** (#55534E): secondary text on Paper (5.8:1) and on Sheet (5.1:1). Use it for SET values, hints and captions.
- **Plate** (#161616): dark-theme background, from the engineering plates.
- **Plate Raised** (#272727): dark-theme cards, the folder in front, the keypad well.
- **Plate Line** (#E2E2E2): dark-theme ink for text and line work (14:1 on Plate).
- **Plate Muted** (#909090): secondary text in dark theme (5.7:1 on Plate, 4.7:1 on Plate Raised).

### Named Rules
**The One Signal Rule.** A screen or widget shows at most one accent. Green means ready or running, and magenta means time's up. When the alarm rings, magenta replaces green; the two never appear together.

**The Ink Budget Rule.** Accent covers at most about 10% of any surface. Everything else is ground and one ink.

**The No-Green-Text Rule.** Green is never text on Paper or Sheet. Green labels exist only on Plate.

## Typography

**Display, headline, title and label font:** Parallax Compass (`app/assets/fonts/ParallaxCompass-*.otf` once wired in; see CLAUDE.md). It comes in Thin 100, Light 300, Regular 400, Bold 700 and Black 900. It has capitals, tabular figures and `: . - / '` only. Lowercase input renders as capitals.
**Body font:** not chosen yet. Until it is, use the system `sans-serif` (Roboto) for sentences.

**Character:** a wide, round, compass-built face. Thin weights at large sizes read as drafting line work. Regular, tracked wide at small sizes, reads as stencilled plate labels.

### Hierarchy
- **Display** (Thin 100, 88 sp, line height 1): the time on the timer screen and the Time's up page. Use Light 300 when the face sits on a busy dial. Never use Bold or Black for the time; it stops being line work.
- **Headline** (Light 300, 32 sp, 1.1): page titles such as TIME'S UP or SETTINGS, and the time in sub-displays.
- **Title** (Regular 400, 18 sp, 1.3, tracking 0.12 em): settings row titles and button text such as START.
- **Label** (Regular 400, 12 sp, 1.3, tracking 0.16 em, all capitals): units (HR MIN SEC), LEFT and SET, tab labels, captions, the notification title. The minimum is 11 sp.
- **Body** (sans-serif 400, 14 sp, 1.45, at most 60 characters a line): setting descriptions and any sentence. Parallax Compass is never used for sentences.

**Widget sizes:** fit the time to the card instead of using a fixed sp. Compass Light, with the time's cap height at about 38% of the card's height on 2×2, 55% on 2×1 and 50% on 1×1. Labels stay at 11–12 sp.

### Named Rules
**The Tab Label Rule.** A label that names a section sits on a folder tab, written as `- LABEL -` with the dashes in the same face.

**The Tabular Rule.** Times always use the default tabular figures. Never kern or proportion them; the time must not move as it counts.

**The Weight Ladder Rule.** The bigger the text, the thinner the weight: 88 sp Thin, 32 sp Light, 18 sp and below Regular. Bold and Black are for the app icon wordmark and single-glyph emphasis only.

## Layout

- **Grid:** a 4 dp base. Use 4, 8, 12, 16, 24, 32 and 48 dp, with 24 dp screen margins and 16 dp gaps inside cards.
- **Composition:** one specimen per screen, the time, centred on its dial with generous empty paper around it. Apparatus (chips, labels, keypad) sits along the edges, aligned to a shared baseline or a vertical rule, the way captions sit along the edge of a plate.
- **Rules as structure:** sections are divided by a 1 dp hairline in Graphite Soft or Plate Muted, or by a dashed rule (4 dp dash, 4 dp gap). Hairlines replace boxes and backgrounds; never wrap a group in a card just to group it.
- **Touch:** every target is at least 48 × 48 dp with 8 dp between targets, as Android requires. A thin visual element such as a node or tick gets an invisible 48 dp target.
- **Insets:** go edge to edge, applying system-bar, cutout and IME insets. The dial never sits under the status bar.

## Elevation & Depth

Flat. There are no shadows anywhere, including widgets, sheets and dialogs. Depth comes from two things:
1. **Folder stacks:** up to three cut-corner sheets offset by 8 dp vertically, the front sheet in Paper (or Plate Raised) and the ones behind in Sheet (or Graphite Soft). Use them for the settings pages and the widget colour picker.
2. **Tone:** Paper over Sheet, Plate Raised over Plate. Never more than two tones on one surface.

**The Flat Plate Rule.** If something needs a shadow to separate it, it needs a hairline or a tone step instead.

## Shapes

- **The chamfer is the signature corner.** Folder tabs and in-app cards cut their corners at 45°: 10 dp on tabs, 16 dp on cards, 6 dp on small badges. A card chamfers one or two corners, at the tab end, and keeps the rest square. This is drawn as a path; it's not a rounded corner.
- **Pills and nodes come from the flow diagrams.** Chips are full pills with a 1.5 dp outline. Selected chips fill with Graphite (Plate Line in dark theme). State nodes are 8–12 dp open circles with a 1.5 dp stroke, filled when active.
- **Widgets** use the launcher's corner radius (`system_app_widget_background_radius`), because Android draws that frame. The chamfer appears inside the widget on its label tab, not on its outer edge.
- **Line weights:** 1 dp hairline (rules, guides, ticks), 1.5 dp structure (chips, nodes, icons, dial ring), 2 dp emphasis (the current-unit arc, a focused outline). Nothing heavier except type.
- **Guides:** construction circles and ellipses are dashed 1 dp lines in Graphite Soft or Plate Muted, with a small + marking each centre. Use them around the time on the dial, never as background decoration.

## Components

- **Dial:** a 1.5 dp ring with 60 one-second ticks (1 dp, 6 dp long), with longer 12 dp ticks at each third. The set duration is a dashed guide circle and the time left is a solid 2 dp arc. Units are picked with node chips beneath it.
- **Unit chip (HR / MIN / SEC):** a node chip, 48 dp tall, in Label type. The selected chip fills with Graphite, and the unit being typed shows a Signal Green node at its left.
- **Start button:** a Signal Green pill, 56 dp tall, with Graphite Title text. It's the only filled colour on the timer screen. Its disabled state is a 1.5 dp Graphite Soft outline with Graphite Muted text.
- **Keypad:** digits in Compass Light at 28 sp in a 3 × 4 grid of 64 dp cells on Sheet, separated by hairlines rather than per-key backgrounds.
- **Settings rows:** a Title, Body text in Graphite Muted, and a Material switch themed to Graphite and Signal Green, with 16 dp vertical padding and a hairline between rows. Grouped under folder tabs.
- **Time's up page:** on Plate in both themes, with the time or 00:00 in Display, Alarm Magenta guide rings and a hint in Label type (PICK UP TO DISMISS).
- **Widgets:** the time in Compass Light over a hairline dial or rule, with LEFT and SET as Label type on a cut-corner tab. Tap zones are unchanged by the redesign: the time toggles, the rest opens the app, and the 1×1 toggles anywhere.

### Iconography
- **UI icons:** monoline, 1.5 dp stroke on a 24 dp grid with a 2 dp safe margin, flat ends and round joins. They're built from circles, arcs and straight lines only, the same construction as Compass. A diagram-style icon may end a stroke in an open node. No filled glyph icons, and no Material Symbols mixed in.
- **App icon:** a single solid geometric mark in Graphite Soft (#37353B) on a Signal Green background, like the icon references: built from circles and 30°/45° divisions, readable at 48 px, with no line work under 2 px at that size. It has a monochrome layer for Android's themed icons. It doesn't use dot-matrix motifs, which read as Nothing's branding.
- **Notification icon:** the app icon's silhouette as a single flat white shape on transparent, with no internal detail thinner than 2 dp at 24 dp.

## Motion

The motion is a pen plotter, not a physics engine: lines draw on, values step, and nothing bounces.

- **Draw-on:** guides, rings and dividers appear by stroking along their path, in 240–360 ms with the standard decelerate curve (`cubic-bezier(0.0, 0.0, 0.2, 1)`), staggered 40 ms in drawing order.
- **Counting:** digits swap instantly each second, with no slide, roll or fade. The time-left arc steps once a second (it isn't continuous), and the step itself takes 120 ms linear.
- **State changes:** start, pause and reset crossfade the affected chips over 150 ms. Page transitions use Material shared-axis X (300 ms).
- **Time's up:** magenta guide rings redraw outward from the time in pulses synced to the alarm sound (the existing `SoundSync`), and the time blinks at the same rhythm. Pulse speed follows the sound, not a fixed timer.
- **Reduced motion:** when Android's animator duration scale is 0, every draw-on and pulse becomes an instant cut. The alarm still shows a static magenta ring.

## Glyph Matrix

The rear matrix is a monochrome LED grid with values from 0 to 4095: 25 × 25 masked to a circle on the Phone (3), and 13 × 13 on the Phone (4a) Pro. Colour roles become brightness levels:

| Role on screen | On the matrix |
| --- | --- |
| Ink (time, active stroke) | 4095 (full) |
| Signal / current unit | 4095, blinking at 1 Hz while paused |
| Structure (dial ring, ticks) | 1400 (the existing `DIM`) |
| Guides (dashed construction circles) | 500, every other LED on the path |
| Paper / Plate | 0 (off) |

- **Type:** the digits are the Compass skeletons from `make_font.py`, rasterised to one-LED strokes. On 25 × 25, each digit is 9 LEDs tall and 5–6 wide, two digits a row, MM over SS (HH:MM above an hour). On 13 × 13, show one 2-digit number 7 LEDs tall: minutes, or seconds in the last minute. Hand-correct each rasterised digit until its bowls read round, and save the bitmaps as fixed tables. Don't rasterise at run time.
- **No anti-aliasing inside type.** Grey LEDs inside a digit look like flicker. Intermediate brightness is only for structure and guides.
- **Dial on the matrix:** the outer ring of the circular mask shows time left as lit structure LEDs, sweeping like the on-screen arc and stepping once a second.
- **Nodes don't translate:** open-circle terminals and chamfers have no meaning at one-LED resolution, so leave them out on the matrix. The Compass bowls and the dial carry the identity.
- **Time's up:** guide rings expand outward from the centre at 500, with the time at 4095 between pulses, synced to `SoundSync` as above. Keep it monochrome and geometric: rings, arcs and the digits. Never use pictograms or scrolling text.
- **Frame rate:** update only when something changes: once a second while counting, or at the animation's own rhythm during time's up.

## Do's and Don'ts

### Do
- Make every line mean something: seconds, thirds, the set time, the time left, or a state.
- Keep the time the largest and thinnest thing on any surface.
- Use folder tabs with `- LABEL -` to name sections, and hairlines to divide them.
- Use the same Compass skeletons on screen, on widgets and on the matrix.
- Check both sheets, Paper and Plate, for every surface, plus the wallpaper-colour widget variant.

### Avoid
- **Copying the reference packs:** their marks, labels ("SHAPES BUNDLE", "GOD ctrl", the `0-9-98P-18-76` serial strings), specific diagrams or paper scans. Parallax borrows the language, not the assets.
- **Decorative fake data:** charts, serial numbers or coordinates that mean nothing.
- **Nothing's branding:** dot-matrix display type (NDot, Doto) on screen, Nothing's red, their wordmark style. The matrix is Nothing's hardware; the drawing language is Parallax's.
- **Leftovers from 2.3:** the isometric extrusion, the drafting-red Z dimension, seven-segment lettering, Space Mono labels, the half-and-half icon.
- **Shadows, gradients, glow, blur, glassmorphism, or paper grain textures** in the app or widgets.
- **Uniform rounded-rectangle cards** everywhere. In-app cards chamfer; only pills and nodes are round.
- **Green and magenta on the same screen**, green text on Paper, or magenta for anything except time's up.
- **Heavy type for the time** (Bold or Black), condensed or italic styles, or lowercase (Compass has none).
- **A plain progress ring or filled progress bar as the main visual.** Time left is an arc on a measured dial.
- **Bouncy, springy or rolling-digit motion.**
- **Fill icons, emoji, or mixed icon sets.**
