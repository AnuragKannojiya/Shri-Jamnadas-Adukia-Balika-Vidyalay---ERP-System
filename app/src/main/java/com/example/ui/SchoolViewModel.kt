package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdmissionInquiryEntity
import com.example.data.AuditLogEntity
import com.example.data.CceMarkEntity
import com.example.data.FeeReceiptEntity
import com.example.data.HomeworkEntity
import com.example.data.LeavingCertificateEntity
import com.example.data.NoticeEntity
import com.example.data.SchoolDatabase
import com.example.data.SchoolRepository
import com.example.data.StudentEntity
import com.example.ui.navigation.StaffRole
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SchoolUiState(
    val isLoading: Boolean = true,
    val selectedAcademicYear: String = "2026-2027 (Active)",
    val currentStaffRole: StaffRole = StaffRole.HEAD_CLERK,
    val selectedSiblingGr: String = "GR-2026-0412",
    val parentMobileInput: String = "9820144512",
    val otpDigits: List<String> = listOf("4", "8", "2", "9", "1", "6"),
    val otpSecondsRemaining: Int = 42,
    val adminSearchQuery: String = "",
    val selectedFeeStudentGr: String = "GR-2026-0412",
    val selectedCceClass: String = "Std VIII — Division A (40 Students)",
    val selectedCceSubject: String = "Marathi Kumarbharati",
    val selectedCceTerm: String = "Term I — First Semester (100 Marks)",
    val statusBannerMessage: String? = null
)

class SchoolViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SchoolRepository

    init {
        val db = SchoolDatabase.getInstance(application)
        repository = SchoolRepository(db.schoolDao())
        viewModelScope.launch {
            repository.ensureSeeded()
            _uiState.value = _uiState.value.copy(isLoading = false)
        }
        startOtpCountdown()
    }

    private val _uiState = MutableStateFlow(SchoolUiState())
    val uiState: StateFlow<SchoolUiState> = _uiState.asStateFlow()

    val students: StateFlow<List<StudentEntity>> = repository.students
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val homework: StateFlow<List<HomeworkEntity>> = repository.homework
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cceMarks: StateFlow<List<CceMarkEntity>> = repository.cceMarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val feeReceipts: StateFlow<List<FeeReceiptEntity>> = repository.feeReceipts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notices: StateFlow<List<NoticeEntity>> = repository.notices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val admissionInquiries: StateFlow<List<AdmissionInquiryEntity>> = repository.admissionInquiries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLogEntity>> = repository.auditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val leavingCertificates: StateFlow<List<LeavingCertificateEntity>> = repository.leavingCertificates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredStudents: StateFlow<List<StudentEntity>> = combine(students, _uiState) { list, state ->
        val q = state.adminSearchQuery.trim()
        if (q.isEmpty()) list
        else list.filter {
            it.grNumber.contains(q, ignoreCase = true) ||
                it.saralId.contains(q, ignoreCase = true) ||
                it.fullName.contains(q, ignoreCase = true) ||
                it.standard.contains(q, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun startOtpCountdown() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val curr = _uiState.value.otpSecondsRemaining
                if (curr > 0) {
                    _uiState.value = _uiState.value.copy(otpSecondsRemaining = curr - 1)
                }
            }
        }
    }

    fun resetOtpTimer() {
        _uiState.value = _uiState.value.copy(otpSecondsRemaining = 42)
    }

    fun updateParentMobile(mobile: String) {
        _uiState.value = _uiState.value.copy(parentMobileInput = mobile.take(10))
    }

    fun updateOtpDigit(index: Int, value: String) {
        if (index !in 0..5) return
        val digit = value.filter { it.isDigit() }.takeLast(1)
        val updated = _uiState.value.otpDigits.toMutableList()
        updated[index] = digit
        _uiState.value = _uiState.value.copy(otpDigits = updated)
    }

    fun selectStaffRole(role: StaffRole) {
        _uiState.value = _uiState.value.copy(currentStaffRole = role)
    }

    fun selectAcademicYear(year: String) {
        _uiState.value = _uiState.value.copy(selectedAcademicYear = year)
    }

    fun selectSibling(grNumber: String) {
        _uiState.value = _uiState.value.copy(selectedSiblingGr = grNumber)
    }

    fun updateAdminSearch(query: String) {
        _uiState.value = _uiState.value.copy(adminSearchQuery = query)
    }

    fun selectFeeStudent(grNumber: String) {
        _uiState.value = _uiState.value.copy(selectedFeeStudentGr = grNumber)
    }

    fun updateCceFilters(classDiv: String? = null, subject: String? = null, term: String? = null) {
        _uiState.value = _uiState.value.copy(
            selectedCceClass = classDiv ?: _uiState.value.selectedCceClass,
            selectedCceSubject = subject ?: _uiState.value.selectedCceSubject,
            selectedCceTerm = term ?: _uiState.value.selectedCceTerm
        )
    }

    fun showStatus(message: String) {
        _uiState.value = _uiState.value.copy(statusBannerMessage = message)
    }

    fun clearStatus() {
        _uiState.value = _uiState.value.copy(statusBannerMessage = null)
    }

    fun toggleAttendance(student: StudentEntity) {
        viewModelScope.launch {
            repository.toggleStudentAttendance(student)
        }
    }

    fun submitRollCall(classLabel: String, presentCount: Int, absentCount: Int) {
        viewModelScope.launch {
            repository.logRollCallSubmission(classLabel, presentCount, absentCount)
            showStatus("Roll Call submitted ($presentCount present). $absentCount WhatsApp alerts queued.")
        }
    }

    fun postHomework(
        standard: String,
        subject: String,
        instructions: String,
        dueDate: String,
        attachmentName: String?
    ) {
        if (instructions.isBlank()) return
        viewModelScope.launch {
            repository.saveHomework(standard, subject, instructions.trim(), dueDate, attachmentName)
            showStatus("Homework posted for $standard ($subject) to Parent App.")
        }
    }

    fun saveCceMarks(marks: List<CceMarkEntity>) {
        viewModelScope.launch {
            repository.saveCceMarks(marks)
            showStatus("Saved & audit-logged ${marks.size} CCE mark entries.")
        }
    }

    fun collectFee(student: StudentEntity, paymentMode: String) {
        viewModelScope.launch {
            val net = if (student.term2FeeDue > 0) student.term2FeeDue else 6450
            val concession = if (student.concessionNote.contains("10%")) 1000 else 0
            val receipt = repository.collectFee(
                student = student,
                paymentMode = paymentMode,
                tuition = 5800,
                lab = 1200,
                library = 450,
                concession = concession,
                netPayable = net
            )
            showStatus("Receipt ${receipt.receiptNumber} issued for ₹$net (${receipt.auditId}).")
        }
    }

    fun payFeeFromParent(student: StudentEntity) {
        viewModelScope.launch {
            val net = student.term2FeeDue.coerceAtLeast(0)
            if (net == 0) {
                showStatus("No Term II dues pending for ${student.fullName}.")
                return@launch
            }
            val receipt = repository.collectFee(
                student = student,
                paymentMode = "Razorpay UPI",
                tuition = 5800,
                lab = 1200,
                library = 450,
                concession = if (student.concessionNote.contains("10%")) 1000 else 0,
                netPayable = net
            )
            showStatus("Razorpay payment successful! Receipt ${receipt.receiptNumber} generated.")
        }
    }

    fun admitStudent(
        fullName: String,
        motherName: String,
        standard: String,
        saralId: String,
        parentMobile: String,
        statusBadge: String
    ) {
        if (fullName.isBlank()) return
        viewModelScope.launch {
            repository.admitStudent(fullName.trim(), motherName.trim(), standard, saralId.trim(), parentMobile.trim(), statusBadge)
            showStatus("Student $fullName admitted to General Register.")
        }
    }

    fun publishNotice(
        title: String,
        message: String,
        category: String,
        showWebsite: Boolean,
        showParent: Boolean,
        showTeacher: Boolean
    ) {
        if (title.isBlank() || message.isBlank()) return
        viewModelScope.launch {
            repository.publishNotice(title.trim(), message.trim(), category, showWebsite, showParent, showTeacher)
            showStatus("Circular \"$title\" published to selected portals.")
        }
    }

    fun submitAdmissionInquiry(
        studentName: String,
        parentMobile: String,
        seekingStandard: String,
        medium: String,
        onRecorded: (String) -> Unit
    ) {
        if (studentName.isBlank() || parentMobile.isBlank()) return
        viewModelScope.launch {
            val code = repository.submitAdmissionInquiry(
                studentName.trim(),
                parentMobile.trim(),
                seekingStandard,
                medium
            )
            onRecorded(code)
            showStatus("Inquiry recorded ($code). Admissions desk updated.")
        }
    }

    fun approveLeavingCertificate(lc: LeavingCertificateEntity) {
        viewModelScope.launch {
            repository.approveLeavingCertificate(lc)
            showStatus("Leaving Certificate ${lc.lcNumber} approved & signed by Principal.")
        }
    }
}
