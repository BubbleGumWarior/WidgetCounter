---
version: 1
slug: "counter-app-widget-singlecounterwidget-kt-e743e2f2"
primary_target: "app/src/main/java/com/widgetcounter/app/widget/SingleCounterWidget.kt"
related_targets: ["app/src/main/java/com/widgetcounter/app/widget/GroupCounterWidget.kt","app/src/main/java/com/widgetcounter/app/ui"]
---

# Home-screen counter widgets + companion screens

Scope: the two Glance widgets (single counter, counter group) and the Compose screens that name and edit them. Visitor mode: Operate.
Audience/job: glance at a tally on the home screen, tap + or −, move on. Setup happens once per widget.
Constraints: RemoteViews limits (no custom fonts, no letter-spacing, corner radius API 31+), every launcher size, light and dark.
Chosen sketch: .impeccable/mocks/decision/model-pick.html (Swatch Chip).
Unresolved: history/statistics, negative counts (floored at 0 for now).

## Direction contract

THESIS: Each counter is a paint sample card: a solid matte colour block carrying the user's own words, with the count printed in a clean strip beneath. Refuses the category default of one tonal rounded card with a centred number and two circles.

OWN-WORLD: Nine named paint colours (Terracotta, Sea Glass, Marigold, Fern, Harbour, Plum, Rosehip, Sand, Ink; the two pale chips, Marigold and Sand, print in ink) as full-bleed blocks; a paper-white strip (deep charcoal at night) in ink #2D3142; Roboto Bold for label and count, small caps colour name as the chip's printed code. Controls: outlined square-ish − and a filled ink +. No gradients, no shadows, matte only.

STORY: The user sees what they are counting and how many at a glance, recognises each counter by its colour, taps + without thinking, and taps the colour block to rename or recolour.

FIRST VIEWPORT: Single widget 2x2: colour block top ~60% with label top-left in 22sp bold white and the colour name bottom-left; strip below with count bold left, − outlined and + filled right. Group widget 4x2: paper card of stacked bands, each a colour block carrying the label (up to two lines), then the count set against its − and + keys.

FORM: Swatch Chip, Impeccable's pick (position 1 of my grounded list); seed:494ef67b14de0ea6

FINISH: unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance
