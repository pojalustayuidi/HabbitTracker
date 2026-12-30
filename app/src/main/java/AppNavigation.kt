
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.habbittracker.data.local.HabitDatabase
import com.example.habbittracker.data.local.SharedPrefsHelper
import com.example.habbittracker.data.local.TokenManager
import com.example.habbittracker.data.remote.RetrofitClient
import com.example.habbittracker.data.repository.AuthRepository
import com.example.habbittracker.data.repository.HabitRepository
import com.example.habbittracker.presentation.auth.AuthViewModel
import com.example.habbittracker.presentation.auth.AuthViewModelFactory
import com.example.habbittracker.presentation.auth.HabitViewModelFactory
import com.example.habbittracker.presentation.habits.HabitViewModel
import com.example.habbittracker.ui.screens.HabitConfigScreen
import com.example.habbittracker.ui.screens.HabitSection
import com.example.habbittracker.ui.screens.HomeScreen
import com.example.habbittracker.ui.screens.LoginScreen
import com.example.habbittracker.ui.screens.RegisterScreen
import com.example.habbittracker.ui.screens.WelcomeScreen

@Composable
fun CoinHabitApp(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    // Data layer

    val database = remember(context) {
        HabitDatabase.getDatabase(context)
    }

    val prefsHelper = remember(context) {
        SharedPrefsHelper(context)
    }

    val tokenManager = remember(context) {
        TokenManager(context)
    }

    val habitRepository = remember(database, prefsHelper) {
        HabitRepository(
            database.habitDao(),
            prefsHelper,
            HabitApi = RetrofitClient.habitApi
        )
    }

    val authRepository = remember(tokenManager) {
        AuthRepository(tokenManager)
    }

    // Presentation layer

    val habitFactory = remember(habitRepository, tokenManager) {
        HabitViewModelFactory(
            habitRepository,
            tokenManager
        )
    }

    val sharedViewModel: HabitViewModel = viewModel(
        factory = habitFactory
    )

    val authFactory = remember(authRepository, tokenManager) {
        AuthViewModelFactory(
            authRepository,
            tokenManager
        )
    }

    val authViewModel: AuthViewModel = viewModel(
        factory = authFactory
    )

    val token by tokenManager.getToken.collectAsState(
        initial = "loading"
    )

    // Navigation

    NavHost(
        navController = navController,
        startDestination = "splash_screen"
    ) {

        // Splash Screen

        composable("splash_screen") {

            LaunchedEffect(token) {

                if (token != "loading") {

                    val destination = if (token.isNullOrEmpty()) {
                        "welcome"
                    } else {
                        "home"
                    }

                    navController.navigate(destination) {
                        popUpTo("splash_screen") {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            }
        }

        // Welcome Screen

        composable("welcome") {

            WelcomeScreen(
                modifier = modifier,

                onRegisterClick = {
                    authViewModel.resetState()

                    navController.navigate("register_screen") {
                        launchSingleTop = true
                    }
                },

                onLoginClick = {
                    authViewModel.resetState()

                    navController.navigate("login_screen") {
                        launchSingleTop = true
                    }
                }
            )
        }

        // Registration Screen

        // Registration Screen
        composable("register_screen") {

            RegisterScreen(
                viewModel = authViewModel,

                // Возвращение на Welcome
                onBackClick = {
                    authViewModel.resetState()

                    navController.popBackStack()
                },

                // Успешная регистрация
                onNextClick = {

                    navController.navigate("habit_section") {

                        popUpTo("welcome") {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                // Переход к авторизации
                onLoginClick = {

                    authViewModel.resetState()

                    navController.navigate("login_screen") {

                        popUpTo("welcome") {
                            inclusive = false
                        }

                        launchSingleTop = true
                    }
                }
            )
        }

        // Login Screen

        composable("login_screen") {

            LoginScreen(
                viewModel = authViewModel,

                onNextClick = {
                    navController.navigate("habit_section") {
                        popUpTo("welcome") {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                onRegisterClick = {
                    authViewModel.resetState()

                    navController.navigate("register_screen") {
                        popUpTo("welcome") {
                            inclusive = false
                        }

                        launchSingleTop = true
                    }
                }
            )
        }

        // Habit Selection Screen

        composable("habit_section") {

            HabitSection(
                viewModel = sharedViewModel,

                onNextClick = {
                    navController.navigate("habit_config") {
                        launchSingleTop = true
                    }
                }
            )
        }

        // Habit Configuration Screen

        composable("habit_config") {

            HabitConfigScreen(
                viewModel = sharedViewModel,

                onFinishClick = {
                    sharedViewModel.completeOnboarding()

                    navController.navigate("home") {
                        popUpTo("habit_section") {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }

        // Home Screen

        composable("home") {

            HomeScreen(
                viewModel = sharedViewModel,

                onAddHabitClick = {
                    navController.navigate("habit_section") {
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}
