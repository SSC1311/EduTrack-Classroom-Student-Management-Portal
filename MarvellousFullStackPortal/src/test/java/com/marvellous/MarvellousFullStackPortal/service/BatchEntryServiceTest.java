package com.marvellous.MarvellousFullStackPortal.service;

import com.marvellous.MarvellousFullStackPortal.Entity.BatchEntry;
import com.marvellous.MarvellousFullStackPortal.Repository.BatchEntryRepository;
import com.marvellous.MarvellousFullStackPortal.Repository.StudentRepository;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BatchEntryServiceTest {
    private final BatchEntryRepository batches = mock(BatchEntryRepository.class);
    private final StudentRepository students = mock(StudentRepository.class);
    private final BatchEntryService service = new BatchEntryService(batches, students);
    private static final String ID = "507f1f77bcf86cd799439011";

    @Test void createPersistsBatchAndReturnsSavedDocument() {
        BatchEntry input = new BatchEntry();
        input.setName("Java Full Stack");
        when(batches.save(input)).thenReturn(input);
        assertSame(input, service.save(input));
        verify(batches).save(input);
    }

    @Test void findAllDelegatesToRepository() {
        when(batches.findAll()).thenReturn(java.util.List.of(new BatchEntry()));
        assertEquals(1, service.findAll().size());
    }

    @Test void findByIdReturnsRepositoryResult() {
        BatchEntry batch = new BatchEntry();
        when(batches.findById(ID)).thenReturn(Optional.of(batch));
        assertSame(batch, service.findById(ID).orElseThrow());
    }

    @Test void updateChangesAllBatchFields() {
        BatchEntry old = new BatchEntry();
        old.setId(ID);
        when(batches.findById(ID)).thenReturn(Optional.of(old));
        when(batches.save(old)).thenReturn(old);
        BatchEntry input = new BatchEntry();
        input.setName("Java Full Stack");
        input.setFees(5000);
        input.setSchedule("Weekdays");
        input.setDuration("3 months");
        input.setTrainer("Piyush");
        BatchEntry result = service.update(ID, input);
        assertEquals("Java Full Stack", result.getName());
        assertEquals(5000, result.getFees());
        assertEquals("Weekdays", result.getSchedule());
        assertEquals("3 months", result.getDuration());
        assertEquals("Piyush", result.getTrainer());
        verify(batches).save(old);
    }

    @Test void updateMissingBatchThrowsNotFound() {
        when(batches.findById(ID)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.update(ID, new BatchEntry()));
        verify(batches, never()).save(any());
    }

    @Test void deleteRejectsBatchWithStudents() {
        when(batches.existsById(ID)).thenReturn(true);
        when(students.countByBatchId(ID)).thenReturn(2L);
        assertThrows(ConflictException.class, () -> service.delete(ID));
        verify(batches, never()).deleteById(ID);
    }

    @Test void deleteMissingBatchThrowsNotFound() {
        when(batches.existsById(ID)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.delete(ID));
    }

    @Test void deleteRemovesEmptyBatch() {
        when(batches.existsById(ID)).thenReturn(true);
        when(students.countByBatchId(ID)).thenReturn(0L);
        service.delete(ID);
        verify(batches).deleteById(ID);
    }
}
