package com.example.ui.navigation

object AppRoutes {
    const val LOGIN = "login"
    const val PUBLIC_WEBSITE = "public_website"
    const val PARENT_APP = "parent_app"
    const val TEACHER_MOBILE = "teacher_mobile"
    const val ERP_ADMIN = "erp_admin"
    const val ERP_ACCOUNTANT = "erp_accountant"
    const val ERP_TEACHER_CCE = "erp_teacher_cce"
    const val ERP_NOTICES = "erp_notices"
    const val ERP_PRINCIPAL = "erp_principal"
    const val DOC_CCE_REPORT_CARD = "doc_cce_report_card"
    const val DOC_LEAVING_CERTIFICATE = "doc_leaving_certificate"
}

enum class StaffRole(
    val displayName: String,
    val initials: String,
    val designation: String,
    val email: String,
    val defaultRoute: String
) {
    HEAD_CLERK(
        displayName = "Sunita Deshmukh",
        initials = "SD",
        designation = "Head Clerk · Admin",
        email = "clerk@adukiavidyalay.edu.in",
        defaultRoute = AppRoutes.ERP_ADMIN
    ),
    ACCOUNTANT(
        displayName = "Ramesh Kulkarni",
        initials = "RK",
        designation = "Senior Accountant",
        email = "accounts@adukiavidyalay.edu.in",
        defaultRoute = AppRoutes.ERP_ACCOUNTANT
    ),
    TEACHER(
        displayName = "Priya Sawant",
        initials = "PS",
        designation = "Class Teacher · VIII-A",
        email = "priya.sawant@adukiavidyalay.edu.in",
        defaultRoute = AppRoutes.TEACHER_MOBILE
    ),
    PRINCIPAL(
        displayName = "Dr. Vandana Joshi",
        initials = "VJ",
        designation = "Principal · Super Admin",
        email = "principal@adukiavidyalay.edu.in",
        defaultRoute = AppRoutes.ERP_PRINCIPAL
    )
}
