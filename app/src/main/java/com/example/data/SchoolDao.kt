package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SchoolDao {
    // Students
    @Query("SELECT * FROM students ORDER BY rollNumber ASC")
    fun observeStudents(): Flow<List<StudentEntity>>

    @Query("SELECT COUNT(*) FROM students")
    suspend fun countStudents(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudents(students: List<StudentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity)

    @Update
    suspend fun updateStudent(student: StudentEntity)

    @Query("UPDATE students SET isPresentToday = :isPresent, markedTime = :markedTime WHERE id = :studentId")
    suspend fun updateStudentAttendance(studentId: Int, isPresent: Boolean, markedTime: String)

    @Query("UPDATE students SET term2FeeDue = 0 WHERE grNumber = :grNumber")
    suspend fun markStudentFeePaid(grNumber: String)

    // Homework
    @Query("SELECT * FROM homework ORDER BY id DESC")
    fun observeHomework(): Flow<List<HomeworkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHomework(homework: HomeworkEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHomeworks(items: List<HomeworkEntity>)

    // CCE Marks
    @Query("SELECT * FROM cce_marks ORDER BY rollNumber ASC")
    fun observeCceMarks(): Flow<List<CceMarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCceMarks(marks: List<CceMarkEntity>)

    @Update
    suspend fun updateCceMark(mark: CceMarkEntity)

    // Fee Receipts
    @Query("SELECT * FROM fee_receipts ORDER BY id DESC")
    fun observeFeeReceipts(): Flow<List<FeeReceiptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeReceipt(receipt: FeeReceiptEntity)

    // Notices
    @Query("SELECT * FROM notices ORDER BY id DESC")
    fun observeNotices(): Flow<List<NoticeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotice(notice: NoticeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotices(notices: List<NoticeEntity>)

    // Admission Inquiries
    @Query("SELECT * FROM admission_inquiries ORDER BY id DESC")
    fun observeAdmissionInquiries(): Flow<List<AdmissionInquiryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdmissionInquiry(inquiry: AdmissionInquiryEntity)

    // Audit Logs
    @Query("SELECT * FROM audit_logs ORDER BY timestampMillis DESC, id DESC")
    fun observeAuditLogs(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLogs(logs: List<AuditLogEntity>)

    // Leaving Certificates
    @Query("SELECT * FROM leaving_certificates ORDER BY id ASC")
    fun observeLeavingCertificates(): Flow<List<LeavingCertificateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeavingCertificates(lcs: List<LeavingCertificateEntity>)

    @Query("UPDATE leaving_certificates SET isApproved = :approved WHERE id = :id")
    suspend fun updateLcApproval(id: Int, approved: Boolean)
}
