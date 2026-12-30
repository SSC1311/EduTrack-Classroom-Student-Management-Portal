package com.marvellous.MarvellousFullStackPortal;

import com.marvellous.MarvellousFullStackPortal.Entity.BatchEntry;
import com.marvellous.MarvellousFullStackPortal.Entity.Student;
import com.marvellous.MarvellousFullStackPortal.Repository.BatchEntryRepository;
import com.marvellous.MarvellousFullStackPortal.Repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * End-to-end test against a real MongoDB server.
 * Run with EDUTRACK_INTEGRATION_TESTS=true and MONGODB_URI pointing to a
 * dedicated test database (never point this test at production or personal data).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnabledIfEnvironmentVariable(named = "EDUTRACK_INTEGRATION_TESTS", matches = "true")
class MongoDbIntegrationTest {
    @Autowired TestRestTemplate http;
    @Autowired BatchEntryRepository batches;
    @Autowired StudentRepository students;

    @BeforeEach
    void cleanTestDatabase() {
        // The integration profile must point to a dedicated edutrack_test database.
        students.deleteAll();
        batches.deleteAll();
    }

    @Test
    void batchAndStudentLifecycleWorksAgainstMongoDb() {
        BatchEntry batch = new BatchEntry();
        batch.setName("Integration Java Batch");
        batch.setFees(4500);
        batch.setSchedule("Weekdays 6 PM");
        batch.setDuration("12 weeks");
        batch.setTrainer("Integration Trainer");

        ResponseEntity<BatchEntry> createdBatch =
                http.postForEntity("/api/batches", batch, BatchEntry.class);
        assertEquals(HttpStatus.CREATED, createdBatch.getStatusCode());
        assertNotNull(createdBatch.getBody());
        String batchId = createdBatch.getBody().getId();
        assertNotNull(batchId);
        assertTrue(batches.existsById(batchId), "Batch must be persisted in MongoDB");

        ResponseEntity<BatchEntry[]> allBatches =
                http.getForEntity("/api/batches", BatchEntry[].class);
        assertEquals(HttpStatus.OK, allBatches.getStatusCode());
        assertNotNull(allBatches.getBody());
        assertTrue(allBatches.getBody().length >= 1);

        BatchEntry batchUpdate = new BatchEntry();
        batchUpdate.setName("Integration Java Batch Updated");
        batchUpdate.setFees(5000);
        batchUpdate.setSchedule("Monday to Saturday");
        batchUpdate.setDuration("16 weeks");
        batchUpdate.setTrainer("Updated Integration Trainer");
        ResponseEntity<BatchEntry> updatedBatch = http.exchange(
                "/api/batches/" + batchId, HttpMethod.PUT,
                new HttpEntity<>(batchUpdate), BatchEntry.class);
        assertEquals(HttpStatus.OK, updatedBatch.getStatusCode());
        assertNotNull(updatedBatch.getBody());
        assertEquals("Integration Java Batch Updated", updatedBatch.getBody().getName());
        assertEquals(5000, updatedBatch.getBody().getFees());

        ResponseEntity<BatchEntry> fetchedBatch =
                http.getForEntity("/api/batches/" + batchId, BatchEntry.class);
        assertEquals(HttpStatus.OK, fetchedBatch.getStatusCode());
        assertNotNull(fetchedBatch.getBody());
        assertEquals("Integration Java Batch Updated", fetchedBatch.getBody().getName());

        Student student = new Student();
        student.setName("Integration Student");
        student.setContact("9876543210");
        student.setEmail("integration@example.com");
        student.setEnrollmentDate(LocalDate.of(2026, 12, 30));
        student.setBatchId(batchId);

        ResponseEntity<Student> createdStudent =
                http.postForEntity("/api/students", student, Student.class);
        assertEquals(HttpStatus.CREATED, createdStudent.getStatusCode());
        assertNotNull(createdStudent.getBody());
        String studentId = createdStudent.getBody().getId();
        assertNotNull(studentId);
        assertTrue(students.existsById(studentId), "Student must be persisted in MongoDB");

        ResponseEntity<Student> fetchedStudent =
                http.getForEntity("/api/students/" + studentId, Student.class);
        assertEquals(HttpStatus.OK, fetchedStudent.getStatusCode());
        assertNotNull(fetchedStudent.getBody());
        assertEquals("Integration Student", fetchedStudent.getBody().getName());

        Student studentUpdate = new Student();
        studentUpdate.setName("Integration Student Updated");
        studentUpdate.setContact("9876543210");
        studentUpdate.setEmail("updated.integration@example.com");
        studentUpdate.setEnrollmentDate(LocalDate.of(2026, 12, 31));
        studentUpdate.setBatchId(batchId);
        ResponseEntity<Student> updatedStudent = http.exchange(
                "/api/students/" + studentId, HttpMethod.PUT,
                new HttpEntity<>(studentUpdate), Student.class);
        assertEquals(HttpStatus.OK, updatedStudent.getStatusCode());
        assertNotNull(updatedStudent.getBody());
        assertEquals("Integration Student Updated", updatedStudent.getBody().getName());
        assertEquals("updated.integration@example.com", updatedStudent.getBody().getEmail());

        ResponseEntity<Student[]> byBatch =
                http.getForEntity("/api/students/batch/" + batchId, Student[].class);
        assertEquals(HttpStatus.OK, byBatch.getStatusCode());
        assertNotNull(byBatch.getBody());
        assertEquals(1, byBatch.getBody().length);
        assertEquals(studentId, byBatch.getBody()[0].getId());

        ResponseEntity<Student[]> allStudents =
                http.getForEntity("/api/students", Student[].class);
        assertEquals(HttpStatus.OK, allStudents.getStatusCode());
        assertNotNull(allStudents.getBody());
        assertEquals(1, allStudents.getBody().length);

        // A batch with students must not be deleted.
        ResponseEntity<String> blockedDelete = http.exchange(
                "/api/batches/" + batchId, HttpMethod.DELETE, null, String.class);
        assertEquals(HttpStatus.CONFLICT, blockedDelete.getStatusCode());
        assertTrue(batches.existsById(batchId));

        ResponseEntity<Void> deletedStudent = http.exchange(
                "/api/students/" + studentId, HttpMethod.DELETE, null, Void.class);
        assertEquals(HttpStatus.NO_CONTENT, deletedStudent.getStatusCode());
        assertFalse(students.existsById(studentId));
        assertEquals(HttpStatus.NOT_FOUND,
                http.getForEntity("/api/students/" + studentId, String.class).getStatusCode());

        ResponseEntity<Void> deletedBatch = http.exchange(
                "/api/batches/" + batchId, HttpMethod.DELETE, null, Void.class);
        assertEquals(HttpStatus.NO_CONTENT, deletedBatch.getStatusCode());
        assertFalse(batches.existsById(batchId));
        assertEquals(HttpStatus.NOT_FOUND,
                http.getForEntity("/api/batches/" + batchId, String.class).getStatusCode());
    }

    @Test
    void invalidMongoIdsReturnBadRequest() {
        assertEquals(HttpStatus.BAD_REQUEST,
                http.getForEntity("/api/batches/not-an-object-id", String.class).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST,
                http.getForEntity("/api/students/not-an-object-id", String.class).getStatusCode());
    }
}
