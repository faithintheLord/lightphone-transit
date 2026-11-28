# Light Phone Transit

A text-first [Light Phone III](https://www.thelightphone.com/) tool for public transit at Google Maps scale: origin and destination anywhere, transit routes, step-by-step directions, and departures — without map chrome or photos.

Modeled on [lightphone-bible](https://github.com/faithintheLord/lightphone-bible). Live mode uses Google Maps Platform **Directions** (`mode=transit`) and **Places Autocomplete**. Demo mode ships sample NYC and London trips with no API key.

## Pairing

1. In [Google Cloud Console](https://console.cloud.google.com/google/maps-apis), enable **Directions API** and **Places API**, then create an API key.
2. On a computer, open the pairing page (`docs/pair/index.html`, or once published: `https://faithinthelord.github.io/lightphone-transit/pair/`).
3. Paste the key, show the QR, and on the phone tap **SCAN**.

The key is stored encrypted with the Android Keystore. A Places Autocomplete probe validates it; `REQUEST_DENIED` clears the pairing.

Or tap **TRY DEMO** on the phone for sample routes without a key.

## Build

Requirements: JDK 17, Android SDK platform 36 / build-tools 36.0.0, Git. Pinned Light SDK **v0.2.12** (for `editText` place entry).

```bash
git clone --recurse-submodules https://github.com/faithintheLord/lightphone-transit.git
cd lightphone-transit
cp local.properties.example local.properties
# Set sdk.dir
source scripts/android-env.sh
./gradlew :tool:check :tool:assembleDebug
```

## Gaps (honest)

- No Google Maps UI, Static Maps, Street View, or place photos (by design).
- Live departures are the departure/arrival times returned on Directions transit steps (not a separate realtime board API in v1).
- Routes API (`computeRoutes`) is a documented upgrade path; v1 uses Directions Transit.
- Billing and key restrictions are Warren’s Google Cloud project responsibility.

See `docs/transit-plan.md` for the full product judgment.
