package com.marvellous.MarvellousFullStackPortal.service;
import com.marvellous.MarvellousFullStackPortal.Entity.BatchEntry;
import com.marvellous.MarvellousFullStackPortal.Repository.BatchEntryRepository;
import com.marvellous.MarvellousFullStackPortal.Repository.StudentRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
@Service
public class BatchEntryService {
    private final BatchEntryRepository batches; private final StudentRepository students;
    public BatchEntryService(BatchEntryRepository batches, StudentRepository students){this.batches=batches;this.students=students;}
    public BatchEntry save(BatchEntry batch){return batches.save(batch);}
    public List<BatchEntry> findAll(){return batches.findAll();}
    public Optional<BatchEntry> findById(String id){return batches.findById(id);}
    public BatchEntry update(String id,BatchEntry input){BatchEntry old=batches.findById(id).orElseThrow(()->new ResourceNotFoundException("Batch not found: "+id)); old.setName(input.getName());old.setFees(input.getFees());old.setSchedule(input.getSchedule());old.setDuration(input.getDuration());old.setTrainer(input.getTrainer());return batches.save(old);}
    public void delete(String id){if(!batches.existsById(id))throw new ResourceNotFoundException("Batch not found: "+id);if(students.countByBatchId(id)>0)throw new ConflictException("Cannot delete a batch while students are assigned to it. Move or delete its students first.");batches.deleteById(id);}
}
