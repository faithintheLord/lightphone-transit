# Light Phone III Transit: plan

## Goal

A text-first Light Phone III tool for public transit anywhere Google Maps covers: enter origin and destination, list transit options, open step-by-step directions, and read departures. Repo: `~/code/lightphone-apps/lightphone-transit` (GitHub `faithintheLord/lightphone-transit`), modeled on `lightphone-bible` / `lightphone-cursor`, pinned to Light SDK **v0.2.12** (`0f39e9d`, for `editText` place entry).

Done when `:tool:check` and `:tool:assembleDebug` pass (or JVM unit tests + pairing contract when disk blocks a full Android build), the demo gateway exercises the full flow without a key, and a live Google Maps key can be paired for global transit.

## What Google Maps Platform allows

| Need | Official surface | Decision |
| --- | --- | --- |
| Place search anywhere | Places API Autocomplete (legacy Places or Places API New) | **v1:** legacy Autocomplete JSON (`/maps/api/place/autocomplete/json`) — same key as Directions, well documented. |
| Place resolve | Place Details or place_id in Directions | Autocomplete returns `place_id`; Directions accepts `place_id:…` origins. |
| Transit routes | Directions API `mode=transit` (+ `alternatives=true`) | **v1 primary.** Returns legs, steps, walking + transit, departure/arrival times. |
| Newer routing | Routes API `computeRoutes` with `TRANSIT` | Documented upgrade path; not required for v1. |
| Live departures | Directions transit_details times; optional Departures board where available | v1 shows departure/arrival from the chosen route’s transit steps. |
| Maps / Street View / photos | Maps JavaScript, Static Maps, Places photos | **Rejected.** LP3 is text-first; no map chrome, no photos. |

Billing: a Google Cloud project with Directions API + Places API enabled; restrict the browser key used on the pairing page and the key stored on device (HTTP referrer / API restriction as Warren prefers). The phone never shows Google Maps UI — only text derived from JSON.

## Pairing (API key)

Light SDK has no browser. Same QR pattern as Cursor / Spotify Remote:

1. Static page `docs/pair/index.html` (GitHub Pages target: `https://faithinthelord.github.io/lightphone-transit/pair/`).
2. User pastes a Google Maps Platform API key on a computer; page shows a QR.
3. Phone scans with `LightQrCodeScanner` and stores the key encrypted (Android Keystore AES-GCM).

QR payload contract (v1), JSON:

```json
{"v":1,"api_key":"<Google Maps API key>"}
```

Accepted keys: non-empty, trimmed, length 16–512, typically `AIza…`. After save, phone probes Places Autocomplete with a tiny query (`"a"`); `REQUEST_DENIED` / HTTP 403 clears pairing.

**Demo mode (ships in v1):** unpaired home offers **TRY DEMO**. `DemoTransitGateway` returns deterministic NYC and London sample trips so every screen works without network or billing. Live mode replaces the gateway when paired.

## Data shape

Gateway interface `TransitGateway` (no Android types):

- `autocomplete(query): List<PlaceSuggestion>`
- `directions(originPlaceId, destinationPlaceId): List<TransitRoute>`
- optional `probe(): Unit` for key validation

Domain (no `@Serializable`, no Android imports):

- `ApiKey`, `Pairing`
- `PlaceId`, `PlaceSuggestion(placeId, primaryText, secondaryText)`
- `TransitRoute(id, summary, durationText, departureText, arrivalText, transfers, legs)`
- `TransitLeg(steps)`
- `TransitStep` sealed: `Walk(instruction, durationText, distanceText)` | `Transit(instruction, lineName, vehicleType, headsign, fromStop, toStop, departureText, arrivalText, numStops, durationText)`
- `TransitError` sealed: `NotPaired`, `Unauthorized`, `Denied`, `NoResults`, `RateLimited`, `Network`, `Unexpected(status, message)`

DTOs `@Serializable` with `ignoreUnknownKeys` at the HTTP boundary only (`GoogleDirectionsDto`, `GooglePlacesDto`).

## Screens

Only LightOS chrome: top bar, text rows, bottom bar, `editText` / `LightTextField`. No maps, no photos, no Street View.

| Screen | Content | Bottom bar |
| --- | --- | --- |
| Home, unpaired | Pairing URL + instructions; demo entry | SCAN; TRY DEMO |
| Home, paired / demo | From + To fields (tap → editText), recent labels | ROUTES; ACCOUNT |
| Suggestions | Autocomplete rows for the active field | (back) |
| Routes | Summary lines: duration, departure, transfers | REFRESH |
| Steps | Ordered walk + transit steps with times and stops | (back) |
| Account | Masked key or “Demo”; how to revoke in Google Cloud | DISCONNECT / EXIT DEMO |

Tool label: **Transit**.

## Architecture

```
TransitApp → PairingStore + TransitAuth + TransitGateway
                ├─ DemoTransitGateway (default / TRY DEMO)
                └─ GoogleMapsTransitGateway (paired key → Places + Directions)
```

UI ViewModels call the gateway only. Parsing and error mapping live in `data/`. Pairing crypto mirrors Cursor (`PairingCipher` / `PairingKeystore` with transit key alias).

## Guardrails

- JVM tests: pairing parse/mask; demo gateway route shape; Google DTO decode + MockEngine Directions/Places success and `REQUEST_DENIED`.
- No Static Maps, Places Photo, or image URL fields in `tool/src/main`.
- Pairing page Node smoke (`scripts/test-pairing-page.mjs`) matches Kotlin payload contract.

## Throughput checkpoint

| Phase | Work | Check |
| --- | --- | --- |
| Blocking | Plan, repo scaffold, SDK submodule v0.2.12 | Gradle configures |
| Stream A | Domain + demo + Google gateway + pairing | Unit tests green |
| Stream B | Screens + navigation | assembleDebug when disk allows |
| Shared | Pairing page + CI | pairing mjs + `:tool:check` |
| Final | Screenshots under Project `media/transit/`, PR | verify-submission when disk allows |

## Open items for Warren

- Enable **Directions API** and **Places API** on a Google Cloud project; create an API key; restrict it.
- Publish the pairing page via GitHub Pages (`main`, `/docs`) when ready.
- Disk headroom on the Mac (~11 GiB free at plan time); full Android Gradle builds want more free space than unit tests alone.
