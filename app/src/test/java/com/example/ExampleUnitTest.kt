package com.example

import com.example.data.CceMarkEntity
import com.example.data.StudentEntity
import com.example.data.computeCceGrade
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun cceGradeSlabs_areAccurate() {
        assertEquals("A1", computeCceGrade(93))
        assertEquals("A2", computeCceGrade(89))
        assertEquals("B1", computeCceGrade(76))
        assertEquals("B2", computeCceGrade(67))
        assertEquals("C1", computeCceGrade(55))
        assertEquals("C2", computeCceGrade(45))
        assertEquals("D", computeCceGrade(35))
        assertEquals("E1", computeCceGrade(25))
        assertEquals("E2", computeCceGrade(12))
    }

    @Test
    fun cceMarkEntity_computesTotalAndGrade() {
        val mark = CceMarkEntity(
            studentGrNumber = "GR-2026-0412",
            studentName = "Aarohi Rajesh Patil",
            rollNumber = 14,
            standard = "Std VIII-A",
            subject = "Marathi Kumarbharati",
            term = "Term I",
            formativeMarks = 19,
            summativeMarks = 74
        )
        assertEquals(93, mark.totalMarks)
        assertEquals("A1", mark.grade)
    }

    @Test
    fun studentEntity_computesAttendancePercentage() {
        val student = StudentEntity(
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
        )
        assertEquals(96.2, student.attendancePercentage, 0.1)
    }
}
