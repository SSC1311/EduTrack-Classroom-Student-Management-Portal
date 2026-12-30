package com.marvellous.MarvellousFullStackPortal.Repository;
import com.marvellous.MarvellousFullStackPortal.Entity.Student;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
public interface StudentRepository extends MongoRepository<Student,String> {
    List<Student> findByBatchId(String batchId);
    long countByBatchId(String batchId);
}
