# PicStore

A native Android (Java) photo album app that browses images from the [Lorem Picsum](https://picsum.photos) API with infinite scrolling, search, and offline favorites stored in a Room database.

## Overview

PicStore loads photos page by page from the Picsum `v2/list` endpoint and shows them in a scrolling list with the photographer's name. Users can search the loaded photos, like the ones they want to keep, and open a separate screen that lists their saved favorites from local storage.

## Features

- **Paginated, infinite scrolling**: photos are fetched 30 at a time and the next page loads automatically when you reach the bottom of the list.
- **Efficient image loading**: Glide loads images with a placeholder while loading and an error image on failure.
- **Search**: filter loaded photos by author name or image ID as you type.
- **Favorites**: tap the heart icon to save or remove a photo; favorites are stored in a local Room (SQLite) database.
- **Local storage screen**: a floating action button opens the list of saved photos, with an empty state when there are none.
- **Cached start-up**: photos already saved in the database are shown on launch; otherwise the first page is fetched from the API.
- **Error handling**: network errors show a message with a **Retry** button, plus loading indicators for the first load and for each new page.

## Tech stack

| Area | Details |
| --- | --- |
| Language | Java (source/target 1.8) |
| Build | Gradle Kotlin DSL (`build.gradle.kts`) |
| SDK levels | `minSdk 21`, `targetSdk 34`, `compileSdk 34` |
| Networking | Retrofit 2.9.0 with Gson converter |
| Images | Glide 4.16.0 |
| Local storage | Room 2.6.1 |
| UI | Material Components 1.12.0, RecyclerView, CardView, ConstraintLayout |
| API | [Lorem Picsum](https://picsum.photos) `GET /v2/list?page={page}&limit={limit}` |

## Project structure

```
app/src/main/java/com/example/photoalbumapp/
├── MainActivity.java          # Photo list, pagination, search, retry
├── LikedPhotosActivity.java   # Saved (liked) photos from the local database
├── PhotoAdapter.java          # RecyclerView adapter, Glide loading, like/unlike
├── Photo.java                 # Room entity + Gson model (id, author, download_url)
├── PhotoDao.java              # Room DAO queries
├── AppDatabase.java           # Room database singleton
├── PhotoRepository.java       # Fetches photos via Retrofit
├── ApiClient.java             # Retrofit client (base URL https://picsum.photos)
└── PhotoApiService.java       # Retrofit API interface
```

## Getting started

### Prerequisites

- Android Studio with Android SDK 34
- An Android device or emulator running Android 5.0 (API 21) or higher
- Internet connection (to fetch photos)

### Run

1. Clone the repository:
   ```bash
   git clone https://github.com/riyanachwani/PicStore.git
   ```
2. Open the project in Android Studio and let Gradle sync.
3. Run the `app` configuration on an emulator or a connected device.

No API key is required.

## Usage

- **Browse**: scroll down to load more photos automatically.
- **Search**: type an author's name or an image ID in the search bar.
- **Like / unlike**: tap the heart icon to save or remove a photo from favorites.
- **View favorites**: tap the local storage button (bottom right) to see saved photos.
- **Retry**: if loading fails, tap **Retry**.

## APK download

[Download the APK](https://drive.google.com/file/d/1hoIMOisg5ilkakCvQ0-PDE0Y-6kZbb3t/view?usp=sharing)

## Author

**Riya Nachwani** - [github.com/riyanachwani](https://github.com/riyanachwani)
