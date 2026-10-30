# PicStore

A native Android (Java) photo album app that browses images from the [Lorem Picsum](https://picsum.photos) API, with infinite scrolling, search, a full-screen photo view and favorites saved on the phone.

## Overview

PicStore loads photos page by page from the Picsum `v2/list` endpoint and shows them in a grid of photo cards with the photographer's name. You can search the loaded photos, open any photo full screen, save the ones you like, and see your saved photos even when you're offline.

## Features

- **Photo grid with infinite scrolling**: photos load 30 at a time, and the next page loads when you reach the bottom. The grid shows 2 columns on phones, 3 on small tablets and 4 on large screens.
- **Light thumbnails**: cards load a 480 × 600 resized image instead of the full original (often 5000px wide), with a placeholder while loading and an error tile on failure.
- **Search**: filter loaded photos by photographer or photo number as you type. Extra spaces and letter case are ignored, and a clear message shows when nothing matches.
- **Full-screen photo view**: tap a card to see the whole photo on a dark background, with its photographer, number and original size, plus **Save** and **Share** buttons. The image is scaled to at most 1600px on its longest side.
- **Favorites**: tap the heart on any card to save or remove a photo. Saved photos are stored in a local Room database, and hearts stay in sync across screens.
- **Saved photos screen**: lists everything you saved, with a photo count, an empty state, and **Undo** after removing a photo.
- **Clear errors**: the app tells apart no connection, a timeout, too many requests, a server problem and a bad response. A failed first load shows a full screen message with **Try again** and a shortcut to saved photos; a failed later page shows a message with **Retry** and keeps the photos already loaded.
- **Survives rotation**: the feed, search and scroll position are kept in a ViewModel.
- **Light and dark themes**: every screen follows the system setting.

## Design

PicStore has its own plum and rose look, chosen to feel like a photo gallery and to let the photos stand out.

| Role | Light | Dark |
| --- | --- | --- |
| Primary (plum) | `#5B2C83` | `#D7B8FF` |
| Accent (rose) | `#E0457B` | `#FF8FB0` |
| Background | `#FBF8FC` | `#16121B` |
| Photo view (lightbox) | `#120D17` | `#120D17` |

- **Home**: a serif plum title, a pill shaped search field, and photo cards with rounded corners in a 4:5 print shape. Each card has a soft gradient so the photographer's name reads on any photo, and a heart button in the corner.
- **Saved button**: a rose floating button that shrinks while you scroll down and grows back when you scroll up.
- **Saved photos**: a toolbar with a back button and photo count, and a friendly empty state with a button back to browsing.
- **Photo view**: a dark lightbox so the photo is the focus.
- **App icon**: two stacked prints, rose behind and white in front, on plum.

## Tech stack

| Area | Details |
| --- | --- |
| Language | Java (source/target 1.8) |
| Build | Gradle Kotlin DSL (`build.gradle.kts`) |
| SDK levels | `minSdk 21`, `targetSdk 34`, `compileSdk 34` |
| Networking | Retrofit 2.9.0 with Gson converter, OkHttp timeouts |
| Images | Glide 4.16.0 |
| Local storage | Room 2.6.1 |
| Architecture | ViewModel and LiveData (AndroidX Lifecycle) |
| UI | Material Components 1.12.0 (Material 3), RecyclerView, ConstraintLayout |
| API | [Lorem Picsum](https://picsum.photos) `GET /v2/list?page={page}&limit={limit}` |

## How it's built

```
app/src/main/java/com/example/photoalbumapp/
├── MainActivity.java          # Home screen: grid, search, paging, error states
├── PhotoListViewModel.java    # Feed state that survives rotation; loading, search, favorites
├── FeedState.java             # What the home screen shows at a given moment
├── PaginationState.java       # Which page comes next, and when the feed has ended
├── PhotoFilter.java           # Search matching (photographer or photo number)
├── LikedPhotosActivity.java   # Saved photos screen with undo
├── PhotoDetailActivity.java   # Full-screen photo view with save and share
├── PhotoDetailArgs.java       # Checks the photo passed to the photo view
├── PhotoAdapter.java          # Photo cards; redraws only what changed
├── PhotoListUtils.java        # Stable ids, merging pages, marking saved photos
├── FavoritesStore.java        # Reads and writes favorites off the main thread
├── Photo.java                 # Room entity and Gson model
├── PhotoDao.java              # Room queries
├── AppDatabase.java           # Room database (version 2, with migration)
├── AppExecutors.java          # Shared background and main thread executors
├── PhotoRepository.java       # Fetches pages and turns failures into LoadError
├── PhotoValidator.java        # Drops photos with a missing id or bad address
├── LoadError.java             # Kinds of loading failure and their messages
├── PicsumUrls.java            # Resized thumbnail and full-view addresses
├── Event.java                 # One-time messages from the ViewModel
├── ApiClient.java             # Shared Retrofit client with timeouts
└── PhotoApiService.java       # Retrofit API interface
```

The home screen always shows the live feed from the API; the database is only used for saved photos and to show which photos are hearted. Version 2 of the database adds a unique index on the photo id, and its migration removes any duplicate favorites saved by older versions instead of wiping the database.

## Getting started

### Prerequisites

- Android Studio with Android SDK 34
- An Android device or emulator running Android 5.0 (API 21) or higher
- Internet connection (to fetch photos; saved photos open offline)

### Run

1. Clone the repository:
   ```bash
   git clone https://github.com/riyanachwani/PicStore.git
   ```
2. Open the project in Android Studio and let Gradle sync.
3. Run the `app` configuration on an emulator or a connected device.

No API key is required.

### Tests

The project has 82 JVM unit tests covering search, paging, error mapping, photo validation, image addresses, list merging, the repository and the favorites store. Run them with:

```bash
./gradlew test
```

## Usage

- **Browse**: scroll down to load more photos automatically.
- **Search**: type a photographer's name or a photo number in the search bar.
- **View a photo**: tap a card to open it full screen; use **Share** to send its link.
- **Save / remove**: tap the heart on a card, or **Save** in the photo view.
- **Saved photos**: tap the rose **Saved** button (bottom right). Removing a photo there offers **Undo**.
- **Errors**: if loading fails, tap **Try again** or **Retry**.

## APK download

[Download the APK](https://drive.google.com/file/d/1hoIMOisg5ilkakCvQ0-PDE0Y-6kZbb3t/view?usp=sharing)

Note: this APK was built before the latest changes, so it doesn't include the new design and features yet.

## Author

**Riya Nachwani** - [github.com/riyanachwani](https://github.com/riyanachwani)
