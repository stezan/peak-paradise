---
version: 1
slug: "composeapp-src-commonmain-kotlin-app-kt"
primary_target: "composeApp/src/commonMain/kotlin/App.kt"
related_targets: []
---

# Surface: Peak paradise booking page (single page, composeApp)

Mode: Persuade. Audience: families and couples (mostly Italian) planning a ski week or summer stay, on phones, often arriving from Airbnb. Action: dates + guests → pre-filled WhatsApp to +39 392 230 8111; phone and email beside it. Proof: 4.91 from 33 Airbnb reviews, real review quotes (reviews.json), the owner's 20 photos. Secondary: current guests (directions, heating season, phone) at the very bottom.

Sequence: poster first viewport with booking strip → La casa (photo plates + legend) → Dicono di noi (quotes) → Dove siamo → close (strip again) → Per chi è già qui.

Constraints: Compose Multiplatform / Wasm canvas; IT + EN only, first language from browser (Italian for it-*, else English); no prices or availability; Dolores never a standalone selling point (quotes may mention her); "2° piano, senza ascensore" disclosed; Airbnb only as proof, never a booking CTA. Open: logo not yet supplied.

## Direction contract

THESIS: Peak paradise is a Val di Sole travel poster, reissued every season: from November to April the winter edition, from May to October the summer one. It refuses the listing clone (photo gallery, amenity icon grid, sticky green bar).

OWN-WORLD: Four flat litho inks per edition and nothing else. Inverno: ink #1E3A5C, paper #EAF0F2, glacier #7FB7CC, red #C3322B. Estate: ink #2B4F8F, paper #EFF2E9, meadow #6E9E3F, red #C3322B. Overprints make the extra tones; spatter grain on the sky; mountains as stacked ridge paths with snow/light bands; photos set as plates in a 6dp paper border; square corners, 2dp ink rules, no shadows, no radius. Lettering: Big Shoulders Display 900 caps; text in Barlow Semi Condensed 500/700, tabular figures.

STORY: In one screen the visitor knows this is an apartment in Malè, sees the season they are planning for and the 4.91 rating, and can send dates on WhatsApp. Scrolling walks down the valley, ridge by ridge, through the rooms, the other season, guests' words and the location, to a second booking strip.

FIRST VIEWPORT: Phone: edition label top left, IT·EN box top right; PEAK / PARADISE at ~100sp across the sky; MALÈ · VAL DI SOLE tracked in the third ink; ridges from mid-screen with the season photo inset as a plate; two pinned fact labels on the ridges; the paper booking strip at the foot: legend line, arrivo / partenza / ospiti cells, red WhatsApp bar, rating and call/email line. Desktop: the same sheet widened, lettering left, plate right, strip spanning the foot.

FORM: Seasonal travel poster, position 6 of 7 on the grounded list; seed:abc03acc03dc584c. Signature interaction: the WhatsApp bar stays unlit until the dates and guests are valid, then prints red. Ristampa: the Inverno | Estate switch in the hero header (opens on the current season) reprints the page in that season's inks. Motion grammar: one load moment where the ridge layers slide up into register; colour crossfades on reprint; nothing else moves.

FINISH: unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance
