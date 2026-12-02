package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.SchoolViewModel
import com.example.ui.components.ErpSidebarShell
import com.example.ui.navigation.AppRoutes
import com.example.ui.screens.AccountantFeePortalScreen
import com.example.ui.screens.AdminClerkPortalScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.NoticePublisherScreen
import com.example.ui.screens.ParentMobileScreen
import com.example.ui.screens.PrincipalOverviewScreen
import com.example.ui.screens.PublicWebsiteScreen
import com.example.ui.screens.SchoolLeavingCertificateScreen
import com.example.ui.screens.TeacherCcePortalScreen
import com.example.ui.screens.TeacherMobileRollCallScreen
import com.example.ui.screens.TermICceReportCardScreen
import com.example.ui.theme.AdukiaVidyalayTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AdukiaVidyalayTheme {
                val vm: SchoolViewModel = viewModel()
                val uiState by vm.uiState.collectAsStateWithLifecycle()
                val students by vm.students.collectAsStateWithLifecycle()
                val filteredStudents by vm.filteredStudents.collectAsStateWithLifecycle()
                val homework by vm.homework.collectAsStateWithLifecycle()
                val cceMarks by vm.cceMarks.collectAsStateWithLifecycle()
                val receipts by vm.feeReceipts.collectAsStateWithLifecycle()
                val notices by vm.notices.collectAsStateWithLifecycle()
                val inquiries by vm.admissionInquiries.collectAsStateWithLifecycle()
                val auditLogs by vm.auditLogs.collectAsStateWithLifecycle()
                val leavingCerts by vm.leavingCertificates.collectAsStateWithLifecycle()

                val navController = rememberNavController()
                val navigateTo: (String) -> Unit = { route ->
                    navController.navigate(route) {
                        launchSingleTop = true
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.LOGIN
                ) {
                    composable(AppRoutes.LOGIN) {
                        LoginScreen(
                            uiState = uiState,
                            onMobileChange = vm::updateParentMobile,
                            onOtpDigitChange = vm::updateOtpDigit,
                            onResetOtpTimer = vm::resetOtpTimer,
                            onSelectStaffRole = vm::selectStaffRole,
                            onNavigate = navigateTo
                        )
                    }

                    composable(AppRoutes.PUBLIC_WEBSITE) {
                        PublicWebsiteScreen(
                            notices = notices,
                            onSubmitInquiry = vm::submitAdmissionInquiry,
                            onNavigate = navigateTo
                        )
                    }

                    composable(AppRoutes.PARENT_APP) {
                        ParentMobileScreen(
                            students = students,
                            selectedSiblingGr = uiState.selectedSiblingGr,
                            homework = homework,
                            receipts = receipts,
                            notices = notices,
                            statusMessage = uiState.statusBannerMessage,
                            onClearStatus = vm::clearStatus,
                            onSelectSibling = vm::selectSibling,
                            onPayViaRazorpay = vm::payFeeFromParent,
                            onOpenReportCard = { navigateTo(AppRoutes.DOC_CCE_REPORT_CARD) },
                            onNavigate = navigateTo
                        )
                    }

                    composable(AppRoutes.TEACHER_MOBILE) {
                        TeacherMobileRollCallScreen(
                            students = students,
                            statusMessage = uiState.statusBannerMessage,
                            onClearStatus = vm::clearStatus,
                            onToggleAttendance = vm::toggleAttendance,
                            onSubmitRollCall = vm::submitRollCall,
                            onNavigate = navigateTo
                        )
                    }

                    composable(AppRoutes.ERP_ADMIN) {
                        ErpSidebarShell(
                            currentRoute = AppRoutes.ERP_ADMIN,
                            selectedAcademicYear = uiState.selectedAcademicYear,
                            staffRole = uiState.currentStaffRole,
                            statusMessage = uiState.statusBannerMessage,
                            onClearStatus = vm::clearStatus,
                            onAcademicYearChange = vm::selectAcademicYear,
                            onNavigate = navigateTo
                        ) {
                            AdminClerkPortalScreen(
                                students = filteredStudents,
                                inquiries = inquiries,
                                searchQuery = uiState.adminSearchQuery,
                                onSearchChange = vm::updateAdminSearch,
                                onAdmitStudent = vm::admitStudent,
                                onPublishNotice = vm::publishNotice,
                                onShowMessage = vm::showStatus
                            )
                        }
                    }

                    composable(AppRoutes.ERP_ACCOUNTANT) {
                        ErpSidebarShell(
                            currentRoute = AppRoutes.ERP_ACCOUNTANT,
                            selectedAcademicYear = uiState.selectedAcademicYear,
                            staffRole = uiState.currentStaffRole,
                            statusMessage = uiState.statusBannerMessage,
                            onClearStatus = vm::clearStatus,
                            onAcademicYearChange = vm::selectAcademicYear,
                            onNavigate = navigateTo
                        ) {
                            AccountantFeePortalScreen(
                                students = students,
                                selectedStudentGr = uiState.selectedFeeStudentGr,
                                receipts = receipts,
                                onSelectStudent = vm::selectFeeStudent,
                                onCollectFee = vm::collectFee,
                                onShowMessage = vm::showStatus
                            )
                        }
                    }

                    composable(AppRoutes.ERP_TEACHER_CCE) {
                        ErpSidebarShell(
                            currentRoute = AppRoutes.ERP_TEACHER_CCE,
                            selectedAcademicYear = uiState.selectedAcademicYear,
                            staffRole = uiState.currentStaffRole,
                            statusMessage = uiState.statusBannerMessage,
                            onClearStatus = vm::clearStatus,
                            onAcademicYearChange = vm::selectAcademicYear,
                            onNavigate = navigateTo
                        ) {
                            TeacherCcePortalScreen(
                                cceMarks = cceMarks,
                                selectedClass = uiState.selectedCceClass,
                                selectedSubject = uiState.selectedCceSubject,
                                selectedTerm = uiState.selectedCceTerm,
                                onFilterChange = vm::updateCceFilters,
                                onSaveMarks = vm::saveCceMarks,
                                onExportCceSheet = { navigateTo(AppRoutes.DOC_CCE_REPORT_CARD) },
                                onPostHomework = vm::postHomework
                            )
                        }
                    }

                    composable(AppRoutes.ERP_NOTICES) {
                        ErpSidebarShell(
                            currentRoute = AppRoutes.ERP_NOTICES,
                            selectedAcademicYear = uiState.selectedAcademicYear,
                            staffRole = uiState.currentStaffRole,
                            statusMessage = uiState.statusBannerMessage,
                            onClearStatus = vm::clearStatus,
                            onAcademicYearChange = vm::selectAcademicYear,
                            onNavigate = navigateTo
                        ) {
                            NoticePublisherScreen(
                                notices = notices,
                                onPublishNotice = vm::publishNotice
                            )
                        }
                    }

                    composable(AppRoutes.ERP_PRINCIPAL) {
                        ErpSidebarShell(
                            currentRoute = AppRoutes.ERP_PRINCIPAL,
                            selectedAcademicYear = uiState.selectedAcademicYear,
                            staffRole = uiState.currentStaffRole,
                            statusMessage = uiState.statusBannerMessage,
                            onClearStatus = vm::clearStatus,
                            onAcademicYearChange = vm::selectAcademicYear,
                            onNavigate = navigateTo
                        ) {
                            PrincipalOverviewScreen(
                                students = students,
                                receipts = receipts,
                                auditLogs = auditLogs,
                                leavingCertificates = leavingCerts,
                                onApproveAndOpenLc = { lc ->
                                    vm.approveLeavingCertificate(lc)
                                    navigateTo(AppRoutes.DOC_LEAVING_CERTIFICATE)
                                },
                                onShowMessage = vm::showStatus
                            )
                        }
                    }

                    composable(AppRoutes.DOC_CCE_REPORT_CARD) {
                        val activeStudent = students.find { it.grNumber == uiState.selectedSiblingGr }
                            ?: students.firstOrNull()
                        TermICceReportCardScreen(
                            student = activeStudent,
                            marks = cceMarks,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.DOC_LEAVING_CERTIFICATE) {
                        SchoolLeavingCertificateScreen(
                            lc = leavingCerts.firstOrNull(),
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
