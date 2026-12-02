package com.gondroid.subtrack.feature.dashboard

import com.gondroid.subtrack.core.preferences.UsageRole
import com.gondroid.subtrack.domain.model.Subscription
import com.gondroid.subtrack.domain.model.UserAlias

/** The "Primeros pasos" checklist on Inicio, in the order the card shows it. */
enum class GettingStartedStep { ADD_SUBSCRIPTION, ADD_PEOPLE, SET_ALIAS, SEND_CHARGE }

data class GettingStarted(val done: Set<GettingStartedStep>) {
    val doneCount: Int get() = done.size
}

/**
 * Only for users who charge others (the onboarding role). Null when the card shouldn't show:
 * another role, dismissed, or every step done.
 */
fun gettingStarted(
    role: UsageRole?,
    dismissed: Boolean,
    subscriptions: List<Subscription>,
    alias: UserAlias,
    chargeSent: Boolean
): GettingStarted? {
    if (role != UsageRole.CHARGE_OTHERS || dismissed) return null
    val done = buildSet {
        if (subscriptions.isNotEmpty()) add(GettingStartedStep.ADD_SUBSCRIPTION)
        if (subscriptions.any { sub -> sub.isShared && sub.members.isNotEmpty() }) add(GettingStartedStep.ADD_PEOPLE)
        if (listOf(alias.yape, alias.plin, alias.cciNumber).any { !it.isNullOrBlank() }) add(GettingStartedStep.SET_ALIAS)
        if (chargeSent) add(GettingStartedStep.SEND_CHARGE)
    }
    return GettingStarted(done).takeIf { done.size < GettingStartedStep.entries.size }
}
