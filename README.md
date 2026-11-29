<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/hero-dark.svg">
    <img src="assets/hero-light.svg" alt="WishyClip, a free open-source frame-by-frame animation app for Android" width="100%">
  </picture>
</p>

<p align="center">
  <a href="https://github.com/wishissue/WishyClip/stargazers"><img src="https://img.shields.io/github/stars/wishissue/WishyClip?style=flat-square&logo=github&color=4B4FC9&labelColor=EBE8F4" alt="Stars"></a>
  <a href="https://github.com/wishissue/WishyClip/network/members"><img src="https://img.shields.io/github/forks/wishissue/WishyClip?style=flat-square&logo=github&color=0B5FFF&labelColor=EBE8F4" alt="Forks"></a>
</p>

<p align="center">
  <b>A free, open-source frame-by-frame 2D animation app for Android.</b><br>
  Draw, animate, add sound, export. No ads, no paywalls, no subscriptions, no tracking.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/platform-Android%208.0%2B-3ddc84?logo=android&logoColor=white" alt="Platform">
  <img src="https://img.shields.io/badge/language-Kotlin-7f52ff?logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285f4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/license-Apache%202.0-blue" alt="License">
</p>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/chips-dark.svg">
    <img src="assets/chips-light.svg" alt="Native Kotlin, Jetpack Compose, zero trackers, no ads, open source" height="40">
  </picture>
</p>

<p align="center">
  <a href="https://github.com/wishissue/WishyClip/releases"><img src="https://img.shields.io/github/v/release/wishissue/WishyClip?style=for-the-badge&logo=github&label=Version&color=4B4FC9&labelColor=2A2D8F" alt="Latest Version"></a>
  <a href="https://github.com/wishissue/WishyClip/releases"><img src="https://img.shields.io/github/downloads/wishissue/WishyClip/total?style=for-the-badge&logo=cloud&label=Downloads&color=0B5FFF&labelColor=0A3DA8" alt="Total Downloads"></a>
</p>

<p align="center">
  <sub>WishyClip is free and ad-free. A tip keeps the cat fed 🐱</sub><br><br>
  <a href="https://ko-fi.com/wishismachine"><img src="https://img.shields.io/badge/%E2%98%95-Buy%20Wishy%20a%20coffee-FFF1DC?style=for-the-badge&labelColor=FF8A65" alt="Buy Wishy a coffee on Ko-fi"></a>
  &nbsp;
  <a href="https://wishissue.github.io/wishy-apps/donate.html"><img src="https://img.shields.io/badge/%F0%9F%AA%99-Tip%20a%20little%20USDT-E3F6EC?style=for-the-badge&labelColor=26A17B" alt="Tip Wishy with USDT"></a>
</p>

> **Heads up:** WishyClip is an early beta and a small independent project, so some things may be rough or not work on your device. Please read [Known issues and limits](#known-issues-and-limits) and [tell me](#contact-and-bug-reports) if you hit a problem.
>
> *WishyClip is not affiliated with or endorsed by FlipaClip or Vblast.*

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/divider-dark.svg">
    <img src="assets/divider-light.svg" alt="" width="100%">
  </picture>
</p>

<a id="screenshots"></a>
## <img src="assets/shape-1.svg" height="26" align="top"> Screenshots

<div align="center">
<table align="center">
  <tr>
    <td align="center"><b>Home</b><br><img src="images/home.png" width="230" alt="Project list"></td>
    <td align="center"><b>New project</b><br><img src="images/projectsettings.png" width="230" alt="New project screen"></td>
    <td align="center"><b>Editor and timeline</b><br><img src="images/editor.png" width="230" alt="Editor with onion skin"></td>
  </tr>
  <tr>
    <td align="center"><b>Brushes</b><br><img src="images/brushes.png" width="230" alt="Brush picker"></td>
    <td align="center"><b>Text and fonts</b><br><img src="images/text.png" width="230" alt="Text editor"></td>
    <td align="center"><b>Themes and settings</b><br><img src="images/settings.png" width="230" alt="Settings"></td>
  </tr>
</table>
</div>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/divider-dark.svg">
    <img src="assets/divider-light.svg" alt="" width="100%">
  </picture>
</p>

<a id="why-wishy"></a>
## <img src="assets/shape-2.svg" height="26" align="top"> Why Wishy?

Animation apps tend to be either locked behind a subscription or full of ads. WishyClip gives you a canvas, a timeline and the tools you need, and nothing else.

- **Free for real.** No ads, no paywall, no subscription.
- **Private by default.** Projects stay on your device. The only thing the app ever sends over the internet is one request to GitHub, at start-up, asking whether a newer version exists (you can switch it off in Settings → About).
- **Built for drawing.** Stylus pressure, optional palm rejection, a stabilizer and motion-predicted, low-latency input.
- **Bring your own stuff.** Import brush packs, fonts and themes from other apps and communities.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/divider-dark.svg">
    <img src="assets/divider-light.svg" alt="" width="100%">
  </picture>
</p>

<a id="features"></a>
## <img src="assets/shape-3.svg" height="26" align="top"> Features

### Drawing and tools

| Feature | Details |
| --- | --- |
| **11 brushes + eraser** | Pen, Pencil, Marker, Airbrush, Calligraphy, Highlighter, Charcoal, Ink, Watercolor, Chalk and Pixel Pen. Size and opacity per brush |
| **Stabilizer** | Smooths wobbly lines, adjustable from the brush menu |
| **Stylus support** | Pressure sensitivity, low-latency input, and an optional **Palm Rejection** toggle in Settings |
| **Fill** | Flood fill with adjustable tolerance |
| **Lasso** | Freeform selection with move, resize and rotate |
| **Shapes** | Line, rectangle and ellipse |
| **Text** | Built-in fonts, plus your own `.ttf` / `.otf` files |
| **Eyedropper** | Picks the composited colour, including layer opacity and blend modes |
| **Mirror** | Left/right, top/bottom or 4-way symmetry. Works with brushes, the eraser, shapes and imported brushes |
| **Ruler** | A movable, rotatable straight edge that strokes snap to |
| **Canvas view** | Pinch zoom, pan and rotate, rotate-90 buttons and reset view |

### Layers

Add, delete, reorder, hide, lock, set opacity and **merge down**. Each layer has a blend mode: Normal, Multiply, Screen, Overlay, Darken, Lighten or Add.

### Animation

- **Frame timeline:** add, duplicate, delete, reorder, copy and paste frames, and set how long each frame is held.
- **Onion skin:** see the previous frame as a ghost while you draw.
- **Playback:** play and pause at your project's frame rate, with previous/next frame buttons.
- **Import as frames:** bring in images or a video clip.
- **Canvas presets:** Square 1:1, Landscape 16:9 and Portrait 9:16 (all 1080p), or a custom size.

### Audio

Import an audio file or record your voice at the playhead (Audio > *Record voice*, up to 10 minutes per recording, the microphone permission is asked on first use). Then trim it (start and length sliders; the sound file itself is never cut), split it at the playhead, change its volume and line it up on the timeline. Multiple tracks are supported. A clip is anchored to a position on the timeline, so inserting or deleting frames before it does not move it.

### Export

| Format | Output |
| --- | --- |
| **MP4** | H.264 video, with your audio tracks mixed in |
| **GIF** | Animated GIF that respects each frame's hold time |
| **PNG sequence** | A `.zip` of numbered PNG frames (`frame_001.png`, `frame_002.png`, ...) |
| **Current frame** | A single PNG |

Exports run in a foreground service with a progress notification, so you can leave the app while it works.

### Brushes, themes and layout

- **Brush import:** `.wbrush`, Krita `.kpp` and `.bundle`, Photoshop `.abr`, GIMP `.gbr` and `.gih`, and Procreate `.brush` and `.brushset`. See [`BRUSHES.md`](BRUSHES.md) for how the brush engine works.
- **Themes:** Cloud, Midnight, Flip Dark, AMOLED Black, Candy, Light and Dark, plus a theme editor and **JSON theme import**.
- **Layouts:** portrait and landscape, with a **left-handed mode**.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/divider-dark.svg">
    <img src="assets/divider-light.svg" alt="" width="100%">
  </picture>
</p>

<a id="finding-your-way-around-the-editor"></a>
## <img src="assets/shape-4.svg" height="26" align="top"> Finding your way around the editor

| Button | What it does |
| --- | --- |
| **←** (top left) | Back to your projects (your work is autosaved) |
| **Undo / Redo** | Step through your history |
| **Layers** (stack icon, top bar) | Open the layer panel |
| **⋮** (top bar) | More options |
| **Tool dock** (bottom) | Brush, eraser, lasso, fill, line, text and more. Tap the brush button to open the brush picker, which also has **Import brushes** |
| **Colour circle** | Open the colour picker |
| **▶ / ⏮ / ⏭** | Play, previous frame, next frame |
| **Onion skin** button | Show or hide the previous-frame ghost |
| **Duplicate / delete frame** buttons | Copy or remove the current frame |
| **+** in the frame strip | Add a new frame |
| **+** next to *Audio* | Add an audio track |

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/divider-dark.svg">
    <img src="assets/divider-light.svg" alt="" width="100%">
  </picture>
</p>

<a id="getting-started"></a>
## <img src="assets/shape-5.svg" height="26" align="top"> Getting started

### Easiest: download the APK

Grab an APK from the [Releases page](https://github.com/wishissue/WishyClip/releases) and open it on your phone. Android will ask you to allow installs from your browser or file manager the first time.

| File | Use it on |
| --- | --- |
| `WishyClip-1.1.0-arm64-v8a-release.apk` | Almost all modern phones and tablets (64-bit ARM) |
| `WishyClip-1.1.0-armeabi-v7a-release.apk` | Older 32-bit ARM devices |
| `WishyClip-1.1.0-universal-release.apk` | Any architecture (larger file) |

### Let GitHub build it for you

The release workflow (`.github/workflows/release.yml`) builds, signs and publishes release APKs on pushes to `main`.

### Build it yourself

Requirements: **Android Studio Ladybug (2024.2.1) or newer** (needed by Android Gradle Plugin 8.7.3) and **JDK 17**.

```bash
git clone https://github.com/wishissue/WishyClip.git
cd WishyClip

./gradlew assembleDebug        # debug APK: app/build/outputs/apk/debug/
./gradlew testDebugUnitTest    # JVM unit tests
./gradlew lintDebug            # Android lint
```

Release builds (`./gradlew assembleRelease`) are shrunk and split per CPU architecture. They are only signed if you provide a `keystore.properties` file and a `keystore/` folder, which are git-ignored. Without them the release APK is unsigned and will not install, so use `assembleDebug` for a quick local build.

### Install over USB

```
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/divider-dark.svg">
    <img src="assets/divider-light.svg" alt="" width="100%">
  </picture>
</p>

<a id="compatibility"></a>
## <img src="assets/shape-6.svg" height="26" align="top"> Compatibility

- **Android 8.0 (API 26) and newer.** Built against Android 15 (API 35).
- **Portrait and landscape.** The editor has a layout for each, and rotating the device does not restart the app.
- **Permissions:** notifications and a foreground service (for export progress), and storage write access on Android 8 to 9 only (to save exports). Internet, used only for the update check and for downloading an update you accept; and permission to ask Android to install that update.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/divider-dark.svg">
    <img src="assets/divider-light.svg" alt="" width="100%">
  </picture>
</p>

<a id="whats-stored-and-what-isnt"></a>
## <img src="assets/shape-7.svg" height="26" align="top"> What's stored, and what isn't

**Your projects live in a folder you choose, not inside the app.** When you create your first project (or in
Settings > Project folder) WishyClip asks you to pick a folder, for example `Documents/WishyClip`. Every
project gets its own sub-folder there, named after the project:

```
Documents/WishyClip/
    My Cat/
        wishyclip-project.json    the project (frames, layers, settings)
        wishyclip-project.bak     the previous save, kept as a safety copy
        layers/                   one PNG per layer picture (named by content, never edited afterwards)
        audio/                    imported sound files
        thumbnail.png
        README.txt
```

- **Uninstalling, clearing data, updating or crashing the app does not touch these folders.** After a
  reinstall, choose the same folder again and WishyClip lists the projects it finds so you can import them.
  (Android removes an app's access to a folder when the app is uninstalled, so the folder must be chosen again.)
- You can copy, zip, back up or share a project folder like any other folder, and put it wherever you like.
- Saves are crash-safe: pictures are never overwritten, the project file is written last and the previous one
  is kept as `.bak`, so an interrupted save always leaves a complete, readable project.
- A project saved by a **newer** version of WishyClip is never modified by an older one; it is listed as
  "saved by a newer version" instead.
- The app also keeps a fast working copy of your projects in its own storage (frames and layers as PNG bitmaps
  plus a local Room database). That copy is rebuilt from the folder, so losing it never loses a project.
- If the folder was changed by something else (another device, a sync app) the app does not overwrite it: it asks
  whether to keep the app's version or use the folder's.
- Removing a project from the app keeps its folder; you choose separately whether to delete the folder too.

Also stored in the app's private storage: brushes, fonts and themes you import, and your settings.

Nothing is uploaded anywhere by WishyClip. There are no accounts, no cloud sync and no analytics, ad or
crash-reporting SDKs. (If you choose a folder that another app syncs, such as a cloud drive, that app does the
syncing.) See [`PRIVACY.md`](PRIVACY.md) for the full policy.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/divider-dark.svg">
    <img src="assets/divider-light.svg" alt="" width="100%">
  </picture>
</p>

<a id="updates-and-releases"></a>
## <img src="assets/shape-8.svg" height="26" align="top"> Updates and releases

The app checks GitHub for a newer release when it starts. If there is one, a dialog offers **Update** or **Later**; *Later* simply asks again the next time the app opens. **Update** downloads the new APK, checks the checksum and that it is signed with the same key as the installed app, and then hands it to Android's installer (Android asks once for permission to install from this app). Your projects live in your project folder, so even if an update ever cannot be installed in place, installing the new version and choosing the same folder brings every project back.

Release builds are signed by GitHub Actions using repository secrets; keys are never committed to git.

<a id="under-the-hood"></a>
## <img src="assets/shape-9.svg" height="26" align="top"> Under the hood

| Layer | Choice |
| --- | --- |
| **Language** | Kotlin 2.0 |
| **UI** | Jetpack Compose with Material 3, custom design system in `ui/design/` |
| **Drawing** | `DrawingSurfaceView` with Android's motion-prediction library, `StrokeRenderer` and a dab-based brush engine |
| **Storage** | Room (projects, frames, layers, audio tracks), DataStore (settings), PNG layer bitmaps |
| **Audio** | Media3 ExoPlayer for playback, a waveform extractor for the timeline |
| **Export** | `MediaCodec` + `MediaMuxer` for MP4, a built-in GIF encoder, an audio mixer, and a foreground service |
| **Images** | Coil |
| **Tests** | JUnit and Robolectric unit tests for the canvas, brushes, data layer and exporter |

### Where things live

| Package | Responsibility |
| --- | --- |
| `canvas/` | Drawing surface, strokes, fill, lasso, ruler, onion skin, blending, undo |
| `brush/` | Brush file parsers and the on-disk brush store |
| `data/` | Database, repository, importers, settings, font and brush libraries |
| `audio/` | Multi-track playback, waveforms |
| `export/` | MP4 and GIF encoders, audio mixer, export service |
| `model/` | Tools, blend modes, mirror modes, presets |
| `ui/` | Design system, components and screens |

### Developer notes

- **Toolchain:** Gradle 8.9, Android Gradle Plugin 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, compile and target SDK 35, min SDK 26.
- **Architecture:** MVVM. `EditorViewModel` owns the editor state, and screens are Compose functions in `ui/screens/`.
- **Adding themes, tokens or icons:** see [`DESIGN.md`](DESIGN.md).
- **Adding brush formats:** see [`BRUSHES.md`](BRUSHES.md).
- **Contributing:** see [`CONTRIBUTING.md`](CONTRIBUTING.md).

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/divider-dark.svg">
    <img src="assets/divider-light.svg" alt="" width="100%">
  </picture>
</p>

<a id="known-issues-and-limits"></a>
## <img src="assets/shape-1.svg" height="26" align="top"> Known issues and limits

Being upfront about what can go wrong:

**Early beta**
- This is the first public beta. Expect bugs, and please report them.
- **Big canvases use more memory.** The New Project screen shows an estimated cache size, so check it before choosing a very large canvas or frame rate.

**Not finished yet**
- **Project folders:** the folder is written by one device at a time. Renaming a project renames its folder too, unless you renamed the folder yourself. Folders on slow or cloud-backed storage can make saving slower.
- **Layers are stored as full bitmaps.** Very long or very large projects use a lot of memory, so new canvases are limited to about 8.8 megapixels (for example 4096 x 2160).
- **Not available yet (code exists but is not connected to the app):** icon packs, and a tiled sparse layer store. They are deliberately not advertised until they work end to end. See `STABILITY_1_0.md`.
- **Krita and Procreate brush import is best effort.** The tip shape, name and spacing are recovered, but not grain or full dynamics. Computed round brushes inside `.abr` files are skipped.
- **Palm rejection is optional** and off until you turn it on in Settings.

**Things that may go wrong**
- Imported brush packs come from many sources, and some may not import or may look different from the original app.
- Very long video imports are limited to a maximum number of frames so a clip cannot fill your device.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/divider-dark.svg">
    <img src="assets/divider-light.svg" alt="" width="100%">
  </picture>
</p>

<a id="support-the-project"></a>
## <img src="assets/shape-2.svg" height="26" align="top"> Support the project

WishyClip is free, has no ads and no tracking, and is built in spare time. If it is useful to you, a tip helps me keep it going. It is completely optional.

<p align="center">
  <a href="https://ko-fi.com/wishismachine"><img src="https://img.shields.io/badge/%E2%98%95-Buy%20Wishy%20a%20coffee-FFF1DC?style=for-the-badge&labelColor=FF8A65" alt="Buy Wishy a coffee on Ko-fi"></a>
  &nbsp;
  <a href="https://wishissue.github.io/wishy-apps/donate.html"><img src="https://img.shields.io/badge/%F0%9F%AA%99-Tip%20a%20little%20USDT-E3F6EC?style=for-the-badge&labelColor=26A17B" alt="Tip Wishy with USDT"></a>
</p>

The crypto page has QR codes and a copy button for each network. You can also use the addresses below directly.

<details>
<summary><b>USDT wallet addresses</b></summary>

| Network | Address |
| --- | --- |
| **Tron (TRC20)** | `TUn7M6syjxrgfcUskaxH7UdjnpUngh3fYp` |
| **Ethereum (ERC20)** | `0x7c11cd045bb237e579e8ce58591313aff6f87781` |

Only send **USDT** on the matching network. Funds sent on a different network can't be recovered. Tron has much lower fees, and the minimum is 1 USDT.

</details>

Not able to donate? Starring the repo and sharing it with a friend helps just as much.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/divider-dark.svg">
    <img src="assets/divider-light.svg" alt="" width="100%">
  </picture>
</p>

<a id="contact-and-bug-reports"></a>
## <img src="assets/shape-3.svg" height="26" align="top"> Contact and bug reports

Something not working on your device? I want to hear about it.

- **Report a bug or ask a question:** open an issue at [github.com/wishissue/WishyClip/issues](https://github.com/wishissue/WishyClip/issues)
- **Contact me directly:** [github.com/wishissue](https://github.com/wishissue)

A good bug report includes:
- your phone or tablet model and Android version,
- what you did and what happened instead,
- a screenshot or screen recording if possible,
- the log, if you can get it: `adb logcat -d | grep -i -E "wishy|AndroidRuntime"`

Ideas, brush packs, themes and pull requests are welcome too. Read [`CONTRIBUTING.md`](CONTRIBUTING.md) and the [Code of Conduct](CODE_OF_CONDUCT.md) first. For security problems, see [`SECURITY.md`](SECURITY.md).

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/divider-dark.svg">
    <img src="assets/divider-light.svg" alt="" width="100%">
  </picture>
</p>

<a id="credits-and-licenses"></a>
## <img src="assets/shape-4.svg" height="26" align="top"> Credits and licenses

- Code: [Apache License 2.0](LICENSE)
- Libraries: AndroidX, Jetpack Compose, Room, Media3 ExoPlayer, Coil and Kotlin Coroutines (Apache-2.0)
- Icons: Material Symbols Rounded (Apache 2.0)
- Fonts: Plus Jakarta Sans and Bagel Fat One (SIL OFL 1.1), Inter (SIL OFL 1.1)
- App and design: made by [WishIssue](https://github.com/wishissue) (including the Wishy Blue palette and typography)

See [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) and [`ATTRIBUTIONS.md`](ATTRIBUTIONS.md) for the full accounting.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/divider-dark.svg">
    <img src="assets/divider-light.svg" alt="" width="100%">
  </picture>
</p>

<p align="center">
  Made for people who love to draw. 🐱
</p>
