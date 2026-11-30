<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/herodark.svg">
    <img src="assets/hero-light.svg" alt="WishyClip, a free open-source frame-by-frame animation app for Android. No ads, no paywalls, no trackers." width="100%">
  </picture>
</p>

<p align="center">
  <a href="#screenshots"><img src="assets/nav-screenshots.svg" height="36" alt="Screenshots"></a>
  <a href="#features"><img src="assets/nav-features.svg" height="36" alt="Features"></a>
  <a href="#getting-started"><img src="assets/nav-install.svg" height="36" alt="Install"></a>
  <a href="#whats-stored-and-what-isnt"><img src="assets/nav-files.svg" height="36" alt="Your files"></a>
  <a href="#support-the-project"><img src="assets/nav-support.svg" height="36" alt="Support"></a>
</p>

<p align="center">
  <b>A free, open-source frame-by-frame 2D animation app for Android.</b><br>
  Draw, animate, add sound, export. No ads, no paywalls, no subscriptions, no tracking.
</p>

<p align="center">
  <a href="https://github.com/wishissue/WishyClip/releases"><img src="assets/btn-download.svg" height="56" alt="Download the APK"></a>
</p>

<p align="center">
  <a href="https://github.com/wishissue/WishyClip/releases"><img src="https://img.shields.io/github/v/release/wishissue/WishyClip?style=for-the-badge&logo=github&label=Version&color=0166FF&labelColor=001B3E" alt="Version"></a>
  <a href="https://github.com/wishissue/WishyClip/releases"><img src="https://img.shields.io/github/downloads/wishissue/WishyClip/total?style=for-the-badge&logo=cloud&label=Downloads&color=12A38A&labelColor=00473A" alt="Downloads"></a>
</p>

<p align="center">
  <img src="assets/stats.svg" width="100%" alt="27 brushes, 7 layer blend modes, 4 export formats, 20 built-in themes">
</p>

> [!NOTE]
> WishyClip is an early beta and a small independent project, so some things may be rough or not work on your device. Please read [Known issues and limits](#known-issues-and-limits) and [tell me](#contact-and-bug-reports) if you hit a problem.

*WishyClip is not affiliated with or endorsed by FlipaClip or Vblast.*

<p align="center"><img src="assets/divider-light.svg" width="100%" alt=""></p>

## What's new in 1.2

- **Wishy look.** Four new Wishy Blue themes (Light, Dark, Dusk, OLED) and Plus Jakarta Sans across the whole interface. With no saved choice the app follows your system light/dark setting, and Settings → Theme has a *Follow system* option.
- **Layers rebuilt.** Layers are now shared by all frames: add, reorder, hide, lock, blend, rename or delete a layer once and it applies everywhere. Empty layers use no memory, so 20+ layers no longer lag. Deleting or merging a layer asks first because it affects every frame.
- **Select tool rework.** The Lasso now only *selects*: outlining an area no longer changes your drawing. Choose **Freeform** or **Rectangle**, then **Move**, **Cut**, **Copy** or **Paste**. Cut and Copy keep the area for Paste, which drops it on the selected layer of any frame, where it was copied from, ready to move.
- **16 new original brushes** (graphite, inks, charcoal, pastel, gouache, bristle and more) installed into your brush library on first launch. Pencils, charcoal, pastel and spray also get darker as you press harder.
- **Accurate playback up to 60 fps.** Playback runs on a fixed schedule instead of drifting 2 to 4% fast, and frames are loaded ahead of the playhead.
- **Drawing aids.** A magnifier (loupe) while you draw, canvas controls, a draggable eyedropper in the colour picker, onion-skin and audio-track previews, and a customisable minimised tool rail.
- **In-app updates.** WishyClip checks GitHub Releases at start-up and offers **Update** or **Later**. The APK is checksum-verified and must be signed with the same key as the installed app.
- **Keyboard shortcuts that work.** `B` brush, `E` eraser, `F` fill, `L` lasso, `T` text, `R` ruler, `M` mirror, `O` onion skin, `Space` play, arrows to step frames, `Ctrl+Z` / `Ctrl+Shift+Z` / `Ctrl+Y` for undo and redo.
- **Safer saving.** Saves never crash the app, pictures are written atomically, corrupt layer files are quarantined instead of overwritten, and low memory shows a message instead of crashing.
- **Fixes.** Projects imported from your project folder now show their thumbnail on the home screen. Palm rejection and haptic feedback now actually work, GIF timing no longer runs slow, a duplicated layer no longer comes back blank, Back closes open panels before leaving the editor, and screens no longer draw under the system bars.

See [`CHANGELOG.md`](CHANGELOG.md) for the full list.

## Screenshots

| **Home** | **Editor and onion skin** | **Brushes** |
| :---: | :---: | :---: |
| [<img src="images/home.png" alt="Project list" width="240">](images/home.png) | [<img src="images/editor2.png" alt="Editor with onion skin and the tool dock" width="240">](images/editor2.png) | [<img src="images/brushes.png" alt="Brush picker" width="240">](images/brushes.png) |

<details>
<summary><b>More screenshots</b></summary>

| **New project** | **Text and fonts** | **Themes and settings** |
| :---: | :---: | :---: |
| [<img src="images/projectsettings.png" alt="New project screen" width="240">](images/projectsettings.png) | [<img src="images/text.png" alt="Text editor" width="240">](images/text.png) | [<img src="images/settings.png" alt="Settings" width="240">](images/settings.png) |

</details>

## Why Wishy?

Animation apps tend to be either locked behind a subscription or full of ads. WishyClip gives you a canvas, a timeline and the tools you need, and nothing else.

- **Free for real.** No ads, no paywall, no subscription.
- **Private by default.** Projects stay on your device. The only thing the app sends over the internet is one request to GitHub at start-up asking whether a newer version exists (switch it off in Settings → About).
- **Built for drawing.** Stylus pressure, optional palm rejection, a stabilizer, a magnifier and motion-predicted, low-latency input.
- **Bring your own stuff.** Import brush packs, fonts and themes from other apps and communities.
- **Your files, your folder.** Projects live in a folder you pick, so reinstalling or clearing the app never touches them.

<p align="center"><img src="assets/divider-light.svg" width="100%" alt=""></p>

## Features

**Drawing and tools**

| Feature | Details |
| --- | --- |
| **11 brushes + eraser** | Pen, Pencil, Marker, Airbrush, Calligraphy, Highlighter, Charcoal, Ink, Watercolor, Chalk and Pixel Pen. Size and opacity per brush |
| **16-brush starter pack** | Graphite HB / 6B, Sketch pencil, Colour pencil, Technical pen, Ink liner, Brush pen, Dry ink, Charcoal stick, Pastel, Gouache, Oil flat, Bristle, Splatter, Stipple and Spray grain. Original, generated in code, and editable or deletable |
| **Pressure response** | Stylus pressure changes size, and for pencils, charcoal, pastel and spray it also changes darkness |
| **Stabilizer** | Smooths wobbly lines, adjustable from the brush menu |
| **Magnifier** | A loupe that stays in the corner away from your pen so your hand never covers it |
| **Stylus support** | Pressure, low-latency input, and an optional **Palm Rejection** toggle (fingers navigate, stylus or mouse draws) |
| **Fill** | Flood fill with adjustable tolerance |
| **Select** | Freeform or rectangle selection. Outline an area, then **Move** (with resize and rotate), **Cut**, **Copy** or **Paste**. Nothing changes until you pick an action, and every change can be undone |
| **Shapes** | Line, rectangle and ellipse |
| **Text** | Built-in fonts, plus your own `.ttf` / `.otf` files |
| **Eyedropper** | Picks the composited colour, including layer opacity and blend modes. Draggable from the colour picker |
| **Mirror** | Left/right, top/bottom or 4-way symmetry for brushes, eraser, shapes and imported brushes |
| **Ruler** | A movable, rotatable straight edge that strokes snap to |
| **Canvas view** | Pinch zoom, pan and rotate, rotate-90 buttons and reset view |
| **Tool rail** | Pin the tools you use most to the minimised rail, and drag the dock where you want it |

**Layers and animation**

- **Layers are shared by all frames.** Add, delete, reorder, hide, lock, rename, set opacity, **merge down**, and pick one of 7 blend modes (Normal, Multiply, Screen, Overlay, Darken, Lighten, Add). Only the drawings are per frame. Up to 64 layers per frame.
- **Sparse layers.** A layer that has never been painted costs no memory.
- **Frame timeline:** add, duplicate, delete, reorder, copy and paste frames, and set how long each frame is held.
- **Onion skin:** see the previous frame as a ghost while you draw.
- **Playback:** play and pause at your project's frame rate (up to 60 fps) with previous/next frame buttons.
- **Import as frames:** bring in images or a video clip.
- **Canvas presets:** Square 1:1, Landscape 16:9 and Portrait 9:16 (all 1080p), or a custom size from 64 to 4096 px per side.

**Audio and export**

Import an audio file or record your voice at the playhead (Audio → *Record voice*, up to 10 minutes per recording; the microphone permission is asked on first use). Trim it, split it at the playhead, change its volume and line it up on the timeline. Multiple tracks are supported, and a clip stays anchored to its timeline position when you insert or delete frames before it.

| Format | Output |
| --- | --- |
| **MP4** | H.264 video, with your audio tracks mixed in |
| **GIF** | Animated GIF whose total length matches the animation |
| **PNG sequence** | A `.zip` of numbered PNG frames (`frame_00001.png`, `frame_00002.png`, ...) |
| **Current frame** | A single PNG |

Exports run in a foreground service with a progress notification, so you can leave the app while it works. Blank layers are skipped, which makes exports of many-layer projects much faster.

**Brushes, themes and layout**

- **Brush import:** `.wbrush`, Krita `.kpp` and `.bundle`, Photoshop `.abr`, GIMP `.gbr` and `.gih`, and Procreate `.brush` and `.brushset`. See [`BRUSHES.md`](BRUSHES.md).
- **Themes:** 20 built in (Indigo, Wishy Blue, Wishy, Coral, Material You, Cloud, Midnight, Flip Dark, AMOLED Black, Candy, Light and Dark, in light, dark, dusk and OLED variants where they exist), plus a theme editor and **JSON theme import**.
- **Layouts:** portrait and landscape, with a **left-handed mode**.
- **Accessibility:** 48 dp tool buttons, visible keyboard focus, TalkBack labels, value and range on sliders, and a hardware-keyboard shortcut set.

## Finding your way around the editor

| Button | What it does |
| --- | --- |
| **←** (top left) | Back to your projects (your work is autosaved). Closes any open panel or dialog first |
| **Undo / Redo** | Step through your history |
| **Layers** (stack icon, top bar) | Open the layer panel |
| **⋮** (top bar) | More options, including export |
| **Tool dock** (left side, or right in left-handed mode; drag to move it) | Brush, eraser, lasso, fill, line, text and more. Tap the brush button for the brush picker, which also has **Import brushes** |
| **Colour circle** | Open the colour picker |
| **▶ / ⏮ / ⏭** | Play, previous frame, next frame |
| **Onion skin** button | Show or hide the previous-frame ghost |
| **⋮** (timeline) | Duplicate, copy, cut, paste, move or delete the current frame, manage audio tracks and set the frame rate |
| **+** in the frame strip | Add a new frame |
| **+** next to *Audio* | Add an audio track |

<p align="center"><img src="assets/divider-light.svg" width="100%" alt=""></p>

## Getting started

### Easiest: download the APK

Grab the latest APK from the [Releases page](https://github.com/wishissue/WishyClip/releases) and open it on your phone. There is one universal file for every device, named `WishyClip-<version>.apk`, with a `.sha256` checksum next to it. Android will ask you to allow installs from your browser or file manager the first time. After that, WishyClip can update itself from inside the app.

### Build it yourself

Requirements: **Android Studio Ladybug (2024.2.1) or newer** (needed by Android Gradle Plugin 8.7.3) and **JDK 17**.

```
git clone https://github.com/wishissue/WishyClip.git
cd WishyClip

./gradlew assembleDebug        # debug APK: app/build/outputs/apk/debug/
./gradlew testDebugUnitTest    # JVM unit tests
./gradlew lintDebug            # Android lint
```

Install over USB:

```
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Debug builds use the app id `org.wishyclip.app.debug`, so they install next to the release app instead of replacing it.

Release builds (`./gradlew assembleRelease`) are shrunk and only signed if you provide a keystore, either through a git-ignored `keystore.properties` file or the `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD` environment variables. Without one the release APK is unsigned and will not install, so use `assembleDebug` for a quick local build.

### Let GitHub build it for you

The release workflow (`.github/workflows/release.yml`) builds, signs and publishes a universal release APK on every push to `main`, versioned `<BASE_VERSION>.<run number>`. It needs the repository secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`. Keys are never committed to git.

<p align="center"><img src="assets/divider-light.svg" width="100%" alt=""></p>

## Compatibility

- **Android 8.0 (API 26) and newer.** Built against Android 15 (API 35).
- **Portrait and landscape.** The editor has a layout for each, and rotating the device does not restart the app.
- **Permissions:**
  - Notifications and a foreground service, for export progress.
  - Microphone, only when you record your voice.
  - Internet, only for the update check and for downloading an update you accept.
  - Permission to ask Android to install that update.
  - Storage write access on Android 8 to 9 only, to save exports.

## What's stored, and what isn't

**Your projects live in a folder you choose, not inside the app.** When you create your first project (or in Settings → Project folder) WishyClip asks you to pick a folder, for example `Documents/WishyClip`. Every project gets its own sub-folder there:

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

- **Uninstalling, clearing data, updating or crashing the app does not touch these folders.** After a reinstall, choose the same folder again and WishyClip lists the projects it finds so you can import them.
- You can copy, zip, back up or share a project folder like any other folder.
- **Saves are crash-safe.** Pictures are never overwritten, the project file is written last and the previous one is kept as `.bak`, so an interrupted save always leaves a complete, readable project. Undecodable layer files are set aside as `*.png.corrupt` instead of being overwritten.
- A project saved by a **newer** version of WishyClip is never modified by an older one; it is listed as "saved by a newer version" instead.
- The app keeps a fast working copy in its own storage (PNG bitmaps plus a local Room database). That copy is rebuilt from the folder, so losing it never loses a project. Android backup is turned off so a restored database can never go out of sync with your pictures.
- If something else changed the folder (another device, a sync app) the app asks whether to keep its version or use the folder's.
- Removing a project from the app keeps its folder; you choose separately whether to delete it.

Also kept in the app's private storage: brushes, fonts and themes you import, and your settings.

Nothing is uploaded anywhere by WishyClip. There are no accounts, no cloud sync and no analytics, ad or crash-reporting SDKs. (If you pick a folder that another app syncs, such as a cloud drive, that app does the syncing.) See [`PRIVACY.md`](PRIVACY.md).

## Updates and releases

The app checks GitHub for a newer release when it starts. If there is one, a dialog offers **Update** or **Later**. **Update** downloads the new APK, verifies its checksum and that it is signed with the same key as the installed app, then hands it to Android's installer. Your projects live in your project folder, so even if an update cannot be installed in place, installing the new version and choosing the same folder brings every project back.

## Under the hood

| Layer | Choice |
| --- | --- |
| **Language** | Kotlin 2.0 |
| **UI** | Jetpack Compose with Material 3, custom design system in `ui/design/` |
| **Drawing** | Compose `DrawingCanvas`, `StrokeRenderer` with dirty-rect updates, and a dab-based brush engine |
| **Layers** | Sparse per-frame bitmaps, a memory-budgeted frame cache and a look-ahead loader for playback |
| **Storage** | Room (projects, frames, layers, audio tracks), DataStore (settings), PNG layer bitmaps, a user-chosen project folder |
| **Audio** | Media3 ExoPlayer for playback, a waveform extractor for the timeline |
| **Export** | `MediaCodec` + `MediaMuxer` for MP4, a built-in GIF encoder, an audio mixer and a foreground service |
| **Updates** | GitHub Releases parser, checksum and signature verification, system package installer |
| **Images** | Coil |
| **Tests** | JUnit and Robolectric unit tests (about 35 test classes) covering canvas, brushes, data, export, audio and updates |

| Package | Responsibility |
| --- | --- |
| `canvas/` | Strokes, fill, lasso, ruler, onion skin, blending, undo, playback clock, loupe |
| `brush/` | Brush file parsers, the starter pack and the on-disk brush store |
| `data/` | Database, repository, importers, project folders, settings, font and brush libraries |
| `audio/` | Multi-track playback and waveforms |
| `export/` | MP4 and GIF encoders, audio mixer, export service |
| `update/` | Update check, verification and install |
| `model/` | Tools, blend modes, mirror modes, presets, project limits |
| `ui/` | Design system, components and screens |

**Developer notes**

- **Toolchain:** Gradle 8.9, Android Gradle Plugin 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, compile and target SDK 35, min SDK 26.
- **Architecture:** MVVM. `EditorViewModel` owns the editor state, and screens are Compose functions in `ui/screens/`.
- **Database changes:** every schema version bump must add a Room `Migration`. There is no destructive fallback.
- **Strings:** UI labels are moving into `strings.xml` so the app can be translated.
- **Adding themes, tokens or icons:** see [`DESIGN.md`](DESIGN.md). **Adding brush formats:** see [`BRUSHES.md`](BRUSHES.md). **Contributing:** see [`CONTRIBUTING.md`](CONTRIBUTING.md).

## Known issues and limits

Being upfront about what can go wrong:

**Early beta**

- Expect bugs, and please report them.
- **Big canvases use more memory.** The New Project screen shows an estimated cache size. New canvases are limited to about 8.8 megapixels (for example 4096 x 2160) and 64 layers per frame.

**Not finished yet**

- **Project folders:** a folder is written by one device at a time. Renaming a project renames its folder too, unless you renamed the folder yourself. Slow or cloud-backed storage can make saving slower.
- **Not connected to the app yet:** icon packs and a tiled layer store. They are not advertised until they work end to end.
- **No smudge or blur tool** yet. See [`docs/FLIPACLIP_GAP_ANALYSIS.md`](docs/FLIPACLIP_GAP_ANALYSIS.md).
- **Krita and Procreate brush import is best effort.** Tip shape, name and spacing are recovered, but not grain or full dynamics. Computed round brushes inside `.abr` files are skipped.
- **Palm rejection is optional** and off until you turn it on in Settings.
- Some interface text is not translated yet.

**Things that may go wrong**

- Imported brush packs come from many sources, and some may not import or may look different from the original app.
- Very long video imports are limited to a maximum number of frames so a clip cannot fill your device.

<p align="center"><img src="assets/divider-light.svg" width="100%" alt=""></p>

## Support the project

WishyClip is free, has no ads and no tracking, and is built in spare time. If it is useful to you, a tip helps me keep it going and keeps the cat fed. It is completely optional.

<p align="center">
  <a href="https://ko-fi.com/wishismachine"><img src="assets/btn-coffee.svg" height="48" alt="Buy Wishy a coffee on Ko-fi"></a>
  &nbsp;
  <a href="https://wishissue.github.io/wishy-apps/donate.html"><img src="assets/btn-usdt.svg" height="48" alt="Tip Wishy with USDT"></a>
</p>

The crypto page has QR codes and a copy button for each network. You can also use the addresses below directly.

| Network | Address |
| --- | --- |
| **Tron (TRC20)** | `TUn7M6syjxrgfcUskaxH7UdjnpUngh3fYp` |
| **Ethereum (ERC20)** | `0x7c11cd045bb237e579e8ce58591313aff6f87781` |

Only send **USDT** on the matching network. Funds sent on a different network can't be recovered. Tron has much lower fees, and the minimum is 1 USDT.

Not able to donate? Starring the repo and sharing it with a friend helps just as much.

## Contact and bug reports

Something not working on your device? I want to hear about it.

- **Report a bug or ask a question:** [open an issue](https://github.com/wishissue/WishyClip/issues)
- **Contact me directly:** [github.com/wishissue](https://github.com/wishissue)

A good bug report includes:

- your phone or tablet model and Android version,
- what you did and what happened instead,
- a screenshot or screen recording if possible,
- the log, if you can get it: `adb logcat -d | grep -i -E "wishy|AndroidRuntime"`

Ideas, brush packs, themes and pull requests are welcome too. Read [`CONTRIBUTING.md`](CONTRIBUTING.md) and the [Code of Conduct](CODE_OF_CONDUCT.md) first. For security problems, see [`SECURITY.md`](SECURITY.md).

## Credits and licenses

- Code: [Apache License 2.0](LICENSE)
- Libraries: AndroidX, Jetpack Compose, Room, Media3 ExoPlayer, Coil and Kotlin Coroutines (Apache-2.0)
- Icons: Material Symbols Rounded (Apache 2.0), also used in the README artwork under `assets/` ([license copy](assets/icons/LICENSES/MATERIAL_SYMBOLS_LICENSE.txt))
- README style inspired by [Orion Store](https://github.com/RookieEnough/Orion-Store) by RookieEnough
- Fonts: Plus Jakarta Sans and Bagel Fat One (SIL OFL 1.1), Inter (SIL OFL 1.1)
- App and design: made by [WishIssue](https://github.com/wishissue), including the Wishy Blue palette and typography

See [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) and [`ATTRIBUTIONS.md`](ATTRIBUTIONS.md) for the full accounting.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/footer-dark.svg">
    <img src="assets/footer-light.svg" alt="WishyClip: made for people who love to draw." width="100%">
  </picture>
</p>

<p align="center">
  <a href="https://github.com/wishissue/WishyClip">GitHub repository</a> ·
  <a href="https://github.com/wishissue/WishyClip/releases">Releases</a> ·
  <a href="https://github.com/wishissue/WishyClip/issues">Issues</a>
</p>
