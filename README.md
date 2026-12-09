<div align="center">

<img src="assets/header.svg" alt="PassGen — modern password generator and local password vault" width="100%" />

<p>
  <a href="https://github.com/MrCheeku/PassGen"><img src="https://img.shields.io/github/stars/MrCheeku/PassGen?style=for-the-badge&label=STARS&cacheSeconds=60&v=1" alt="GitHub stars" /></a>
  <a href="https://github.com/MrCheeku/PassGen"><img src="https://img.shields.io/github/last-commit/MrCheeku/PassGen?style=for-the-badge&label=UPDATED" alt="Last commit" /></a>
  <a href="https://github.com/MrCheeku/PassGen"><img src="https://img.shields.io/github/repo-size/MrCheeku/PassGen?style=for-the-badge&label=SIZE" alt="Repository size" /></a>
</p>

<p><strong>Strong password generation • Local vault storage • Encrypted backups</strong></p>

<a href="https://github.com/MrCheeku"><img src="https://img.shields.io/badge/ENGINEERED%20BY-Mr.Cheeku-111827?style=for-the-badge&logo=github&logoColor=white" alt="Engineered by Mr.Cheeku — open GitHub profile" /></a>

</div>

---

## 🔐 What is PassGen?

**PassGen** is a modern Android password generator and personal credential vault designed around a **local-first** workflow. The project combines secure password generation, credential organization, a master lock, and encrypted backup import/export in one focused app.

### ✨ Highlights

| Capability | What it does |
|---|---|
| **Password Generator** | Generates passwords from uppercase, lowercase, numbers, and symbols with configurable length from 6–64 characters. |
| **Password Vault** | Stores credential records including title, username, password, website, notes, favorites, and timestamps. |
| **Master Lock** | Stores a salted PBKDF2-HMAC-SHA256 PIN verifier (120,000 iterations), with a 30-second cooldown after five failed attempts. |
| **At-Rest Encryption** | Encrypts all user-entered credential text fields (title, username, password, website and notes) with AES-256-GCM. Legacy plaintext metadata is upgraded when first loaded. |
| **Encrypted Backups** | Creates AES-GCM backups with PBKDF2-HMAC-SHA256 (120,000 iterations); imports older v1 backups using their original KDF settings. |
| **Theme Support** | Includes persisted system, dark, and light theme preferences. |

> **Security note:** older installations may contain a legacy locally stored fallback key so existing vault data can remain readable if Android Keystore becomes unavailable. New Android installations fail closed instead of creating a new locally stored fallback key. PassGen has not undergone an independent security audit.

---

## 📦 Android Application Identity

- **Application ID:** `com.mrcheeku.passgen`
- **Namespace:** `com.mrcheeku.passgen`
- **Kotlin package root:** `com.mrcheeku.passgen`

The application code and package structure are maintained by Mr.Cheeku. It uses established third-party Android tooling, including Kotlin, Android SDK, Gradle and Jetpack Compose.

---

## ✨ Core Experience

```text
Generate → Review Strength → Save Credential → Lock Vault → Export Encrypted Backup
```

PassGen's UI is built from focused Jetpack Compose screens and reusable components, including dashboard, generator, master-lock, settings, credential cards, password-strength UI, and add/edit flows.



## 🧰 Tech Stack

<div align="center">

### Android & UI
<img src="https://skillicons.dev/icons?i=android,kotlin,gradle" alt="Android, Kotlin, Gradle" />

### Architecture & Storage
<img src="https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=flat-square&logo=android&logoColor=white" alt="Jetpack Compose" />
<img src="https://img.shields.io/badge/Room-Local%20Database-6B4EFF?style=flat-square" alt="Room" />
<img src="https://img.shields.io/badge/Room-Local%20Persistence-6B4EFF?style=flat-square" alt="Room local persistence" />
<img src="https://img.shields.io/badge/Android%20Storage%20Access%20Framework-Backup%20Files-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android Storage Access Framework" />

### Security
<img src="https://img.shields.io/badge/AES--256--GCM-Encryption-111827?style=flat-square" alt="AES-256-GCM" />
<img src="https://img.shields.io/badge/PBKDF2--HMAC--SHA256-Key%20Derivation-111827?style=flat-square" alt="PBKDF2 HMAC SHA-256" />
<img src="https://img.shields.io/badge/Android%20Keystore-Key%20Protection-111827?style=flat-square&logo=android&logoColor=white" alt="Android Keystore" />

</div>

---

## 🧭 Project Structure

The diagram below uses standard Mermaid flowchart syntax supported by GitHub. It intentionally avoids custom Mermaid styling and special node syntax to keep the diagram compatible with GitHub's Markdown renderer.

```mermaid
flowchart TB
    repo["PassGen repository"]
    repo --> app["app/"]
    app --> main["src/main/"]
    main --> manifest["AndroidManifest.xml"]
    main --> source["java/com/mrcheeku/passgen/"]

    source --> activity["MainActivity.kt"]
    source --> data["data/"]
    data --> database["AppDatabase.kt"]
    data --> dao["VaultDao.kt"]
    data --> entity["VaultEntity.kt"]
    data --> model["VaultItem.kt"]
    data --> repository["VaultRepository.kt"]

    source --> security["security/"]
    security --> generator["PasswordGenerator.kt"]
    security --> health["PasswordHealthAnalyzer.kt"]
    security --> strength["PasswordStrength.kt"]
    security --> manager["VaultSecurityManager.kt"]

    source --> ui["ui/"]
    ui --> appUi["PassGenApp.kt"]
    ui --> viewModel["VaultViewModel.kt"]
    ui --> components["components/"]
    ui --> screens["screens/"]
    ui --> theme["theme/"]

    app --> appBuild["app/build.gradle.kts"]
    repo --> workflows[".github/workflows/"]
    repo --> assets["assets/"]
    repo --> docs["docs/"]
    repo --> gradle["gradle/"]
    repo --> rootBuild["build.gradle.kts"]
    repo --> settings["settings.gradle.kts"]
```

### 📂 Project Structure as Text

The tree below lists the main application files and the supporting project configuration. Test folders are shown separately so the production source layout stays easy to scan.

```text
PassGen/
├── .github/
│   └── workflows/
│       ├── android-apk.yml
│       ├── android-ci.yml
│       └── live-stars.yml
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/mrcheeku/passgen/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   ├── data/
│   │   │   │   │   ├── AppDatabase.kt
│   │   │   │   │   ├── VaultDao.kt
│   │   │   │   │   ├── VaultEntity.kt
│   │   │   │   │   ├── VaultItem.kt
│   │   │   │   │   └── VaultRepository.kt
│   │   │   │   ├── security/
│   │   │   │   │   ├── PasswordGenerator.kt
│   │   │   │   │   ├── PasswordHealthAnalyzer.kt
│   │   │   │   │   ├── PasswordStrength.kt
│   │   │   │   │   └── VaultSecurityManager.kt
│   │   │   │   └── ui/
│   │   │   │       ├── PassGenApp.kt
│   │   │   │       ├── VaultViewModel.kt
│   │   │   │       ├── components/
│   │   │   │       ├── screens/
│   │   │   │       └── theme/
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   │   ├── test/
│   │   └── androidTest/
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── assets/
│   ├── header.svg
│   └── footer.svg
├── docs/
│   ├── UPTODOWN_RELEASE.md
│   └── privacy-policy/
│       └── index.md
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
│       └── gradle-wrapper.properties
├── PRIVACY_POLICY.md
├── README.md
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```

### 🔄 How the pieces connect

```text
App entry point
    |
    v
UI screens and reusable components
    |
    v
VaultViewModel
    |
    +--------------------+
    |                    |
    v                    v
Data layer           Security layer
Room + repository    Password generation,
                     PIN verification and encryption
```

The folders are grouped by responsibility: **UI** handles the screens, **data** manages local persistence, and **security** contains password-generation and vault-protection logic. Unit tests and Android instrumentation tests live under `app/src/test/` and `app/src/androidTest/`, respectively.

---

## 🛡️ Security Design

PassGen currently implements several concrete security mechanisms:

- **SecureRandom** is used for password generation and security salts/IVs.
- All user-entered credential text—titles, usernames, passwords, website addresses and notes—is encrypted at rest with **AES/GCM/NoPadding**, using a 256-bit Android Keystore key. Legacy plaintext metadata is encrypted when first loaded.
- Master-lock PINs are stored as salted **PBKDF2WithHmacSHA256** derived hashes rather than as plaintext PINs.
- Backup files use a separate password-derived key and AES-GCM encrypted payload.

Production releases block Android screenshots and recent-app previews while open. The separate debug build used for store screenshots has this protection disabled and must not be distributed. Older installations retain PIN compatibility: their existing PIN hash is upgraded after a successful unlock. Security features have not been independently audited; users should keep a separate encrypted backup and use a strong backup passphrase.

---

## 📲 Download for Android

The repository's historical `v1.0.0` APK predates the package migration and uses the old application ID. **Do not install or distribute that file as the current PassGen release.** The migrated app is version `1.0.2` (version code `3`), and its production-signed APK will be published after the permanent upload key is configured and the release is verified.

The archived [v1.0.0 APK asset](https://github.com/MrCheeku/PassGen/releases/download/v1.0.0/PassGen.apk) is **22,714,529 bytes** and was produced by the historical debug-build workflow. Its published SHA-256 is:

```text
beb6a339d000f2f1cf19d1065a2901ab6770e741f4ca5b418ca85d71d547dfc2
```

Keep this release for historical reproducibility; it is not an optimized build of the current `com.mrcheeku.passgen` package. The current production build is being configured to shrink unused code and resources, and future signed releases will include a downloadable SHA-256 checksum file. Do not treat a smaller APK as evidence of faster network delivery by itself: hosting and ISP routing still affect download time.

> **Release signing:** production APKs are built as release variants and signed with the developer-controlled upload keystore. GitHub Actions requires the `KEYSTORE_BASE64`, `STORE_PASSWORD`, and `KEY_PASSWORD` repository secrets. See [the signed release guide](docs/UPTODOWN_RELEASE.md) before building or publishing.

> **Store screenshots:** Android CI also provides a `PassGen-Screenshot-Only` debug artifact so genuine screenshots can be captured despite the production app's screenshot protection. This debug APK is for screenshots only and must never be distributed. The production-signed `PassGen-Android-APK` is the only artifact suitable for release.

---

## 🚀 Getting Started

### Requirements

- Android Studio with a recent Android/Gradle toolchain
- JDK 17 (the Android CI and current Gradle/Android Gradle Plugin toolchain use Java 17)
- Android SDK matching the project's configured compile/target SDK

### Clone with HTTPS

```bash
git clone https://github.com/MrCheeku/PassGen.git
cd PassGen
gradle :app:assembleDebug
```

### Clone with SSH

SSH is useful when you regularly clone, pull, or push from your development machine. GitHub uses your SSH key pair for authentication; **keep the private key private** and only add the public key to your GitHub account.

```bash
git clone git@github.com:MrCheeku/PassGen.git
cd PassGen
gradle assembleDebug
```

> The repository does not include the Gradle wrapper scripts or wrapper JAR. Install Gradle 9.3.1 (the version used by CI) or import the project in Android Studio and use its configured Gradle distribution. CI uses JDK 17. The app's Java source/target compatibility remains Java 11.

The Android module is configured for `compileSdk` 37, `targetSdk` 36, and `minSdk` 24.

---

## 🧪 Testing

The Android module includes JVM tests, Android instrumentation tests, Compose UI test dependencies, Robolectric, and Roborazzi testing support.

```bash
gradle :app:testDebugUnitTest :app:lintDebug
gradle :app:connectedDebugAndroidTest
```

---

## 📦 Backup Format

Encrypted backups are represented as a small JSON envelope:

```json
{
  "app": "PassGen",
  "format": "encrypted_vault_v2",
  "iterations": 120000,
  "salt": "…",
  "iv": "…",
  "ciphertext": "…"
}
```

The encrypted payload is generated from vault data and a passphrase of at least 12 characters. PassGen can save the JSON backup through Android's system file picker or copy the encrypted text to the clipboard. Import supports selecting a JSON file or pasting its contents. New exports use the v2 format; older v1 backups remain supported.

---

## 🔏 Privacy

PassGen's [Privacy Policy](PRIVACY_POLICY.md) explains local vault storage, encrypted backups and the app's current permission model.

---

## 🌐 Official Links

<div align="center">

<a href="https://techwithcheeku.lovable.app/"><img src="https://img.shields.io/badge/Visit%20Tech%20with%20Cheeku-Website-7c3aed?style=for-the-badge&logo=googlechrome&logoColor=white" alt="Visit Tech with Cheeku website" /></a>

<a href="https://whatsapp.com/channel/0029Vb9OpwgD8SDvISwrn73Y"><img src="https://img.shields.io/badge/Join%20WhatsApp%20Channel-25D366?style=for-the-badge&logo=whatsapp&logoColor=white" alt="Join Tech with Cheeku WhatsApp channel" /></a>

<a href="https://discord.gg/c9Ce54dw96"><img src="https://img.shields.io/badge/Join%20My%20Discord-5865F2?style=for-the-badge&logo=discord&logoColor=white" alt="Join My Discord" /></a>

</div>

---

## 👨‍💻 Engineered By

<div align="center">

<a href="https://github.com/MrCheeku"><img src="https://avatars.githubusercontent.com/u/235286067?v=4" width="88" height="88" alt="Mr.Cheeku GitHub avatar" /></a>

### **Mr.Cheeku**

<a href="https://github.com/MrCheeku"><img src="https://img.shields.io/badge/Visit%20Developer%20Profile-↗-111827?style=for-the-badge&logo=github&logoColor=white" alt="Visit Mr.Cheeku's GitHub profile" /></a>

</div>

---

<div align="center">

<a href="https://github.com/MrCheeku/PassGen/issues">Report an issue</a>
&nbsp;•&nbsp;
<a href="https://github.com/MrCheeku/PassGen">View source</a>
&nbsp;•&nbsp;
<a href="https://github.com/MrCheeku">Developer profile</a>

<br /><br />

<img src="assets/footer.svg" alt="PassGen footer — local-first password security, engineered by Mr.Cheeku" width="100%" />

</div>

<!-- LIVE_STARS: 1 | automatically synced 2026-11-26T12:58:44.807Z -->
