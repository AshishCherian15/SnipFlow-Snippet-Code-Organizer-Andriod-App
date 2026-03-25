<div align="center">

# 🚀 SnipFlow — Smart Code Snippet Organizer

### ✨ Organize · Explain · Visualize · Share

A modern **Android app** to manage your code snippets with **AI-powered explanations**, **collections**, **favorites**, and **SnapCode image export** — built entirely in **Kotlin + Jetpack Compose** with **zero XML**.

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](#)
[![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](#)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](#)
[![Material 3](https://img.shields.io/badge/Material%203-757575?style=for-the-badge&logo=materialdesign&logoColor=white)](#)
[![Room](https://img.shields.io/badge/Room%20DB-0B57D0?style=for-the-badge&logo=sqlite&logoColor=white)](#)
[![Gemini AI](https://img.shields.io/badge/Gemini%20AI-8E75B2?style=for-the-badge&logo=google&logoColor=white)](#)
[![IDE](https://img.shields.io/badge/Android%20Studio-3DDC84?style=for-the-badge&logo=androidstudio&logoColor=white)](#)

<br/>

> 🎓 **Built as a side project during the [MindMatrix Internship](https://www.linkedin.com/) program**
> — Front-End UI task completed using Jetpack Compose with a fully declarative, zero-XML approach.

> 🛠️ **Developed using [Android Studio](https://developer.android.com/studio)** · Powered by **[Antigravity](https://antigravity.in/)**

</div>

---

## 🎬 Live Demo

> Full walkthrough of SnipFlow — splash animation, dashboard, code details, AI explanation, SnapCode export, profile, and settings.

<div align="center">

<a href="https://github.com/AshishCherian15/SnipFlow-Snippet-Code-Organizer-Andriod-App/blob/main/screenshots/snipflow_demo_github.mp4">
  <img src="./screenshots/09_snapcode_export.png" width="280" alt="Watch SnipFlow demo" />
</a>

**GitHub Preview Video:** [snipflow_demo_github.mp4](https://github.com/AshishCherian15/SnipFlow-Snippet-Code-Organizer-Andriod-App/blob/main/screenshots/snipflow_demo_github.mp4)

**Direct MP4:** [Open Demo Video](https://raw.githubusercontent.com/AshishCherian15/SnipFlow-Snippet-Code-Organizer-Andriod-App/main/screenshots/snipflow_demo_github.mp4)

**Full Quality WebM:** [snipflow_demo.webm](https://raw.githubusercontent.com/AshishCherian15/SnipFlow-Snippet-Code-Organizer-Andriod-App/main/screenshots/snipflow_demo.webm)

The MP4 version is compressed for GitHub preview and faster loading. The original WebM is still available above if you want the full recording quality.

<video src="https://raw.githubusercontent.com/AshishCherian15/SnipFlow-Snippet-Code-Organizer-Andriod-App/main/screenshots/snipflow_demo_github.mp4" controls width="320"></video>

</div>

---

## 📱 App Screens — Detailed Walkthrough

SnipFlow is built across **9 fully composable screens** — not a single XML layout file. Every screen below is pure Kotlin + Jetpack Compose.

---

### 1. Home Screen — App Icon on Device

<p align="center"><img src="./screenshots/01_home_screen_app_icon.png" width="280" /></p>

The SnipFlow app icon on the Android home screen dock — a purple `</>` code symbol badge. Tap to launch the app directly.

---

### 2. Splash Screen — Animated Code Logo

<p align="center"><img src="./screenshots/02_splash_screen.png" width="280" /></p>

A clean, centered splash screen with the SnipFlow code icon featuring a **spring bounce animation**. Minimalist purple-on-white design that transitions into the branding screen.

---

### 3. Splash Branding — SnipFlow Identity

<p align="center"><img src="./screenshots/03_splash_branding.png" width="280" /></p>

The branded splash shows the **SnipFlow** name with tagline _"Your Smart Code Library"_, a terminal icon inside an animated gradient ring (purple → teal), and a loading spinner. This screen auto-navigates to Login or Dashboard based on saved session state.

---

### 4. Dashboard — My Library

<p align="center"><img src="./screenshots/04_dashboard_library.png" width="280" /></p>

The main **My Library** dashboard showing:
- **3 saved snippets** — "HTML & CSS", "click me", "CARD"
- Each card shows a **code preview**, **language badge** (CSS/HTML), and a **⭐ favorite star**
- **Search bar** at top: _"Search snippets, tags, language..."_
- **Filter chips**: All (3) · ⭐ Favorites · 📂 Collections
- **"+ New Snippet"** FAB at the bottom
- **Navigation drawer** (hamburger menu) for Collections, Profile, Settings, About
- **Profile avatar badge** (top-right) for quick profile access

---

### 5. Snippet Detail — Code View + AI Section

<p align="center"><img src="./screenshots/05_snippet_detail_code_view.png" width="280" /></p>

The snippet detail screen for an "HTML & CSS" snippet showing:
- **Code View / Rendered Output** toggle chips
- A dark-themed **WebView code block** displaying the full HTML source (DOCTYPE, head, meta, style, body)
- **Action row**: Copy · SnapCode · Share buttons
- **Full-screen** and **clipboard** icons in the toolbar
- **AI Explanation** section at the bottom — _"Powered by Gemini AI"_ with a generated Code Analysis for CSS/HTML
- Top bar actions: ⭐ Favorite, ✏️ Edit, 🖼️ Image, 📤 Share, 🗑️ Delete

---

### 6. AI Explanation — Full Gemini Analysis

<p align="center"><img src="./screenshots/06_snippet_detail_ai_explanation.png" width="280" /></p>

Scrolled-down view of the **AI Explanation** section showing a complete Gemini-powered code analysis:
- 🌐 **Purpose**: _"This is an HTML web page titled 'Card Example'"_
- 🏗️ **Structure**: div containers, headings, paragraphs, buttons
- 🎨 **CSS Features**: Flexbox layout, Rounded corners, Box shadows, Transition animations, Hover effects, Color palette (#f4f4f9, #fff, #333, #666, #007BFF)
- ✨ **Suggestions**: Add media queries for responsive design, Use semantic HTML5 elements
- 📊 **Statistics**: 59 total lines, 53 non-empty, 1146 characters, Complexity: **Intermediate**

---

### 7. Rendered HTML Preview

<p align="center"><img src="./screenshots/07_snippet_rendered_preview.png" width="280" /></p>

The **Rendered Output** mode for a "CARD" snippet — displays the actual HTML output inside a WebView:
- Shows a card with _"Hi, ASHISH"_, _"This is SnipFlow App"_, and a gradient **"Code Snippets with Animation ✨"** button
- Toggle between **Code View** and **Rendered Output** with chips
- Same action bar: Copy · SnapCode · Share
- AI Explanation section visible below

---

### 8. Full-Screen Preview

<p align="center"><img src="./screenshots/08_fullscreen_preview.png" width="280" /></p>

**Full-screen** immersive preview of the rendered HTML card:
- The card output fills the entire screen on a dark background
- **Zoom controls** (+/−) as floating action buttons at the bottom-right
- Top bar with **Copy** and **Exit fullscreen** actions
- Great for studying or presenting code output on device

---

### 9. SnapCode — Code-to-Image Export

<p align="center"><img src="./screenshots/09_snapcode_export.png" width="280" /></p>

The **SnapCode** screen for generating shareable code images:
- IDE-style preview card with **traffic light dots** (red/yellow/green), dark background, monospaced   code text
- **Theme selector** chips: Dark IDE · Monokai · Solarized · Ocean (horizontal scroll)
- **"Generate & Share as Image"** primary button — creates a PNG bitmap with line numbers + header
- **"Export as Text / Copy"** — exports snippet metadata and code as text
- **"Share Raw Code"** — shares the raw code string via Android share sheet

---

### 10. SnapCode — Share Sheet

<p align="center"><img src="./screenshots/10_snapcode_share.png" width="280" /></p>

Android's native **share sheet** triggered from SnapCode:
- Shows the generated code image thumbnail with message _"Check out this code snippet: HTML & CSS"_
- Share targets: Quick Share, Print, Drive, Maps, Messages, and more
- The image is saved to `Pictures/CodeSnippets/` and shared as a PNG with read permission

---

### 11. Add New Snippet

<p align="center"><img src="./screenshots/11_add_new_snippet.png" width="280" /></p>

The **New Snippet** creation form with clean Material 3 cards:
- **Snippet Details** section: Title field, Description (optional)
- **Categorization** section: Language dropdown (25+ languages including multi-language combos like HTML+CSS+JS), Tags (comma separated)
- **Code Editor** section: Monospace text area with line counter (_"1 lines"_), placeholder _"Paste or type your code here..."_
- **Save** action in the toolbar — validates that title or code is not blank
- Same screen doubles as **Edit Snippet** when navigated with a snippet ID

---

### 12. About SnipFlow

<p align="center"><img src="./screenshots/12_about_snipflow.png" width="280" /></p>

The **About SnipFlow** screen showing:
- Large app icon (terminal symbol on purple container)
- **"SnipFlow"** heading + _"Version 1.0.0"_
- Description: _"SnipFlow is your ultimate companion for organizing, visualizing, and sharing code snippets on the go."_
- Feature highlights with icons:
  - 💻 **Smart Organization** — Categorize snippets with tags and languages
  - ℹ️ **AI Explanations** — Understand complex code with Gemini AI-powered summaries
  - 🖥️ **Code Visualization** — Syntax highlighting and high-quality image generation
- Footer: _"Developed with ❤️ by Ashish"_

---

### 13. My Profile

<p align="center"><img src="./screenshots/13_profile_screen.png" width="280" /></p>

The **My Profile** screen showing:
- **Gradient-ringed avatar** with initial letter "A" and a 📷 camera badge for image picker
- User info: **Ashishcherian15** · ashishcherian15@gmail.com
- **Stats card** with 4 metrics: 3 Snippets · 3 Favorites · 1 Collection · 2 Languages
- **Account Management** section with:
  - **Sign Out** button (outlined)
  - **Delete Account** button (red outlined, with confirmation dialog)
- Top-right ✏️ Edit icon toggles inline editing for name + email

---

### 14. Settings

<p align="center"><img src="./screenshots/14_settings_screen.png" width="280" /></p>

The **Settings** screen with persisted preferences:
- **Appearance** section:
  - Theme: System Default / Light / Dark (radio buttons, currently System Default)
- **Editor** section:
  - Font Size slider (10px–24px, currently 23px)
  - Show Line Numbers toggle (currently ON)
- **About** section:
  - Version: 1.0.0
  - Build: Kotlin + Jetpack Compose
  - Database: Room (SQLite)
  - AI Engine: Gemini AI
  - Syntax: highlight.js

---

## 🌟 Feature Summary

| Feature | Description |
|---|---|
| 📚 **Snippet Library** | Create, edit, delete & favorite code snippets |
| 🔍 **Smart Search** | Filter by title, language, or tags in real time |
| 📂 **Collections** | Organize snippets into named groups |
| 🤖 **AI Explanation** | Gemini AI analysis with smart local fallback |
| 🖼️ **SnapCode Export** | Generate IDE-style code images & share as PNG |
| 🌐 **HTML Preview** | Render HTML snippets live inside WebView |
| 🔲 **Full-Screen View** | Immersive code/preview mode with zoom controls |
| 👤 **Profile** | Avatar, stats dashboard, account management |
| ⚙️ **Settings** | Theme (system/light/dark), font size, line numbers |
| 📤 **Share** | Share raw code or exported images via Android share sheet |
| 🔐 **Login/Session** | Persisted login state with SharedPreferences |

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin (JVM 17) |
| **UI Framework** | Jetpack Compose + Material 3 |
| **Navigation** | Navigation Compose |
| **Database** | Room (SQLite) |
| **State Management** | Kotlin Coroutines + StateFlow |
| **AI Engine** | Gemini Generative AI SDK |
| **Image Loading** | Coil Compose |
| **Networking** | Retrofit + Gson |
| **IDE** | Android Studio |
| **Min SDK** | 26 (Android 8.0) |
| **Target SDK** | 34 (Android 14) |

---

## 🏗️ Architecture

```text
┌─────────────────────────────────┐
│    UI Layer (Compose Screens)   │
│  9 screens · pure Kotlin · 0 XML│
└──────────────┬──────────────────┘
               ↓
┌──────────────────────────────────┐
│  ViewModel (State + Logic)       │
│  StateFlow · SharedPreferences   │
└──────────────┬───────────────────┘
               ↓
┌──────────────────────────────────┐
│  Repository                      │
│  Single source of truth          │
└───────┬──────────────┬───────────┘
        ↓              ↓
┌──────────────┐ ┌─────────────────┐
│  Room DAO    │ │  Gemini API     │
│  (SQLite)    │ │  (AI Explain)   │
└──────────────┘ └─────────────────┘
```

---

## 📦 Download

Install the latest APK from GitHub Releases:

👉 **[Download Latest Release](https://github.com/AshishCherian15/SnipFlow-Snippet-Code-Organizer-Andriod-App/releases)**

---

## ⚙️ Local Setup

### Prerequisites
- **Android Studio** (latest stable)
- **JDK 17**
- **Android SDK** (compileSdk 34)

### Clone & Run
```bash
git clone https://github.com/AshishCherian15/SnipFlow-Snippet-Code-Organizer-Andriod-App.git
cd SnipFlow-Snippet-Code-Organizer-Andriod-App
./gradlew assembleDebug
```

### Gemini AI Key (Optional)

Open `app/src/main/java/com/example/codesnippetorganizer/data/remote/GeminiApi.kt` and replace:

```kotlin
private val apiKey = "YOUR_GEMINI_API_KEY"
```

with your key from [Google AI Studio](https://aistudio.google.com/app/apikey).

> Without a key, SnipFlow still works — it uses a built-in intelligent local code analysis fallback that detects patterns, keywords, and structure for 10+ languages.

---

## 🔐 Permissions

| Permission | Purpose |
|---|---|
| `INTERNET` | Gemini AI explanations |
| `READ_MEDIA_IMAGES` | Profile image picker |
| `READ/WRITE_EXTERNAL_STORAGE` | SnapCode image save (legacy devices) |

---

## 🎓 Context

This project was built as a **side project** during the **MindMatrix Internship** program.

The complete front-end UI was developed as part of the **MindMatrix Frontend UI task** — 9 fully composable screens built entirely in **Kotlin + Jetpack Compose** with **zero XML layouts**.

**Key highlights from the build:**
- ✅ Splash screen with spring bounce animation
- ✅ Login screen with glassmorphism UI & AnimatedContent
- ✅ Dashboard with Modal Drawer, search, and filter chips
- ✅ Add/Edit Snippet with support for 25+ programming languages
- ✅ Snippet detail view with WebView-based syntax highlighting
- ✅ AI-powered code explanation using Gemini AI
- ✅ Collections with expandable cards
- ✅ Profile screen with gradient avatar & stats
- ✅ Navigation drawer with icons and structured sections

> 🔥 **Biggest win:** Not a single XML layout file — everything from UI to navigation and state management is built using pure composable Kotlin.

---

## 👨‍💻 Developer

<div align="center">

**Built with ❤️ by Ashish Cherian**

Developed using **Android Studio** · Powered by **Antigravity**

[GitHub](https://github.com/AshishCherian15) · [LinkedIn](https://www.linkedin.com/)

</div>

---

## 📄 License

This project is open source. Add a `LICENSE` file to specify reuse terms.

---

<div align="center">

**#JetpackCompose #AndroidDev #Kotlin #SideProject #AppDevelopment #BuildInPublic #MindMatrix #MaterialDesign3 #MobileUI #StudentDeveloper #TechCommunity #MindMatrixEd**

</div>
