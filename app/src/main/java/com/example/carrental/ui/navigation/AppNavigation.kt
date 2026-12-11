
package com.example.carrental.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import androidx.compose.ui.platform.LocalContext

import com.example.carrental.CarRentalApp
import com.example.carrental.ui.auth.AuthViewModel
import com.example.carrental.ui.auth.AuthViewModelFactory
import com.example.carrental.ui.auth.LoginScreen
import com.example.carrental.ui.auth.RegisterScreen
import com.example.carrental.ui.catalog.CatalogScreen
import com.example.carrental.ui.catalog.CarDetailsScreen
import com.example.carrental.ui.balance.BalanceScreen
import com.example.carrental.ui.profile.ProfileScreen
import com.example.carrental.ui.rental.RentalScreen
import com.example.carrental.ui.admin.AdminCarsScreen
import com.example.carrental.ui.admin.AdminCarsViewModelFactory
import com.example.carrental.ui.admin.requests.AdminRequestsScreen
import com.example.carrental.ui.admin.requests.AdminRequestsViewModelFactory
import com.example.carrental.ui.admin.requests.AdminRequestsViewModel
import com.example.carrental.ui.admin.rentals.AdminRentalsScreen
import com.example.carrental.ui.admin.rentals.AdminRentalsViewModelFactory
import com.example.carrental.ui.admin.users.AdminUsersScreen
import com.example.carrental.ui.admin.users.AdminUsersViewModelFactory
import com.example.carrental.ui.history.TransactionHistoryScreen
import com.example.carrental.ui.myrentals.MyRentalsScreen

object Routes {
    const val CATALOG = "catalog"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val PROFILE = "profile"
    const val CAR_DETAILS = "car_details/{carId}"
    const val RENTAL = "rental/{carId}/{userId}"

    const val ADMIN_CARS = "admin_cars"
    const val ADMIN_REQUESTS = "admin_requests"
    const val ADMIN_RENTALS = "admin_rentals"
    const val ADMIN_USERS = "admin_users"

    fun carDetails(carId: Long) = "car_details/$carId"

    fun rental(carId: Long, userId: Long) =
        "rental/$carId/$userId"
}

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val app = context.applicationContext as CarRentalApp
    val container = app.container

    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(container.authRepository)
    )

    val navController = rememberNavController()

    val isAuthenticated by authViewModel.isAuthenticated.collectAsState()
    val isAdmin by authViewModel.isAdmin.collectAsState()
    val authenticatedUser by authViewModel.authenticatedUser.collectAsState()

    val savedUserId by container.sessionManager.userId.collectAsState(
        initial = Long.MIN_VALUE
    )

    var sessionChecked by remember {
        mutableStateOf(false)
    }

    var pendingRentalCarId by remember {
        mutableStateOf<Long?>(null)
    }

    var authDestinationHandled by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(savedUserId) {
        if (savedUserId != Long.MIN_VALUE) {
            if (savedUserId != null) {
                authViewModel.restoreSession(savedUserId!!)
            }
            sessionChecked = true
        }
    }

    LaunchedEffect(
        isAuthenticated,
        isAdmin,
        authenticatedUser?.id,
        pendingRentalCarId
    ) {
        if (!isAuthenticated) {
            authDestinationHandled = false
            return@LaunchedEffect
        }

        val user = authenticatedUser ?: return@LaunchedEffect

        if (!authDestinationHandled) {
            val destination = when {
                pendingRentalCarId != null ->
                    Routes.rental(pendingRentalCarId!!, user.id)

                isAdmin ->
                    Routes.ADMIN_CARS

                else ->
                    Routes.CATALOG
            }

            authDestinationHandled = true
            pendingRentalCarId = null

            navController.navigate(destination) {
                popUpTo(Routes.CATALOG) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    }

    if (!sessionChecked) {
        LoadingScreen()
        return
    }

    NavHost(
        navController = navController,
        startDestination = Routes.CATALOG
    ) {

        composable(Routes.CATALOG) {
            CatalogScreen(
                carRepository = container.carRepository,
                onCarClick = { carId ->
                    navController.navigate(Routes.carDetails(carId))
                },
                onProfileClick = {
                    if (isAuthenticated) {
                        navController.navigate(Routes.PROFILE)
                    } else {
                        navController.navigate(Routes.LOGIN)
                    }
                },
                onFilterClick = {
                    // Фильтры подключены непосредственно в CatalogScreen.
                }
            )
        }

        composable(
            route = Routes.CAR_DETAILS,
            arguments = listOf(
                navArgument("carId") {
                    type = NavType.LongType
                }
            )
        ) { entry ->
            val carId = entry.arguments?.getLong("carId")
                ?: return@composable

            CarDetailsScreen(
                carId = carId,
                carRepository = container.carRepository,
                onBackClick = {
                    navController.popBackStack()
                },
                onRentClick = { requestedCarId ->
                    if (isAuthenticated && authenticatedUser != null) {
                        navController.navigate(
                            Routes.rental(
                                requestedCarId,
                                authenticatedUser!!.id
                            )
                        )
                    } else {
                        pendingRentalCarId = requestedCarId
                        navController.navigate(Routes.LOGIN)
                    }
                }
            )
        }

        composable(
            route = Routes.RENTAL,
            arguments = listOf(
                navArgument("carId") {
                    type = NavType.LongType
                },
                navArgument("userId") {
                    type = NavType.LongType
                }
            )
        ) { entry ->
            val carId = entry.arguments?.getLong("carId")
                ?: return@composable

            val userId = entry.arguments?.getLong("userId")
                ?: return@composable

            RentalScreen(
                carId = carId,
                userId = userId,
                carRepository = container.carRepository,
                rentalRepository = container.rentalRepository,
                userDao = container.userDao,
                onBack = {
                    navController.popBackStack()
                },
                onTopUp = {
                    navController.navigate("balance")
                },
                onBookingComplete = {
                    navController.navigate(Routes.PROFILE) {
                        popUpTo(Routes.CATALOG) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                },
                onVerificationRequired = {
                    navController.navigate(Routes.PROFILE) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onRegisterClick = {
                    authViewModel.clearError()
                    navController.navigate(Routes.REGISTER)
                },
                onBackClick = {
                    authViewModel.clearError()
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                onLoginClick = {
                    authViewModel.clearError()
                    navController.navigate(Routes.LOGIN)
                },
                onBackClick = {
                    authViewModel.clearError()
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.PROFILE) {
            val user = authenticatedUser

            if (user != null) {
                ProfileScreen(
                    userId = user.id,
                    repository = container.profileRepository,
                    onTopUp = {
                        navController.navigate("balance")
                    },
                    onTransactionHistory = {
                        navController.navigate("transaction_history")
                    },
                    onMyRentals = {
                        navController.navigate("my_rentals")
                    },
                    onLogout = {
                        pendingRentalCarId = null
                        authViewModel.logout()

                        navController.navigate(Routes.CATALOG) {
                            popUpTo(Routes.CATALOG) {
                                inclusive = true
                            }
                        }
                    }
                )
            }
        }

        composable("balance") {
            val userId = authenticatedUser?.id

            if (userId != null) {
                BalanceScreen(
                    userId = userId,
                    repository = container.balanceRepository,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            } else {
                LaunchedEffect(Unit) {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo("balance") {
                            inclusive = true
                        }
                    }
                }
            }
        }

        composable("transaction_history") {
            val userId = authenticatedUser?.id

            if (userId != null) {
                TransactionHistoryScreen(
                    userId = userId,
                    repository = container.balanceRepository,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            } else {
                LoadingScreen()
            }
        }

        composable("my_rentals") {
            val userId = authenticatedUser?.id

            if (userId != null) {
                MyRentalsScreen(
                    userId = userId,
                    repository = container.rentalRepository,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            } else {
                LoadingScreen()
            }
        }

        composable(Routes.ADMIN_CARS) {
            AdminCarsScreen(
                factory = AdminCarsViewModelFactory(
                    container.adminCarRepository
                ),
                onBack = {
                    navController.navigate(Routes.CATALOG) {
                        popUpTo(Routes.ADMIN_CARS) {
                            inclusive = true
                        }
                    }
                },
                onNavigate = { route ->
                    navController.navigate(route) {
                        launchSingleTop = true
                    }
                }
            )
        }


        composable(Routes.ADMIN_REQUESTS) {
            val adminId = savedUserId

            if (adminId != null && adminId != Long.MIN_VALUE) {
                val requestsViewModel: AdminRequestsViewModel = viewModel(
                    factory = AdminRequestsViewModelFactory(
                        repository = container.adminVerificationRepository,
                        adminId = adminId
                    )
                )

                AdminRequestsScreen(
                    viewModel = requestsViewModel,
                    onBack = {
                        navController.popBackStack()
                    },
                    onNavigate = { route ->
                        navController.navigate(route) {
                            launchSingleTop = true
                        }
                    }
                )
            } else {
                LoadingScreen()
            }
        }

        composable(Routes.ADMIN_RENTALS) {
            AdminRentalsScreen(
                factory = AdminRentalsViewModelFactory(
                    container.adminRentalRepository
                ),
                onBack = {
                    navController.popBackStack()
                },
                onNavigate = { route ->
                    navController.navigate(route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.ADMIN_USERS) {
            AdminUsersScreen(
                factory = AdminUsersViewModelFactory(
                    container.adminUserRepository
                ),
                onBack = {
                    navController.popBackStack()
                },
                onNavigate = { route ->
                    navController.navigate(route) {
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}

@Composable
fun PlaceholderScreen(
    title: String,
    description: String = "",
    onBack: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall
        )

        if (description.isNotBlank()) {
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (onBack != null) {
            TextButton(onClick = onBack) {
                Text("Назад")
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
    }
}
