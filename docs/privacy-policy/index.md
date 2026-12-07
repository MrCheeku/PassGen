# PassGen Privacy Policy

**Effective date:** December 7, 2026  
**Developer:** Mr.Cheeku  
**Application:** PassGen for Android  
**Source code:** [github.com/MrCheeku/PassGen](https://github.com/MrCheeku/PassGen)

PassGen is designed to work locally on your Android device. This policy explains what information the current version of PassGen handles, where it is stored, and what choices you have.

## 1. Information PassGen handles

When you use PassGen, you may enter and store:

- Credential titles, usernames, website addresses, passwords, and notes.
- Your vault lock preference and the verification data needed for your app PIN.
- App preferences, such as your selected theme.
- Encrypted backup files that you choose to export or import.

PassGen does not require you to create an account.

## 2. Where your information is stored

The current app implementation stores vault records and app preferences locally on your Android device. The current Android manifest does not declare the Android Internet permission, and the app is designed for offline, local use. The current source does not identify a PassGen-operated server to which vault information is sent.

Passwords and notes in the vault are encrypted at rest using AES-GCM. New Android installations use Android Keystore key material; if secure key initialization fails, the app fails closed instead of creating a new locally stored fallback key. The app PIN is stored as a salted PBKDF2-HMAC-SHA256 derived value, not as the plain PIN. Titles, usernames, website addresses, favorite flags and record metadata are not individually encrypted by the current field-encryption implementation.

Other vault fields—such as titles, usernames, website addresses, and record metadata—are stored in the local app database and are not individually encrypted by the current field-encryption implementation. Protect your device with its screen lock and keep Android up to date.

## 3. Backups and exports

If you choose to export a vault backup, PassGen creates an encrypted JSON backup protected by a passphrase of at least 12 characters. You can save it through Android's system file picker or copy the encrypted text to the clipboard. You can restore by selecting a JSON file or pasting its contents. PassGen does not automatically upload backup files. The encrypted text remains in the clipboard until another item replaces it or Android clears it. Anyone who obtains the backup file and its passphrase may be able to access its contents.

Android cloud-backup and device-transfer rules exclude the vault database and local vault-key preferences so that the local vault is not restored separately from its encryption key. Keep a separate encrypted PassGen backup when you need to move your vault to another device.

## 4. Sharing and sale of information

The current app is designed to keep vault information on your device. The developer does not receive, sell, or rent your vault entries through a PassGen-operated service.

If you independently share an exported backup, use a third-party storage provider, or enable Android device backup, that activity is subject to the relevant provider's terms and privacy policy.

## 5. Permissions and third-party services

The current Android manifest does not declare runtime permissions or the Android Internet permission. The current source configuration also indicates that Firebase/Google services are not enabled for the app. Android itself and your device manufacturer may process information under their own system privacy terms.

This policy describes the current source-code version and may be updated if future releases add permissions, online features, analytics, advertising, or other third-party services.

## 6. Data retention and deletion

Vault records remain in the app's local database until you delete individual entries, clear the vault, or uninstall the app. Uninstalling the app may not remove copies held in Android backups or files you exported. Delete exported backup files separately and review your Android backup settings if you want those copies removed.

## 7. Children's privacy

PassGen is a general-purpose utility and is not designed to collect personal information from children. Because the current app is designed for local use and does not provide an account or server-based data collection, the developer does not knowingly collect children's personal information through the app.

## 8. Security

PassGen uses local encryption for vault passwords and notes and hashes the app PIN. No method of storage or encryption can guarantee absolute security. Keep your device protected, use a strong device passcode, choose a strong backup password, and do not share your PIN or backup password.

## 9. Changes to this policy

This policy may be updated when PassGen's features or data practices change. The latest version will be published at this page. The effective date at the top indicates when this version took effect.

## 10. Contact

For privacy questions or requests, contact the developer through the [PassGen GitHub repository](https://github.com/MrCheeku/PassGen) by opening an issue. Do not include passwords, PINs, backup files, or other confidential information in a public issue.

---

*This policy is written for the current PassGen Android source code. If a future version adds online services, advertising, analytics, or new permissions, update this policy before distributing that version. This document is informational and is not a substitute for jurisdiction-specific legal advice.*
