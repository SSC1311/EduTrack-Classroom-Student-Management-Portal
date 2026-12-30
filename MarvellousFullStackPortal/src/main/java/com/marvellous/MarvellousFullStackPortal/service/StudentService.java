package com.marvellous.MarvellousFullStackPortal.service;
import com.marvellous.MarvellousFullStackPortal.Entity.Student;
import com.marvellous.MarvellousFullStackPortal.Repository.BatchEntryRepository;
import com.marvellous.MarvellousFullStackPortal.Repository.StudentRepository;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class StudentService {
    private final StudentRepository students; private final BatchEntryRepository batches;
    public StudentService(StudentRepository students,BatchEntryRepository batches){this.students=students;this.batches=batches;}
    public Student create(Student student){ensureBatchExists(student.getBatchId());return students.save(student);}
    public List<Student> findAll(){return students.findAll();}
    public List<Student> findByBatch(String batchId){ensureBatchExists(batchId);return students.findByBatchId(batchId);}
    public Student findById(String id){return students.findById(id).orElseThrow(()->new ResourceNotFoundException("Student not found: "+id));}
    public Student update(String id,Student input){Student old=findById(id);ensureBatchExists(input.getBatchId());old.setName(input.getName());old.setContact(input.getContact());old.setEmail(input.getEmail());old.setEnrollmentDate(input.getEnrollmentDate());old.setBatchId(input.getBatchId());return students.save(old);}
    public void delete(String id){if(!students.existsById(id))throw new ResourceNotFoundException("Student not found: "+id);students.deleteById(id);}
    private void ensureBatchExists(String id){if(id==null||!org.bson.types.ObjectId.isValid(id)||!batches.existsById(id))throw new ResourceNotFoundException("Assigned batch not found: "+id);}
}
