package com.gondroid.subtrack.core.navigation

import org.jetbrains.compose.resources.StringResource

import com.gondroid.subtrack.resources.Res
import com.gondroid.subtrack.resources.nav_dashboard
import com.gondroid.subtrack.resources.nav_people
import com.gondroid.subtrack.resources.nav_profile
import com.gondroid.subtrack.resources.nav_subscriptions

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import com.gondroid.subtrack.core.designsystem.theme.AccentGreen
import com.gondroid.subtrack.core.designsystem.theme.BgApp
import com.gondroid.subtrack.core.designsystem.theme.BorderDefault
import com.gondroid.subtrack.core.designsystem.theme.SubTrackType
import com.gondroid.subtrack.core.designsystem.theme.TextPrimary
import com.gondroid.subtrack.core.designsystem.theme.TextTertiary
import kotlin.reflect.KClass
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.TextAutoSize

/** Without the system navigation inset; main screens leave this room under their content. */
val BOTTOM_NAV_HEIGHT = 78.dp

private data class BottomNavItem(
    val route: Route,
    val routeClass: KClass<out Route>,
    val icon: ImageVector,
    val labelRes: StringResource
)

private val bottomNavItems = listOf(
    BottomNavItem(Route.Dashboard, Route.Dashboard::class, Icons.Outlined.Dashboard, Res.string.nav_dashboard),
    BottomNavItem(Route.SubscriptionList, Route.SubscriptionList::class, Icons.Outlined.CreditCard, Res.string.nav_subscriptions),
    BottomNavItem(Route.People, Route.People::class, Icons.Outlined.People, Res.string.nav_people),
    BottomNavItem(Route.Profile, Route.Profile::class, Icons.Outlined.Person, Res.string.nav_profile),
)

@Composable
fun BottomNavBar(navController: NavController) {
    val currentDestination = navController.currentBackStackEntryAsState().value?.destination

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgApp)
            .drawBehind {
                drawLine(
                    color = BorderDefault,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx()
                )
            }
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(BOTTOM_NAV_HEIGHT)) {
            bottomNavItems.forEach { item ->
                val selected = currentDestination?.hasRoute(item.routeClass) == true
                val iconColor by animateColorAsState(
                    targetValue = if (selected) TextPrimary else TextTertiary,
                    animationSpec = tween(200),
                    label = "nav_icon_color_${item.labelRes.key}"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = stringResource(item.labelRes),
                            tint = iconColor,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(item.labelRes),
                            style = SubTrackType.monoXS,
                            color = iconColor,
                            maxLines = 1,
                            // Large font scales shrink the label instead of breaking "Suscripciones"
                            autoSize = TextAutoSize.StepBased(
                                minFontSize = 8.sp,
                                maxFontSize = SubTrackType.monoXS.fontSize
                            )
                        )
                    }

                    if (selected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp)
                                .width(28.dp)
                                .height(2.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(AccentGreen)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.navigationBarsPadding())
    }
}
