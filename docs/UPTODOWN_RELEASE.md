# Signed Android release and Uptodown publication

PassGen production APKs must be signed with one stable upload key. The release workflow intentionally does not publish a debug-signed APK.

**Existing tag warning:** the repository already has a `v1.0.0` release from the previous application package and debug-signed build. Do not reuse or overwrite that tag. The migrated `com.mrcheeku.passgen` package is set to version name `1.0.2` and version code `3`; its first signed release should use the new tag `v1.0.2`.

## 1. Create the upload key

On the development computer, run:

```powershell
keytool -genkeypair -v -keystore my-upload-key.jks -storetype JKS -keyalg RSA -keysize 4096 -validity 10000 -alias upload
```

Choose strong, unique passwords for the keystore and key. Keep the `.jks` file and both passwords in a secure, backed-up location. **Do not commit or send the keystore to anyone.** The same key is required for future app updates.

## 2. Add GitHub Actions secrets

In the PassGen repository, open **Settings → Secrets and variables → Actions → New repository secret**.

Create these three secrets:

- `KEYSTORE_BASE64`: the Base64-encoded contents of `my-upload-key.jks`
- `STORE_PASSWORD`: the keystore password
- `KEY_PASSWORD`: the key password

To encode the keystore in Windows PowerShell:

```powershell
$bytes = [System.IO.File]::ReadAllBytes("my-upload-key.jks")
[Convert]::ToBase64String($bytes)
```

Copy the resulting single-line value into `KEYSTORE_BASE64`. Do not put the key, its passwords, or the Base64 value in repository files, commits, issues, or pull requests.

## 3. Capture genuine store screenshots

The Android CI workflow uploads a separate artifact named **`PassGen-Screenshot-Only`**. It is a debug build for capturing the real app interface:

1. Open [Android CI](https://github.com/MrCheeku/PassGen/actions/workflows/android-ci.yml) and select the latest successful run for `main`.
2. Download the `PassGen-Screenshot-Only` artifact from that run.
3. Install that debug APK on an Android device or emulator.
4. Add fictional sample credentials only, then capture at least four clean portrait screenshots of the Dashboard, Generator, Vault and Settings screens.

The screenshot-only debug variant has Android's screenshot-blocking flag disabled so normal screen capture works. **Do not submit this debug APK to Uptodown.** It is only for capturing genuine images from the running app. The production release variant has screenshot blocking enabled.

## 4. Build and verify the production APK

Before building, create your permanent upload keystore and configure all three GitHub Actions repository secrets in section 2. Never send the keystore or its passwords in chat, issues, commits or repository files.

1. Open **Actions → Build signed Android APK**.
2. Select **Run workflow** on the approved `main` branch.
3. Download the `PassGen-Android-APK` artifact.
4. Confirm the file is named `PassGen.apk`, its application ID is `com.mrcheeku.passgen`, and its version is `1.0.2`.
5. Install this production APK on a physical Android device or emulator and test first launch, password generation, saving/editing/deleting a fictional credential, Master PIN setup/lock/unlock, backup export/import and theme switching.

**Only the production-signed `PassGen-Android-APK` artifact is eligible for store upload.** The workflow verifies the APK signature, ZIP alignment and application ID. A `v*` tag also publishes the signed APK as a GitHub Release asset; a manual workflow run creates an artifact only. Create the tag `v1.0.2` only after the manual build has passed and the APK has been installed and tested. The existing `v1.0.0` tag is obsolete and must not be reused.

For a future app update, increase `versionCode` and `versionName` in `app/build.gradle.kts`, then create a new, unique version tag.

## 5. Prepare the store listing

- **App name:** PassGen
- **Author:** Mr.Cheeku
- **Package ID:** `com.mrcheeku.passgen`
- **Version:** `1.0.2` (version code `3`)
- **Operating system:** Android
- **Website:** https://techwithcheeku.lovable.app/
- **Privacy policy:** https://github.com/MrCheeku/PassGen/blob/main/PRIVACY_POLICY.md
- **Short description (63/70 characters):**

> Strong password generator and offline encrypted personal vault.

- **Long description:**

PassGen is an offline-first Android password generator and personal credential vault. Create strong passwords using adjustable length and character options, check password strength, and save account details in a private local vault. Titles, usernames, website addresses, passwords and notes are encrypted on the device. Protect access with a Master PIN. Export or restore your vault using an encrypted backup protected by your own passphrase. Organize entries with favorites, search and password-health checks, and switch between dark, light or system themes. PassGen does not require an online account.

Choose the most accurate category offered by Uptodown. The repository does not contain an open-source license file, so do not select an open-source license unless you add and intend to use one. Select the distribution and license options that match your actual release plans. The current app has no advertising, paid features or subscription flow.

## 6. Submit to Uptodown

Upload the signed `PassGen.apk` file in the Uptodown Developers Console. Set the app name to **PassGen**, author to **Mr.Cheeku**, operating system to **Android**, and select the most accurate available Tools/Security category. The package ID is read from the APK and should be `com.mrcheeku.passgen`.

Upload a square PNG icon at least 256 × 256 pixels (512 × 512 is a good working size). Uptodown's publication criteria reject invalid icons at or below 128 × 128 pixels. Provide at least four clear portrait screenshots of the real running app, covering the dashboard, generator, vault and settings. A featured image is separate from the screenshot gallery; Uptodown specifies an exact 1024 × 500 pixel banner for that field. Select the actual distribution and license model; do not claim a license or feature the app does not have.

### Screenshot set to capture before submission

The repository does not contain an approved store screenshot gallery. Capture at least four portrait screenshots directly from the installed app on an Android device or emulator, using fictional sample entries only. Uptodown recommends vertical Android screenshots and at least four representative images. The app's Compose/Robolectric tests are not store screenshots; submit genuine captures of the running interface, not mockups or test renders.

1. **Dashboard:** the main vault overview with sample data
2. **Password Generator:** generated password, length and character options
3. **Password Vault:** organized sample entries, favorites and search
4. **Password Health:** weak/reused password indicators using fictional data, if visible in the shipped UI
5. **Settings:** theme and Master Lock settings
6. **Master PIN screen:** optional; do not show a real PIN or any personal information

Keep each screenshot clean and legible, with no notification shade, personal account details, real passwords, debugging overlays or test banners. Do not use mockups or promotional artwork in place of screenshots from the running app.

## 7. Important package migration note

The application ID changed from the old AI Studio package to `com.mrcheeku.passgen`. Android treats this as a different app, so an existing installation under the old package cannot be updated in place. Before removing the old app, export its encrypted vault backup. Install the new PassGen build and import that backup. Reconfigure the Master PIN in the new installation; the PIN itself is not included in the exported vault backup.

Uptodown makes the final publication decision. A successful build or a completed submission does not guarantee acceptance.


## 8. Confirm distribution settings

- **Distribution model:** Free
- **In-app purchases:** No
- **Subscription:** No
- **Ads:** No
- **License type:** Proprietary (the repository has no open-source license file)
- **Country restriction:** Leave unrestricted unless you intentionally want to limit availability

Uptodown's current developer documentation recommends a square PNG icon (at least 256 × 256), vertical screenshots for Android (at least four are recommended), and a 1024 × 500 pixel featured banner when using that separate field. Its publication criteria also require a valid square icon larger than 128 × 128 and review the app for complete, working functionality and accurate store information.

Official references:
- [How to publish an app on Uptodown](https://support.uptodown.com/hc/en-us/articles/360053260491-How-to-publish-an-app-on-Uptodown)
- [Uptodown publication criteria](https://support.uptodown.com/hc/en-us/articles/360052792972-Uptodown-s-app-publication-criteria)
- [Uptodown ASO guide](https://support.uptodown.com/hc/en-us/articles/37101277576205-ASO-guide-and-best-practices-when-publishing-apps-on-Uptodown)
