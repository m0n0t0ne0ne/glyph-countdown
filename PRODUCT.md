# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

Owners of a Nothing Phone (3) or Phone (4a) Pro who chose the phone for its design and its rear Glyph Matrix, and want a countdown timer that matches it. They set a time in the app, then read the time left from the back of the phone or from a home-screen widget.

## Product Purpose

Parallax (formerly Glyph Countdown) is a countdown timer that shows the time left on the phone's rear Glyph Matrix, on home-screen widgets, and in the app. Success is a timer people set quickly, read at a glance from wherever the phone is, and that dismisses naturally when time is up.

## Positioning

More customisation than Nothing's own Glyph counter: choice of countdown faces for the matrix, time's-up animations synced to the alert sound, several widget sizes and colours, and sensor-aware behaviour (flip to start, pick up to dismiss, dark in a pocket). The rear Glyph Matrix is the star.

## Operating Context

- The phone often lies face down on a table, matrix up; the widget is read from the home screen between other apps.
- Widgets are Android home-screen app widgets: drawn by the app as bitmaps and shown by the Nothing Launcher. They receive taps only; swipes never reach them (tested on the Phone (3), 2026-11-27).
- Timers run from seconds up to 23:59:59.

## Capabilities and Constraints

- Plain Java Android app, no Gradle; minSdk 33, targetSdk 35. Signed releases come only from GitHub Actions.
- Widgets: 1×1, 2×1 and 2×2. Taps can start/pause/dismiss, reset, or open the app. Widget colour can come from the wallpaper's own colours (WallpaperColors), separate from Nothing's dynamic theme.
- Light and dark themes for app and widgets, following the phone or set by hand.
- On Nothing phones the app uses the NDot font from the system; Doto (OFL) is bundled as the fallback. Space Mono for labels.
- The applicationId stays `com.glyphcountdown.app`.
- **Complete redesign (decided 2026-11-28, branch `redesign`):** every surface gets one new, cohesive visual language built from the owner's reference images (see Brand Commitments): the app icon and notification icon, the home-screen widgets, the timer screen, the Time's up page, the settings page, the countdown faces and time's-up animations on the Glyph Matrix, and the website. Nothing from the 2.3 look has to be kept (Isometric Pad widgets, NDot/Doto/Space Mono, the half-and-half icon). The website is redesigned last, once the app design is final.
- Behaviour is not part of the redesign unless the owner asks: timer logic, sensors (flip to start, pick up to dismiss, placement) and tap-only widgets stay as they are.
- **Fonts:** the owner plans to make the repo private and is testing the redesign on his own Phone (3), so a commercial font may be bundled for now. The typeface in docs/design/fonts/ is **Furion** ("Furion - Modern Futuristic Sans", variable, Thin to Black). Open: the font file is not in the project yet. If the repo or releases go public again, the font's licence must allow redistribution.

## Brand Commitments

- Name: Parallax. Unofficial app, not affiliated with Nothing; it must not imitate Nothing's branding.
- App icon: a new one-colour geometric mark in the style of the icon references replaces the "half and half" icon (decided 2026-11-28). The notification icon follows it.
- Reference images the owner made binding for the redesign (use them alongside his answers; they are references, not assets to copy):
  - docs/design/widgets/: utilitarian technical-diagram sheets: hairline line work, tick-mark dials, radar and polar charts, node-and-pill flow diagrams, dot and square-marker scatter fields, isometric wireframe solids and surfaces, small mono serial labels (E10619_*, on off-white paper); and white-plus-magenta engineering plates on black with bracketed mono captions (E15889_*).
  - docs/design/fonts/: a geometric sans across Thin to Black, wide round numerals and circled numerals, shown on cut-corner folder tabs with "- LABEL -" headings, cream paper, charcoal and one green accent.
  - docs/design/app-icons/: bold one-colour geometric marks (radial, triangular, striped, dotted), dark charcoal on green.

## Evidence on Hand

- Real screenshots of earlier versions: docs/design/timer-screen.png, docs/design/widgets.png (pre-redesign; evidence of function and layout only, not of the new look).
- Redesign references: docs/design/widgets/, docs/design/fonts/, docs/design/app-icons/ (third-party asset-pack previews; don't ship them or their branding).
- No testimonials, user counts or reviews exist; don't invent any.

## Product Principles

1. The time left is readable at a glance, from any surface.
2. Customisation is the reason to choose Parallax over the built-in counter.
3. Releases must not break other features; sensor behaviour is tuned on real recordings.
4. Feels at home on a Nothing phone without copying Nothing.
5. One design system across icon, widgets, app screens, Glyph Matrix and website: each surface should look like it came from the same drawing set.
