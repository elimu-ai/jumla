package ai.elimu.jumla

import ai.elimu.analytics.utils.LearningEventUtil
import ai.elimu.content_provider.utils.ContentProviderUtil
import ai.elimu.model.v2.enums.content.NumeracySkill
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
import org.json.JSONObject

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

    private var reportedValue: Int? = null

    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val newUiState = withContext(Dispatchers.IO) { fetchLowestNumber() }
            _uiState.value = newUiState
            if (newUiState is NumberUiState.Success) {
                reportLearningEvent(newUiState.value)
            }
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

    /** Reports to elimu.ai Analytics that the number was presented, once per number. */
    private fun reportLearningEvent(value: Int) {
        if (value == reportedValue) return
        reportedValue = value

        LearningEventUtil.reportNumeracyLearningEvent(
            numeracySkill = NumeracySkill.NUMBER_IDENTIFICATION,
            additionalData = JSONObject().put("number_value", value),
            context = getApplication(),
            analyticsApplicationId = BuildConfig.ANALYTICS_APPLICATION_ID
        )
    }

    private companion object {
        const val TAG = "NumberViewModel"
    }
}
