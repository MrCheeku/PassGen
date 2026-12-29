# PassGen Privacy Policy

**Effective date: December 7, 2026**

PassGen is designed as an offline-first Android password generator and local credential vault. This policy explains what the app stores and how that information is handled.

## Information stored on your device

When you use PassGen, the information you enter into the vault—such as account titles, usernames, passwords, website addresses, notes, favorites and timestamps—is stored locally on your Android device. PassGen does not require you to create an online account.

All user-entered credential text—including titles, usernames, passwords, website addresses and notes—is encrypted locally using AES-GCM. New Android installations use Android Keystore-backed key material; if secure key initialization fails on a new device, vault encryption is disabled rather than creating a new plaintext-stored fallback key. Older plaintext title, username and website fields are encrypted automatically when first loaded. The optional Master PIN is stored as a salted PBKDF2-HMAC-SHA256 verifier, not as a plaintext PIN. Favorite flags and timestamps remain ordinary database metadata. Protect access to your Android device.

## Information sent to the developer

The app may connect to the developer's Supabase service to retrieve a small public app-configuration record, such as version information, maintenance status and optional announcements. The response is cached on the device for up to 24 hours to reduce network requests. This request does not include vault entries, passwords, usernames, notes, PINs, encryption keys or backup files. PassGen does not use this service for account sign-in, advertising, analytics or vault synchronization. The developer cannot read your local vault through this configuration service.

## Encrypted backup files

You can export your vault as an encrypted JSON backup protected by a passphrase of at least 12 characters. The export is initiated by you. PassGen can save the backup to a location you choose through Android's system file picker, or copy the encrypted backup text to the clipboard. To restore a backup, you can select a saved JSON file or paste its contents into PassGen. PassGen does not automatically upload backup files to the developer.

You are responsible for choosing a strong backup passphrase and keeping the exported file somewhere safe. Store the passphrase separately from the backup file. Anyone with access to both the backup file and its passphrase may be able to read the backup contents. If you use the clipboard option, remember that the encrypted backup text remains in the clipboard until another item replaces it or Android clears it.

## Device storage, deletion and backups

Vault data remains on the device until you delete entries, clear the app's data, or uninstall the app. Android cloud-backup and device-transfer rules exclude the vault database and local vault-key preferences so that an encrypted vault is not restored separately from its device key. Keep a separate encrypted PassGen backup when you need to move your vault to another device.

If you uninstall PassGen or clear its app data without first exporting a backup, locally stored vault data may be permanently lost.

## Permissions and third-party services

The Android app requests Internet access only for the optional remote app-configuration request described above. Vault storage and cryptographic operations remain on-device. This policy applies to the PassGen app build described here and will be updated if future versions change data handling.

## Children's privacy

PassGen does not knowingly collect personal information from children or other users through an online service. The app is a local utility and does not require an online account.

## Security limitations

PassGen uses on-device encryption and PIN verification, but the app has not undergone an independent security audit. No software or storage method can guarantee absolute security. Keep Android updated, protect access to your device, use a strong backup passphrase, and never share your Master PIN or backup passphrase.

## Changes to this policy

This policy may be updated when the app's functionality or data practices change. The effective date at the top of this document will be revised when a new version is published.

## Contact

For questions about this policy, open an issue in the PassGen repository: https://github.com/MrCheeku/PassGen/issues. Please do not include passwords, PINs, backup files or other private credential information in public issues.
