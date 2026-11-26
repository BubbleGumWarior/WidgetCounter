---
name: Widget Counter
description: Home-screen tally widgets drawn as paint sample cards, a named colour block over a paper strip.
colors:
  swatch-terracotta: "#B84A33"
  swatch-sea-glass: "#46777A"
  swatch-marigold: "#F2A03D"
  swatch-fern: "#4F772D"
  swatch-harbour: "#2F6690"
  swatch-plum: "#7B4B94"
  swatch-rosehip: "#B54A6E"
  swatch-sand: "#E3D5B8"
  swatch-ink: "#2D3142"
  on-swatch-light: "#FFFFFF"
  on-swatch-ink: "#2D3142"
  paper-day: "#FFFFFF"
  paper-night: "#1E1F24"
  ink-day: "#2D3142"
  ink-night: "#EEEBE5"
  soft-ink-day: "#5D6170"
  soft-ink-night: "#B4B1AB"
  rule-day: "#DAD7D0"
  rule-night: "#3C3E46"
  ground-day: "#F4F3F0"
  ground-night: "#141518"
  surface-variant-day: "#E9E7E2"
  surface-variant-night: "#2A2C32"
  outline-day: "#8E909A"
  outline-night: "#8A8C94"
  error-day: "#B3261E"
  error-night: "#F2B8B5"
typography:
  chip-label:
    fontFamily: "Roboto, sans-serif"
    fontSize: "22sp"
    fontWeight: 700
    lineHeight: "26sp"
  chip-label-large:
    fontFamily: "Roboto, sans-serif"
    fontSize: "24sp"
    fontWeight: 700
  band-label:
    fontFamily: "Roboto, sans-serif"
    fontSize: "15sp"
    fontWeight: 700
    lineHeight: "18sp"
  colour-code:
    fontFamily: "Roboto, sans-serif"
    fontSize: "11sp"
    fontWeight: 500
  count-chip:
    fontFamily: "Roboto, sans-serif"
    fontSize: "32sp"
    fontWeight: 700
    lineHeight: 1
  count-chip-large:
    fontFamily: "Roboto, sans-serif"
    fontSize: "40sp"
    fontWeight: 700
  count-band:
    fontFamily: "Roboto, sans-serif"
    fontSize: "24sp"
    fontWeight: 700
  card-title:
    fontFamily: "Roboto, sans-serif"
    fontSize: "14sp"
    fontWeight: 700
  headline:
    fontFamily: "Roboto, sans-serif"
    fontSize: "32sp"
    fontWeight: 700
    lineHeight: "40sp"
  title:
    fontFamily: "Roboto, sans-serif"
    fontSize: "16sp"
    fontWeight: 700
    lineHeight: "24sp"
  body:
    fontFamily: "Roboto, sans-serif"
    fontSize: "14sp"
    fontWeight: 400
    lineHeight: "20sp"
rounded:
  key: "12dp"
  tile: "12dp"
  button: "16dp"
  card: "24dp"
  widget: "system_app_widget_background_radius (API 31+)"
spacing:
  band-gap: "2dp"
  key-gap: "4dp"
  inset-tight: "14dp"
  inset: "16dp"
  gutter: "20dp"
  section: "28dp"
components:
  chip-block:
    backgroundColor: "{colors.swatch-sea-glass}"
    textColor: "{colors.on-swatch-light}"
    typography: "{typography.chip-label}"
    padding: "14dp 16dp 12dp 16dp"
  chip-strip:
    backgroundColor: "{colors.paper-day}"
    textColor: "{colors.ink-day}"
    typography: "{typography.count-chip}"
    height: "64dp"
    padding: "0 6dp 0 16dp"
  chip-strip-night:
    backgroundColor: "{colors.paper-night}"
    textColor: "{colors.ink-night}"
  strip-card:
    backgroundColor: "{colors.paper-day}"
    textColor: "{colors.ink-day}"
    typography: "{typography.card-title}"
    rounded: "{rounded.card}"
  band:
    height: "56dp"
    width: "44% block / remainder strip"
    typography: "{typography.band-label}"
    padding: "0 10dp 0 14dp"
  step-key-plus:
    backgroundColor: "{colors.ink-day}"
    textColor: "{colors.paper-day}"
    rounded: "{rounded.key}"
    size: "40dp drawn, 48dp hit"
  step-key-plus-night:
    backgroundColor: "{colors.ink-night}"
    textColor: "{colors.paper-night}"
  step-key-minus:
    backgroundColor: "transparent"
    textColor: "{colors.ink-day}"
    rounded: "{rounded.key}"
    size: "40dp drawn, 48dp hit"
  step-key-minus-disabled:
    textColor: "{colors.soft-ink-day}"
  step-key-band:
    size: "38dp drawn, 48dp hit"
  swatch-tile:
    rounded: "{rounded.tile}"
    size: "52dp"
  button-primary:
    backgroundColor: "{colors.ink-day}"
    textColor: "{colors.paper-day}"
    typography: "{typography.title}"
    rounded: "{rounded.button}"
    height: "56dp"
---

# Design System: Widget Counter

## Overview

**Creative North Star: "The Paint Sample Card"**

Every counter is a paint chip pulled from a hardware-store rack: a solid, matte block of one named colour carrying the user's own words, and beneath it a clean paper strip where the count is printed next to its − and + keys. The group widget is the strip card, several chips stacked on one sheet with a hairline of paper between them. The companion app is the rack the chips sit in: a warm off-white ground with the same chips shown at true size, never a different visual language.

The system is flat, matte and print-like. Colour is carried entirely by the nine named swatches; everything else is paper, ink and a single warm rule line. Depth comes from the colour block meeting the paper, not from shadows. Type is Roboto throughout, bold for anything the user reads at a glance, because RemoteViews cannot load custom fonts or apply letter-spacing, and the app matches the widget rather than outdressing it.

Density is generous at the chip and tight in the group: a 2x2 chip spends about 60% of its height on the colour block, while bands in a strip card are 56dp high so three fit in a 4x2.

**Key Characteristics:**
- Nine named matte swatches, each with a fixed on-colour that clears 4.5:1.
- Paper strip (white by day, deep charcoal by night) in ink #2D3142 / #EEEBE5.
- Roboto Bold labels and counts; an 11sp uppercase colour name printed as the chip's code.
- Outlined rule-coloured − key and filled ink + key, 12dp corners, 48dp hit area.
- No gradients, no shadows, no tonal tints of the swatches.

## Colors

A fixed paint-rack palette of nine named matte colours over a paper-and-ink neutral system that flips day and night.

### Primary
- **Ink** (ink-day / ink-night): the only accent that acts. Fills the + key, the Save button and the companion app's primary role; prints every count and title on paper. At night it inverts to warm bone so the + key stays the strongest mark on the strip.

### Secondary (the swatch rack)
The nine swatches are content colour, chosen by the user per counter; they never act as UI chrome.
- **Terracotta** (swatch-terracotta), **Sea Glass** (swatch-sea-glass), **Fern** (swatch-fern), **Harbour** (swatch-harbour), **Plum** (swatch-plum), **Rosehip** (swatch-rosehip), **Ink** (swatch-ink): print in white (on-swatch-light).
- **Marigold** (swatch-marigold) and **Sand** (swatch-sand): the two pale chips, print in ink (on-swatch-ink).
- Swatches are identical day and night: a paint chip does not change colour when the lights go down.
- A new counter in a group takes the first swatch not already used in that group, so a strip card never repeats a colour until all nine are spent.

### Neutral
- **Paper** (paper-day / paper-night): the widget surface and the strip under every block; also the companion app's card surface.
- **Soft Ink** (soft-ink-day / soft-ink-night): secondary text, the disabled − glyph, helper copy.
- **Rule** (rule-day / rule-night): the − key's outline, dividers, outlineVariant.
- **Ground** (ground-day / ground-night): the companion app's background, a warm off-white the paper cards sit on. Widgets never use it.
- **Surface Variant**, **Outline**, **Error**: Material 3 roles in the companion app only (text-field strokes, error copy).

### Named Rules
**The Named Paint Rule.** Every block colour is one of the nine swatches with its paired on-colour. No tints, no opacity washes, no new colours for a single surface; the only alpha used is 60% on-colour for a placeholder label.

**The Ink Acts Rule.** Ink is the action colour; swatches are identity. A swatch never fills a button, key or control, and ink never fills a counter's block unless the user picked the Ink swatch.

## Typography

**Display Font:** Roboto (platform default)
**Body Font:** Roboto (platform default)

**Character:** One family, two weights that matter: Bold for the user's label and the count, Medium for the printed colour code. The plainness is deliberate; the colour block is the expressive element.

### Hierarchy
- **Chip label** (Bold, 22sp / 26sp; 24sp on the large chip; 16sp on the wide one-row chip; 15sp on the narrow chip): the user's words, top-left of the block, up to two lines.
- **Count** (Bold, 32sp on the standard chip; 28sp under 200dp width; 40sp large; 34sp on the block of the narrow chip; 24 to 30sp on the wide chip): left-aligned on the strip, ink on paper, or on-colour when it rides on the block.
- **Band label** (Bold, 15sp / 18sp; 14sp in a narrow group): left in each band's block, up to two lines.
- **Band count** (Bold, 24sp; 20sp on the block in a narrow group): set against its keys, right side of the strip.
- **Colour code** (Medium, 11sp, uppercase): the swatch name, bottom-left of the block, shown only when the chip is at least 150dp tall (or 90dp on the wide chip).
- **Card title** (Bold, 14sp): the optional group title in a 40dp row above the bands.
- **App headline / title / body** (Material 3 scale, headline and title weights raised to Bold): companion screens only.

### Named Rules
**The User's Voice Rule.** The label is the loudest text on any block. It gets two lines before it ellipsizes, and the count never shrinks below it in weight.

**The No Tracking Rule.** No letter-spacing anywhere. Widgets cannot apply it, so the app does not either; the uppercase colour code is set at default tracking.

## Layout

Each widget is one sheet of paper. The single chip splits into a colour block (flexible, takes the remaining height) over a 64dp strip (72dp on the large chip). It adapts across five responsive sizes: under 100dp tall the block moves left (38% of width under 220dp, otherwise 44%) and the strip runs right; under 160dp wide the count moves onto the block and the two keys get the full strip, each centred in half its width.

The group widget is a 40dp title row (when titled) above a scrolling list of 56dp bands separated by 2dp of paper. Each band is a block at 44% width and a strip carrying the count and both keys, right-aligned so the count sits against its keys. Under 240dp wide the count joins the label on the block and the strip holds only the keys.

Insets: 16dp start inside a block, 14dp on tighter blocks and band blocks, 6dp or 4dp at the strip's trailing edge so the 48dp key hit areas sit close to the edge. The companion app uses 20dp screen gutters, a 560dp maximum content width, 28dp between form sections and 12dp between cards.

## Elevation & Depth

Flat. No shadows anywhere, in widgets or app; Material surfaces are used at tonal elevation 0. Depth is conveyed by the colour block meeting paper and by the paper card sitting on the warm ground in the app.

### Named Rules
**The Matte Rule.** No gradients, shadows, glows or translucency. If a surface needs separating, use paper against ground, or a 2dp paper gap.

## Shapes

Gently rounded rectangles at two scales. The outer sheet takes the launcher's own widget radius (system_app_widget_background_radius, API 31+; square corners below 31, 24dp in picker previews); app cards that stand in for a widget use 24dp. Keys and swatch tiles use 12dp, squarer than a pill, so they read as printed keys rather than Material circles. App buttons use 16dp. Blocks are never individually rounded: they are clipped by the sheet, and bands are square-edged slices of it.

## Components

### Step keys
Printed keys, not floating buttons.
- **Shape:** 12dp rounded square, 40dp drawn (38dp inside a band) within a 48dp hit area so neighbours keep spacing.
- **Plus:** filled ink with a paper-coloured 20dp plus glyph (2dp stroke).
- **Minus:** 1.5dp rule-coloured outline, transparent fill, ink 20dp minus glyph.
- **Minus at zero:** outline thins to 1dp and the glyph turns soft ink; the key does nothing.
- **Order:** always − then +, + nearest the trailing edge.
- **Feedback:** none beyond the number changing. One tap, one count.

### Chips (single counter widget)
- **Style:** swatch block over paper strip, on one sheet. Label top-left, colour code bottom-left, count left on the strip, keys right.
- **State:** the block is the edit affordance (opens the editor); the keys are the only other targets. A blank label in previews prints at 60% on-colour.

### Cards / Containers (strip card, group widget)
- **Corner Style:** the launcher widget radius; 24dp in the app.
- **Background:** paper.
- **Shadow Strategy:** none (see Elevation & Depth).
- **Border:** none; bands are separated by 2dp of paper.
- **Internal Padding:** title row 16dp horizontal; band block 14dp start, 10dp end; strip 14dp start, 4dp end.

### Swatch picker tiles
- **Style:** 52dp swatch squares at 12dp radius in a wrapping row, 10dp gaps.
- **Selected:** 3dp on-surface border and a check mark in the swatch's on-colour; the colour's name prints below in soft ink.

### Inputs / Fields
- **Style:** Material 3 outlined text fields on the ground colour, outline stroke, Roboto body.
- **Error:** Material error role.

### Buttons
- **Primary:** full-width ink button, 56dp tall, 16dp radius, Bold title text in paper colour.
- **Secondary:** outlined 52dp button at 16dp radius for "add counter"; text buttons for reset.

## Do's and Don'ts

### Do:
- **Do** take every block colour from the nine swatches and print on it in that swatch's own on-colour.
- **Do** keep every tappable key at a 48dp hit area, with the drawn key at 40dp (38dp in bands).
- **Do** let the user's label take two lines before it ellipsizes.
- **Do** draw the app's previews with the same chip, band and key parts the widget draws, at the same sizes.
- **Do** use the launcher's widget radius for the outer sheet so the widget belongs on the home screen.

### Don't:
- **Don't** add shadows, gradients, glows or tinted washes of a swatch.
- **Don't** use a swatch for controls, or ink for a block the user did not colour Ink.
- **Don't** introduce custom fonts or letter-spacing; widgets cannot render them and the app must match.
- **Don't** round blocks or bands individually; the sheet does the clipping.
- **Don't** draw the keys as circles or as tonal Material buttons; they are 12dp printed keys, outlined − and filled +.
