---
name: Parallax
description: A countdown timer drawn as an isometric engineering drawing, from the app's screens to its home-screen widgets.
colors:
  pad: "#EEF2F3"
  ink: "#1F2427"
  grid: "#A9D3E0"
  back: "#7FB3C4"
  acc: "#D64B2A"
  acc-text: "#B14329"
  sub: "#4E585C"
  faint: "#A8ACAE"
  rule: "#676C6E"
  alarm: "#D62E2E"
  pad-dark: "#14191B"
  ink-dark: "#E9EEF0"
  grid-dark: "#24434D"
  back-dark: "#4F8797"
  acc-dark: "#FF7A52"
  acc-text-dark: "#FF7A52"
  sub-dark: "#A3ADB2"
  faint-dark: "#656A6C"
  rule-dark: "#9EA3A5"
  alarm-dark: "#FF5A5A"
typography:
  title:
    fontFamily: "Space Mono, monospace"
    fontSize: "24px"
    fontWeight: 700
    lineHeight: 1
  keypad:
    fontFamily: "Space Mono, monospace"
    fontSize: "28px"
    fontWeight: 700
    lineHeight: 1
  name:
    fontFamily: "Space Mono, monospace"
    fontSize: "18px"
    fontWeight: 700
    lineHeight: 1
  row-title:
    fontFamily: "Space Mono, monospace"
    fontSize: "15px"
    fontWeight: 700
    lineHeight: 1
  button:
    fontFamily: "Space Mono, monospace"
    fontSize: "15px"
    fontWeight: 700
    lineHeight: 1
    letterSpacing: "0.25em"
  value:
    fontFamily: "Space Mono, monospace"
    fontSize: "14px"
    fontWeight: 400
    lineHeight: 1
  body:
    fontFamily: "Space Mono, monospace"
    fontSize: "12px"
    fontWeight: 400
    lineHeight: 1.3
  table-label:
    fontFamily: "Space Mono, monospace"
    fontSize: "12px"
    fontWeight: 700
    lineHeight: 1
    letterSpacing: "0.15em"
  group-label:
    fontFamily: "Space Mono, monospace"
    fontSize: "11px"
    fontWeight: 700
    lineHeight: 1
    letterSpacing: "0.18em"
rounded:
  button: "12px"
  pill: "999px"
spacing:
  hair: "4px"
  xs: "8px"
  sm: "12px"
  md: "16px"
  gutter: "24px"
  grid: "16px"
components:
  button-primary:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.pad}"
    typography: "{typography.button}"
    rounded: "{rounded.button}"
    height: "56px"
  button-outlined:
    backgroundColor: "{colors.pad}"
    textColor: "{colors.ink}"
    typography: "{typography.button}"
    rounded: "{rounded.button}"
    height: "56px"
  button-outlined-disabled:
    backgroundColor: "{colors.pad}"
    textColor: "{colors.faint}"
    rounded: "{rounded.button}"
    height: "56px"
  button-alarm:
    backgroundColor: "{colors.alarm}"
    textColor: "{colors.pad}"
    typography: "{typography.button}"
    rounded: "{rounded.button}"
    height: "56px"
  segment-selected:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.pad}"
    rounded: "{rounded.button}"
    height: "44px"
  segment:
    backgroundColor: "{colors.pad}"
    textColor: "{colors.ink}"
    height: "44px"
  row-ruled:
    textColor: "{colors.ink}"
    typography: "{typography.row-title}"
    padding: "16px 0"
    height: "64px"
  table-row:
    textColor: "{colors.sub}"
    typography: "{typography.table-label}"
    height: "52px"
  swatch-group-label:
    textColor: "{colors.sub}"
    typography: "{typography.group-label}"
  switch:
    backgroundColor: "{colors.ink}"
    rounded: "{rounded.pill}"
    width: "52px"
    height: "30px"
  radio:
    textColor: "{colors.acc}"
    rounded: "{rounded.pill}"
    size: "20px"
  icon-button:
    backgroundColor: "{colors.pad}"
    textColor: "{colors.ink}"
    rounded: "{rounded.button}"
    size: "48px"
---

# Design System: Parallax

## Overview

**Creative North Star: "The Isometric Pad"**

Every surface of Parallax is the same sheet of drafting paper. The app's screens and the home-screen widgets share one ground, a pad ruled with a ±30° isometric grid, and one set of drafting colours: graphite ink for lettering and front edges, pale blue for back edges and secondary lines, and a single drafting red for whatever is picked, dragged or measured. The time is drawn the way an engineer would draw a solid: seven-segment lettering as hairlines, extruded into the page by how much time is left, with a red Z dimension measuring that depth. As the timer runs, the digits flatten into the paper.

The world is calm, technical and dense without being busy. There are no cards, no shadows and no tinted panels. Structure comes from lines and space: hairline rules under rows, an ink outline on buttons, and plain gaps between groups of rows. The one filled shape on a screen is the primary action, filled with ink. Space Mono carries every word, so the drawing reads like a labelled plan, not a phone settings page.

The rear Glyph Matrix appears inside the drawing as a round disc of ink dots on the pad, never as glowing LEDs on black. It is the same drawing whether the phone is in the light or dark theme, and the wallpaper-picked widget colour retints the blues and the red so the app and the widgets stay one drawing.

**Key Characteristics:**
- One ground everywhere: pad colour ruled with a 16dp isometric grid, anchored to the top-left.
- Lines, not boxes: ruled rows and outlined buttons; one ink-filled primary per screen.
- One drafting red, reserved for the picked unit, the dial handle, the Z dimension, picked radios and the dim-level scale.
- The time as an extruded seven-segment wireframe whose depth is the time left.
- Space Mono in two weights for all text; no dot-matrix display face on the screens.
- Every control drawn on the canvas: icons, switch, radio, slider, matrix.

## Colors

A cool graphite-on-paper drafting palette: a neutral pad and ink, two non-repro blues, and one warm red. All values in the frontmatter are the default (no widget colour) light theme, with `-dark` siblings for the dark theme.

### Primary
- **Drafting Red** (`acc`, light / `acc-dark`): the one accent. The picked unit label and its 2dp underline, the dial handle (a ring that fills while dragging), the Z dimension line and its end ticks, a picked radio, and the filled part of the dim-level scale. Never used for body text at its raw value (see the Readable Red Rule).
- **Red as Text** (`acc-text`, light / `acc-text-dark`): the red stepped toward ink until it reaches 4.5:1 on the pad. Used for small red text only: the picked HR / MIN / SEC label, the "Z" label, "PLAYING". In the default dark theme the raw red already passes, so the two match.

### Secondary
- **Back-Edge Blue** (`back`): back edges and connectors of every extruded solid, the disc's depth circle and tangents, and unlit ticks on the dial ring.
- **Non-Repro Grid Blue** (`grid`): the isometric ruling of the ground (drawn at alpha 170 dark / 140 light), unlit matrix dots, and the press ripple (grid at 40% alpha).

### Neutral
- **Pad** (`pad`): the page. Also the fill inside outlined buttons, the matrix disc and the switch track when off.
- **Graphite Ink** (`ink`): titles, row titles, values, front edges of the time, lit matrix dots, outlines of buttons, the filled primary.
- **Secondary Ink** (`sub`): row explanations, table labels, swatch group labels, chevrons, the off-state switch knob, unpicked radio rings, the paused state. Set at 4.5:1 or better on the pad.
- **Faint Ink** (`faint`, ink mixed 62% dark / 66% light toward pad): digits not typed yet, disabled outlines and labels, a disabled switch.
- **Rule** (`rule`, ink mixed 35% toward pad): the hairline under every ruled row.
- **Alarm Red** (`alarm`): time's up and errors only. Fills the primary at time's up, colours the lit dial ticks and pulses the matrix (alpha 0x48 on the off beat). It never retints.

### The widget colour retint
When a colour is picked in Settings › Widget colour, its hue `h` and saturation become the drawing's tint, with `s = clamp(saturation + 0.15, 0.45, 0.75)`:

| Role | Light (HSL) | Dark (HSL) |
| --- | --- | --- |
| pad | h, 0.18, 0.95 | h, 0.15, 0.09 |
| grid | h, 0.45, 0.80 | h, 0.35, 0.24 |
| back | h, s, 0.62 | h, s, 0.48 |
| acc | h, s, 0.40 | h, s, 0.66 |

Ink, sub, faint, rule and alarm are fixed or derived, so legibility never depends on the wallpaper. `acc-text` is recomputed from the retinted red, and every screen redraws when the theme or the colour changes.

### Named Rules
**The One Red Rule.** The drafting red marks the one thing being picked, dragged or measured. If two reds on a screen mean different things, one of them is wrong. Time's up uses Alarm Red, which is a separate token.

**The Readable Red Rule.** Red as small text always uses `acc-text`, stepped toward ink in tenths until it reaches 4.5:1 on the pad. Lines and shapes may use the raw red.

**The Retint, Not Repaint Rule.** The widget colour moves pad, grid, back and red; it never touches ink, secondary ink or alarm.

## Typography

**Body Font:** Space Mono (regular and bold), bundled, falling back to the system monospace.
**Display:** none. The large time is not type; it is drawn seven-segment geometry (see Components).

**Character:** a monospaced drafting hand. Bold for names and actions, regular for values and explanations, tracked caps for labels that sit on the drawing like annotations. All sizes are sp, with font padding turned off.

### Hierarchy
- **Title** (700, 24sp): the page title in the header row, single line, ellipsised.
- **Keypad** (700, 28sp): the typing keypad's digits.
- **Name** (700, 18sp): the name beside a matrix preview (countdown style, time's-up animation).
- **Row title** (700, 15sp): the title of a ruled row, fold or toggle.
- **Button** (700, 15sp, tracked 0.25em for START, 0.2em for the keypad's SET / CANCEL): button labels in caps. Segmented options use 13sp tracked 0.15em; the preview's PLAY uses 12sp tracked 0.15em.
- **Value** (400, 14sp): the current choice at the right of a table row or fold head.
- **Body** (400, 12sp, line spacing 1.3): row explanations, the hint line, notes, wallpaper-colour messages.
- **Table label** (700, 12sp, tracked 0.15em, caps): FACE / ALERT on the timer table and HR / MIN / SEC under the time.
- **Group label** (700, 11sp, tracked 0.18em, caps): names a swatch grid on Widget colour (FROM YOUR WALLPAPER, PLAIN). Small annotations (PLAYING, scale ends, the preview's mode) also sit at 11sp.

### Named Rules
**The One Typeface Rule.** Space Mono is the only face on the screens. The dot-matrix look belongs to the Glyph Matrix drawing, not to the text.

**The Annotation Rule.** Caps with tracking are for labels that annotate the drawing (table labels, unit labels, swatch group labels, button labels). Sentences stay in sentence case.

## Layout

A single column on the ruled ground, with a 24dp side gutter added to the system-bar and cutout insets, 16–20dp above the header and 24dp at the foot. The isometric ruling repeats every 16dp, anchored to the top-left of the screen so it does not shift between pages.

- **Header:** a drawn back arrow in a 48dp target (pulled 14dp into the gutter so the arrow aligns with the text edge), then the title. The timer screen puts an outlined 48dp settings button on the right instead.
- **Rows:** full-width ruled rows. Plain rows are at least 64dp tall with 16dp vertical padding; toggle rows 72dp; animation rows 68dp; fold heads 64dp; timer table rows and sound rows 52dp. Titles and their explanation sit 4dp apart; a trailing control sits 16dp from the text.
- **Groups:** groups of settings rows are separated by a plain 16dp gap between ruled rows. There are no headings over groups of rows.
- **Timer screen:** the dial is square, up to 340dp and no wider than the column, shrinking to fit short screens (never under 200dp). The extruded time spans the width below it. A two-row ruled table sits 16dp lower. A flexible spacer pushes the controls down: reset (64 × 56dp), START (up to 190 × 56dp, narrower on small screens) and 00 (64 × 56dp), 12dp apart, with a single-line hint 16dp below.
- **Keypad:** slides up over the foot on the same ground, under a 1dp ink edge; 4 rows of 60dp keys, then a full-width 56dp SET / CANCEL button 12dp below.

## Elevation & Depth

Flat. There are no shadows, no elevation and no tonal layering anywhere on the screens. Depth exists only inside the drawing, as isometric projection: an extruded solid is drawn as its front face in ink, its back face offset by (0.866 d, −0.5 d) in back-edge blue, and connectors between them in thinner blue. The depth `d` is a value, not a style: it is the time left.

### Named Rules
**The Drawn Depth Rule.** Depth is drawn with isometric lines and always means something (time left). Nothing on the screens is lifted with a shadow or a raised surface.

**The Hairline Weights Rule.** Line weight carries the hierarchy: ground ruling 0.6dp, row rules 0.8dp, the keypad edge 1dp, button and switch outlines 1.2dp, radio rings 1.4dp, icons 1.8dp, the time's front edges about a tenth of the digit height. Heavier means nearer.

## Shapes

Rectangles with 12dp corners for anything pressable that holds a label (buttons, the segmented control and its selected segment, the settings button). Pill ends only on the switch track. Circles for the matrix disc, the dial handle, radios and the slider knob. Row separators are straight hairlines with no corners at all. Icon strokes use square caps and mitre joins, so even the curved icons end in drafting-pen corners.

## Components

### Buttons
Drawn, not raised: an ink outline or a solid ink fill on the pad.
- **Shape:** 12dp corners, 56dp tall in the timer foot and keypad.
- **Primary:** filled with ink, label in pad colour, bold caps tracked wide. One per screen: START (or PAUSE / RESUME / DISMISS), the keypad's SET, the preview's PLAY. At time's up the primary fills with Alarm Red.
- **Outlined:** pad fill, 1.2dp ink outline, ink label or drawn icon (reset, 00, settings, STOP while playing).
- **Disabled:** the outline and label drop to faint ink; an empty timer shows START outlined in faint ink instead of filled.
- **Press:** a ripple in grid blue at 40% alpha, clipped to the shape.

### Segmented control
- **Style:** an outlined 12dp container with 4dp inner padding; options 44dp tall, 6dp apart, bold caps 13sp tracked 0.15em.
- **State:** the selected option is a filled ink segment with a pad-coloured label; others are bare ink labels with a press ripple. Used for Theme (PHONE / LIGHT / DARK) and the Time's up sound source tabs.

### Ruled rows (the list form)
- **Style:** transparent over the ground, with a 0.8dp rule along the bottom. No box, no fill, no corner.
- **Content:** bold 15sp title, 12sp secondary-ink explanation below, then a trailing chevron, switch, radio or value. The whole row is the tap target and carries the spoken description.
- **Timer table:** the same rule with a top rule above the first row; tracked caps label left (FACE, ALERT), the current value right in 14sp ink, then a chevron.

### Swatch group labels (Widget colour)
Bold 11sp caps in secondary ink, tracked 0.18em, with no line. Each names the swatch grid directly below it (FROM YOUR WALLPAPER, PLAIN). This is a label for a grid of swatches only, not a header over ruled rows.

### Folds (Time's up)
A ruled 64dp head row: bold title left, the current pick in 14sp secondary ink right, then a chevron that points down while closed and up while open. Tapping the head shows or hides the body below (the animation list, the sound list). The head announces "expanded" or "collapsed".

### Drawn icons
Hairline icons drawn on a 24-unit grid at 1.8dp, square caps, mitre joins: back arrow, chevron (in secondary ink), gear (two circles and eight 2.4dp teeth), reset (a 290° arc with an arrowhead), delete (a key-cap outline with an ×). Play and stop are the only filled glyphs. Every interactive icon sits in a 48dp target.

### Switch
52 × 30dp. Off: a pad-filled pill with a 1.2dp ink outline and a small secondary-ink knob on the left. On: the track fills with ink and a pad-coloured knob sits on the right. Disabled: the ink becomes faint ink. The row speaks for it.

### Radio
20dp. Unpicked: a 1.4dp secondary-ink ring. Picked: the ring turns drafting red with a 4.5dp red centre.

### Dim-level scale (Time's up)
A drafting scale rather than a slider track: a 1dp ink rule with a tick every 10% (longer every 50%), a 3dp red line from the start to the knob, and a pad-filled knob with a 2.2dp red ring.

### The extruded time (signature)
The time HH:MM:SS drawn as seven-segment hairlines on the isometric grid. Front edges in ink (digits not yet typed in faint ink), back edges and connectors in back-edge blue; extrusion depth is 0.6 × digit height × the fraction of time left. To the right, a red Z dimension line with end ticks measures the depth, labelled "Z" in red text. HR / MIN / SEC sit under their digit pairs in tracked bold caps; the picked unit is red with a 2dp, 44dp-wide red underline. Each pair is its own tap target. Paused, the ink drops to secondary ink; at time's up it turns Alarm Red and pulses.

### The dial and the matrix (signature)
The Glyph Matrix preview is a disc: pad fill, ink outline, and each LED drawn as a dot from grid blue (off) to ink (full), with even a dim LED lifted to at least 35% so it reads against an unlit one. Behind it, a back-blue circle and two tangents extrude the disc by the time left. A ring of 30 ticks surrounds it like a protractor: lit ticks in ink (2.6 units), unlit in back-edge blue (1.4 units), every fifth longer. While setting, a red ring handle rides the ticks and fills while dragged. The same disc, at 140dp or 48dp, previews countdown styles and time's-up animations.

### The widgets
The home-screen widgets are the same drawing on a rounded or round pad with a 10-unit ruling: the extruded time with its Z dimension and a LEFT / SET ruled table on the 2×2, time and SET on the 2×1, one extruded number with its unit on the 1×1.

## Do's and Don'ts

### Do:
- **Do** put every screen on the ruled pad ground, with the 16dp isometric ruling anchored to the top-left.
- **Do** separate content with 0.8dp rules under full-width rows, not with cards or panels, and separate groups of rows with a plain 16dp gap.
- **Do** give each screen at most one ink-filled primary; every other button is a 1.2dp ink outline with 12dp corners.
- **Do** keep the drafting red for the picked, dragged or measured thing, and use `acc-text` whenever the red is small text.
- **Do** draw controls and icons as hairlines on the canvas, with square caps and mitre joins.
- **Do** draw the Glyph Matrix as ink dots on a pad disc, and depth as isometric extrusion that means time left.
- **Do** derive pad, grid, back and red from the widget colour with the HSL rules above, and keep ink and alarm fixed.

### Don't:
- **Don't** use shadows, elevation or tinted surface panels; the drawing is flat paper.
- **Don't** put rounded grey cards on a black Material screen, which is the look this world replaced.
- **Don't** set titles or labels in a dot-matrix display face; the dots belong to the matrix drawing.
- **Don't** introduce a second accent colour, or use Alarm Red for anything but time's up and errors.
- **Don't** use icon-font or emoji glyphs; icons are drawn paths.
- **Don't** put small-caps headings over groups of rows; the gap does that job.
