# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Users

- **Primary: prospective guests** deciding whether to book a holiday apartment in Malè (Val di Sole, Trentino). They are comparing options, often after finding the listing on Airbnb, and want to know whether the place suits their trip and how to book it.
- **Secondary: current guests** who are already booked or staying and need practical info quickly: how to get there and how to get on the wifi. This content is smaller and comes after the booking story.

## Product Purpose

Peak paradise is the website for a single holiday apartment. It turns interest into **direct bookings** that skip Airbnb's fees. Success means a visitor contacts the host directly to book. WhatsApp is the preferred channel, with phone and email as alternatives. The site also works as a small guest guide for people already staying.

## Positioning

You book directly with the host at the best price, guaranteed. The Airbnb listing and its rating only serve as proof; the site should not push people to book there. The apartment's draw is all year round and comes from where it is: winter skiing in Val di Sole, summer outdoors (hiking, biking, rafting), and a walkable spot in Malè town.

## Operating Context

- Visitors often arrive from Airbnb or a shared link, many of them on phones.
- The booking conversation happens off-site: on WhatsApp, a phone call, or email with the host.
- Current guests open the page while travelling or on arrival to find directions (Google Maps link) and wifi details.
- Bilingual: Italian and English only, switchable from the header. The first language follows the visitor's browser: Italian for an Italian browser, English for everything else. All copy needs both languages.

## Capabilities and Constraints

- **Stack (confirmed to keep):** Kotlin Multiplatform + Compose Multiplatform compiled to Wasm (`composeApp/`), rendered on a canvas, deployed to Firebase Hosting (project `peak-paradise`). The owner chose to stay on it knowing the trade-offs: limited SEO, no native text selection, a heavy first load. Design work stays within what Compose can do.
- Current sections: image carousel, welcome heading, capacity line, Airbnb rating card with a link out, booking pitch, and an accordion (Directions, Wifi).
- Capacity: 3 guests, 2 bedrooms, 2 beds, 1 bath.
- From the Airbnb listing and reviews:
  - Second-floor apartment in a small building. **The lift doesn't work** (a 4-star review mentions it).
  - Free private parking and a balcony with a valley view.
  - Central heating runs from 1 November to 30 April only.
  - Ski lifts can be reached without driving; Frank's review says the ski bus stop is a short walk away. Madonna di Campiglio and Folgarida-Marilleva are a few minutes away.
  - Wifi speed is verified.
  - Guests can drop off luggage before check-in or after check-out.
- Walking times (owner, 2026-12-08): town centre 3 minutes, supermarket 3 minutes.
- Hosts: Davide and Stefano, with their mother Dolores, who welcomes guests in person.
- Address: Via Molini 21, 38027 Malè (TN), Trentino, Italy. Map: https://maps.app.goo.gl/vAqAgEMFPgMB916SA
- Airbnb listing: https://airbnb.it/h/trentino, rated 4.9 (hard-coded today).
- Contact: phone and WhatsApp both on +39 392 230 8111; email stezan97@gmail.com. The site currently links only `tel:`, with no WhatsApp or email link yet.
- **Open:** the wifi network name and password currently sit in plain text on the public page and in the repo. Whether guest-only info should stay public hasn't been decided.

## Brand Commitments

- Name: **Peak paradise** (written that way in the app copy; the HTML title reads "PeakParadise").
- A logo/brand mark exists but isn't in the repo yet.
- Voice in the current copy: warm, direct, hospitable ("Benvenuti a Peak paradise").
- **Dolores and the homemade baking are never a standalone selling point**: no headline, section, badge or copy of ours built around her (owner's decision, 2026-12-08). Guest review quotes may mention her freely, as part of what guests said.

## Evidence on Hand

- **Photos (in the repo):** the full set of 20 Airbnb listing photos, the owner's own, saved at 1920px in `composeApp/src/commonMain/composeResources/drawable/photo_*.jpg`. Views: `view_balcony_winter` (snow), `view_balcony_spring`, `view_valley_summer`, `view_window_valley`, `view_garden_street`, `balcony_door_view`. Interiors: living room (×4), kitchen (×2), double bedroom (×3), single bedroom (×2), bathroom (×2), bookshelf detail. The live site still hot-links one winter photo from Airbnb's CDN (`presentation/UiState.kt`).
- **Airbnb rating (real, as of 2026-12-08):** 4.91 out of 5 from 33 reviews; 91% five-star, 9% four-star; 4.9 in every category (cleanliness, accuracy, check-in, communication, location, value).
- **Guest reviews (in the repo):** all 33 Airbnb reviews, verbatim, in `composeApp/src/commonMain/composeResources/files/reviews.json`. Each has first name, rating, month, original language and text, plus English (original or Airbnb's translation) and Italian where the guest wrote in Italian (21 of 33). Host replies are included. Quotes may be shortened with an ellipsis but never reworded. Use first names only.
- **What guests praise most** (Airbnb's mention counts): hospitality 31, cleanliness 12, location 8. Reviews keep coming back to the same things: Dolores's homemade sweets left at the door (strudel, cakes, biscotti, garden fruit), a spacious and well-equipped apartment, quick and discreet communication, a balcony with a valley view, and a 3–5 minute walk to the centre and shops.
- **Exists, not yet in the repo:** the logo.
- Don't invent any other review counts, quotes, prices, awards or availability claims.

## Product Principles

1. **Direct beats platform.** Every section should make contacting the host (WhatsApp first) easier. Airbnb is there to build trust, never as the destination.
2. **Proof over promise.** Use the real rating, real reviews and real photos to persuade. Never use invented claims.
3. **One place, two seasons.** Treat winter skiing and summer outdoors as equal reasons to come, and back both with the location in Malè.
4. **Both languages, always.** Every piece of copy ships in Italian and English, and neither is an afterthought.
5. **Guests first, then the guide.** Booking content leads. Practical info for current guests stays easy to find but secondary.
