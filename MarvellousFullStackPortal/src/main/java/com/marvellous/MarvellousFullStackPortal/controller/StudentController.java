package com.marvellous.MarvellousFullStackPortal.controller;
import com.marvellous.MarvellousFullStackPortal.Entity.Student;
import com.marvellous.MarvellousFullStackPortal.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/students")
public class StudentController {
    private final StudentService service;
    public StudentController(StudentService service){this.service=service;}
    @PostMapping public ResponseEntity<Student> create(@Valid @RequestBody Student student){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(student));}
    @GetMapping public List<Student> getAll(){return service.findAll();}
    @GetMapping("/{id}") public Student getById(@PathVariable String id){return service.findById(parseId(id));}
    @GetMapping("/batch/{batchId}") public List<Student> getByBatch(@PathVariable String batchId){return service.findByBatch(parseId(batchId));}
    @PutMapping("/{id}") public Student update(@PathVariable String id,@Valid @RequestBody Student student){return service.update(parseId(id),student);}
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable String id){service.delete(parseId(id));return ResponseEntity.noContent().build();}
    private String parseId(String id){if(!org.bson.types.ObjectId.isValid(id))throw new IllegalArgumentException("Invalid MongoDB ID: "+id);return id;}
}
