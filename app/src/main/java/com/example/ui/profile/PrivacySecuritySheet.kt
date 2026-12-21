package com.example.ui.profile

import androidx.compose.runtime.Composable

/**
 * Unified in-app Privacy, Terms, Security, Licenses & Developer Support sheet.
 * Backwards-compatible wrapper around [LegalCenterSheet].
 */
@Composable
fun PrivacySecuritySheet(
    initialTab: LegalDocumentType = LegalDocumentType.PRIVACY,
    onDismiss: () -> Unit,
    onNotify: ((String) -> Unit)? = null
) {
    LegalCenterSheet(
        initialTab = initialTab,
        onDismiss = onDismiss,
        onNotify = onNotify
    )
}
