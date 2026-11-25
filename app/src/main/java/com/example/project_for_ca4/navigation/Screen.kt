package com.example.project_for_ca4.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")

    // Student Routes
    object StudentHome : Screen("student_home")
    object StudentMachines : Screen("student_machines")
    object Booking : Screen("booking/{machineId}") {
        fun createRoute(machineId: String) = "booking/$machineId"
    }
    object BookingSuccess : Screen("booking_success/{bookingId}") {
        fun createRoute(bookingId: String) = "booking_success/$bookingId"
    }
    object MyBookings : Screen("my_bookings")
    object StudentProfile : Screen("student_profile")
    object Chatbot : Screen("chatbot")

    // Admin Routes
    object AdminDashboard : Screen("admin_dashboard")
    object AdminMachines : Screen("admin_machines")
    object AdminBookings : Screen("admin_bookings")
    object AdminSettings : Screen("admin_settings")
    object AdminAnalytics : Screen("admin_analytics")
}
