# Patches

> Generated from `patches-list.json` — **v1.1.0-dev.1** (`dev`) · **76 patches** across **2 apps** · back to [README](README.md)

---

## YouTube Music (com.google.android.apps.youtube.music)

**Supported versions:** `experimental 9.47.52` `experimental 9.46.55` `experimental 9.44.52` `9.35.54` `9.30.53` `9.15.51`

| Patch | Details |
|---|---|
| **A-B loop** | Adds an option to loop part of a song by long-pressing the seekbar to set the loop start and end. |
| **Android Auto** | Bypasses certificate checks and restores YouTube Music Home recommendations, Library collections, and podcasts in Android Auto. |
| **Android Auto third-party apps** | Allows third-party Android Auto apps, such as DriveDeck, Gearslip, AARE and Flywheel, to browse Home and Library. Any installed app can then browse YouTube Music. |
| **App refresh rate** | Adds an option to change the app refresh rate. |
| **Apple Music animated artwork** | Adds an option to show the animated album artwork of Apple Music in the player. |
| **Change header** | Adds an option to change the header logo in the top left corner of the app.<br><sub>Options: Custom header logo</sub> |
| **Change miniplayer color** | Adds an option to change the miniplayer background color to match the fullscreen player. |
| **Change start page** | Adds an option to set which page the app opens in instead of the homepage. |
| **Check watch history domain name resolution** | Checks if the device DNS server is preventing user watch history from being saved. |
| **Crossfade** | Adds a true dual-player crossfade between consecutive tracks. |
| **Custom branding** | Adds options to change the app icon and app name. For mounted (root) installations the branding is applied while patching, because it cannot be changed from the app settings.<br><sub>Options: App name, Custom icon, App icon</sub> |
| **Custom font** | Adds an option to show the app with the device system font or a custom TTF or OTF font file instead of YouTube Sans. |
| **Disable DRC audio** | Adds options to disable DRC (Dynamic Range Compression) audio and loudness normalization. |
| **Disable QUIC protocol** | Adds an option to disable QUIC (Quick UDP Internet Connections) network protocol. |
| **Disable audio ducking** | Adds an option to keep the volume unchanged when another app plays a short sound, such as a notification. |
| **Disable auto captions** | Adds an option to disable captions from being automatically enabled. |
| **Disable dislike redirection** | Adds an option to prevent skipping to the next track when the dislike button is pressed. |
| **Disable swipe to change track** | Adds options to disable changing the track by swiping left or right on the player or the miniplayer. |
| **Discord Rich Presence** | Adds an option to show the playing track on your Discord profile. |
| **Downloads** | Adds support to download songs, albums, and playlists using the in-app download button, either inside YouTube Music or with an external downloader app, and exports songs and videos saved by the app to the device. |
| **Enable audio/video switch** | Adds an option to switch between the song and the music video of a track without YouTube Music Premium, and for tracks the app has no other version for. |
| **Enable debugging** | Adds options for debugging and exporting Morphe logs to the clipboard. |
| **Enable exclusive audio playback** | Enables the option to play audio without video. |
| **Enable forced miniplayer** | Adds an option to enable forced miniplayer when switching between music videos, podcasts, or songs. |
| **Enable swipe to dismiss miniplayer** | Adds an option to enable dismissing the miniplayer by swiping down on it. |
| **Force original audio** | Adds an option to always use the original audio track. |
| **Force portrait orientation** | Adds an option to keep the app in portrait orientation when the device is rotated. |
| **Glass menus** | Adds an option to show the menus as frosted glass, with the content behind the menu blurred. This patch works on Android 12 and newer. |
| **GmsCore support** | Allows the app to work without root by using a different package name when patched using a GmsCore instead of Google Play Services. |
| **Hide ads** | Adds options to hide fullscreen ads, Premium promotions and video ads. |
| **Hide flyout menu components** | Adds options to hide individual items from the player and queue flyout menus. |
| **Hide layout components** | Adds options to hide general layout components. |
| **Hide music action buttons** | Adds options to hide action buttons under the player. |
| **Jam queue sharing** | Shares the host queue and playback controls through an authenticated Jam bridge. Root installation is not supported. |
| **Media notification controls** | Adds options to disable the seekbar and previous/next buttons in the media notification and headphone controls. |
| **Miniplayer previous and next buttons** | Adds options to show previous and next track buttons in the miniplayer. |
| **Navigation bar** | Adds options to hide and change the bottom navigation bar (such as the Upgrade button) and the upper navigation toolbar. |
| **Network proxy** | Adds settings to route supported network requests through an HTTP or HTTPS proxy. Including this patch may cause connectivity problems on certain devices |
| **No automatic mix** | Adds an option to play a single song without filling the queue with a mix. The mix becomes autoplay songs instead, so the autoplay setting decides whether it plays. |
| **Open other music player links** | Opens Spotify, Apple Music and Deezer song, album and artist links in YouTube Music. The links must be turned on in the "Open by default" settings of the app. Root installation is not supported. |
| **Open system share sheet** | Adds an option to always open the system share sheet instead of the in-app share sheet. |
| **Pause when muted** | Adds an option to pause playback when the system volume is muted, and to resume it when the volume is raised. |
| **Play album songs** | Adds an option to play the songs of albums instead of their music videos. |
| **Playback speed** | Adds options to change the playback speed and pitch of tracks. |
| **Playlist tags** | Adds an option to tag playlists from their menu, and to filter the Library playlists by tag. |
| **Playlist track tap action** | Adds an option to play only the tapped track of a playlist or album, or to add it to the queue, instead of replacing the queue with the whole playlist. |
| **PoToken provider** | Adds option to get PoToken using an external PoToken minter app. |
| **Queue likes filter** | Adds an option to remove songs with few likes from auto-generated mixes and radio, using the like counts of Return YouTube Dislike. Playlists and albums are left unchanged. |
| **Remember repeat state** | Adds an option to remember the repeat state when playing a new track or playlist. |
| **Remember shuffle state** | Adds an option to remember the shuffle state when playing a new track or playlist. |
| **Remember video quality** | Adds options to set default video qualities and remember the last selected video quality. |
| **Remove background playback restrictions** | Removes restrictions on background playback, including playing kids videos in the background. |
| **Remove viewer discretion dialog** | Adds an option to remove the dialog that appears when opening a video that has been age-restricted by accepting it automatically. This does not bypass the age restriction. |
| **Return YouTube Dislike** | Adds an option to show the dislike count of tracks with Return YouTube Dislike. |
| **Sanitize sharing links** | Removes the tracking query parameters from shared links. |
| **Scrobbling** | Adds options to add played tracks to Last.fm and ListenBrainz. |
| **Settings menu filter** | Adds an option to hide items on the standard YouTube Music settings screen by their visible name. |
| **Skip silence** | Adds an option to automatically skip silent pauses in audio playback. |
| **Smart loudness control** | Adds an option to change the loudness target of loudness normalization from the player menu, and to raise the volume of quiet tracks. |
| **Sonos Cast** | Adds an option to stream the audio to Sonos and other UPnP speakers on the same Wi-Fi network from the Cast button. |
| **SoundProof** | Adds an option to skip tracks of artists reported as AI in the SoundProof community database. |
| **SponsorBlock** | Adds options to enable and configure SponsorBlock, which can skip non-music segments. |
| **Spoof app version** | Adds an option to trick the app into thinking you are running an older version. |
| **Spoof video streams** | Adds options to spoof the client video streams to fix playback. |
| **TenSei glass preset** | Turns on Morphe's floating glass navigation bar and miniplayer with TenSei's tuned preset: bigger aligned bar, slim miniplayer, bold sliding selected-tab oval, lighter blur and no tab ripple. Applied on top of the "Navigation bar" patch. |
| **TenSei search without keyboard** | Opening search shows suggestions without popping up the keyboard. Tap the search box when you want to type. |
| **Theme** | Adds options for theming, and settings to change the app foreground and background colors.<br><sub>Options: Dark theme color</sub> |
| **Third-party lyrics** | Adds synced lyrics from 20+ providers with word-sync karaoke, translation, romanization, ruby, fullscreen, sharing and offline dictionaries. |
| **Video effects** | Adds an option to change the colors of videos or add visual effects, such as black and white. |

---

## YouTube Music (app.morphe.android.apps.youtube.music)

| Patch | Details |
|---|---|
| **TenSei glass preset** | Turns on Morphe's floating glass navigation bar and miniplayer with TenSei's tuned preset: bigger aligned bar, slim miniplayer, bold sliding selected-tab oval, lighter blur and no tab ripple. Applied on top of the "Navigation bar" patch. |
| **TenSei search without keyboard** | Opening search shows suggestions without popping up the keyboard. Tap the search box when you want to type. |

---

## Universal

| Patch | Details |
|---|---|
| **Change installer source** | Spoofs the installer source so the app appears to be installed from an app store.<br><sub>Options: Spoofed package installer name</sub> |
| **Clone app** | Changes the app package name to allow installing the same app multiple times. By default ".morphe" is appended to the package name. Each cloned install must use a unique package name. Cloning does not work with all apps and using this patch may cause app crashes or other unexpected behavior.<br><sub>Options: Package name, Update permissions, Update providers</sub> |
| **Disable Play Store updates** | Disables Play Store updates by setting the version code to the maximum allowed. This patch may cause unexpected issues with some apps and does not work if the app is installed by root mounting |
| **Override certificate pinning** | Overrides certificate pinning, allowing to inspect traffic via a proxy. |
| **Spoof signature** | Spoofs the package signature of the original APK. |
