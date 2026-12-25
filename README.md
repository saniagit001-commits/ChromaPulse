# Chroma Pulse

Android application (Java + XML) built for the *Android Application Development* course.
**Chroma Pulse** is a Stroop-effect colour game: a colour name appears in a different ink
colour and the player must tap the correct colour before the timer runs out.

The project grows across four assignments, and this repository contains all of them:

| Assignment | Topic | Status |
|---|---|---|
| 1 | Feasibility study | Submitted as a document |
| 2 | Common screens (splash, login, register, password recovery, dashboard, profile) | Done |
| 3 | Adapters, data integration, menus, tabs and navigation drawer | Done |
| 4 | Offline support and cloud sync, web service with Postman, WebView, notifications | Done |

---

## Assignment 3: Features

### Adapters

| Adapter | Type | Where | Why |
|---|---|---|---|
| `ArrayAdapter<String>` with `simple_list_item_1` | **Default** | How to Play screen (`HowToPlayActivity`) | Each row is one plain line of text |
| `ScoreAdapter extends BaseAdapter` with `item_score.xml` | **Custom** | Score History screen (`ScoresActivity`) | Each row has a name, mode and date, points and a menu button; uses the ViewHolder pattern |

### Data sources

| Data | Source | Class / file |
|---|---|---|
| Score history (create, read, update, delete) | **SQLite** database `chromapulse.db`, table `scores` | `ScoreDbHelper`, model `Score` |
| Game rules list | String-array resource | `res/values/arrays.xml` |
| Registered users, selected game mode | SharedPreferences | `LoginActivity`, `RegisterActivity`, `DashboardActivity` |

The database is seeded with 3 demo scores, and every finished game is saved automatically
by `GameActivity`.

### Menus

| Menu | How to open it | Actions | Resource |
|---|---|---|---|
| **Options menu** | Toolbar of the Score History screen | Play Game, Clear All Scores, Profile, Logout | `menu_options.xml` |
| **Context menu** | Long-press a score row | Edit player name, Delete | `menu_context.xml` |
| **Popup menu** | Tap the arrow button on a score row | View Details, Share Score | `menu_popup.xml` |

### Navigation

- **Tabs** (`TabLayout`) on the Score History screen: **All** (newest first) and **Top 5**
  (highest scores, `ORDER BY score DESC LIMIT 5`).
- **Navigation drawer** (`DrawerLayout` + `NavigationView`) on the Dashboard: Dashboard,
  Play Game, Scores, How to Play, Profile, Logout. The header shows the user's name and email.

### The game

- Word mode (tap the colour the word says) and Ink mode (tap the colour of the ink), chosen from the Dashboard.
- 3 lives, a countdown timer that gets shorter after each correct answer, pulse and shake animations.
- When the lives run out, the score is saved to SQLite and the Game Over dialog shows the score and best score.

---

## Assignment 4: Features

| Component | Status | Implementation |
|---|---|---|
| Offline support (SharedPreferences + SQLite) | Done | Users and game mode in SharedPreferences, scores in SQLite with a `synced` flag |
| External / cloud sync | Done | `SyncManager` uploads unsynced scores to a Supabase database |
| Web service with Postman testing | Done | Supabase REST API (GET and POST) called with `HttpURLConnection` and tested in Postman |
| WebView mini browser | Done | `WebActivity`: address bar, progress bar, in-app links, Back navigation |
| In-app notifications (one reusable function) | Done | `NotificationHelper.show(context, title, text)` |
| Map integration (optional) | Not implemented | - |
| AI model integration (optional) | Not implemented | - |

### Offline support and cloud sync

The app works without internet. Every finished game is saved to SQLite first, with `synced = 0`.
`SyncManager` then uploads the waiting rows on a background thread:

1. `GameActivity.endGame()` saves the score locally and starts a sync.
2. `SyncManager` reads the rows with `synced = 0` (the 3 demo rows are skipped) and sends each as a POST request.
3. A `2xx` answer marks the row `synced = 1`. If the phone is offline the row stays at 0 and is retried
   after the next game or from **Scores > menu > Sync now**.

| Layer | Technology | Purpose |
|---|---|---|
| Settings and accounts | SharedPreferences | Registered users, selected game mode |
| Local database | SQLite `chromapulse.db` (version 2) | Scores plus the `synced` column; `onUpgrade` uses `ALTER TABLE`, so old scores are kept |
| Cloud database | Supabase (PostgreSQL) via REST | Online copy of the scores |

### Web service and Postman

Base URL: `https://<your-project-id>.supabase.co/rest/v1/scores`

| Method | Request | Headers | Body | Response |
|---|---|---|---|---|
| GET | `scores?select=*&order=score.desc&limit=10` | `apikey` | none | `200 OK`, JSON array of the top 10 |
| POST | `scores` | `apikey`, `Content-Type: application/json`, `Prefer: return=minimal` | `{"player":"Postman Test","score":42,"mode":"Word","played_at":"2026-12-18"}` | `201 Created` |

`ApiClient.postScore()` is the POST used by the app. `ApiClient.fetchTop()` is the GET request that was tested in Postman.

### WebView mini browser

`WebActivity` has an address bar, a Go button, a progress bar and a `WebView`.
A `WebViewClient` keeps links inside the app, the Back button goes to the previous page first,
and text that is not a web address is searched on Google. It opens from the **Web** card on the Dashboard
and from **Web Browser** in the navigation drawer. Only `https://` pages load, because Android blocks plain `http://` by default.

### Notifications

`NotificationHelper.show(context, title, text)` creates the notification channel, checks the Android 13
notification permission and shows the alert. It is used for **New high score!** and **Scores synced**
(after a game and from the **Sync now** menu item). The permission is requested when the Dashboard opens.

---

## Setting up the cloud database (Supabase)

The repository does not contain any keys. To run the cloud sync with your own database:

1. Create a free project at [supabase.com](https://supabase.com).
2. In **SQL Editor**, run:

```sql
create table scores (
  id bigint generated always as identity primary key,
  player text,
  score int,
  mode text,
  played_at text,
  created_at timestamptz default now()
);

alter table scores enable row level security;
create policy "anon read"   on scores for select to anon using (true);
create policy "anon insert" on scores for insert to anon with check (true);

grant usage on schema public to anon;
grant select, insert on public.scores to anon;
```

3. Open `app/src/main/java/com/example/chromapulse/ApiConfig.java` and enter your project URL and publishable key:

```java
public static final String BASE_URL = "https://<your-project-id>.supabase.co";
public static final String API_KEY  = "<your-publishable-key>";
```

Without a key the app still works fully offline; scores simply stay unsynced.

---

## Navigation Flow

```
Splash -> Login -> Dashboard (navigation drawer)
                     |- Play -> Game -> (score saved, then synced to the cloud) -> Score History
                     |- Scores -> Score History: tabs (All / Top 5), options (incl. Sync now), context and popup menus
                     |- Mode (dialog)
                     |- Stats (dialog)
                     |- How to Play (default adapter list)
                     '- Profile -> Logout -> Login

Login -> Register -> Login
Login -> Forgot Password -> Reset Password -> Login
```

## Assignment 2 Features (still working)

- Splash, Login, Register, Forgot Password, Reset Password, Dashboard (card grid), Profile.
- Input validation, simulated authentication and password recovery.
- Default and night-mode resources; LinearLayout, GridLayout and ConstraintLayout.
- Explicit Intents for all navigation.

**Demo login:** `user@test.com` / `123456`

## Project Structure (Assignments 3 and 4)

```
app/src/main/
├── java/com/example/chromapulse/
│   ├── Score.java              model
│   ├── ScoreDbHelper.java      SQLite data source
│   ├── ScoreAdapter.java       custom adapter
│   ├── ScoresActivity.java     tabs + options, context and popup menus
│   ├── HowToPlayActivity.java  default adapter
│   ├── GameActivity.java       the game (saves the score, alerts, starts the sync)
│   ├── DashboardActivity.java  card grid + navigation drawer + notification permission
│   ├── WebActivity.java        WebView mini browser (A4)
│   ├── ApiConfig.java          cloud URL and key (A4)
│   ├── ApiClient.java          REST calls, GET and POST (A4)
│   ├── SyncManager.java        uploads unsynced scores (A4)
│   └── NotificationHelper.java reusable notification function (A4)
└── res/
    ├── menu/    menu_options, menu_context, menu_popup, menu_drawer
    ├── layout/  activity_scores, item_score, activity_how_to_play, activity_game, activity_web, nav_header
    └── values/  arrays.xml, strings.xml, colors.xml (+ night), styles.xml
```

## How to Run

1. `git clone https://github.com/saniagit001-commits/ChromaPulse.git`
2. Open the folder in Android Studio and wait for the Gradle sync.
3. Run the `app` configuration on an emulator or device (Min SDK 24).

## Tech

Java, XML, Android Studio, Material Components, SQLite, SharedPreferences, WebView, HttpURLConnection, Supabase REST API, Postman.
