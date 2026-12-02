package com.gondroid.subtrack.feature.subscriptiondetail.admin

import com.gondroid.subtrack.domain.model.Template

import com.gondroid.subtrack.domain.usecase.template.GetAllTemplatesUseCase

import com.gondroid.subtrack.domain.util.monthKey

import com.gondroid.subtrack.domain.util.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gondroid.subtrack.core.preferences.UserPreferences
import com.gondroid.subtrack.domain.model.ContactInfo
import com.gondroid.subtrack.domain.model.Member
import com.gondroid.subtrack.domain.model.NewMemberData
import com.gondroid.subtrack.domain.model.enums.DebtDecision
import com.gondroid.subtrack.domain.usecase.member.AddMemberUseCase
import com.gondroid.subtrack.domain.usecase.member.ArchiveMemberUseCase
import com.gondroid.subtrack.domain.usecase.member.GetArchivedMembersUseCase
import com.gondroid.subtrack.domain.usecase.member.GetMembersForSubscriptionUseCase
import com.gondroid.subtrack.domain.usecase.member.MarkMemberAsPaidUseCase
import com.gondroid.subtrack.domain.usecase.member.RemoveMemberUseCase
import com.gondroid.subtrack.domain.usecase.member.UpdateMemberUseCase
import com.gondroid.subtrack.domain.usecase.payment.GetPaymentHistoryUseCase
import com.gondroid.subtrack.domain.usecase.subscription.GetSubscriptionDetailUseCase
import com.gondroid.subtrack.domain.usecase.user.GetCurrentUserUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.gondroid.subtrack.domain.usecase.subscription.DeleteSubscriptionUseCase
import com.gondroid.subtrack.domain.usecase.subscription.PauseSubscriptionUseCase

// ── Sheet navigation state ────────────────────────────────────────────────────

sealed interface ActiveSheet {
    data object None : ActiveSheet
    data object AddMemberStep1 : ActiveSheet
    data class AddMemberStep2(val selectedContact: ContactInfo) : ActiveSheet
    data class EditMember(val memberId: String) : ActiveSheet
    data class EditMemberData(val memberId: String) : ActiveSheet
    data class RemoveMember(val memberId: String) : ActiveSheet
    data class ExitRequest(val requestId: String) : ActiveSheet
    data object BulkReminder : ActiveSheet
}

// ── One-shot events to composable ─────────────────────────────────────────────

sealed interface AdminDetailEvent {
    data class MemberAdded(val name: String) : AdminDetailEvent
    data class MemberMarkedAsPaid(val name: String) : AdminDetailEvent
    data class MemberArchived(val name: String) : AdminDetailEvent
    data class MemberForgiven(val name: String) : AdminDetailEvent
    data class MemberUpdated(val name: String) : AdminDetailEvent
    data class BulkReminderSent(val count: Int) : AdminDetailEvent
    data class PausedChanged(val paused: Boolean) : AdminDetailEvent
    data object Deleted : AdminDetailEvent
    /** Generic failure; the UI shows common_error_generic, never the exception text. */
    data object Error : AdminDetailEvent
}

// ── ViewModel ─────────────────────────────────────────────────────────────────

class AdminDetailViewModel(
    private val subscriptionId: String,
    getSubscriptionDetail: GetSubscriptionDetailUseCase,
    getMembersForSubscription: GetMembersForSubscriptionUseCase,
    getArchivedMembers: GetArchivedMembersUseCase,
    getPaymentHistory: GetPaymentHistoryUseCase,
    getCurrentUser: GetCurrentUserUseCase,
    private val addMemberUseCase: AddMemberUseCase,
    private val updateMemberUseCase: UpdateMemberUseCase,
    private val archiveMemberUseCase: ArchiveMemberUseCase,
    private val removeMemberUseCase: RemoveMemberUseCase,
    private val markMemberAsPaidUseCase: MarkMemberAsPaidUseCase,
    private val pauseSubscriptionUseCase: PauseSubscriptionUseCase,
    private val deleteSubscriptionUseCase: DeleteSubscriptionUseCase,
    getAllTemplates: GetAllTemplatesUseCase,
    private val userPreferences: UserPreferences
) : ViewModel() {

    /** The user's message templates (edited ones included) for the bulk reminder. */
    val templates: StateFlow<List<Template>> = getAllTemplates()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())



    val uiState: StateFlow<AdminDetailUiState> = combine(
        getSubscriptionDetail(subscriptionId),
        getMembersForSubscription(subscriptionId),
        getArchivedMembers(subscriptionId),
        getPaymentHistory(subscriptionId, months = 3),
        getCurrentUser()
    ) { subscription, activeMembers, archivedMembers, history, user ->
        if (subscription == null) {
            AdminDetailUiState.NotFound
        } else {
            AdminDetailUiState.Success(
                buildAdminDetailData(subscription, activeMembers, archivedMembers, history, user?.name.orEmpty())
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AdminDetailUiState.Loading
    )

    private val _activeSheet = MutableStateFlow<ActiveSheet>(ActiveSheet.None)
    val activeSheet: StateFlow<ActiveSheet> = _activeSheet.asStateFlow()

    private val _events = MutableSharedFlow<AdminDetailEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<AdminDetailEvent> = _events.asSharedFlow()

    var transferringFromMemberId: String? = null
        private set

    // ── Sheet navigation ──────────────────────────────────────────────────────

    fun openAddMember() { _activeSheet.value = ActiveSheet.AddMemberStep1 }

    fun onContactSelected(contact: ContactInfo) {
        _activeSheet.value = ActiveSheet.AddMemberStep2(contact)
    }

    fun openEditMember(memberId: String) { _activeSheet.value = ActiveSheet.EditMember(memberId) }

    fun openEditMemberData(memberId: String) { _activeSheet.value = ActiveSheet.EditMemberData(memberId) }

    fun openRemoveMember(memberId: String) { _activeSheet.value = ActiveSheet.RemoveMember(memberId) }

    fun openBulkReminder() { _activeSheet.value = ActiveSheet.BulkReminder }

    fun closeSheet() {
        _activeSheet.value = ActiveSheet.None
        transferringFromMemberId = null
    }

    // ── Mutations ─────────────────────────────────────────────────────────────

    fun addMember(data: NewMemberData) {
        viewModelScope.launch {
            addMemberUseCase(subscriptionId, data)
                .onSuccess { member ->
                    _events.emit(AdminDetailEvent.MemberAdded(member.name))
                    closeSheet()
                }
                .onFailure { _events.emit(AdminDetailEvent.Error) }
        }
    }

    fun updateMember(member: Member) {
        viewModelScope.launch {
            updateMemberUseCase(member)
                .onSuccess {
                    _events.emit(AdminDetailEvent.MemberUpdated(member.name))
                    closeSheet()
                }
                .onFailure { _events.emit(AdminDetailEvent.Error) }
        }
    }

    fun archiveMember(memberId: String, decision: DebtDecision) {
        val memberName = resolveActiveMemberName(memberId)
        viewModelScope.launch {
            when (decision) {
                DebtDecision.ARCHIVE_WITH_DEBT -> {
                    archiveMemberUseCase(memberId).onSuccess {
                        _events.emit(AdminDetailEvent.MemberArchived(memberName))
                        closeSheet()
                    }
                }
                DebtDecision.FORGIVE -> {
                    removeMemberUseCase(memberId).onSuccess {
                        _events.emit(AdminDetailEvent.MemberForgiven(memberName))
                        closeSheet()
                    }
                }
                DebtDecision.TRANSFER_TO_NEW -> {
                    archiveMemberUseCase(memberId).onSuccess {
                        transferringFromMemberId = memberId
                        _activeSheet.value = ActiveSheet.AddMemberStep1
                    }
                }
            }
        }
    }

    fun markAsPaid(memberId: String) {
        val memberName = resolveActiveMemberName(memberId)
        viewModelScope.launch {
            val monthKey = currentMonthKey()
            markMemberAsPaidUseCase(memberId, monthKey)
                .onSuccess {
                    _events.emit(AdminDetailEvent.MemberMarkedAsPaid(memberName))
                    closeSheet()
                }
                .onFailure { _events.emit(AdminDetailEvent.Error) }
        }
    }

    fun onBulkReminderSent(count: Int) {
        if (count == 0) return
        viewModelScope.launch {
            userPreferences.setChargeSent()
            _events.emit(AdminDetailEvent.BulkReminderSent(count))
        }
    }

    /** Marks "Envía tu primer cobro" on Inicio's checklist. */
    fun onReminderSent() {
        viewModelScope.launch { userPreferences.setChargeSent() }
    }

    // ── Subscription actions (⋮ menu) ─────────────────────────────────────────

    fun setPaused(paused: Boolean) {
        viewModelScope.launch {
            pauseSubscriptionUseCase(subscriptionId, paused)
                .onSuccess { _events.emit(AdminDetailEvent.PausedChanged(paused)) }
                .onFailure { _events.emit(AdminDetailEvent.Error) }
        }
    }

    /** The detail router leaves the screen once the subscription disappears. */
    fun deleteSubscription() {
        viewModelScope.launch {
            deleteSubscriptionUseCase(subscriptionId)
                .onSuccess { _events.emit(AdminDetailEvent.Deleted) }
                .onFailure { _events.emit(AdminDetailEvent.Error) }
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    fun currentMonthKey(): String = today().monthKey()

    private fun resolveActiveMemberName(memberId: String): String {
        val state = uiState.value
        return if (state is AdminDetailUiState.Success) {
            state.data.activeMembers.find { it.id == memberId }?.name ?: memberId
        } else memberId
    }
}
