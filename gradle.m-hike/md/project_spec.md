# M-Hike Project Specification (AI-Ready)

## 1. Project Overview
M-Hike is a mobile application for hikers to record planned hikes, store observations made during hikes, perform searches, and later upload data to a server. The coursework requires delivering both:

1. A **Native Android App (Java)** implementing features (a–d).
2. A **Cross-platform Xamarin/.NET MAUI prototype** implementing features (e–f).

Additional (optional) enhancements (g) may be implemented in either or both apps.

---

## 2. Required Features

### Feature (a) — Enter Hike Details (Android/Java)
The user must enter the following fields:

| Field | Requirement | Input Type |
|-------|------------|------------|
| name | required | text |
| location | required | text (or GPS auto-fill if enhanced) |
| date | required | date picker |
| parkingAvailable | required | Switch / RadioGroup |
| length | required | numeric/text |
| difficulty | required | Spinner (Easy/Medium/Hard) |
| description | optional | text |
| customField1 | required/optional | text/choice |
| customField2 | required/optional | text/choice |

Required fields show error message if left empty.
After validation → show a **confirmation screen** (editable).

---

### Feature (b) — Store, View, Edit, Delete (Android/Java)
All data must be stored in **SQLite**.
Users must be able to:

- Insert a new hike
- List all hikes
- View hike details
- Edit a hike
- Delete a single hike
- Delete all hikes (reset database)

---

### Feature (c) — Observations (Android/Java)
Each hike can have multiple observations.

Observation fields:

| Field | Requirement |
|--------|------------|
| observationText | required |
| timestamp | required (default: now) |
| comments | optional |

Users can:

- View observations linked to a hike
- Add / edit / delete observations
- Store them in SQLite with foreign key

---

### Feature (d) — Search (Android/Java)
Two-level search:

1. **Basic search:** search by name (exact or partial)
2. **Advanced search:** filter by:
   - name
   - location
   - date
   - length

Search results appear in a list. Selecting an item shows full details.

---

## 3. Xamarin/.NET MAUI Requirements

### Feature (e) — Cross-platform Prototype
Re-implement as much of feature (a) as possible using .NET MAUI:

- Add Hike
- Validate fields
- Basic UI only

### Feature (f) — Persistence in MAUI
Implement as much of feature (b) as possible:

- SQLite storage
- List hikes
- View details (if possible)

---

## 4. Optional Enhancements (Feature g)
Bonus features demonstrating advanced skills:

- Add photos to hikes or observations
- Auto-detect location with GPS
- Show locations on a map
- Integrate external API (e.g., weather data)
- Push notifications for planned hikes
- Cloud backup sync
- Export hikes as PDF or share data

---

## 5. Data Architecture

### Hike Table
| Column | Type |
|--------|------|
| id | INTEGER PK AUTOINCREMENT |
| name | TEXT |
| location | TEXT |
| date | TEXT |
| parkingAvailable | INTEGER (0/1) |
| length | TEXT or REAL |
| difficulty | TEXT |
| description | TEXT |
| customField1 | TEXT |
| customField2 | TEXT |

### Observation Table
| Column | Type |
|--------|------|
| id | INTEGER PK AUTOINCREMENT |
| hikeId | INTEGER FK |
| observationText | TEXT |
| timestamp | TEXT |
| comments | TEXT |

---

## 6. UI Screens (Android)
### Hikes
- AddHikeActivity
- ConfirmHikeActivity
- HikeListActivity
- HikeDetailsActivity
- EditHikeActivity

### Observations
- ObservationListActivity
- AddObservationActivity
- EditObservationActivity

### Search
- SearchActivity
- SearchResultsActivity

---

## 7. Deliverables
- Complete Android Studio project
- MAUI project folder
- SQLite DB included
- APK build
- README + screenshots
- Optional enhancement description

---

# End of PROJECT_SPEC.md
