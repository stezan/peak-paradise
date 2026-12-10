---
name: Peak paradise
description: A Val di Sole travel poster for one holiday apartment in Malè, reissued every season in four litho inks.
colors:
  winter-ink: "#1E3A5C"
  winter-paper: "#EAF0F2"
  winter-glacier: "#7FB7CC"
  winter-overprint: "#0F2A4A"
  summer-ink: "#2B4F8F"
  summer-paper: "#EFF2E9"
  summer-meadow: "#6E9E3F"
  summer-overprint: "#133123"
  poster-red: "#C3322B"
  poster-red-pressed: "#A82B25"
  action-label: "#FFFFFF"
typography:
  display:
    fontFamily: "Big Shoulders Display"
    fontSize: "96sp"
    fontWeight: 900
    lineHeight: 0.86
    letterSpacing: "-0.005em"
  headline:
    fontFamily: "Big Shoulders Display"
    fontSize: "48sp"
    fontWeight: 900
    lineHeight: 0.92
    letterSpacing: "0.01em"
  lettered:
    fontFamily: "Big Shoulders Display"
    fontSize: "26sp"
    fontWeight: 700
    lineHeight: 1.05
    letterSpacing: "0.03em"
    fontFeature: "tnum"
  body:
    fontFamily: "Barlow Semi Condensed"
    fontSize: "18sp"
    fontWeight: 500
    lineHeight: "26sp"
    letterSpacing: "0.005em"
    fontFeature: "tnum"
  body-small:
    fontFamily: "Barlow Semi Condensed"
    fontSize: "15sp"
    fontWeight: 500
    lineHeight: "21sp"
    letterSpacing: "0.005em"
    fontFeature: "tnum"
  quote:
    fontFamily: "Barlow Semi Condensed"
    fontSize: "21sp"
    fontWeight: 600
    lineHeight: "29sp"
    letterSpacing: "0em"
  label:
    fontFamily: "Barlow Semi Condensed"
    fontSize: "12sp"
    fontWeight: 700
    lineHeight: "16sp"
    letterSpacing: "0.14em"
    fontFeature: "tnum"
rounded:
  none: "0dp"
spacing:
  gutter-narrow: "20dp"
  gutter-wide: "48dp"
  sheet-max: "1344dp"
  column-gap-wide: "56dp"
  block: "28dp"
  plate-border: "6dp"
  rule: "2dp"
components:
  button-action:
    backgroundColor: "{colors.poster-red}"
    textColor: "{colors.action-label}"
    typography: "{typography.lettered}"
    rounded: "{rounded.none}"
    padding: "0 18dp"
    height: "54dp"
  button-action-hover:
    backgroundColor: "{colors.poster-red-pressed}"
  button-solid:
    backgroundColor: "{colors.winter-ink}"
    textColor: "{colors.winter-paper}"
    typography: "{typography.lettered}"
    rounded: "{rounded.none}"
    padding: "0 18dp"
    height: "46dp"
  button-outline:
    backgroundColor: "transparent"
    textColor: "{colors.winter-paper}"
    typography: "{typography.lettered}"
    rounded: "{rounded.none}"
    padding: "0 18dp"
    height: "50dp"
  pin:
    backgroundColor: "{colors.winter-paper}"
    textColor: "{colors.winter-ink}"
    typography: "{typography.label}"
    rounded: "{rounded.none}"
    padding: "4dp 7dp"
  date-cell:
    backgroundColor: "transparent"
    textColor: "{colors.winter-ink}"
    typography: "{typography.lettered}"
    rounded: "{rounded.none}"
    padding: "8dp 10dp"
  calendar-day-selected:
    backgroundColor: "{colors.winter-ink}"
    textColor: "{colors.winter-paper}"
    rounded: "{rounded.none}"
---

# Design System: Peak paradise

## Overview

**Creative North Star: "The Seasonal Reissue"**

The page is a Val di Sole travel poster, printed flat in four litho inks and reissued every season: the winter edition (Inverno) from November to April, the summer edition (Estate) from May to October. Everything is a printed object. The sky carries spatter grain, mountains are stacked flat ridge silhouettes with a band of a second ink under the crests, photographs sit in the sheet as plates with paper showing through as a border, and type is either lettered (tall condensed display caps) or set (a semi-condensed text face with tabular figures).

The page renders to a canvas through Compose Multiplatform (Wasm), so every token here is a Kotlin value (`Color`, `dp`, `sp`, `TextStyle`), not CSS. The source of truth is `presentation/theme/Inks.kt` (inks, overprint, reprint), `presentation/theme/Type.kt` (type styles) and `presentation/poster/Parts.kt` (primitives, `SheetMax`). Density is poster-like: big lettering, wide ink fields, few elements per band. Scrolling walks down the valley. Each section's top edge is cut along a ridge line in the colour above, so the page reads as layer after layer of the valley.

**Motion grammar:**
- **Load (once):** the three hero ranges slide up 44dp into register, far to near, staggered by 120ms, over 1100ms with ExpoOut `CubicBezierEasing(0.16, 1, 0.3, 1)`.
- **Reprint:** ink, paper, third and thirdOnInk crossfade together over 700ms with ExpoOut. Red holds.
- **Calendar:** fades in over 180ms and out over 140ms.
- **Reduced motion:** every duration goes to 0 and the ranges start in register.
- Nothing else moves.

Rejected by the direction: the listing clone (a photo gallery, an amenity icon grid, a sticky green bar).

**Key Characteristics:**
- Four inks per edition. Other tones come only from an overprint or a transparent wash of an ink.
- Red is printed on one thing only: the booking action.
- Square corners everywhere, 2dp ink rules, no shadows.
- Lettered caps (Big Shoulders Display) over set text (Barlow Semi Condensed), with tabular figures throughout.
- Ridge-edged full-bleed sections inside a centred column up to 1344dp.
- Two motions only: the ridges slide up once on load, and the inks crossfade on reprint.

## Colors

Each edition is a four-ink print: ink, paper, a third ink and the shared poster red. The overprint is computed, not chosen.

### Primary
- **Poster Red** (poster-red): the booking action and nothing else. When the WhatsApp bar is valid it prints red. On hover or press it deepens to poster-red-pressed (each channel multiplied by 0.86). Both editions share it, and it does not crossfade on reprint.

### Secondary
- **Glacier** (winter-glacier) / **Meadow** (summer-meadow): the third ink. It is a shape ink (far ranges, shoulder bands, firs, the in-range wash in the calendar at 45% alpha) and carries labels on ink only where it holds contrast. That rule is encoded as `thirdOnInk`: glacier in winter, and summer-paper in summer, because meadow cannot carry type on summer-ink.

### Neutral
- **Ink** (winter-ink / summer-ink): the sky, every set type colour on paper, rules, outlines, selected calendar days, and the backgrounds of the House, Close and footer bands.
- **Paper** (winter-paper / summer-paper): the unprinted sheet. It is the background of the booking strip, the Where and Guests sections, the plate borders, and type on ink.
- **Overprint** (winter-overprint / summer-overprint): ink multiplied with the third ink. It fills the Reviews band, the shoulder or far range, the firs, and the area behind a plate before its photo loads.

### Named Rules
**The Four Inks Rule.** An edition is ink, paper, third and red. Any other tone is either the multiply overprint of ink and third, or an ink at reduced alpha: inkSoft is ink at 78% for quiet text on paper, paper at 86–92% for body text on ink, ink at 72% for the calendar scrim, and ink or paper at 8–18% for hover washes. Never introduce a new hue.

**The Red Is The Booking Rule.** Red appears on the booking action only. A disabled action stays unlit: an ink outline at 35% with its label at 50%, no red. The bar lights only once dates and guests are valid.

**The Reprint Rule.** Switching edition swaps all four inks of the whole page at once. The season switch in the hero header is the only way to switch; the page opens on the edition the calendar is in.

## Typography

**Display Font:** Big Shoulders Display, Black 900 and Bold 700 (bundled TTF, no fallback)
**Body Font:** Barlow Semi Condensed, Medium 500, SemiBold 600 and Bold 700 (bundled TTF)

**Character:** Tall, condensed poster lettering stands over a compact, sturdy text face. Both are narrow, so the sheet holds big words and dense specs without crowding.

### Hierarchy
- **Display** (900, size passed per use, line-height 0.86×, −0.005em): PEAK / PARADISE across the sky. On narrow sheets this is min(23.5% of width, 96sp); on wide sheets min(10% of width, 156sp). The Where address 40sp and 56sp, and the opening quote mark 64sp.
- **Headline** (900, 48sp narrow / 72sp wide, 0.92×, +0.01em): section headings. Smaller cases are the Guests heading at 36sp / 44sp and the calendar month at 34sp.
- **Lettered** (700, 0.03em, tnum, 1.05×): values in caps. Date and guest cells use 26sp, buttons 26sp at 52dp or more in height and 20sp below that, calendar days 20sp, place values and the calendar summary 22sp, and MALÈ · VAL DI SOLE 26sp / 34sp tracked to 0.22em in the third ink.
- **Body** (500, 18sp / 26sp): section copy, max width 640dp (hero intro 360dp narrow, 500dp wide). **Body small** (15sp / 21sp) is used for facts, lists and helper lines.
- **Quote** (600, 21sp / 29sp): guest review text.
- **Label** (700, 12sp, 0.14em, tracked caps, tnum): edition mark, pins, legend, bylines, cell labels (11sp inside cells), the language switch, and the rating, call and email links.

### Named Rules
**The Lettered Or Set Rule.** Every piece of text is either lettered (Big Shoulders, caps) or set (Barlow). Lettered text is for words meant to be seen from across the room, and for values. Set text is for reading. There is nothing in between.

**The Tabular Figures Rule.** Labels, body and lettered values all set `tnum`, so dates, guest counts and specs line up.

## Layout

The inks run full-bleed. Content sits in a centred column capped at `SheetMax` (1344dp), with side gutters of 20dp on narrow sheets and 48dp on wide ones.

**Breakpoint:** a single one. The sheet is wide at `maxWidth >= 900dp` (`LocalWide`). On a wide sheet, sections go to two columns with a 56dp gap (text and plate). Reviews run in pairs with a 48dp gap, and Guests info in three columns with a 32dp gap. On narrow sheets everything stacks.

**First viewport:** the hero fills the viewport minus the booking strip (strip 252dp narrow, 196dp wide; hero at least 440dp / 520dp tall). The paper booking strip sits directly under the hero, so the action is in the first screen.

**Section rhythm:** a section is a ridge edge (56dp narrow, 88dp wide), then the content column with 28dp / 40dp above and 64dp / 96dp below. Within a section, blocks step at 18dp (heading to body), 24–28dp (body to the next block) and 36–40dp (into grids). The calendar sheet is at most 440dp wide, centred on wide sheets and docked to the bottom on narrow ones.

**The Ridge Sequence.** Sections alternate light and dark down the valley (House and Reviews are two dark bands in a row, read as nearer and farther ranges), each cut along a seeded ridge in the colour above. The order is hero (ink sky) → booking strip (paper) → House (ink, seed 11) → Reviews (overprint, 37) → Where (paper, 41) → Close (ink, 53) → Guests (paper, 67) → footer (ink, 79; edge 48dp / 72dp).

## Elevation & Depth

There are no shadows anywhere. Depth is printed: stacked ridge layers (far range, shoulder, slope), crest bands, overprint tones, and the paper border that lifts a plate off the ink. The one overlay, the calendar, sits on a scrim of the page's own ink at 72% rather than on a shadow.

### Named Rules
**The Flat Print Rule.** No shadows and no blur. If something must sit above the page, dim the page with its own ink.

## Shapes

Every corner is square (0dp radius, no rounded modifiers in the build). Structure comes from rules and outlines: 2dp ink rules under the legend and between place rows, 2dp outlines on date cells and outline buttons, and 1.5dp outlines on the room pins and the season and language switches. Drawn marks (arrow, chevrons, plus, minus, close, snowflake, sun) use one 2dp square-capped, mitred stroke. The star is the one filled mark. The recurring silhouette is the ridge line: the hero ranges and every section's top edge.

## Components

### Buttons (`PosterButton`)
- **Shape:** square, minimum height 54dp by default (64dp for the wide strip's action, 50dp for outline buttons in sections, 46dp in the calendar, 40dp for copy password). 18dp horizontal padding. The label is lettered caps, with a trailing arrow mark (24dp at 52dp or taller, 18dp below) spread to the far edge.
- **Action:** the WhatsApp booking bar. Poster red with a white label. Hover or press deepens it to poster-red-pressed.
- **Action, disabled:** unlit. Transparent, a 2dp outline in the on-colour at 35%, and the label at 50%. This is the default state until dates and guests are valid.
- **Solid:** a fill in the on-colour (ink by default) with paper text, or ink text when the fill is not ink.
- **Outline:** transparent with a 2dp outline in the on-colour. Hover adds a 12% wash of the on-colour.
- **Focus:** a 3dp outer border in the on-colour (ink for Action), inset 3dp from the fill. The cursor is a hand when enabled.

### Text links (`TextLink`)
- Underlined, hand cursor, and a 12% wash of the link colour on hover. Focus draws a 2dp border in the link colour.

### Pin
- A label in tracked caps on a paper block (7dp × 4dp padding) with a 2dp × 10dp stem dropped 9dp in, pointing at what it names. It labels hero facts on the ridges, and the room plate.

### Room pins (chips)
- **Style:** tracked caps label, 10dp × 7dp padding, 1.5dp paper outline at 60%, 8dp gap in a wrapping row.
- **State:** selected is a paper fill with ink text. Hover or focus adds a 16% paper wash. Focus adds a 3dp third-on-ink border. Choosing one swaps the plate.

### Season switch
- Two equal cells (snowflake WINTER · sun SUMMER) in a 1.5dp third-on-ink outline, at the left of the hero header (after the edition mark on wide sheets, with the edition mark dropping to its own line below on narrow ones). It opens on the calendar's season. A third-on-ink block slides under the chosen cell over 700ms ExpoOut while the page reprints, and the labels crossfade to ink; both are instant under reduced motion. Cells are 10dp × 7dp with 14dp marks on narrow sheets, 14dp × 9dp with 16dp marks on wide ones. Hover gives an 18% wash, and focus a 2dp paper border.

### Language switch
- Two cells (IT · EN) in a 1.5dp third-on-ink outline. The selected cell is filled third-on-ink with ink text. Hover gives an 18% wash, and focus a 2dp paper border.

### Legend
- The printer's specs in one line of tracked caps joined by " · ", ruled underneath with a 2dp line 9dp below. The same line heads the booking strip and the House section.

### Plate
- A photo cropped to fill, inside a paper border (6dp default, 8dp for the wide House plate; an ink border when the plate sits on paper). The photo is never recoloured, and overprint fills the area behind it before it loads.

### Booking strip (`BookingStrip`) — signature
- The legend, then a 2dp-outlined row of cells (Arrival | Departure | Guests, split by 2dp ink rules), then the Action bar. On wide sheets the cells and bar share one row (bar 68dp); on narrow sheets the bar sits below. Date cells hold an 11sp label over a 26sp lettered value (inkSoft when empty), and hover or focus gives an 8% ink wash. The guests cell has 32dp square steppers with minus and plus marks, dimmed to 30% at their limits. Under it come a helper line (14sp, inkSoft), then the star rating and the Call / Email label-links. It appears twice: under the hero, and on a paper panel in the Close section.

### Calendar sheet (`CalendarSheet`)
- A paper sheet over a 72% ink scrim. Arrival and Departure step cells sit in a 2dp outline, and the active step is lit (ink fill, paper text). The month is a 34sp headline with 40dp square chevron buttons. Days are 20sp lettered. A selected end is an ink fill with paper text, days in range a 45% third-ink wash, past days ink at 28%, and hover an ink wash at 10%. The footer has a 22sp lettered summary and a Solid 46dp confirm button.

## Do's and Don'ts

### Do:
- **Do** take every colour from `LocalInks.current`. Use `overprint` for the extra dark tone and an alpha wash of an ink for quiet text and hover.
- **Do** keep poster red for the booking action, unlit until the enquiry is valid.
- **Do** open every new section with a `RidgeEdge` in the colour above, and alternate ink and paper down the valley.
- **Do** set photos as `Plate`s with a paper border (an ink border on paper) and never recolour them.
- **Do** keep content inside `SheetMax` (1344dp) with 20dp / 48dp gutters, and switch layout only at 900dp.
- **Do** letter values and headings in Big Shoulders caps, and set reading text in Barlow Semi Condensed with tabular figures.
- **Do** draw new marks in the single 2dp square-capped stroke from `Marks.kt`.

### Don't:
- **Don't** print red on anything except the booking action: no red links, badges, errors or decoration.
- **Don't** add a hue outside the edition's four inks, or pick a hand-mixed "dark" when the overprint exists.
- **Don't** round corners or add shadows or blur.
- **Don't** add motion beyond the load slide-up, the reprint crossfade (with the season switch's sliding block) and the calendar fade.
- **Don't** build the listing clone: a photo gallery or carousel, an amenity icon grid, or a sticky green booking bar.
