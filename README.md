# Chroma Pulse

Android application (Java + XML) built for the *Android Application Development* course.
**Chroma Pulse** is a Stroop-effect colour game: a colour name appears in a different ink
colour and the player must tap the correct colour before the timer runs out.

The project grows across three assignments, and this repository contains all of them:

| Assignment | Topic | Status |
|---|---|---|
| 1 | Feasibility study | Submitted as a document |
| 2 | Common screens (splash, login, register, password recovery, dashboard, profile) | Done |
| 3 | Adapters, data integration, menus, tabs and navigation drawer | Done |

---

## Assignment 3: New Features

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

## Navigation Flow

```
Splash -> Login -> Dashboard (navigation drawer)
                     |- Play -> Game -> (score saved) -> Score History
                     |- Scores -> Score History: tabs (All / Top 5), options, context and popup menus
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

## Project Structure (new in Assignment 3)

```
app/src/main/
├── java/com/example/chromapulse/
│   ├── Score.java              model
│   ├── ScoreDbHelper.java      SQLite data source
│   ├── ScoreAdapter.java       custom adapter
│   ├── ScoresActivity.java     tabs + options, context and popup menus
│   ├── HowToPlayActivity.java  default adapter
│   ├── GameActivity.java       the game
│   └── DashboardActivity.java  card grid + navigation drawer
└── res/
    ├── menu/    menu_options, menu_context, menu_popup, menu_drawer
    ├── layout/  activity_scores, item_score, activity_how_to_play, activity_game, nav_header
    └── values/  arrays.xml, strings.xml, colors.xml (+ night), styles.xml
```

## How to Run

1. `git clone https://github.com/saniagit001-commits/ChromaPulse.git`
2. Open the folder in Android Studio and wait for the Gradle sync.
3. Run the `app` configuration on an emulator or device (Min SDK 24).

## Tech

Java, XML, Android Studio, Material Components, SQLite, SharedPreferences.
