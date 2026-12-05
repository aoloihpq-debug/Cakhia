# Cakhia TV – Vidda C2S

Android TV WebView wrapper for https://cakhiazkk.cc/.

- Landscape immersive layout for TV
- Android TV launcher entry
- Remote D-pad / OK input forwarded to the website
- Fullscreen video via WebChromeClient
- Keeps display awake
- Refreshes the homepage every 5 minutes only when the homepage is open; does not reload during fullscreen playback or on match/detail pages

## Build APK
GitHub Actions builds a debug APK on every push to main and on manual workflow dispatch.

Open **Actions → Build Cakhia TV APK**, then download the artifact named **CakhiaTV-ViddaC2S-debug** after the run succeeds.

## Install
Extract app-debug.apk from the artifact ZIP, copy it to the Vidda C2S, enable installation from unknown sources for the file manager, and install.

## Important limitation
This app displays the Cakhia website directly. No public M3U/M3U8 playlist was provided and this project does not extract or convert private website streams into IPTV URLs, or bypass login, DRM, anti-bot protections, ads, or geographic restrictions. Playback depends on what the website makes available to ordinary visitors and on the projector's WebView/codecs.
