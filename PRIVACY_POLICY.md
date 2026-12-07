# PassGen Privacy Policy

**Effective date: December 7, 2026**

PassGen is designed as an offline-first Android password generator and local credential vault. This policy explains what the app stores and how that information is handled.

## Information stored on your device

When you use PassGen, the information you enter into the vault—such as account titles, usernames, passwords, website addresses, notes, favorites and timestamps—is stored locally on your Android device. PassGen does not require you to create an online account.

Vault passwords and notes are encrypted locally using AES-GCM. New installations use Android Keystore-backed key material when available. The optional Master PIN is stored as a salted PBKDF2-HMAC-SHA256 verifier, not as a plaintext PIN.

## Information sent to the developer

The current PassGen app does not request the Android Internet permission and does not include an in-app account, analytics, advertising or cloud-sync service. The developer does not receive your vault entries through the app.

## Encrypted backup files

You can choose to export your vault as an encrypted backup protected by a passphrase. The export is initiated by you. The resulting file is saved or shared through the Android file picker or share destination you select. PassGen does not automatically upload that file to the developer.

You are responsible for choosing a strong backup passphrase and keeping the exported file somewhere safe. Anyone with access to both the backup file and its passphrase may be able to read the backup contents.

## Device storage, deletion and backups

Vault data remains on the device until you delete entries, clear the app's data, or uninstall the app. Android device backup and transfer rules exclude the vault database and local vault-key preferences so that an encrypted vault is not restored separately from its device key. Keep a separate encrypted PassGen backup when you need to move your vault to another device.

If you uninstall PassGen or clear its app data without first exporting a backup, locally stored vault data may be permanently lost.

## Permissions and third-party services

The current Android manifest does not request runtime permissions or the Internet permission. The app uses Android platform storage, cryptography and UI components to provide its local features. This policy applies to the PassGen app build described here; it may need updating if future versions add permissions, analytics, online services or other data handling.

## Children's privacy

PassGen does not knowingly collect personal information from children or other users through an online service. The app is a local utility and does not require an online account.

## Security limitations

PassGen uses on-device encryption and PIN verification, but the app has not undergone an independent security audit. No software or storage method can guarantee absolute security. Keep Android updated, protect access to your device, use a strong backup passphrase, and never share your Master PIN or backup passphrase.

## Changes to this policy

This policy may be updated when the app's functionality or data practices change. The effective date at the top of this document will be revised when a new version is published.

## Contact

For questions about this policy, open an issue in the PassGen repository: https://github.com/MrCheeku/PassGen/issues. Please do not include passwords, PINs, backup files or other private credential information in public issues.
