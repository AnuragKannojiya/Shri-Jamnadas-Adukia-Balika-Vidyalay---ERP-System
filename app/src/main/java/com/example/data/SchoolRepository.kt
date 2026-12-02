package com.example.data

import kotlinx.coroutines.flow.Flow

class SchoolRepository(private val dao: SchoolDao) {

    val students: Flow<List<StudentEntity>> = dao.observeStudents()
    val homework: Flow<List<HomeworkEntity>> = dao.observeHomework()
    val cceMarks: Flow<List<CceMarkEntity>> = dao.observeCceMarks()
    val feeReceipts: Flow<List<FeeReceiptEntity>> = dao.observeFeeReceipts()
    val notices: Flow<List<NoticeEntity>> = dao.observeNotices()
    val admissionInquiries: Flow<List<AdmissionInquiryEntity>> = dao.observeAdmissionInquiries()
    val auditLogs: Flow<List<AuditLogEntity>> = dao.observeAuditLogs()
    val leavingCertificates: Flow<List<LeavingCertificateEntity>> = dao.observeLeavingCertificates()

    suspend fun ensureSeeded() {
        if (dao.countStudents() > 0) return

        val initialStudents = listOf(
            StudentEntity(
                grNumber = "GR-2026-0412",
                saralId = "2026271904512345678",
                fullName = "Aarohi Rajesh Patil",
                motherName = "Snehal Rajesh Patil",
                standard = "Std VIII-A",
                rollNumber = 14,
                statusBadge = "Verified",
                parentMobile = "9820144512",
                isPresentToday = true,
                attendanceDaysPresent = 102,
                attendanceDaysTotal = 106,
                markedTime = "07:48 AM",
                term2FeeDue = 6450,
                concessionNote = "10% Sibling Concession"
            ),
            StudentEntity(
                grNumber = "GR-2026-0413",
                saralId = "2026271904512345901",
                fullName = "Kavya Rajesh Patil",
                motherName = "Snehal Rajesh Patil",
                standard = "Std V-B",
                rollNumber = 8,
                statusBadge = "Sibling Link",
                parentMobile = "9820144512",
                isPresentToday = true,
                attendanceDaysPresent = 99,
                attendanceDaysTotal = 106,
                markedTime = "07:50 AM",
                term2FeeDue = 5950,
                concessionNote = "10% Sibling Concession"
            ),
            StudentEntity(
                grNumber = "GR-2026-0418",
                saralId = "2026271904512345990",
                fullName = "Diya Prakash Jadhav",
                motherName = "Manisha Prakash Jadhav",
                standard = "Std VIII-A",
                rollNumber = 15,
                statusBadge = "Verified",
                parentMobile = "9820199012",
                isPresentToday = true,
                attendanceDaysPresent = 104,
                attendanceDaysTotal = 106,
                markedTime = "07:48 AM",
                term2FeeDue = 7450,
                concessionNote = "Standard Tuition"
            ),
            StudentEntity(
                grNumber = "GR-2026-0419",
                saralId = "2026271904512346011",
                fullName = "Neha Mahesh More",
                motherName = "Kavita Mahesh More",
                standard = "Std VIII-A",
                rollNumber = 16,
                statusBadge = "Verified",
                parentMobile = "9820188741",
                isPresentToday = false,
                attendanceDaysPresent = 94,
                attendanceDaysTotal = 106,
                markedTime = "07:48 AM",
                term2FeeDue = 7450,
                concessionNote = "Standard Tuition"
            ),
            StudentEntity(
                grNumber = "GR-2026-0421",
                saralId = "2026271904512346044",
                fullName = "Tanvi Santosh Shinde",
                motherName = "Priyanka Santosh Shinde",
                standard = "Std VIII-A",
                rollNumber = 17,
                statusBadge = "Verified",
                parentMobile = "9820177623",
                isPresentToday = true,
                attendanceDaysPresent = 101,
                attendanceDaysTotal = 106,
                markedTime = "07:48 AM",
                term2FeeDue = 7450,
                concessionNote = "Standard Tuition"
            ),
            StudentEntity(
                grNumber = "GR-2026-0422",
                saralId = "2026271904512346088",
                fullName = "Rutuja Anil Kamble",
                motherName = "Varsha Anil Kamble",
                standard = "Std VIII-A",
                rollNumber = 18,
                statusBadge = "Verified",
                parentMobile = "9820166510",
                isPresentToday = false,
                attendanceDaysPresent = 91,
                attendanceDaysTotal = 106,
                markedTime = "07:48 AM",
                term2FeeDue = 7450,
                concessionNote = "Standard Tuition"
            ),
            StudentEntity(
                grNumber = "GR-2026-0414",
                saralId = "Pending Entry",
                fullName = "Meera Sandeep Kulkarni",
                motherName = "Anjali Sandeep Kulkarni",
                standard = "Std XI-Com",
                rollNumber = 22,
                statusBadge = "SARAL Due",
                parentMobile = "9820155432",
                isPresentToday = true,
                attendanceDaysPresent = 100,
                attendanceDaysTotal = 106,
                markedTime = "07:20 AM",
                term2FeeDue = 9200,
                concessionNote = "Junior College Commerce"
            ),
            StudentEntity(
                grNumber = "GR-2026-0415",
                saralId = "2026271904512346112",
                fullName = "Zoya Imran Shaikh",
                motherName = "Farhana Imran Shaikh",
                standard = "Std VI-A",
                rollNumber = 19,
                statusBadge = "RTE 25%",
                parentMobile = "9820133290",
                isPresentToday = true,
                attendanceDaysPresent = 103,
                attendanceDaysTotal = 106,
                markedTime = "12:50 PM",
                term2FeeDue = 0,
                concessionNote = "RTE 25% Exemption"
            )
        )
        dao.insertStudents(initialStudents)

        dao.insertHomeworks(
            listOf(
                HomeworkEntity(
                    standard = "Std VIII-A",
                    subject = "Marathi Kumarbharati",
                    instructions = "Complete Q.3 & Q.4 from Lesson 7 in your homework notebook.",
                    dueDateLabel = "Due Tomorrow",
                    postedDate = "02 Dec 2026",
                    attachmentName = "Lesson7_Notes.pdf"
                ),
                HomeworkEntity(
                    standard = "Std VIII-A",
                    subject = "Mathematics (Algebra)",
                    instructions = "Solve Practice Set 5.2 (Problems 1 to 6) on linear equations.",
                    dueDateLabel = "Due 04 Dec",
                    postedDate = "02 Dec 2026",
                    attachmentName = null
                ),
                HomeworkEntity(
                    standard = "Std V-B",
                    subject = "Environmental Studies",
                    instructions = "Draw and label the Maharashtra river map in your EVS journal.",
                    dueDateLabel = "Due 04 Dec",
                    postedDate = "02 Dec 2026",
                    attachmentName = "Map_Worksheet.pdf"
                )
            )
        )

        dao.insertCceMarks(
            listOf(
                // Std VIII-A Marathi Kumarbharati (Teacher Portal Grid)
                CceMarkEntity(
                    studentGrNumber = "GR-2026-0412",
                    studentName = "Aarohi Rajesh Patil",
                    rollNumber = 14,
                    standard = "Std VIII-A",
                    subject = "Marathi Kumarbharati",
                    term = "Term I",
                    formativeMarks = 19,
                    summativeMarks = 74
                ),
                CceMarkEntity(
                    studentGrNumber = "GR-2026-0418",
                    studentName = "Diya Prakash Jadhav",
                    rollNumber = 15,
                    standard = "Std VIII-A",
                    subject = "Marathi Kumarbharati",
                    term = "Term I",
                    formativeMarks = 17,
                    summativeMarks = 64
                ),
                CceMarkEntity(
                    studentGrNumber = "GR-2026-0419",
                    studentName = "Neha Mahesh More",
                    rollNumber = 16,
                    standard = "Std VIII-A",
                    subject = "Marathi Kumarbharati",
                    term = "Term I",
                    formativeMarks = 14,
                    summativeMarks = 53
                ),
                CceMarkEntity(
                    studentGrNumber = "GR-2026-0421",
                    studentName = "Tanvi Santosh Shinde",
                    rollNumber = 17,
                    standard = "Std VIII-A",
                    subject = "Marathi Kumarbharati",
                    term = "Term I",
                    formativeMarks = 18,
                    summativeMarks = 58
                ),
                // Aarohi Patil full Term I Report Card subjects
                CceMarkEntity(
                    studentGrNumber = "GR-2026-0412",
                    studentName = "Aarohi Rajesh Patil",
                    rollNumber = 14,
                    standard = "Std VIII-A",
                    subject = "English (First Language)",
                    term = "Term I",
                    formativeMarks = 18,
                    summativeMarks = 71
                ),
                CceMarkEntity(
                    studentGrNumber = "GR-2026-0412",
                    studentName = "Aarohi Rajesh Patil",
                    rollNumber = 14,
                    standard = "Std VIII-A",
                    subject = "Hindi (Composite)",
                    term = "Term I",
                    formativeMarks = 18,
                    summativeMarks = 69
                ),
                CceMarkEntity(
                    studentGrNumber = "GR-2026-0412",
                    studentName = "Aarohi Rajesh Patil",
                    rollNumber = 14,
                    standard = "Std VIII-A",
                    subject = "Mathematics",
                    term = "Term I",
                    formativeMarks = 20,
                    summativeMarks = 76
                ),
                CceMarkEntity(
                    studentGrNumber = "GR-2026-0412",
                    studentName = "Aarohi Rajesh Patil",
                    rollNumber = 14,
                    standard = "Std VIII-A",
                    subject = "General Science",
                    term = "Term I",
                    formativeMarks = 19,
                    summativeMarks = 73
                )
            )
        )

        dao.insertFeeReceipt(
            FeeReceiptEntity(
                receiptNumber = "JA-2026-1084",
                studentGrNumber = "GR-2026-0412",
                studentName = "Aarohi Rajesh Patil",
                standardLabel = "Aarohi Rajesh Patil (VIII-A)",
                academicYear = "2026-2027 · Term II",
                tuitionAmount = 5800,
                labAmount = 1200,
                libraryAmount = 450,
                concessionAmount = 1000,
                netPaid = 6450,
                paymentMode = "Counter UPI (QR Verified)",
                auditId = "#9942",
                paidDate = "02 Dec 2026"
            )
        )

        dao.insertNotices(
            listOf(
                NoticeEntity(
                    category = "Admissions",
                    title = "FYJC & Std V–IX Admission Inquiry Schedule",
                    message = "Submit online inquiry forms before 20 Dec 2026. Document verification at Kandivali West office.",
                    publishedDate = "01 Dec 2026",
                    showOnPublicWebsite = true,
                    showOnParentApp = true,
                    showOnTeacherPortal = true
                ),
                NoticeEntity(
                    category = "Examinations",
                    title = "SSC Prelim-I Practical & Oral Timetable",
                    message = "Std X science practical batches begin 14 Dec 2026. Carry certified journals.",
                    publishedDate = "28 Nov 2026",
                    showOnPublicWebsite = true,
                    showOnParentApp = true,
                    showOnTeacherPortal = true
                ),
                NoticeEntity(
                    category = "PTA Circular",
                    title = "Term II Fee Window & Razorpay Portal",
                    message = "Parents may pay Term II fees via the mobile app or school counter before 15 Dec 2026.",
                    publishedDate = "22 Nov 2026",
                    showOnPublicWebsite = true,
                    showOnParentApp = true,
                    showOnTeacherPortal = false
                )
            )
        )

        val now = System.currentTimeMillis()
        dao.insertAuditLogs(
            listOf(
                AuditLogEntity(
                    auditCode = "#9942",
                    actor = "R. Kulkarni (Accountant)",
                    eventType = "Fee Discount",
                    badgeVariant = "warning",
                    transitionText = "₹7,450 → ₹6,450 (Sibling)",
                    timestampMillis = now - 10000
                ),
                AuditLogEntity(
                    auditCode = "#9941",
                    actor = "P. Sawant (Teacher)",
                    eventType = "CCE Marks",
                    badgeVariant = "success",
                    transitionText = "Summative: 71 → 74 (A1)",
                    timestampMillis = now - 20000
                ),
                AuditLogEntity(
                    auditCode = "#9939",
                    actor = "R. Kulkarni (Accountant)",
                    eventType = "Receipt Void",
                    badgeVariant = "error",
                    transitionText = "JA-2026-1079: Paid → Voided",
                    timestampMillis = now - 30000
                )
            )
        )

        dao.insertLeavingCertificates(
            listOf(
                LeavingCertificateEntity(
                    lcNumber = "LC-2026-0029",
                    grNumber = "GR-2025-0198",
                    saralId = "2025261904500112233",
                    udiseCode = "27230401208",
                    pupilName = "Deshmukh Sneha Prakash",
                    motherName = "Sunita Prakash Deshmukh",
                    nationalityAndBirthPlace = "Indian · Mumbai, Maharashtra",
                    dobFiguresAndWords = "14/08/2010 (Fourteenth August Two Thousand Ten)",
                    admissionDateAndStandard = "12 Jun 2020 · Admitted in Std V",
                    progressAndConduct = "Good · Good",
                    standardAndLeavingDate = "Std X (SSC) · 30 May 2026",
                    reasonForLeaving = "Passed SSC Board Examination (Higher Studies)",
                    isApproved = false
                )
            )
        )
    }

    suspend fun toggleStudentAttendance(student: StudentEntity) {
        dao.updateStudentAttendance(student.id, !student.isPresentToday, "07:48 AM")
    }

    suspend fun logRollCallSubmission(classLabel: String, presentCount: Int, absentCount: Int) {
        val auditCode = "#${(9943..9999).random()}"
        dao.insertAuditLog(
            AuditLogEntity(
                auditCode = auditCode,
                actor = "P. Sawant (Teacher)",
                eventType = "Roll Call",
                badgeVariant = "success",
                transitionText = "$classLabel: $presentCount Present, $absentCount Absent (SMS/WA Queued)",
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveHomework(
        standard: String,
        subject: String,
        instructions: String,
        dueDate: String,
        attachmentName: String?
    ) {
        dao.insertHomework(
            HomeworkEntity(
                standard = standard,
                subject = subject,
                instructions = instructions,
                dueDateLabel = "Due $dueDate",
                postedDate = "02 Dec 2026",
                attachmentName = attachmentName
            )
        )
        dao.insertAuditLog(
            AuditLogEntity(
                auditCode = "#${(9943..9999).random()}",
                actor = "P. Sawant (Teacher)",
                eventType = "Homework",
                badgeVariant = "success",
                transitionText = "$standard · $subject posted to Parents",
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveCceMarks(updatedMarks: List<CceMarkEntity>) {
        updatedMarks.forEach { dao.updateCceMark(it) }
        dao.insertAuditLog(
            AuditLogEntity(
                auditCode = "#${(9943..9999).random()}",
                actor = "P. Sawant (Teacher)",
                eventType = "CCE Marks",
                badgeVariant = "success",
                transitionText = "${updatedMarks.size} student records saved & auto-graded",
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun collectFee(
        student: StudentEntity,
        paymentMode: String,
        tuition: Int,
        lab: Int,
        library: Int,
        concession: Int,
        netPayable: Int
    ): FeeReceiptEntity {
        val auditCode = "#${(9943..9999).random()}"
        val receiptNo = "JA-2026-${(1085..1999).random()}"
        val receipt = FeeReceiptEntity(
            receiptNumber = receiptNo,
            studentGrNumber = student.grNumber,
            studentName = student.fullName,
            standardLabel = "${student.fullName} (${student.standard.removePrefix("Std ")})",
            academicYear = "2026-2027 · Term II",
            tuitionAmount = tuition,
            labAmount = lab,
            libraryAmount = library,
            concessionAmount = concession,
            netPaid = netPayable,
            paymentMode = paymentMode,
            auditId = auditCode,
            paidDate = "02 Dec 2026"
        )
        dao.insertFeeReceipt(receipt)
        dao.markStudentFeePaid(student.grNumber)
        dao.insertAuditLog(
            AuditLogEntity(
                auditCode = auditCode,
                actor = "R. Kulkarni (Accountant)",
                eventType = "Fee Payment",
                badgeVariant = "success",
                transitionText = "$receiptNo: ₹$netPayable ($paymentMode)",
                timestampMillis = System.currentTimeMillis()
            )
        )
        return receipt
    }

    suspend fun admitStudent(
        fullName: String,
        motherName: String,
        standard: String,
        saralId: String,
        parentMobile: String,
        statusBadge: String
    ) {
        val nextNum = (425..999).random()
        val grNumber = "GR-2026-0$nextNum"
        dao.insertStudent(
            StudentEntity(
                grNumber = grNumber,
                saralId = saralId.ifBlank { "Pending Entry" },
                fullName = fullName,
                motherName = motherName.ifBlank { "Parent / Guardian" },
                standard = standard,
                rollNumber = (20..45).random(),
                statusBadge = if (saralId.isBlank()) "SARAL Due" else statusBadge,
                parentMobile = parentMobile,
                isPresentToday = true,
                attendanceDaysPresent = 1,
                attendanceDaysTotal = 1,
                markedTime = "08:00 AM",
                term2FeeDue = if (statusBadge == "RTE 25%") 0 else 7450,
                concessionNote = if (statusBadge == "RTE 25%") "RTE 25% Exemption" else "Standard Tuition"
            )
        )
        dao.insertAuditLog(
            AuditLogEntity(
                auditCode = "#${(9943..9999).random()}",
                actor = "S. Deshmukh (Head Clerk)",
                eventType = "Admission",
                badgeVariant = "success",
                transitionText = "$grNumber · $fullName ($standard)",
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun publishNotice(
        title: String,
        message: String,
        category: String,
        showWebsite: Boolean,
        showParent: Boolean,
        showTeacher: Boolean
    ) {
        dao.insertNotice(
            NoticeEntity(
                category = category,
                title = title,
                message = message,
                publishedDate = "02 Dec 2026",
                showOnPublicWebsite = showWebsite,
                showOnParentApp = showParent,
                showOnTeacherPortal = showTeacher
            )
        )
        dao.insertAuditLog(
            AuditLogEntity(
                auditCode = "#${(9943..9999).random()}",
                actor = "S. Deshmukh (Head Clerk)",
                eventType = "Circular",
                badgeVariant = "warning",
                transitionText = "Published: $title",
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun submitAdmissionInquiry(
        studentName: String,
        parentMobile: String,
        seekingStandard: String,
        medium: String
    ): String {
        val code = "#INQ-2026-${(100..999).random()}"
        dao.insertAdmissionInquiry(
            AdmissionInquiryEntity(
                inquiryCode = code,
                studentName = studentName,
                parentMobile = parentMobile,
                seekingStandard = seekingStandard,
                medium = medium,
                createdAt = "02 Dec 2026"
            )
        )
        return code
    }

    suspend fun approveLeavingCertificate(lc: LeavingCertificateEntity) {
        dao.updateLcApproval(lc.id, true)
        dao.insertAuditLog(
            AuditLogEntity(
                auditCode = "#${(9943..9999).random()}",
                actor = "Dr. V. Joshi (Principal)",
                eventType = "LC Approval",
                badgeVariant = "success",
                transitionText = "${lc.lcNumber} (${lc.grNumber}): Pending → Approved",
                timestampMillis = System.currentTimeMillis()
            )
        )
    }
}
