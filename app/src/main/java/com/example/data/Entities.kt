package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val grNumber: String,
    val saralId: String,
    val fullName: String,
    val motherName: String,
    val standard: String,
    val rollNumber: Int,
    val statusBadge: String,
    val parentMobile: String,
    val isPresentToday: Boolean,
    val attendanceDaysPresent: Int,
    val attendanceDaysTotal: Int,
    val markedTime: String,
    val term2FeeDue: Int,
    val concessionNote: String,
    val academicYear: String = "2026-2027"
) {
    val attendancePercentage: Double
        get() = if (attendanceDaysTotal > 0) (attendanceDaysPresent * 100.0) / attendanceDaysTotal else 0.0
}

@Entity(tableName = "homework")
data class HomeworkEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val standard: String,
    val subject: String,
    val instructions: String,
    val dueDateLabel: String,
    val postedDate: String,
    val attachmentName: String? = null
)

@Entity(tableName = "cce_marks")
data class CceMarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentGrNumber: String,
    val studentName: String,
    val rollNumber: Int,
    val standard: String,
    val subject: String,
    val term: String,
    val formativeMarks: Int,
    val summativeMarks: Int
) {
    val totalMarks: Int get() = formativeMarks + summativeMarks
    val grade: String
        get() = computeCceGrade(totalMarks)
}

fun computeCceGrade(total: Int): String = when {
    total >= 91 -> "A1"
    total >= 81 -> "A2"
    total >= 71 -> "B1"
    total >= 61 -> "B2"
    total >= 51 -> "C1"
    total >= 41 -> "C2"
    total >= 33 -> "D"
    total >= 21 -> "E1"
    else -> "E2"
}

@Entity(tableName = "fee_receipts")
data class FeeReceiptEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val receiptNumber: String,
    val studentGrNumber: String,
    val studentName: String,
    val standardLabel: String,
    val academicYear: String,
    val tuitionAmount: Int,
    val labAmount: Int,
    val libraryAmount: Int,
    val concessionAmount: Int,
    val netPaid: Int,
    val paymentMode: String,
    val auditId: String,
    val paidDate: String
)

@Entity(tableName = "notices")
data class NoticeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String,
    val title: String,
    val message: String,
    val publishedDate: String,
    val showOnPublicWebsite: Boolean,
    val showOnParentApp: Boolean,
    val showOnTeacherPortal: Boolean
)

@Entity(tableName = "admission_inquiries")
data class AdmissionInquiryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val inquiryCode: String,
    val studentName: String,
    val parentMobile: String,
    val seekingStandard: String,
    val medium: String,
    val createdAt: String
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val auditCode: String,
    val actor: String,
    val eventType: String,
    val badgeVariant: String,
    val transitionText: String,
    val timestampMillis: Long
)

@Entity(tableName = "leaving_certificates")
data class LeavingCertificateEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val lcNumber: String,
    val grNumber: String,
    val saralId: String,
    val udiseCode: String,
    val pupilName: String,
    val motherName: String,
    val nationalityAndBirthPlace: String,
    val dobFiguresAndWords: String,
    val admissionDateAndStandard: String,
    val progressAndConduct: String,
    val standardAndLeavingDate: String,
    val reasonForLeaving: String,
    val isApproved: Boolean
)
