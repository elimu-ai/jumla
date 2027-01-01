package ai.elimu.jumla.ui

import ai.elimu.jumla.NumberUiState
import ai.elimu.jumla.R
import ai.elimu.jumla.ui.theme.JumlaTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun NumberScreen(uiState: NumberUiState) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        when (uiState) {
            NumberUiState.Loading -> CircularProgressIndicator()
            NumberUiState.ProviderNotInstalled -> Message(R.string.content_provider_not_installed)
            NumberUiState.Empty -> Message(R.string.no_numbers)
            NumberUiState.Error -> Message(R.string.load_failed)
            is NumberUiState.Success -> Text(
                text = uiState.value.toString(),
                color = MaterialTheme.colorScheme.primary,
                fontSize = 200.sp,
                lineHeight = 200.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun Message(stringId: Int) {
    Text(
        text = stringResource(stringId),
        style = MaterialTheme.typography.headlineSmall,
        textAlign = TextAlign.Center
    )
}

@Preview
@Composable
private fun NumberScreenPreview() {
    JumlaTheme {
        Surface {
            NumberScreen(NumberUiState.Success(1))
        }
    }
}
