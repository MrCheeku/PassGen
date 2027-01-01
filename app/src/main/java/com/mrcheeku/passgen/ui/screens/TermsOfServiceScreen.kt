package com.mrcheeku.passgen.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun TermsOfServiceScreen(
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Default.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text("PassGen", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Terms of Service · Version 1.0", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text(
                "Your passwords. Your responsibility.",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "PassGen is an account-free password generator and local password vault. Please read these terms before using the app.",
                style = MaterialTheme.typography.bodyMedium
            )
            TermSection("1. Account-free service", "PassGen does not require an email address, phone number, or user account. You can use its password-management features without registering or signing in.")
            TermSection("2. Local data and privacy", "Your password vault is stored locally on your device. PassGen does not provide a central cloud vault or automatic password recovery service. The account-free design reduces risks associated with account takeovers and centralized password databases, but it cannot guarantee complete protection.")
            TermSection("3. Remember your master password or PIN", "You are responsible for remembering your master password or PIN. If you forget it, PassGen may not be able to recover your encrypted vault. There is no account-based password reset or guaranteed recovery process.")
            TermSection("4. Import and export", "PassGen provides encrypted backup import and export. You can copy and paste backup JSON, save an encrypted JSON backup file, or import a supported backup file. Keep the backup passphrase separate and private. Anyone who obtains an unencrypted export, or both an encrypted backup and its passphrase, may be able to access its contents.")
            TermSection("5. Backups and data loss", "You are responsible for creating and securely storing backups. Data may be lost if your device is damaged, reset, lost, or if app data is deleted. PassGen cannot guarantee recovery of lost vault data.")
            TermSection("6. Security limitations", "No software or security system can guarantee complete protection against malware, device theft, vulnerabilities, or unauthorized access. Keep your device and backups secure and use a strong, unique master password or backup passphrase.")
            TermSection("7. Updates and remote configuration", "PassGen may contact Supabase to retrieve public app configuration, announcements, and update information. This configuration service is not used to upload your password vault.")
            TermSection("8. Acceptable use", "You agree to use PassGen responsibly and for lawful password management and security purposes.")
            TermSection("9. Acceptance", "By selecting “I Agree & Continue”, you confirm that you have read and understood these terms and accept responsibility for managing and protecting your password data.")
            Spacer(Modifier.height(4.dp))
            Button(onClick = onAccept, modifier = Modifier.fillMaxWidth()) {
                Text("I Agree & Continue")
            }
            OutlinedButton(onClick = onDecline, modifier = Modifier.fillMaxWidth()) {
                Text("Exit App")
            }
            Text(
                "You can review these terms again from PassGen settings. Materially updated terms may require renewed acceptance.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TermSection(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
