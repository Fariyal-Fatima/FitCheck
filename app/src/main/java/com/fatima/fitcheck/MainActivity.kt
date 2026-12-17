package com.fatima.fitcheck

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.fatima.fitcheck.ui.FitViewModel
import com.fatima.fitcheck.ui.components.AddItemDialog
import com.fatima.fitcheck.ui.components.LocalOnAddItem
import com.fatima.fitcheck.ui.components.LocalOnProfileClick
import com.fatima.fitcheck.ui.screen.AuthScreen
import com.fatima.fitcheck.ui.screen.ClosetScreen
import com.fatima.fitcheck.ui.screen.HomeScreen
import com.fatima.fitcheck.ui.screen.OnboardingFlow
import com.fatima.fitcheck.ui.screen.OutfitScreen
import com.fatima.fitcheck.ui.screen.ProfileScreen
import com.fatima.fitcheck.ui.screen.WelcomeScreen
import com.fatima.fitcheck.ui.theme.FitCheckTheme
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.initialize

private enum class Route { Welcome, Auth, Onboarding, Home, Closet, Outfit, Profile }

private fun tabToRoute(index: Int): Route? = when (index) {
    0 -> Route.Home
    1 -> Route.Closet
    2 -> Route.Outfit
    else -> null
}

class MainActivity : ComponentActivity() {

    private val vm: FitViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        Firebase.initialize(context = this)
        Firebase.appCheck.installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance()
        )

        setContent {
            FitCheckTheme {
                var route by rememberSaveable {
                    mutableStateOf(if (vm.isLoggedIn()) Route.Home else Route.Welcome)
                }
                var showAddItem by remember { mutableStateOf(false) }

                val onTabSelected: (Int) -> Unit = { index ->
                    tabToRoute(index)?.let { route = it }
                }
                val openProfile: () -> Unit = { route = Route.Profile }
                val openAddItem: () -> Unit = { showAddItem = true }

                CompositionLocalProvider(
                    LocalOnProfileClick provides openProfile,
                    LocalOnAddItem provides openAddItem
                ) {
                    when (route) {
                        Route.Welcome -> WelcomeScreen(
                            onSignUp = { route = Route.Auth }
                        )

                        Route.Auth -> {
                            val loading by vm.authLoading.collectAsState()
                            val error by vm.authError.collectAsState()
                            AuthScreen(
                                loading = loading,
                                error = error,
                                onSignUp = { n, ph, e, p ->
                                    vm.signUp(n, ph, e, p) { route = Route.Onboarding }
                                },
                                onLogin = { e, p ->
                                    vm.signIn(e, p) { route = Route.Home }
                                },
                                onBack = { route = Route.Welcome },
                                onClearError = vm::clearAuthError
                            )
                        }

                        Route.Onboarding -> OnboardingFlow(
                            onFinish = { answers ->
                                vm.saveAnswers(answers)
                                route = Route.Home
                            },
                            onExit = { route = Route.Welcome }
                        )

                        Route.Home -> {
                            val profile by vm.profile.collectAsState()
                            val firstName = profile?.name.orEmpty().trim().substringBefore(" ")
                            HomeScreen(
                                userName = firstName.ifBlank { "there" },
                                onTabSelected = onTabSelected
                            )
                        }

                        Route.Closet -> {
                            val items by vm.items.collectAsState()
                            val photos by vm.photos.collectAsState()
                            ClosetScreen(
                                closetItems = items,
                                photos = photos,
                                onTag = vm::tagPhoto,
                                onAddItem = vm::addItem,
                                onDeleteItem = vm::removeItem,
                                onTabSelected = onTabSelected
                            )
                        }

                        Route.Outfit -> {
                            val items by vm.items.collectAsState()
                            val photos by vm.photos.collectAsState()
                            val state by vm.state.collectAsState()
                            OutfitScreen(
                                state = state,
                                closet = items,
                                photos = photos,
                                onGenerate = vm::generate,
                                onTabSelected = onTabSelected
                            )
                        }

                        Route.Profile -> {
                            val profile by vm.profile.collectAsState()
                            val items by vm.items.collectAsState()
                            ProfileScreen(
                                profile = profile,
                                closetCount = items.size,
                                onBack = { route = Route.Home },
                                onUpdateAnswer = vm::updateAnswer,
                                onLogout = {
                                    vm.signOut()
                                    route = Route.Welcome
                                }
                            )
                        }
                    }

                    if (showAddItem) {
                        AddItemDialog(
                            onDismiss = { showAddItem = false },
                            onTag = vm::tagPhoto,
                            onAdd = vm::addItem,
                            autoOpenCamera = true
                        )
                    }
                }
            }
        }
    }
}