package com.gondroid.subtrack.feature.dashboard

import com.gondroid.subtrack.core.preferences.UsageRole
import com.gondroid.subtrack.domain.model.Member
import com.gondroid.subtrack.domain.model.Subscription
import com.gondroid.subtrack.domain.model.UserAlias
import com.gondroid.subtrack.domain.model.enums.BillingCycle
import com.gondroid.subtrack.domain.model.enums.PaymentStatus
import com.gondroid.subtrack.domain.model.enums.SubscriptionCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GettingStartedTest {

    private val member = Member("m1", null, "Ana", "999", null, 10.0, currentStatus = PaymentStatus.PENDING, joinedAt = 0)
    private fun sub(shared: Boolean, members: List<Member> = emptyList()) = Subscription(
        id = "s", name = "Netflix", brandColor = "#000000", totalAmount = 40.0, cycle = BillingCycle.MONTHLY,
        cutoffDay = 5, ownerId = "u", isShared = shared, category = SubscriptionCategory.STREAMING,
        members = members, createdAt = 0, updatedAt = 0
    )

    @Test fun onlyForUsersWhoChargeOthers() {
        assertNull(gettingStarted(UsageRole.PERSONAL, false, listOf(sub(false)), UserAlias(), false))
        assertNull(gettingStarted(null, false, listOf(sub(false)), UserAlias(), false))
    }

    @Test fun hiddenOnceDismissed() {
        assertNull(gettingStarted(UsageRole.CHARGE_OTHERS, true, listOf(sub(false)), UserAlias(), false))
    }

    @Test fun eachStepIsDoneFromTheData() {
        val personalOnly = gettingStarted(UsageRole.CHARGE_OTHERS, false, listOf(sub(false)), UserAlias(), false)
        assertEquals(setOf(GettingStartedStep.ADD_SUBSCRIPTION), personalOnly?.done)

        // A shared one without members doesn't count as having added people
        val sharedEmpty = gettingStarted(UsageRole.CHARGE_OTHERS, false, listOf(sub(true)), UserAlias(yape = " "), false)
        assertEquals(setOf(GettingStartedStep.ADD_SUBSCRIPTION), sharedEmpty?.done)

        val most = gettingStarted(UsageRole.CHARGE_OTHERS, false, listOf(sub(true, listOf(member))), UserAlias(plin = "999"), false)
        assertEquals(3, most?.doneCount)
    }

    @Test fun hiddenWhenEverythingIsDone() {
        assertNull(gettingStarted(UsageRole.CHARGE_OTHERS, false, listOf(sub(true, listOf(member))), UserAlias(cciNumber = "123"), true))
    }
}
