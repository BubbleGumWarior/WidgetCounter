# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Stack

Kotlin, Jetpack Glance for the home-screen widgets, Jetpack Compose + Material 3 for in-app screens. Gradle (Kotlin DSL) build.

## Users

Android phone users who want to tally something they do repeatedly (glasses of water, push-up sets, cigarettes skipped, days of a habit, people through a door) without opening an app. The job happens on the home screen in a second or two: glance, tap, move on.

## Product Purpose

Put a labelled counter directly on the home screen. The user names what they are counting once; after that the widget itself is the whole interface: the label, the current number, and − / + controls. Success means the count is always one tap away and always correct.

## Positioning

The widget is the product, not a shortcut into an app. Counting never requires launching anything.

## Operating Context

- Used from the launcher home screen, often one-handed, in passing.
- Widgets are placed via the launcher's widget picker; placing one opens a short setup screen to name the counter(s).
- Launchers vary (Pixel, Samsung One UI, others), wallpapers vary, and light/dark mode switches.

## Capabilities and Constraints

- Two widget kinds, both offered in the widget picker:
  - **Single counter**: one label, one count, − and +.
  - **Counter group**: one widget holding several labelled counters, each with its own − and +.
- Each placed widget instance keeps its own counters and counts independently.
- Labels are user-written custom text, set at placement and editable later.
- Counts must persist across reboots and launcher restarts.
- Widgets must stay legible and tappable at every size the launcher allows them to be resized to.
- Undecided: whether counts can go negative, reset behaviour, history/statistics. Default for now: counts floor at 0, reset available from the edit screen, no history.

## Brand Commitments

None yet. Product name working title: "Widget Counter" (undecided).

## Evidence on Hand

None. No users, reviews, screenshots or store assets exist yet; do not fabricate them.

## Product Principles

1. The widget is the interface. Everything a daily user needs fits on the home screen.
2. One tap, one count. No confirmation dialogs or animation delays between a tap and the number changing.
3. The label is the user's voice: show their text prominently and never truncate it carelessly.
4. Belong on the home screen: respect the launcher's shape, the wallpaper, and Material You colours rather than fighting them.

## Accessibility & Inclusion

Touch targets at least 48dp; − / + buttons carry content descriptions that include the counter's label; numbers legible at large font scales; sufficient contrast in light and dark themes. Intended for Google Play distribution.
