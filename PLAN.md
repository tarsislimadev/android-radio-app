# Android Radio App Implementation Plan

## 1. Goal

Replace the Compose starter template with a free, registration-free Android radio app that:

- Provides AM/FM station browsing and search.
- Tunes stations through the device's physical FM/AM receiver when supported.
- Uses a device's physical FM receiver when an appropriate Android device and tuner API/vendor support are available.
- Saves stations as favorites and opens them with one tap.
- Supports Android Auto for local radio controls.
- Preserves a simple, tuner-like interface.

The app will remain Android-only and operate entirely from local station data and local device radio hardware.

## 2. Current Baseline

- Kotlin + Jetpack Compose application generated from a NavigationSuite template.
- `MainActivity` currently displays placeholder navigation and a "Hello Android!" screen.
- Material 3, Compose UI, Adaptive Navigation Suite, Core KTX, and Lifecycle KTX are available.
- The app has no persistence, playback, or data-layer dependencies.
- The debug APK build workflow currently targets Android 37 and Java 17.
- Unit and instrumented test scaffolding exists but contains only example tests.
- No bundled station catalog or FM receiver implementation currently exists.

## 3. Assumptions and Decisions

1. "AM/FM" means local physical tuning only where the hardware/manufacturer exposes a supported Android tuner interface.
2. The initial station catalog will be bundled locally and may include frequency presets, call signs, genres, and locations.
3. The app will not require a login or account.
4. Favorites and listening preferences will remain on-device.
5. Android Auto will use a `MediaBrowserService` and Media3 session.
6. All app data and playback controls are local to the device.

## 4. Target Architecture

### Packages

Create feature-oriented packages under `com.tarsislimadev.android.radio.app`:

- `data/station` - station models, local catalog, and seed data.
- `data/favorites` - persistent favorite storage.
- `data/settings` - local user preferences.
- `player` - Media3 playback, service state, and Android session integration.
- `fm` - physical FM capability detection and tuner abstraction.
- `ui/home` - search and tuning interface.
- `ui/favorites` - favorite station list.
- `ui/station` - station details and playback controls.
- `ui/settings` - capability and playback settings.
- `ui/theme` - existing Material 3 theme.
- `ui/navigation` - destination and navigation state.

### Key abstractions

- `RadioRepository` provides catalog search and station lookup.
- `FavoritesRepository` provides observe/add/remove operations.
- `RadioPlayer` owns playback state and exposes it as Compose state.
- `FmReceiver` exposes capability detection and tune/seek operations.
- `PlayerService` runs foreground playback and exposes a MediaSession.

Use unidirectional data flow: repositories and services expose immutable state; ViewModels transform that state for Compose screens.

## 5. Implementation Phases

### Phase 1: Project Foundation

- Replace placeholder `Greeting` content and define real app navigation.
- Add Material icons or confirm resource ownership for all navigation and playback icons.
- Centralize strings in `res/values/strings.xml`.
- Add core app dependencies:
  - Media3 session for local playback integration.
  - Lifecycle ViewModel Compose integration.
  - Room or Jetpack DataStore, based on complexity.
- Add only the permissions required by the supported local FM and foreground-media APIs.
- Preserve the existing minimum SDK of 24 unless an added API requires a higher level.

### Phase 2: Station Catalog and Search

- Define a normalized station model containing stable ID, name, call sign, frequency, band, genre, location, and country.
- Bundle the station catalog as versioned local data or seed records.
- Implement repository behavior:
  - Load bundled stations immediately.
  - Search name, call sign, frequency, genre, location, and country.
  - Normalize whitespace and AM/FM frequency input.
  - Handle duplicate presets and malformed local records.
- Replace the profile placeholder with a Settings screen unless the destination is explicitly required.

### Phase 3: Favorites

- Persist favorites locally with Room or DataStore.
- Add star/unstar controls to station rows and detail screens.
- Build the Favorites destination from persisted state.
- Support empty, loading, and persistence-error states.
- Ensure a favorite remains available locally for its station metadata and tuning frequency.

### Phase 4: Radio Playback

- Add a Media3 foreground playback service for the device's physical radio session.
- Add play/pause, previous/next, stop, tuning, and error states.
- Add notification playback controls and a notification channel.
- Publish current station and metadata through MediaSession.
- Resume the last selected local station only after explicit user consent or a deliberate app setting.
- Do not request audio or location permissions unless a feature actually requires them.

### Phase 5: Physical FM Receiver

- Create an `FmReceiver` capability interface that can report unsupported devices and APIs.
- Probe for physical FM support at runtime.
- Integrate only through stable/public APIs or a device-specific implementation behind a feature flag.
- Implement tuning, scanning, seek/step, and signal-state abstractions where supported.
- Display a clear unsupported state instead of pretending that a station preset is a physical tuner connection.
- Add no privileged or undocumented radio-control calls.
- Verify behavior on devices that expose a supported receiver and document hardware variance.

### Phase 6: Android Auto

- Add a `MediaBrowserService` backed by the Media3 session.
- Expose Home, Favorites, and station browsing trees.
- Keep station names and metadata concise for vehicle interfaces.
- Handle safe search/play behavior with Android Auto restrictions.
- Test through Android Studio's Android Auto Desktop Head Unit or a compatible vehicle.

### Phase 7: UI Polishing and Accessibility

- Build a minimalist tuner screen with frequency/band context, selected station, play controls, search, and favorites.
- Keep Favorites and Search as top-level, high-value actions.
- Support narrow phones, landscape, tablet layouts, dark mode, dynamic color, and edge-to-edge insets.
- Provide TalkBack labels, 48dp targets, focus order, semantic state, and visible contrast.
- Preserve playback state and destinations across configuration changes and process restoration.

## 6. Testing Plan

### Unit tests

- Frequency parsing for FM and AM.
- Search matching across name, call sign, dial, genre, country, and location.
- Duplicate station removal and catalog normalization.
- Favorites add/remove/ordering behavior.
- Malformed local catalog records and unavailable local tuners.
- Player state transitions and error mapping.

### Compose UI tests

- Search filtering and empty results.
- Favorite/unfavorite action.
- Navigation between Home and Favorites.
- Unsupported-FM state.
- Buffering, playing, stopped, and error state presentation.

### Android/integration tests

- Room/DataStore favorite persistence across recreation.
- Media notification and session lifecycle.
- Foreground playback behavior across pause and service restart.
- Android Auto media browser response.

### Manual acceptance tests

- Clean install opens the app without registration.
- A station plays from the first screen.
- Search works for station name, call sign, frequency, genre, and location.
- Starred stations remain after app restart.
- Playback continues in the background and notification controls work.
- Unsupported FM hardware is handled honestly.
- Android Auto does not crash or interrupt local radio playback unexpectedly.
- The app builds and launches under a real Android emulator/device.

## 7. Validation and Release Gates

- `./gradlew testDebugUnitTest`
- `./gradlew assembleDebug`
- `./gradlew lintDebug`
- Instrumented tests when the emulator or device is available.
- Confirm APK generation from the existing GitHub Actions workflow.
- Verify a release build only after signing and catalog configuration are established.
- Ensure no API keys or service credentials are committed.

## 8. Deliverables

1. Complete station search and catalog repository.
2. Persistent Favorites.
3. Media3 local radio playback service.
4. Minimal tuner-style Compose UI.
5. Best-effort physical FM receiver integration.
6. Android Auto browser.
7. Unit, Compose, and integration test coverage for core behavior.
8. Updated README and build/configuration documentation.

## 9. Explicitly Deferred

- Apple and other platform integrations.
- Account creation, cloud sync, personalized recommendations, and analytics.
- Advertisement or paid-feature infrastructure.
- AM/FM content availability that depends on station licensing or a catalog provider.
