package ai.elimu.jumla

import ai.elimu.content_provider.utils.ContentProviderUtil
import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface NumberUiState {
    data object Loading : NumberUiState
    data object ProviderNotInstalled : NumberUiState
    data object Empty : NumberUiState
    data object Error : NumberUiState
    data class Success(val value: Int) : NumberUiState
}

class NumberViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow<NumberUiState>(NumberUiState.Loading)
    val uiState: StateFlow<NumberUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = withContext(Dispatchers.IO) { fetchLowestNumber() }
        }
    }

    private fun fetchLowestNumber(): NumberUiState {
        val context = getApplication<Application>()

        context.packageManager.resolveContentProvider(
            "${BuildConfig.CONTENT_PROVIDER_APPLICATION_ID}.provider.number_provider", 0
        ) ?: return NumberUiState.ProviderNotInstalled

        return try {
            val numberGsons = ContentProviderUtil.getAllNumberGsons(
                context = context,
                contentProviderApplicationId = BuildConfig.CONTENT_PROVIDER_APPLICATION_ID
            )
            lowestNumber(numberGsons)
                ?.let { NumberUiState.Success(it.value) }
                ?: NumberUiState.Empty
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load numbers", e)
            NumberUiState.Error
        }
    }

    private companion object {
        const val TAG = "NumberViewModel"
    }
}
