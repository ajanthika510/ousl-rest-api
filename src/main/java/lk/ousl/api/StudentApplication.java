package lk.ousl.api;

import jakarta.persistence.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@SpringBootApplication
@RestController
@RequestMapping("/api/students")
public class StudentApplication {
private final StudentRepository repository;
public StudentApplication(StudentRepository repository) {
this.repository = repository;
}

public static void main(String[] args) {
SpringApplication.run(StudentApplication.class, args);
}

    public record StudentRequest(String name, String course) {}

    @PostMapping
    public ResponseEntity<Student> addStudent(@RequestBody StudentRequest request) {
        Student student = new Student(request.name(), request.course());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(repository.save(student));
    }

    @GetMapping
    public List<Student> getStudents() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(
            @PathVariable Long id,
            @RequestBody StudentRequest details) {

        return repository.findById(id)
                .map(student -> {
                    student.setName(details.name());
                    student.setCourse(details.course());
                    return ResponseEntity.ok(repository.save(student));
                })
                .orElse(ResponseEntity.notFound().build());
    }

@DeleteMapping("/{id}")
public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {

if (!repository.existsById(id)) {
return ResponseEntity.notFound().build();
}

repository.deleteById(id);
return ResponseEntity.noContent().build();
}
}

@Entity
@Table(name = "students")
class Student {

@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;

private String name;
private String course;

    public Student() {}

    public Student(String name, String course) {
        this.name = name;
        this.course = course;
    }

public Long getId() {
return id;
}

public String getName() {
return name;
}

public void setName(String name) {
this.name = name;
}

public String getCourse() {
return course;
}

public void setCourse(String course) {
this.course = course;
}
}

interface StudentRepository extends JpaRepository<Student, Long> {}
