# M-Hike

Native Android app (Java) for recording hikes with observations, search, and SQLite persistence. Includes a .NET MAUI prototype (to be added) for cross-platform proof of concept.

## Features
- Add/confirm hikes with validation; edit/delete existing hikes.
- Store hikes/observations in SQLite with FK cascade; photo URIs stored for both.
- List hikes; view details and jump to observations.
- Add/edit/delete observations per hike.
- Basic search by name or advanced filters (name, location, date, length).
- Optional enhancements: attach photos to hikes/observations, GPS autofill of location, and “View on map” deep link from hike details.

## Project Structure
- `app/` – Android project (Java) under `com.mhike`.
  - Activities: add/confirm/list/details/edit hikes; search; list/add/edit observations.
  - Data: `database/DatabaseHelper`, `HikeDao`, `ObservationDao`; models in `models/`.
  - UI: layouts under `res/layout`, adapters under `adapters/`, shared validation in `utils/`.
- `md/` – Spec, structure, and DB schema docs.
- `.NET MAUI` prototype folder will live alongside when implemented.

## Build & Run (Android)
1. Open in Android Studio (Giraffe+), or use CLI:
   - `./gradlew assembleDebug` to build.
   - `./gradlew installDebug` to deploy to a running emulator/device.
2. Min SDK 24, target/compile SDK 36. Package ID: `com.mhike`.
3. Launcher goes to hike list; add a hike, confirm, then view details and observations.
4. Location/photo permissions: grant location for autofill; gallery access when attaching images uses the system picker.

## Notes
- SQLite enforces foreign keys and cascade delete; deleting a hike removes its observations.
- String resources centralize labels/messages for easier polish/localization.
- Empty list states are shown in hike and observation lists.
