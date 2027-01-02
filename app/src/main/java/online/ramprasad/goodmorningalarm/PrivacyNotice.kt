package online.ramprasad.goodmorningalarm

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import online.ramprasad.goodmorningalarm.designsystem.MorningStyle

/** Keep the privacy policy accessible offline from the settings screen. */
@Composable
internal fun PrivacyNotice(modifier: Modifier = Modifier) {
    var visible by rememberSaveable { mutableStateOf(false) }
    val title = stringResource(R.string.privacy_title)
    TextButton(onClick = { visible = true }, modifier = modifier) { Text(title) }
    if (visible) {
        AlertDialog(
            onDismissRequest = { visible = false },
            title = { Text(title) },
            text = {
                Text(
                    stringResource(R.string.privacy_text),
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(onClick = { visible = false }) {
                    Text(stringResource(android.R.string.ok))
                }
            },
        )
    }
}

@Preview
@Composable
private fun PrivacyNoticePreview() {
    MorningStyle { PrivacyNotice() }
}
