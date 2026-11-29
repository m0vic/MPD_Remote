# Changelog

All notable changes to MPD Player will be documented in this file.

## [1.0.0] — 2026-11-29

### Initial functional release

- HTTP audio playback using AndroidX Media3 and ExoPlayer.
- Google Assistant voice control: Play, Pause, Stop, Next and Previous.
- Bidirectional MPD playback state synchronization.
- Event-driven monitoring using the MPD `idle` protocol.
- Automatic reconnection after network interruptions and MPD server restarts.
- Live playback state display and Android TV navigation controls.
- Optimized audio buffering for live streaming.
- Elimination of stale buffered audio during playback resumption.
- Automatic startup after device reboot.
- Silent audio initialization for Android MediaSession activation.
- Proper service lifecycle and connection management.
- Recovery after power failure.

### Tested platform

- Chromecast with Google TV HD (boreal).
- Android TV 14 (API 34).
- MPD 0.24.4 on Debian Linux.

### Known limitations

- MPD hostname and ports are defined in the source code.
- Automatic startup requires an ADB battery optimization exemption on the tested device.
- Internet radio mode is not yet implemented.
- Compatibility with other Android TV devices has not been verified.
  
