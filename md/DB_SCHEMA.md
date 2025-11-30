# M-Hike Database Schema

This document defines the database schema for both the **Native Android (Java)** version (SQLite) and the **.NET MAUI** cross-platform prototype (SQLite via sqlite-net or EF Core Lite).  

The schema includes two primary entities:

1. **Hike** – Represents a planned hike.
2. **Observation** – Represents notes/observations recorded during a hike.

The relationship is:

Hike (1) ---- (Many) Observation

---

# 1. Entity Definitions

## 1.1 Hike Entity

Represents a single planned hike.

### Fields

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | INTEGER PRIMARY KEY AUTOINCREMENT | yes | Unique identifier |
| name | TEXT | yes | Name of hike |
| location | TEXT | yes | Location/place |
| date | TEXT | yes | ISO date |
| parkingAvailable | INTEGER | yes | 0 or 1 |
| length | TEXT | yes | Length in km/miles |
| difficulty | TEXT | yes | Easy/Medium/Hard |
| description | TEXT | no | Notes |
| customField1 | TEXT | optional | Extra field |
| customField2 | TEXT | optional | Extra field |

---

## 1.2 Observation Entity

### Fields

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | INTEGER PRIMARY KEY AUTOINCREMENT | yes | Unique |
| hikeId | INTEGER | yes | FK to Hike |
| observationText | TEXT | yes | Main text |
| timestamp | TEXT | yes | ISO datetime |
| comments | TEXT | optional | Notes |

---

# 2. Database Relationship Diagram

Hikes (1) --> (Many) Observations

---

# 3. SQLite Table Definitions

## Hikes Table
CREATE TABLE IF NOT EXISTS Hikes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    location TEXT NOT NULL,
    date TEXT NOT NULL,
    parkingAvailable INTEGER NOT NULL,
    length TEXT NOT NULL,
    difficulty TEXT NOT NULL,
    description TEXT,
    customField1 TEXT,
    customField2 TEXT
);

## Observations Table
CREATE TABLE IF NOT EXISTS Observations (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    hikeId INTEGER NOT NULL,
    observationText TEXT NOT NULL,
    timestamp TEXT NOT NULL,
    comments TEXT,
    FOREIGN KEY (hikeId) REFERENCES Hikes(id) ON DELETE CASCADE
);

---

# 4. Recommended Indexes

CREATE INDEX IF NOT EXISTS idx_hike_name ON Hikes (name);
CREATE INDEX IF NOT EXISTS idx_hike_location ON Hikes (location);
CREATE INDEX IF NOT EXISTS idx_observation_hikeId ON Observations (hikeId);

---

# 5. Validation Rules

### Hike
- name, location, date, difficulty must be provided
- parkingAvailable only 0 or 1

### Observation
- observationText required
- timestamp should default to now

---

# 6. Cascading Deletes
Deleting a hike removes its observations.

---

# End of DB_SCHEMA.md
