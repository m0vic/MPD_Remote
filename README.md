# MPD Player

**A voice-controlled MPD audio player for Android TV and Google TV.**

MPD Player turns an Android TV device into a network audio player connected to a Music Player Daemon (MPD) server, combining HTTP audio streaming, native Android media controls and Google Assistant voice commands.

The application is designed for everyday audio playback without requiring a visible user interface or an active TV screen.

## Features

- Native Google Assistant voice control.
- Play, Pause, Stop, Next and Previous commands.
- HTTP audio streaming using AndroidX Media3 and ExoPlayer.
- Bidirectional synchronization with the MPD server.
- Event-driven state monitoring using the MPD `idle` protocol.
- Automatic reconnection after network interruptions and MPD server restarts.
- Android TV interface with remote control navigation.
- Automatic startup after device reboot or power failure.
- Background operation without opening the application interface.
- No root access required.

## Voice commands

| Command | Action |
|---|---|
| Play | Start or resume playback |
| Pause the music | Pause playback |
| Stop | Stop playback |
| Next track | Skip to the next track |
| Previous track | Return to the previous track |

## Architecture

MPD is the authoritative source of playback state.

MPD Player receives playback commands through Android MediaSession, forwards them to the MPD server and monitors server-side state changes through a persistent TCP connection.

Audio is streamed directly from the MPD HTTP output using ExoPlayer.

The application automatically follows playback state changes initiated by other MPD clients.

## Requirements

- Android TV or Google TV device.
- MPD server with an enabled HTTP audio output.
- Network connectivity between the Android device and the MPD server.
- Android Studio for building the application from source.
- ADB for installation and initial autostart configuration.

### Tested environment

| Component | Configuration |
|---|---|
| Device | Chromecast with Google TV HD (boreal) |
| Operating system | Android TV 14 (API 34) |
| MPD server | Debian Linux |
| MPD version | 0.24.4 |
| Audio format | WAV, PCM 44.1 kHz / 16-bit / stereo |
| Playback engine | AndroidX Media3 / ExoPlayer |

Compatibility with other Android TV devices has not yet been verified.

## MPD server configuration

Add an HTTP audio output to your MPD configuration:

```conf
audio_output {
    type        "httpd"
    name        "Android TV"
    encoder     "wave"
    port        "8888"
    format      "44100:16:2"
    mixer_type  "software"
}
```

Restart MPD and ensure that the HTTP output is enabled.

The current application uses the following server configuration:

| Parameter | Value |
|---|---|
| MPD hostname | `tvbox` |
| MPD control port | `6600` |
| HTTP audio port | `8888` |

These values are currently defined in the source code. Adjust them to match your network configuration before building the application.

## Building and installation

Clone the repository:

```bash
git clone -b http-player https://github.com/m0vic/MPD_Remote.git
cd MPD_Remote
```

Open the project in Android Studio, build the application and install it on your Android TV device.

Launch the application at least once after installation.

## Automatic startup

MPD Player uses the Android `BOOT_COMPLETED` broadcast to start its media playback service automatically.

On the tested Chromecast device, the application must be exempted from Android battery optimization restrictions.

Run the following command using ADB:

```bash
adb shell dumpsys deviceidle whitelist +com.example.mpdhttpplayer
```

Verify the configuration:

```bash
adb shell dumpsys deviceidle whitelist | grep mpdhttpplayer
```

The application should now start automatically after reboot without manual intervention.

During service initialization, a short silent PCM audio fragment is played to register the application in Android's audio playback history and allow the system to select its MediaSession for media controls.

This operation does not start playback on the MPD server.

## Reliability

The following scenarios have been successfully tested:

- Playback control through Google Assistant.
- Playback control from external MPD clients.
- Synchronization of Android TV interface with MPD state.
- MPD server restart.
- Temporary Wi-Fi disconnection.
- Automatic service startup after Android reboot.
- Recovery after a real power outage.

## Roadmap

- Internet radio mode.
- Configurable MPD server address and ports.
- Remote control button remapping.
- Further startup and lifecycle improvements.
- Optional track metadata display.

## Project status

**Version 1.0 — initial functional release.**

Developed and tested for daily use on Chromecast with Google TV HD.

The project originated as an experiment in Google Assistant voice control of MPD and evolved into a standalone network audio player for Android TV.
## Development and acknowledgements

MPD Player was developed through close collaboration between **m0vic** and **ChatGPT (OpenAI)**.

ChatGPT played a key role throughout the development process, contributing to software architecture, implementation, debugging, technical research and documentation.

Hardware integration, practical testing, project requirements and engineering decisions were carried out by m0vic.

This project demonstrates how human engineering experience and AI-assisted software development can complement each other in solving real-world technical problems.
