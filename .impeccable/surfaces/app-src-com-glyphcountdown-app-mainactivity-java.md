---
version: 1
slug: "app-src-com-glyphcountdown-app-mainactivity-java"
primary_target: "app/src/com/glyphcountdown/app/MainActivity.java"
related_targets: ["app/src/com/glyphcountdown/app/DialView.java","app/src/com/glyphcountdown/app/SettingsActivity.java","app/src/com/glyphcountdown/app/TimesUpActivity.java","app/src/com/glyphcountdown/app/CountdownStyleActivity.java","app/src/com/glyphcountdown/app/WidgetColourActivity.java","app/src/com/glyphcountdown/app/Palette.java"]
---

# App screens: timer and settings (Matrix Dial)

Scope: the timer screen (MainActivity + DialView) and every settings page (Settings, Time's up, Countdown style, Widget colour). Visitor mode: Operate (set a time fast, start it, change a setting). Audience: Nothing Phone owners who chose Parallax for its customisation. Constraints: plain Android Views, no Gradle; light and dark themes; colours retint from the wallpaper hue picked in Widget colour; all current functions stay (drag to set, tap a unit to type, keypad, 00, flip to start, every setting).

## Direction contract

THESIS: The app is the same drafting pad as the widgets: the Glyph Matrix preview is a wireframe disc you drag round like a dial, and the time under it is the widgets' extruded seven-segment solid, depth = time left. Refuses the black Material screen with rounded grey cards and dot-font titles.

OWN-WORLD: Isometric Pad: pad ground (#EEF2F3 / dark #14191B) ruled with a ±30° grid (#A9D3E0 / #24434D), graphite ink (#1F2427 / #E9EEF0), pale-blue back edges (#7FB3C4 / #4F8797), one drafting red (#D64B2A / #FF7A52) for the picked unit, handle and Z dimension. Widget colour retints grid, back edges and red. Space Mono throughout; hairline rules instead of cards; 12 dp-radius outlined buttons, one filled ink primary.

STORY: The owner sees the matrix preview and 1:17:00 at once, drags round the disc or taps MIN to type, presses Start, and finds every setting as a ruled row in the same drawing.

FIRST VIEWPORT: Top: "Timer" left, outlined settings button right. Disc ~60% of width centred, 30 tick ring with red handle, extruded by the time left. Under it the extruded time across the width with a red Z, HR / MIN / SEC labels under their digits, the picked one red and underlined. Ruled table FACE / ALERT. Foot: reset, filled START, 00; hint line.

FORM: Matrix Dial, grounded list position 4 (dealt lead, first hand), kept through a bolder re-roll and picked; seed: seed:bd0a35d80264bf73.

FINISH: unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance
