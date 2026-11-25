package com.example.project_for_ca4.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.project_for_ca4.data.model.Booking
import com.example.project_for_ca4.data.model.LaundryConfig
import com.example.project_for_ca4.data.model.Machine
import com.example.project_for_ca4.data.model.User
import com.example.project_for_ca4.data.repository.AuthRepositoryImpl
import com.example.project_for_ca4.data.repository.BookingRepositoryImpl
import com.example.project_for_ca4.data.repository.ChatRepositoryImpl
import com.example.project_for_ca4.data.repository.MachineRepositoryImpl
import com.example.project_for_ca4.data.repository.SettingsRepositoryImpl
import com.example.project_for_ca4.presentation.admin.AdminAnalyticsScreen
import com.example.project_for_ca4.presentation.admin.AdminBookingsScreen
import com.example.project_for_ca4.presentation.admin.AdminDashboardScreen
import com.example.project_for_ca4.presentation.admin.AdminMachinesScreen
import com.example.project_for_ca4.presentation.admin.AdminSettingsScreen
import com.example.project_for_ca4.presentation.auth.ForgotPasswordScreen
import com.example.project_for_ca4.presentation.auth.LoginScreen
import com.example.project_for_ca4.presentation.auth.OnboardingScreen
import com.example.project_for_ca4.presentation.auth.RegisterScreen
import com.example.project_for_ca4.presentation.auth.SplashScreen
import com.example.project_for_ca4.presentation.student.booking.BookingScreen
import com.example.project_for_ca4.presentation.student.booking.BookingSuccessScreen
import com.example.project_for_ca4.presentation.student.chat.ChatbotScreen
import com.example.project_for_ca4.presentation.student.home.StudentHomeScreen
import com.example.project_for_ca4.presentation.student.machines.StudentMachinesScreen
import com.example.project_for_ca4.presentation.student.mybookings.MyBookingsScreen
import com.example.project_for_ca4.presentation.student.profile.ProfileScreen
import com.example.project_for_ca4.ui.theme.PrimaryPurple
import kotlinx.coroutines.launch

data class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector,
)

val studentNavItems = listOf(
    BottomNavItem(Screen.StudentHome.route, "Home", Icons.Filled.Home),
    BottomNavItem(Screen.StudentMachines.route, "Machines", Icons.Filled.LocalLaundryService),
    BottomNavItem(Screen.MyBookings.route, "My Bookings", Icons.Filled.DateRange),
    BottomNavItem(Screen.StudentProfile.route, "Profile", Icons.Filled.Person),
)

val adminNavItems = listOf(
    BottomNavItem(Screen.AdminDashboard.route, "Dashboard", Icons.Filled.Dashboard),
    BottomNavItem(Screen.AdminMachines.route, "Machines", Icons.Filled.LocalLaundryService),
    BottomNavItem(Screen.AdminBookings.route, "Bookings", Icons.Filled.DateRange),
    BottomNavItem(Screen.AdminSettings.route, "Settings", Icons.Filled.Settings),
    BottomNavItem(Screen.AdminAnalytics.route, "Analytics", Icons.Filled.Analytics),
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val authRepo = remember { AuthRepositoryImpl() }
    val machineRepo = remember { MachineRepositoryImpl() }
    val bookingRepo = remember { BookingRepositoryImpl() }
    val settingsRepo = remember { SettingsRepositoryImpl() }
    val chatRepo = remember { ChatRepositoryImpl() }

    val currentUser by authRepo.getCurrentUser().collectAsState(initial = null)
    val machines by machineRepo.getMachines().collectAsState(initial = emptyList())
    val allBookings by bookingRepo.getAllBookings().collectAsState(initial = emptyList())
    val laundryConfig by settingsRepo.getLaundryConfig().collectAsState(initial = LaundryConfig())

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val scope = rememberCoroutineScope()

    val isStudentRoute = studentNavItems.any { it.route == currentRoute }
    val isAdminRoute = adminNavItems.any { it.route == currentRoute }
    val showBottomBar = (isStudentRoute && currentUser?.isAdmin != true) || (isAdminRoute && currentUser?.isAdmin == true)

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                val items = if (currentUser?.isAdmin == true) adminNavItems else studentNavItems
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    items.forEach { item ->
                        val isSelected = currentRoute == item.route
                        NavigationBarItem(
                            icon = { Icon(imageVector = item.icon, contentDescription = item.title) },
                            label = { Text(text = item.title) },
                            selected = isSelected,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PrimaryPurple,
                                selectedTextColor = PrimaryPurple,
                                indicatorColor = PrimaryPurple.copy(alpha = 0.12f),
                            ),
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(
                    onNavigateNext = { _, _ ->
                        if (currentUser != null) {
                            if (currentUser?.isAdmin == true) {
                                navController.navigate(Screen.AdminDashboard.route) {
                                    popUpTo(Screen.Splash.route) { inclusive = true }
                                }
                            } else {
                                navController.navigate(Screen.StudentHome.route) {
                                    popUpTo(Screen.Splash.route) { inclusive = true }
                                }
                            }
                        } else {
                            navController.navigate(Screen.Onboarding.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                    },
                )
            }

            composable(Screen.Onboarding.route) {
                OnboardingScreen(
                    onGetStarted = { navController.navigate(Screen.Register.route) },
                    onLoginClick = { navController.navigate(Screen.Login.route) },
                )
            }

            composable(Screen.Login.route) {
                LoginScreen(
                    onPerformLogin = { email, pass, _ ->
                        authRepo.login(email, pass)
                    },
                    onLoginSuccess = { loggedUser ->
                        if (loggedUser.isAdmin) {
                            navController.navigate(Screen.AdminDashboard.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        } else {
                            navController.navigate(Screen.StudentHome.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        }
                    },
                    onRegisterClick = { navController.navigate(Screen.Register.route) },
                    onForgotPasswordClick = { navController.navigate(Screen.ForgotPassword.route) },
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    onPerformRegister = { userToCreate, pass ->
                        authRepo.register(userToCreate, pass)
                    },
                    onRegisterSuccess = { _ ->
                        navController.navigate(Screen.StudentHome.route) {
                            popUpTo(Screen.Register.route) { inclusive = true }
                        }
                    },
                    onLoginClick = { navController.navigate(Screen.Login.route) },
                )
            }

            composable(Screen.ForgotPassword.route) {
                ForgotPasswordScreen(
                    onBackToLogin = { navController.popBackStack() },
                )
            }

            // Student Screens
            composable(Screen.StudentHome.route) {
                val studentUser = currentUser ?: User(name = "Student User", role = User.ROLE_STUDENT)
                val userBookings = allBookings.filter { it.userId == studentUser.uid }

                StudentHomeScreen(
                    user = studentUser,
                    machines = machines,
                    userBookings = userBookings,
                    onBookSlotClick = { mId ->
                        val targetId = mId ?: machines.firstOrNull()?.machineId ?: "WM-01"
                        navController.navigate(Screen.Booking.createRoute(targetId))
                    },
                    onCancelBooking = { bookingId ->
                        scope.launch { bookingRepo.cancelBooking(bookingId) }
                    },
                    onViewAllMachines = { navController.navigate(Screen.StudentMachines.route) },
                    onOpenChatbot = { navController.navigate(Screen.Chatbot.route) },
                )
            }

            composable(Screen.StudentMachines.route) {
                StudentMachinesScreen(
                    machines = machines,
                    onBookMachine = { mId ->
                        navController.navigate(Screen.Booking.createRoute(mId))
                    },
                    onBackClick = { navController.popBackStack() },
                )
            }

            composable(
                route = Screen.Booking.route,
                arguments = listOf(navArgument("machineId") { type = NavType.StringType }),
            ) { backStackEntry ->
                val mId = backStackEntry.arguments?.getString("machineId") ?: "WM-01"
                val selectedMachine = machines.find { it.machineId == mId }
                    ?: machines.firstOrNull()
                    ?: Machine(machineId = mId, machineName = "Washing Machine $mId")
                val studentUser = currentUser ?: User(uid = "student_demo_123", name = "Alex Johnson")

                BookingScreen(
                    user = studentUser,
                    machine = selectedMachine,
                    existingBookingsForDate = allBookings.filter { it.machineId == mId },
                    onConfirmBooking = { booking ->
                        bookingRepo.bookSlot(booking)
                    },
                    onBookingComplete = { bookingId ->
                        navController.navigate(Screen.BookingSuccess.createRoute(bookingId)) {
                            popUpTo(Screen.StudentHome.route)
                        }
                    },
                    onBackClick = { navController.popBackStack() },
                )
            }

            composable(
                route = Screen.BookingSuccess.route,
                arguments = listOf(navArgument("bookingId") { type = NavType.StringType }),
            ) { backStackEntry ->
                val bId = backStackEntry.arguments?.getString("bookingId") ?: "RES-1001"
                BookingSuccessScreen(
                    bookingId = bId,
                    onViewMyBookings = {
                        navController.navigate(Screen.MyBookings.route) {
                            popUpTo(Screen.StudentHome.route)
                        }
                    },
                    onReturnHome = {
                        navController.navigate(Screen.StudentHome.route) {
                            popUpTo(Screen.StudentHome.route) { inclusive = true }
                        }
                    },
                )
            }

            composable(Screen.MyBookings.route) {
                val studentUser = currentUser ?: User(uid = "student_demo_123")
                val userBookings = allBookings.filter { it.userId == studentUser.uid || studentUser.uid.isEmpty() }

                MyBookingsScreen(
                    bookings = userBookings,
                    onCancelBooking = { bookingId ->
                        scope.launch { bookingRepo.cancelBooking(bookingId) }
                    },
                    onBookSlotClick = { navController.navigate(Screen.StudentMachines.route) },
                    onBackClick = { navController.popBackStack() },
                )
            }

            composable(Screen.StudentProfile.route) {
                val studentUser = currentUser ?: User(name = "Student User", email = "student@hostel.edu")
                val userBookings = allBookings.filter { it.userId == studentUser.uid }

                ProfileScreen(
                    user = studentUser,
                    totalBookingsCount = userBookings.size,
                    completedBookingsCount = userBookings.count { it.status == Booking.STATUS_COMPLETED },
                    onUpdateProfile = { updated ->
                        scope.launch { authRepo.updateProfile(updated) }
                    },
                    onLogout = {
                        scope.launch {
                            authRepo.logout()
                            navController.navigate(Screen.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    },
                    onBackClick = { navController.popBackStack() },
                )
            }

            composable(Screen.Chatbot.route) {
                val studentUser = currentUser ?: User(name = "Student User", role = User.ROLE_STUDENT)
                val userBookings = allBookings.filter { it.userId == studentUser.uid }

                ChatbotScreen(
                    chatRepo = chatRepo,
                    machines = machines,
                    userBookings = userBookings,
                    onBackClick = { navController.popBackStack() },
                )
            }

            // Admin Screens
            composable(Screen.AdminDashboard.route) {
                AdminDashboardScreen(
                    machines = machines,
                    allBookings = allBookings,
                    onNavigateToMachines = { navController.navigate(Screen.AdminMachines.route) },
                    onNavigateToBookings = { navController.navigate(Screen.AdminBookings.route) },
                    onNavigateToSettings = { navController.navigate(Screen.AdminSettings.route) },
                    onNavigateToAnalytics = { navController.navigate(Screen.AdminAnalytics.route) },
                )
            }

            composable(Screen.AdminMachines.route) {
                AdminMachinesScreen(
                    machines = machines,
                    onAddMachine = { m -> scope.launch { machineRepo.addMachine(m) } },
                    onUpdateMachine = { m -> scope.launch { machineRepo.updateMachine(m) } },
                    onDeleteMachine = { mId -> scope.launch { machineRepo.deleteMachine(mId) } },
                    onUpdateStatus = { mId, status, msg -> scope.launch { machineRepo.updateMachineStatus(mId, status, msg) } },
                    onBackClick = { navController.popBackStack() },
                )
            }

            composable(Screen.AdminBookings.route) {
                AdminBookingsScreen(
                    bookings = allBookings,
                    onCancelBooking = { bId -> scope.launch { bookingRepo.cancelBooking(bId) } },
                    onBackClick = { navController.popBackStack() },
                )
            }

            composable(Screen.AdminSettings.route) {
                AdminSettingsScreen(
                    config = laundryConfig,
                    onSaveConfig = { cfg -> scope.launch { settingsRepo.updateLaundryConfig(cfg) } },
                    onBackClick = { navController.popBackStack() },
                )
            }

            composable(Screen.AdminAnalytics.route) {
                AdminAnalyticsScreen(
                    machines = machines,
                    bookings = allBookings,
                    onBackClick = { navController.popBackStack() },
                )
            }
        }
    }
}
