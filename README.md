# Chroma Pulse : Common Screens

Android application (Java + XML) for the *Android Application Development* course.
It implements the common screens found in most apps: splash, authentication,
password recovery, a dashboard of modules and a user profile. Authentication and
password recovery are simulated locally, so no backend is required.

## Implemented Screens

| Screen | Layout used | What it does |
|---|---|---|
| Splash | ConstraintLayout | Shows the logo and app name, then opens Login after 2 seconds |
| Login | LinearLayout | Email and password, Login button, links to Register and Forgot Password |
| Register | LinearLayout in a ScrollView | Name, email, password, confirm password with validation |
| Forgot Password | ConstraintLayout | Accepts an email and simulates sending a recovery link |
| Reset Password | LinearLayout | New password and confirm password with validation |
| Dashboard | GridLayout | Main modules as cards (icon + text): Play, Scores, Mode, Stats, How to Play, Profile |
| Profile | ConstraintLayout | Shows the user's name and email, with a Logout button |

## Features

- **Input validation:** valid email format, password of at least 6 characters,
  non-empty name, and confirm password must match. Errors appear on the field.
- **Simulated authentication:** demo account plus accounts created on the Register
  screen, saved locally with `SharedPreferences`.
- **Simulated password recovery:** a Toast confirms the "recovery link", then the
  Reset Password screen saves the new password.
- **Appropriate input controls:** `textEmailAddress`, `textPassword` and
  `textPersonName` input types.
- **Resources:** all text in `strings.xml`, default colours in `values/colors.xml`
  and dark-mode colours in `values-night/colors.xml`, reusable `styles.xml`,
  vector logo drawable.
- **Layouts:** LinearLayout, GridLayout and ConstraintLayout are all used.
- **Navigation:** explicit Intents between all Activities; user data is passed with
  Intent extras; Logout clears the back stack so Back cannot return to a logged-in screen.

## Demo Login

| Email | Password |
|---|---|
| `user@test.com` | `123456` |

## Navigation Flow

```
Splash -> Login -> Dashboard -> Profile -> Logout -> Login
          |
          +-> Register -> (back to) Login
          |
          +-> Forgot Password -> Reset Password -> Login
```

## Project Structure

```
app/src/main/
├── java/com/example/chromapulse/
│   ├── SplashActivity.java
│   ├── LoginActivity.java
│   ├── RegisterActivity.java
│   ├── ForgotPasswordActivity.java
│   ├── ResetPasswordActivity.java
│   ├── DashboardActivity.java
│   └── ProfileActivity.java
└── res/
    ├── layout/    (activity_*.xml, layout_module_grid.xml)
    ├── values/    (strings.xml, colors.xml, styles.xml)
    ├── values-night/ (colors.xml)
    └── drawable/  (ic_logo.xml)
```

## How to Run

1. Clone the repository: `git clone https://github.com/saniagit001-commits/ChromaPulse.git`
2. Open it in Android Studio and wait for the Gradle sync.
3. Run the `app` configuration on an emulator or a device (Min SDK 24).

## Tech

Java, XML, Android Studio, Material Components, SharedPreferences.
