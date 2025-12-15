package com.example.project.data

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
// لاحظ التغيير في الـ imports دول، بناخدهم من org.mockito.kotlin
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.check

class CourseRepositoryTest {

    @Mock
    lateinit var mockCourseDao: CourseDao

    lateinit var repository: CourseRepository

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        repository = CourseRepository(mockCourseDao)
    }

    @Test
    fun `add empty course name returns false`() = runBlocking {
        // Act
        val result = repository.addNewCourse("")

        // Assert
        assertFalse(result)

        // التغيير هنا: شيلنا Mockito. وبقينا نستخدم never() و any() بتوع الكوتلن مباشرة
        verify(mockCourseDao, never()).insert(any())
    }

    @Test
    fun `add valid course name returns true`() = runBlocking {
        // Arrange
        val courseName = "Mobile Computing"

        // Act
        val result = repository.addNewCourse(courseName)

        // Assert
        assertTrue(result)

        // التغيير هنا: استخدام verify و check من مكتبة الكوتلن
        verify(mockCourseDao).insert(check {
            assert(it.name == courseName)
        })
    }
}
class StudentRepositoryTest {

    @Mock
    lateinit var mockStudentDao: StudentDao

    lateinit var repository: StudentRepository

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        repository = StudentRepository(mockStudentDao)
    }

    // الحالة 1: اسم الطالب فاضي -> false
    @Test
    fun `add empty student name returns false`() = runBlocking {
        // Act
        val result = repository.addNewStudent("")

        // Assert
        assertFalse(result)
        verify(mockStudentDao, never()).insert(any())
    }

    // الحالة 2: اسم الطالب سليم -> true
    @Test
    fun `add valid student name returns true`() = runBlocking {
        // Arrange
        val studentName = "Sika"

        // Act
        val result = repository.addNewStudent(studentName)

        // Assert
        assertTrue(result)

        // Verify: نتأكد إن الاسم اللي وصل للـ Insert هو "Sika"
        verify(mockStudentDao).insert(check {
            assert(it.name == studentName)
        })
    }
}