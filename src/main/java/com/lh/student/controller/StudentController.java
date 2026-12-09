package com.lh.student.controller;

import com.lh.student.dto.StudentUpdateRequest;
import com.lh.student.model.Student;
import com.lh.student.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(path = "/students")
public class StudentController {

	private final StudentService studentService;

	public StudentController(StudentService studentService) {
		this.studentService = studentService;
	}

	@GetMapping
	public List<Student> getStudentList() {
		return studentService.getStudentList();
	}

	@GetMapping("/{studentId}")
	public Student getStudent(@PathVariable Long studentId) {
		return studentService.getStudent(studentId);
	}

	@PostMapping
	public ResponseEntity<Student> registerNewStudent(@Valid @RequestBody Student student) {
		Student saved = studentService.addNewStudent(student);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(saved.getId())
				.toUri();
		return ResponseEntity.created(location).body(saved);
	}

	@PutMapping("/{studentId}")
	public Student updateStudent(@PathVariable Long studentId,
			@Valid @RequestBody StudentUpdateRequest update) {
		return studentService.updateStudent(studentId, update);
	}

	@DeleteMapping("/{studentId}")
	public ResponseEntity<Void> deleteStudent(@PathVariable Long studentId) {
		studentService.deleteStudent(studentId);
		return ResponseEntity.noContent().build();
	}

	@DeleteMapping
	public ResponseEntity<Void> deleteStudents() {
		studentService.deleteStudents();
		return ResponseEntity.noContent().build();
	}
}
