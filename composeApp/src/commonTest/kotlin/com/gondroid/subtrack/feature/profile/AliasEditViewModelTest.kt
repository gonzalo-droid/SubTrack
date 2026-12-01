package com.gondroid.subtrack.feature.profile

import app.cash.turbine.test
import androidx.lifecycle.viewModelScope
import com.gondroid.subtrack.domain.model.UserAlias
import com.gondroid.subtrack.domain.repository.UserAliasRepository
import com.gondroid.subtrack.domain.usecase.alias.GetUserAliasUseCase
import com.gondroid.subtrack.domain.usecase.alias.UpdateUserAliasUseCase
import com.gondroid.subtrack.feature.profile.alias.AliasEditUiState
import com.gondroid.subtrack.feature.profile.alias.AliasEditViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class AliasEditViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val alias = MutableStateFlow(UserAlias(yape = "987654321"))
    private val repository = object : UserAliasRepository {
        override fun getAlias() = alias
        override suspend fun updateAlias(alias: UserAlias) = Result.success(Unit).also { this@AliasEditViewModelTest.alias.value = alias }
    }
    private val vm by lazy { AliasEditViewModel(GetUserAliasUseCase(repository), UpdateUserAliasUseCase(repository)) }

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = vm.viewModelScope.cancel()

    @Test fun typingShowsOnScreenAndIsSaved() = runTest(dispatcher) {
        vm.uiState.test {
            vm.onYapeChange("911222333")
            val state = expectMostRecentItem() as AliasEditUiState.Success
            assertEquals("911222333", state.data.yape)
            assertEquals(true, state.data.hasChanges)
            vm.save()
            assertEquals("911222333", alias.value.yape)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
