# Jatre Namma Pride

A digital companion for **jatres** — the traditional village fairs of Karnataka. Native Android
app that helps visitors find events, navigate the fairground, and reunite with lost belongings.

Built with **Kotlin** and **Jetpack Compose**, backed by Firebase.

## Features

- 🎪 **Fair directory** — browse jatres with details, dates and descriptions
- 📅 **Event schedule** — what's happening and when, across the fair
- 🗺️ **Interactive map** — stalls, stages and amenities as map markers
- 🧳 **Lost & found** — report and claim lost items during the fair
- 👤 **Accounts** — login, profile, and an admin surface for organisers

## Architecture

```
app/src/main/java/com/example/jatrenammapride/
├── model/          Jatre, Event, FairLocation, LostItem, MarkerItem
├── repository/     JatreRepository, EventRepository, LostFoundRepository
├── navigation/     NavGraph, Screen — type-safe Compose navigation
└── ui/screens/     Splash, Login, Home, JatreDetail, Schedule,
                    Map, LostFound, Profile, Admin
```

A straightforward layered setup — Compose screens read from repositories, which own all
Firestore access.

## Tech stack

| | |
|---|---|
| **Language** | Kotlin |
| **UI** | Jetpack Compose · Material 3 · Compose Shimmer |
| **Navigation** | Navigation Compose |
| **State** | Lifecycle ViewModel Compose |
| **Backend** | Firebase Firestore |
| **Images** | Coil |

**minSdk** 24 · **compileSdk** 35

## Building

```bash
./gradlew assembleDebug
```

Requires a Firebase project — drop your own `app/google-services.json` in place before building.

---

Built by [Bhuvan Prakash](https://github.com/bhuvanp124)
