# Changelog

### 16/12/2026
* Version 0.3.1: the app finds the PC again on slow Wi-Fi networks. After an address change it waited only 0.3 s for
  each address, so a slow first contact (for example through a repeater) made it miss the PC every time. It now makes
  one pass of 1 s and another of 2.5 s, searches after every failed connection, tries the last known address first and
  always uses the Wi-Fi network, even when Android prefers mobile data or a VPN.
  Checked on an emulator with 800 ms of added delay: 0.3.0 did not connect in 2 minutes, 0.3.1 did in about 10 s.

### 29/10/2026
* Replaced the README screenshots with new ones that use made-up data (PC `MY-PC` at 10.73.41.20) and show the
  Dictate and Send permissions and buttons. The tests no longer contain real-looking addresses, names or phone models.
* Version 0.3.0: remote dictation. The app has **Dictate** and **Send** buttons that press Claude Desktop's microphone
  and send buttons on the PC through Windows UI Automation. Each is a separate permission, off by default, set per
  paired phone on the pairing page and applied live. Send only works after a dictation from that phone; presses are
  rate limited and `python -m phonemic --check-claude` reports what can be seen. New dependency: `comtypes`.
  Tested with unit tests (86 in total), a live run against the real Claude Desktop and the app on an emulator.
* Added three screenshots to the README (the pairing page, the pairing confirmation and the app streaming), taken with
  sample data from a throwaway demo server and an Android emulator so that no personal information appears in them.
* Fixed the QR code on the pairing page being cropped on its right side (and therefore not scannable): the SVG had a
  fixed size and no viewBox, so the page CSS cropped it instead of scaling it. A test now guards against it.

### 27/10/2026
* First version: HTTPS + WebSocket server with a pairing code, lockout after wrong codes and a local-network-only filter.
* Phone page that captures the microphone (AudioWorklet, 20 ms chunks), keeps the screen awake and reconnects on its own.
* Audio output into VB-CABLE's "CABLE Input" through WASAPI with a small jitter buffer.
* Self-signed certificate generated per set of local addresses.
* Unit tests for the buffer, pairing, certificates and the WebSocket protocol, plus a real-hardware loopback check
  (1 kHz tone through CABLE, about 150 ms end to end).
* Tested from an Android phone through Chrome: the phone worked as the microphone button of Claude Desktop.
* Native Android app (Kotlin, no AndroidX): foreground microphone service, trust-on-first-use certificate pinning,
  reconnection with backoff, Wi-Fi and wake locks. Builds to a 1.3 MB debug APK.
* The server now prints the certificate SHA-256 and serves the APK at `/app.apk`, so the phone can install it over
  Wi-Fi without a USB cable.
* Published the project as a public GitHub repository (jmtdev0/PhoneMic) under the MIT license.
* Release 0.1.1: the Android app's example address is now a made-up one; 0.1.0 was withdrawn.
* Version 0.2.0, pairing by QR code that never expires:
  * Single-use pairing tokens (5 minutes) shown as a QR code on a loopback-only pairing page, with the link also as text.
  * Each phone gets a permanent identity: a P-256 key created in the Android Keystore, proven by signing a fresh
    challenge on every connection. The paired phones are listed on the page and can be revoked, which cuts them off at once.
  * Stable server key: the certificate is re-issued when the addresses change but the key and its pin stay, so the app
    pins the public key instead of trusting the first certificate it sees.
  * The app finds the PC again after an address change by sweeping the Wi-Fi network for the pinned key.
  * Tests: 48 for the PC side (pairing flow over real sockets included) and 10 for the app; checked end to end on an
    Android 16 emulator against the real server (pair, stream, rediscover after a wrong address, revoke).
