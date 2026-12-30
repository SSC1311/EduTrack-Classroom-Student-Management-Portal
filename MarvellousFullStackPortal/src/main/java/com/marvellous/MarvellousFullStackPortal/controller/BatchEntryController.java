package com.marvellous.MarvellousFullStackPortal.controller;
import com.marvellous.MarvellousFullStackPortal.Entity.BatchEntry;
import com.marvellous.MarvellousFullStackPortal.service.BatchEntryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/batches")
public class BatchEntryController {
    private final BatchEntryService service;
    public BatchEntryController(BatchEntryService service){this.service=service;}
    @PostMapping public ResponseEntity<BatchEntry> create(@Valid @RequestBody BatchEntry batch){return ResponseEntity.status(HttpStatus.CREATED).body(service.save(batch));}
    @GetMapping public List<BatchEntry> getAll(){return service.findAll();}
    @GetMapping("/{id}") public BatchEntry getById(@PathVariable String id){return service.findById(parseId(id)).orElseThrow(()->new com.marvellous.MarvellousFullStackPortal.service.ResourceNotFoundException("Batch not found: "+id));}
    @PutMapping("/{id}") public BatchEntry update(@PathVariable String id,@Valid @RequestBody BatchEntry batch){return service.update(parseId(id),batch);}
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable String id){service.delete(parseId(id));return ResponseEntity.noContent().build();}
    private String parseId(String id){if(!org.bson.types.ObjectId.isValid(id))throw new IllegalArgumentException("Invalid MongoDB ID: "+id);return id;}
}
