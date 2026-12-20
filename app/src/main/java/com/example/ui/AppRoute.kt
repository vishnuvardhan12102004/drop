package com.example.ui

sealed class AppRoute(val routeName: String) {
    data object Home : AppRoute("home")
    data object FindDonors : AppRoute("find_donors")
    data object BloodGroups : AppRoute("blood_groups")
    data object Camps : AppRoute("camps")
    data object RegisterDonor : AppRoute("register_donor")
    data object AuthProfile : AppRoute("auth_profile")
    data object AdminDashboard : AppRoute("admin_dashboard")
    data object EmergencyRequest : AppRoute("emergency_request")
    data object AboutUs : AppRoute("about_us")
    data object ContactUs : AppRoute("contact_us")
}
