# Privacy

Light Phone Transit stores a Google Maps Platform API key on device only after you scan a pairing QR. The key is encrypted with the Android Keystore (AES-GCM).

When paired, the tool sends origin/destination queries and place IDs to Google Maps Platform (Places Autocomplete and Directions Transit) over HTTPS. No analytics SDK, advertising, or push notifications are included.

Demo mode does not call Google and does not require a key.

Scan only a QR from **your own** pairing page (`/pair` on this repo’s GitHub Pages). The QR encodes your API key in plaintext by design — anyone who photographs it can reuse the key until you revoke it. Do not scan QR codes from strangers; an attacker’s key would let them observe your Places/Directions queries in their Google Cloud project.

In Google Cloud, restrict the key to Directions API + Places API, and prefer Android application restrictions for package `io.github.faithinthelord.transit` when you have a release signing cert. Revoke keys in Google Cloud Console, then disconnect in the Account screen.
