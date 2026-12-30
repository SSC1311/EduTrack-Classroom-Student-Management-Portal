package com.marvellous.MarvellousFullStackPortal.service;

import com.marvellous.MarvellousFullStackPortal.Entity.Student;
import com.marvellous.MarvellousFullStackPortal.Repository.BatchEntryRepository;
import com.marvellous.MarvellousFullStackPortal.Repository.StudentRepository;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StudentServiceTest {
    private final StudentRepository students = mock(StudentRepository.class);
    private final BatchEntryRepository batches = mock(BatchEntryRepository.class);
    private final StudentService service = new StudentService(students, batches);
    private static final String BATCH_ID = "507f1f77bcf86cd799439011";
    private static final String STUDENT_ID = "507f1f77bcf86cd799439012";

    private Student sample() {
        Student s = new Student();
        s.setName("Amit");
        s.setContact("9876543210");
        s.setEmail("amit@example.com");
        s.setEnrollmentDate(LocalDate.of(2026, 12, 30));
        s.setBatchId(BATCH_ID);
        return s;
    }

    @Test void createRequiresAnExistingBatch() {
        Student s = sample();
        when(batches.existsById(BATCH_ID)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.create(s));
        verify(students, never()).save(any());
    }

    @Test void createSavesStudentWhenBatchExists() {
        Student s = sample();
        when(batches.existsById(BATCH_ID)).thenReturn(true);
        when(students.save(s)).thenReturn(s);
        assertSame(s, service.create(s));
        verify(students).save(s);
    }

    @Test void createRejectsMalformedBatchIdWithoutQueryingRepository() {
        Student s = sample();
        s.setBatchId("not-an-object-id");
        assertThrows(ResourceNotFoundException.class, () -> service.create(s));
        verify(batches, never()).existsById(anyString());
        verify(students, never()).save(any());
    }

    @Test void findAllReturnsStudents() {
        when(students.findAll()).thenReturn(List.of(sample()));
        assertEquals(1, service.findAll().size());
    }

    @Test void findByBatchRequiresExistingBatch() {
        when(batches.existsById(BATCH_ID)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.findByBatch(BATCH_ID));
    }

    @Test void findByBatchReturnsMatchingStudents() {
        when(batches.existsById(BATCH_ID)).thenReturn(true);
        when(students.findByBatchId(BATCH_ID)).thenReturn(List.of(sample()));
        assertEquals(1, service.findByBatch(BATCH_ID).size());
    }

    @Test void findByIdThrowsWhenMissing() {
        when(students.findById(STUDENT_ID)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(STUDENT_ID));
    }

    @Test void updateChangesStudentFieldsAndBatch() {
        Student old = sample();
        old.setId(STUDENT_ID);
        Student input = sample();
        input.setName("Amit Updated");
        when(students.findById(STUDENT_ID)).thenReturn(Optional.of(old));
        when(batches.existsById(BATCH_ID)).thenReturn(true);
        when(students.save(old)).thenReturn(old);
        Student result = service.update(STUDENT_ID, input);
        assertEquals("Amit Updated", result.getName());
        verify(students).save(old);
    }

    @Test void updateRejectsStudentWhenTargetBatchDoesNotExist() {
        Student old = sample();
        old.setId(STUDENT_ID);
        Student input = sample();
        input.setBatchId("507f1f77bcf86cd799439099");
        when(students.findById(STUDENT_ID)).thenReturn(Optional.of(old));
        when(batches.existsById(input.getBatchId())).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.update(STUDENT_ID, input));
        verify(students, never()).save(any());
    }

    @Test void deleteMissingStudentThrowsNotFound() {
        when(students.existsById(STUDENT_ID)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.delete(STUDENT_ID));
    }

    @Test void deleteExistingStudent() {
        when(students.existsById(STUDENT_ID)).thenReturn(true);
        service.delete(STUDENT_ID);
        verify(students).deleteById(STUDENT_ID);
    }
}
