# Privacy

Light Phone Transit stores a Google Maps Platform API key on device only after you scan a pairing QR. The key is encrypted with the Android Keystore (AES-GCM).

When paired, the tool sends origin/destination queries and place IDs to Google Maps Platform (Places Autocomplete and Directions Transit) over HTTPS. No analytics SDK, advertising, or push notifications are included.

Demo mode does not call Google and does not require a key.

Revoke keys in Google Cloud Console, then disconnect in the Account screen.
