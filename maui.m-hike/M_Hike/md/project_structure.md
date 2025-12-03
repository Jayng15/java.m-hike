# Folder Structure for M-Hike Project

This document defines the recommended folder structure for both the **Native Android (Java)** app and the **.NET MAUI** prototype.
It is optimized for clarity, grading, and AI-assisted development.

---

# 1. Android (Java) — Native App

M-Hike-Android/
│
├── app/
│ ├── src/
│ │ ├── main/
│ │ │ ├── java/
│ │ │ │ └── com/mhike/
│ │ │ │ ├── activities/
│ │ │ │ │ ├── AddHikeActivity.java
│ │ │ │ │ ├── ConfirmHikeActivity.java
│ │ │ │ │ ├── HikeListActivity.java
│ │ │ │ │ ├── HikeDetailsActivity.java
│ │ │ │ │ ├── EditHikeActivity.java
│ │ │ │ │ │
│ │ │ │ │ ├── ObservationListActivity.java
│ │ │ │ │ ├── AddObservationActivity.java
│ │ │ │ │ ├── EditObservationActivity.java
│ │ │ │ │ │
│ │ │ │ │ ├── SearchActivity.java
│ │ │ │ │ ├── SearchResultsActivity.java
│ │ │ │ │
│ │ │ │ ├── models/
│ │ │ │ │ ├── Hike.java
│ │ │ │ │ ├── Observation.java
│ │ │ │ │
│ │ │ │ ├── database/
│ │ │ │ │ ├── DatabaseHelper.java
│ │ │ │ │ ├── HikeDao.java
│ │ │ │ │ ├── ObservationDao.java
│ │ │ │ │
│ │ │ │ ├── adapters/
│ │ │ │ │ ├── HikeListAdapter.java
│ │ │ │ │ ├── ObservationListAdapter.java
│ │ │ │ │
│ │ │ │ ├── utils/
│ │ │ │ │ ├── DateUtils.java
│ │ │ │ │ ├── ValidationUtils.java
│ │ │ │ │
│ │ │ │ └── MainActivity.java
│ │ │ │
│ │ │ ├── res/
│ │ │ │ ├── layout/
│ │ │ │ │ ├── activity_add_hike.xml
│ │ │ │ │ ├── activity_confirm_hike.xml
│ │ │ │ │ ├── activity_hike_list.xml
│ │ │ │ │ ├── activity_hike_details.xml
│ │ │ │ │ ├── activity_edit_hike.xml
│ │ │ │ │ │
│ │ │ │ │ ├── activity_observation_list.xml
│ │ │ │ │ ├── activity_add_observation.xml
│ │ │ │ │ ├── activity_edit_observation.xml
│ │ │ │ │ │
│ │ │ │ │ ├── activity_search.xml
│ │ │ │ │ ├── activity_search_results.xml
│ │ │ │ │
│ │ │ │ ├── values/
│ │ │ │ │ ├── strings.xml
│ │ │ │ │ ├── colors.xml
│ │ │ │ │ ├── themes.xml
│ │ │ │ │
│ │ │ │ ├── drawable/
│ │ │ │ ├── mipmap/
│ │ │ │
│ │ │ ├── AndroidManifest.xml
│ │ │
│ │ └── test/
│ │
│ └── build.gradle


---

# 2. .NET MAUI — Cross-Platform Prototype
M-Hike-MAUI/
│
├── M_Hike/
│ ├── App.xaml
│ ├── App.xaml.cs
│ │
│ ├── Models/
│ │ └── Hike.cs
│ │
│ ├── Views/
│ │ ├── AddHikePage.xaml
│ │ ├── AddHikePage.xaml.cs
│ │ ├── HikeListPage.xaml
│ │ ├── HikeListPage.xaml.cs
│ │ ├── HikeDetailsPage.xaml
│ │ ├── HikeDetailsPage.xaml.cs
│ │
│ ├── ViewModels/ // optional but recommended
│ │ ├── AddHikeViewModel.cs
│ │ ├── HikeListViewModel.cs
│ │ └── HikeDetailsViewModel.cs
│ │
│ ├── Database/
│ │ ├── DatabaseService.cs
│ │ └── HikeRepository.cs
│ │
│ ├── Services/
│ │ └── ValidationService.cs
│ │
│ ├── Resources/
│ │ ├── Fonts/
│ │ ├── Images/
│ │ └── Styles/
│ │
│ ├── Platforms/
│ │ ├── Android/
│ │ ├── iOS/
│ │ └── Windows/
│ │
│ ├── M_Hike.csproj
