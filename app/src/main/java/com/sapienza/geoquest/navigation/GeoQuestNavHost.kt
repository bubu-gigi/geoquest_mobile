package com.sapienza.geoquest.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth
import com.sapienza.geoquest.ui.WelcomeScreen
import com.sapienza.geoquest.ui.mission.LeaderboardScreen
import com.sapienza.geoquest.ui.mission.MissionDetailScreen
import com.sapienza.geoquest.ui.mission.MissionExecutionScreen
import com.sapienza.geoquest.ui.mission.MissionListScreen
import com.sapienza.geoquest.ui.user.LoginScreen
import com.sapienza.geoquest.ui.user.ProfileScreen
import com.sapienza.geoquest.ui.user.RegisterScreen
import com.sapienza.geoquest.viewmodel.AuthViewModel
import com.sapienza.geoquest.viewmodel.MissionViewModel

object Routes {

    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val PROFILE = "profile"
    const val MISSIONS = "missions"
    const val MISSION_DETAIL = "mission/{missionId}"
    const val MISSION_EXECUTION = "execution/{missionId}"
    const val LEADERBOARD = "leaderboard"
}

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun GeoQuestNavHost() {

    val navController = rememberNavController()

    val startDestination =
        if (
            FirebaseAuth.getInstance().currentUser != null
        ) {
            Routes.MISSIONS
        } else {
            Routes.WELCOME
        }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        /*
         * ------------------------------------------------
         * WELCOME
         * ------------------------------------------------
         */

        composable(
            route = Routes.WELCOME
        ) {

            WelcomeScreen(
                onLoginClick = {
                    navController.navigate(
                        Routes.LOGIN
                    )
                },

                onRegisterClick = {
                    navController.navigate(
                        Routes.REGISTER
                    )
                }
            )
        }

        /*
         * ------------------------------------------------
         * LOGIN
         * ------------------------------------------------
         */

        composable(
            route = Routes.LOGIN
        ) {

            LoginScreen(
                onRegisterClick = {
                    navController.navigate(
                        Routes.REGISTER
                    )
                },

                onLoginSuccess = {

                    navController.navigate(
                        Routes.MISSIONS
                    ) {

                        popUpTo(
                            Routes.LOGIN
                        ) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        /*
         * ------------------------------------------------
         * REGISTER
         * ------------------------------------------------
         */

        composable(
            route = Routes.REGISTER
        ) {

            RegisterScreen(
                onBackToLogin = {
                    navController.popBackStack()
                },

                onRegisterSuccess = {

                    navController.navigate(
                        Routes.MISSIONS
                    ) {

                        popUpTo(
                            Routes.REGISTER
                        ) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        /*
         * ------------------------------------------------
         * PROFILE
         * ------------------------------------------------
         */

        composable(
            route = Routes.PROFILE
        ) {

            ProfileScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        /*
         * ------------------------------------------------
         * LEADERBOARD
         * ------------------------------------------------
         */

        composable(
            route = Routes.LEADERBOARD
        ) {

            LeaderboardScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        /*
         * ------------------------------------------------
         * MISSIONS
         * ------------------------------------------------
         *
         * IMPORTANT:
         *
         * This ViewModel is scoped to the MISSIONS
         * NavBackStackEntry.
         *
         * Detail + Execution will reuse this exact
         * same ViewModel.
         */
        composable(
            route = Routes.MISSIONS
        ) {

            val authViewModel: AuthViewModel =
                hiltViewModel()

            val missionViewModel: MissionViewModel =
                hiltViewModel()

            MissionListScreen(
                onMissionClick = { missionId ->

                    navController.navigate(
                        "mission/$missionId"
                    )
                },

                onEditProfile = {

                    navController.navigate(
                        Routes.PROFILE
                    )
                },

                onLogout = {

                    authViewModel.logout()

                    navController.navigate(
                        Routes.WELCOME
                    ) {

                        popUpTo(
                            Routes.MISSIONS
                        ) {
                            inclusive = true
                        }
                    }
                },

                onViewLeaderboard = {

                    navController.navigate(
                        Routes.LEADERBOARD
                    )
                }
            )
        }

        /*
         * ------------------------------------------------
         * MISSION DETAIL
         * ------------------------------------------------
         */

        composable(
            route = Routes.MISSION_DETAIL,

            arguments = listOf(
                navArgument("missionId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->

            val missionId =
                backStackEntry.arguments
                    ?.getLong("missionId")
                    ?: return@composable

            /*
             * IMPORTANT:
             *
             * Get the ViewModel belonging to the
             * MISSIONS destination, NOT this Detail
             * destination.
             */
            val missionsBackStackEntry =
                navController.getBackStackEntry(
                    Routes.MISSIONS
                )

            val missionViewModel: MissionViewModel =
                hiltViewModel(
                    missionsBackStackEntry
                )

            MissionDetailScreen(
                missionId = missionId,

                viewModel = missionViewModel,

                onBack = {
                    navController.popBackStack()
                },

                onStartMission = { id ->

                    navController.navigate(
                        "execution/$id"
                    )
                }
            )
        }

        /*
         * ------------------------------------------------
         * MISSION EXECUTION
         * ------------------------------------------------
         */

        composable(
            route = Routes.MISSION_EXECUTION,

            arguments = listOf(
                navArgument("missionId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->

            val missionId =
                backStackEntry.arguments
                    ?.getLong("missionId")
                    ?: return@composable

            /*
             * SAME ViewModel used by Detail.
             */
            val missionsBackStackEntry =
                navController.getBackStackEntry(
                    Routes.MISSIONS
                )

            val missionViewModel: MissionViewModel =
                hiltViewModel(
                    missionsBackStackEntry
                )

            MissionExecutionScreen(
                missionId = missionId,

                viewModel = missionViewModel,

                onBack = {
                    navController.popBackStack()
                },

                onMissionCompleted = {

                    navController.popBackStack(
                        Routes.MISSIONS,
                        inclusive = false
                    )
                }
            )
        }
    }
}