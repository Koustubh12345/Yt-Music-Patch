# Build notes - TenSei Morphe Patches

Local working record for the bundle published at
https://github.com/Koustubh12345/Yt-Music-Patch
Add-source link: https://morphe.software/add-source?github=Koustubh12345/Yt-Music-Patch

## Toolchain and template

- Built from the official template MorpheApp/morphe-patches-template
  (branch dev, commit 22cc048).
- Morphe Gradle plugin software.morphe.patches 2.3.0 (settings.gradle.kts).
- morphe-patcher 2.8.2 (io.github.morpheapp:morphe-patcher, Maven Central;
  its smali/dexlib2 and ARSCLib dependencies resolve from JitPack, which the
  plugin already configures - no GitHub Packages token is needed anywhere).
- Gradle 9.9.3 (wrapper), JDK 21 (CI uses Temurin 21; local JDK 21.0.13.1).
- Group app.tensei, bundle display name "TenSei Morphe Patches",
  author TenSei (Koustubh), license GPLv3 (template LICENSE file kept).

## Compatibility declaration (all versions)

Constants.kt declares one target for package
com.google.android.apps.youtube.music with AppTarget(version = null) and no
version-code pin. In the Morphe API that is the all-versions form: it
supports the latest app version and is expected to work with all other
versions. There is no 9.30.53 pin anywhere in the shipped bundle.

Why this is safe to declare:

- The glass preset only edits Morphe's own extension classes, which the
  official patches create, so it does not depend on the app version at all.
- Resource edits key on resource names (pivot_bar layout, mini_player_height
  dimen, mini_player row, mini_player_watch_fragment_spacer), never numeric
  resource IDs.
- The search patch anchors to stable features of the search flow (the
  toolbar class, the keyboard-show call and the focus request inside its
  activation method, and the fragment lifecycle methods that call it). It
  never relies on the obfuscated fragment class name (found by scanning for
  the lifecycle calls). When a version changes those targets, the patch
  throws a clear PatchException and changes nothing - it never guesses.

Verified on 9.30.53 (see validation below). Declared for all versions.
Per-version success depends on the fingerprint matches above, with clean
failure - not breakage - when a future version changes the targets.

## Patch inventory (mapped to the v11 mod recipe in ytmusic-mod/NOTES.md)

Patch "TenSei glass preset" (TenSeiGlassPresetPatch.kt):

1. Settings defaults in Morphe's extension Settings class (NOTES v2-v8):
   navigation_bar_glass TRUE, miniplayer_glass TRUE; nav height 120,
   width 95, button_spacing 96, rim 85, blur 12; miniplayer blur 10,
   corner_radius 32, artwork_padding 11. Opacity and all other keys are
   untouched. Implementation: each default is installed by saving the
   constructor's default register, loading the new value, and restoring the
   register after the constructor call, because several stock defaults share
   registers (the stock blur Integer is shared with opacity). Anchored on
   the setting field names, which are Morphe source-level names.
2. MusicGlassNavigationBar constants (v4/v5): FLOATING_ROOM = Dim.dp20,
   MAX_SYSTEM_ROOM_OVERLAP = 0, TOP_ROOM = Dim.dp12; plus the v7
   navigationTabCreated invalidate pair (pivot bar invalidate + glass
   drawable invalidateSelf when a glass drawable is active).
3. GlassCapsuleDrawable indicator alpha 0.15f to 0.35f (v4), located as the
   unique 0.15f narrow literal in updateStyle.
4. CapsuleHost.getSelectedTabView (v6+v7): a complete replacement
   implementation is prepended (every path returns, so the stock body with
   its hide-indicator gate is never reached). Resolution order: the tab the
   engine considers selected, then the TabLayout selected position, then
   child 0. This is what makes the oval show from a fresh start.
5. Resources (v4/v7/v8): pivot_bar.xml tabUnboundedRipple=false and
   tabRippleColor=@android:color/transparent; dimen mini_player_height
   68dp to 54dp; mini_player row layout margins 20dp both sides;
   mini_player_watch_fragment_spacer layout_marginEnd to 2.0dip.
   All done through the patcher's resourceXml API (compiled XML edits,
   no full decode).

Patch "TenSei search without keyboard" (SearchWithoutKeyboardPatch.kt):

6. Search opens without the keyboard (v11). A Fingerprint anchored on the
   toolbar activation method's two tail calls (the keyboard-show utility
   call and PlainTextEditText.requestFocus) finds the method without using
   its obfuscated name. The patch clones it as activateWithoutKeyboard with
   exactly those two calls removed (focus removal matters: the focus
   listener would re-trigger activation), then retargets the search
   fragment's onCreateView/onResume calls to the clone and deletes the
   fragment's own extra keyboard-show call in onResume. The toolbar's own
   tap and gesture callers keep using the stock method, so tapping the
   search box still opens the keyboard.

7. No drag code anywhere. The drag feature was cancelled by the user during
   the APK mod work; the bundle contains no DragTabListener/DragSelect
   equivalent (verified by grepping the patched output).

## Dependency and ordering findings

- The patcher has NO cross-bundle dependency mechanism: dependsOn only
  accepts patch objects from the same bundle (compile-time references).
  Executable patches from all loaded bundles run sorted by patch name
  (Patcher.kt, sortedBy name).
- "TenSei glass preset" and "TenSei search without keyboard" both sort
  after the official "Navigation bar" patch, and extension merging happens
  per patch at execution time, so the official patch's classes exist by the
  time the glass preset runs - when it was selected.
- If it was not selected, the glass preset throws a PatchException naming
  the missing official "Navigation bar" patch. It never silently no-ops.
- The README states the required selection plainly.

## Validation

Local environment note: the Gradle wrapper itself downloads fine, but the
Gradle daemon cannot be reached from the Gradle client in this VM (Java
loopback connections from a Java client are reset/dropped in this sandbox;
proven with a minimal Java socket test - a Python server and Python client
work, a Java server works, a Java client receives nothing). So the local
./gradlew buildAndroid could not run here. Two substitutes were used:

1. Local compile check: all patch sources were compiled with the Kotlin
   2.4.21 compiler (from the Gradle 9.9.3 distribution) against the real
   morphe-patcher 2.8.2 jar and its dependencies. Clean compile.
2. CI build proof: GitHub Actions (release.yml, the template's own flow)
   builds the bundle. First successful build: prerelease v1.0.0-dev.1.
   Prerelease v1.0.0-dev.3 contains the all-versions change and the
   const/16 register-width fix described below, and the stable release
   v1.0.0 (asset patches-1.0.0.mpp, 65,889 bytes) was published from main
   on 2026-12-10. The shipped stable artifact was itself run through the
   apply-test below: both patches OK.

Apply-test (the important one): the patcher library was driven directly
from a small local harness (Patcher API + loadPatchesFromJar, single JVM,
no daemon needed) against the fixture APK
~/workspace/user/files/YT_Music_0_7ayf.apk - an already Morphe-patched
YouTube Music 9.30.53, i.e. the exact class and resource surface the
patches tune. The patcher's own compatibility metadata is not enforced by
the library runner, so the Morphe package name of the fixture was not a
blocker and the shipped bundle's compatibility was never touched for the
test. Both the locally compiled test bundle and the shipped CI-built
patches-1.0.0-dev.3.mpp were run. Both patches report OK. The patcher moves
the six modified classes into a new classes11.dex; its output was
disassembled with baksmali and compared item by item with the v11 decode
tree (~/workspace/ytmusic-mod/verify_v11):

- Item 1 (Settings defaults): all 10 values present at the constructor
  sites - TRUE/TRUE, 120, 95, 96, 85, 12, 10, 32, 11. MATCH.
- Item 2 (constants + invalidate): FLOATING_ROOM sget Dim.dp20,
  MAX_SYSTEM_ROOM_OVERLAP const 0, TOP_ROOM sget Dim.dp12; invalidate pair
  present after the findMiniplayer call. MATCH.
- Item 3 (indicator alpha): updateStyle constant is 0x3eb33333 (0.35f);
  the output file has exactly 2 occurrences of 0.35f, same as v11. MATCH.
- Item 4 (CapsuleHost): prepended implementation with the engine-selected
  tab, TabLayout position fallback and child-0 fallback; the stock body
  (with the indicatorShown gate) remains below as dead code. Semantically
  MATCH with v11 (v11 replaced the body instead - same live behavior).
- Item 5 (resources): pivot_bar tabUnboundedRipple=false and
  tabRippleColor transparent; mini_player_height 54.0dip in the edited
  resources and 54.0dp in the recompiled resources.arsc; mini row margins
  20.0dip/20.0dip; spacer marginEnd 2.0dip. MATCH.
- Item 6 (search): SearchToolbarView gains activateWithoutKeyboard with
  zero keyboard/focus calls and the finish-setup call kept; stock f() is
  byte-identical (still has both calls); pdd onCreateView and onResume call
  the clone; zero f() references and zero keyboard-utility calls remain in
  pdd. MATCH.
- Item 7 (no drag): zero DragTabListener/DragSelect tokens in the patched
  output. MATCH.

One real bug was found and fixed by this process: the first CI bundle
(v1.0.0-dev.1) failed the apply-test in setIntConstant - the register
holding MAX_SYSTEM_ROOM_OVERLAP is wider than v15 in this clinit, and
const/4 cannot address it, so the inline smali did not parse. Fixed by
emitting const/16 for registers above v15 (commit "fix: Use const/16 for
wide registers in navigation bar constants", shipped in v1.0.0-dev.3).

Not device-tested: nobody has run the bundle in Morphe Manager on a phone
yet. The remaining proof is the user's own test - stock YouTube Music
(any version, 9.30.53 is the verified one) + official Morphe patches with
Navigation bar selected + this bundle.

## Publishing notes (GitHub)

- Repo created through the GitHub connector (contents/Git Data API; the
  helper cannot git push). Seeded with a contents-API commit because the
  Git Data API refuses an empty repo.
- package-lock.json (192 KB) is not in the repo: the helper passes request
  bodies as command-line arguments and the base64 body exceeds the OS
  argument limit. CI runs npm install, which regenerates it; the one
  visible effect was setup-node failing on its npm cache, so the
  "cache: 'npm'" line was removed from release.yml (template change, kept
  minimal).
- Releases are unsigned: MORPHE_SIGNING_KEY is not set (the connector
  cannot write Actions secrets). The template supports unsigned releases
  (signatureUrlTemplate is empty). To sign later: run
  ./gradlew generateSigningKey in a working Gradle environment, commit
  morphe-signing.pub, and add the key as the MORPHE_SIGNING_KEY secret in
  the repo settings.
- Some release.yml runs end with the Release step marked failed inside
  semantic-release even though the release and its .mpp asset published
  fine. The step that fails is the post-release bookkeeping: the
  patches-bundle.json commit never landed from the automation (the file
  stayed at the empty template placeholder on both branches, most likely
  because the changelog plugin's bundle step expects the signing setup).
  Repaired by hand on 2026-12-10: patches-bundle.json on main now carries
  the v1.0.0 values (version, created_at, release notes, download_url) in
  exactly the format the official Morphe patches repo uses, and the dev
  branch file carries the v1.0.0-dev.3 values. If a future release again
  leaves the file stale, update it the same way (or set up signing, which
  likely makes the plugin's own step work).
- The template's example extension (extensions/, app.template) is still in
  the tree and builds an inert example .mpe that no patch references. It is
  never merged into an app because no patch calls extendWith on it.

## v1.1.0 - Morphe's official YouTube Music patches merged in (2026-12-10)

- Source: MorpheApp/morphe-patches **v2.5.0** (latest stable), commit
  `26846266c8c5f747507cddb92fc3965bb02e4d0c`. Official bundle
  `patches-2.5.0.mpp` SHA-256
  `e9add83341dca919f32dc565a52aadbec3abd55cea47745bdc0f7e84a49a0412`.
- Route: Morphe's patch sources vendored into this repo (music + shared +
  all + util trees, stub subproject included), compiled against
  `io.github.morpheapp:morphe-patches-library` 2.4.0 from Maven Central
  (the official 2.3.3 pin is GitHub-Packages-only). Extension binaries
  (music, shared-youtube, shared .mpe) are taken prebuilt from the
  official v2.5.0 bundle by a CI step; the oversized addresources locale
  tree and one spoof JS file are fetched from the v2.5.0 source tarball
  in the same step (too large for the GitHub API, so not committed).
- Excluded: the YouTube and Reddit patch sets. Six YouTube helper files
  the music set imports are vendored slim (only the used declarations;
  their YouTube patch registrations removed), so no YouTube patch is in
  the bundle. Verified: the patcher lists 75 named patches, 69 declaring
  the stock music package, zero YouTube/Reddit patches.
- Dependency wiring: the glass preset (stock variant) has a real
  same-bundle `dependsOn(navigationBarPatch)`.
- Dual package support (added at TenSei's request): the TenSei patches
  declare both `com.google.android.apps.youtube.music` and
  `app.morphe.android.apps.youtube.music`, all versions on both. The
  glass preset ships as two variants sharing one execute body: the stock
  variant (with the Navigation bar dependency) and a Morphe-package
  variant without it. Reason: the patcher runs dependencies
  unconditionally, and Morphe's own chain refuses an already patched APK
  ("Provided APK is already modified with Morphe patches",
  MORPHE_BRANDING.TXT guard) - proven in the local harness, where the
  dependent variant fails on the fixture and the dependency-free variant
  passes. Per package: stock = full Morphe set + TenSei patches;
  Morphe package = TenSei patches apply directly on the existing glass
  engine, Morphe's own patches keep their stock-only declaration and
  are not offered there.
- Morphe's declared music versions: 9.15.51, 9.30.53, 9.35.54, plus
  experimental 9.44.52, 9.46.55, 9.47.52. TenSei patches: all versions.
- Release flow: feat commit on dev -> v1.0.0-dev.4 prerelease (the first
  run's note push was rejected by GitHub and left an orphan tag; the tag
  was deleted and the re-run published), then dev->main PR merged ->
  stable **v1.1.0** with `patches-1.1.0.mpp` (13,944,385 bytes, SHA-256
  `ad72d7b664e4a3f93126813de75530a210806d1b1def76e733f3b2d1e2a750de`).
  A v1.1.0-dev.1 prerelease was also cut from dev after the merge. The
  automation's patches-bundle.json success step failed again (rebase
  conflict), so patches-bundle.json was hand-repaired in the v1.0.0
  format on main and dev, same as before. Releases are still unsigned.
- Verification: local kotlinc check of all 265 sources clean; shipped
  v1.1.0 .mpp loaded in the local patcher harness lists Morphe's YT
  Music patches incl. "Navigation bar" plus both TenSei patches (75
  total); apply-test of the two TenSei patches against the Morphe-patched
  9.30.53 fixture (his original upload) passes with the shipped dev.4
  bundle. Caveat: an end-to-end run of the combined bundle needs a STOCK
  YouTube Music APK - only a phone test can settle that.
- Note: the template example extension was removed in this merge (the
  line in the v1.0.0 notes above no longer applies).
