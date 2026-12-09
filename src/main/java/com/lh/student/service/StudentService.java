package com.lh.student.service;

import com.lh.student.dto.StudentUpdateRequest;
import com.lh.student.exception.EmailTakenException;
import com.lh.student.exception.StudentNotFoundException;
import com.lh.student.model.Student;
import com.lh.student.repository.StudentRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class StudentService {

	private final StudentRepository studentRepository;

	public StudentService(StudentRepository studentRepository) {
		this.studentRepository = studentRepository;
	}

	public List<Student> getStudentList() {
		return studentRepository.findAll(Sort.by("id"));
	}

	public Student getStudent(Long studentId) {
		return studentRepository.findById(studentId)
				.orElseThrow(() -> new StudentNotFoundException(studentId));
	}

	@Transactional
	public Student addNewStudent(Student student) {
		student.setId(null);
		if (studentRepository.existsByEmail(student.getEmail())) {
			throw new EmailTakenException(student.getEmail());
		}
		return studentRepository.save(student);
	}

	/**
	 * Partially updates a student. Only non-null fields of the request are applied.
	 */
	@Transactional
	public Student updateStudent(Long studentId, StudentUpdateRequest update) {
		Student student = getStudent(studentId);

		if (update.name() != null) {
			student.setName(update.name());
		}
		if (update.surname() != null) {
			student.setSurname(update.surname());
		}
		if (update.dob() != null) {
			student.setDob(update.dob());
		}
		if (update.email() != null && !update.email().equals(student.getEmail())) {
			if (studentRepository.existsByEmail(update.email())) {
				throw new EmailTakenException(update.email());
			}
			student.setEmail(update.email());
		}
		return student;
	}

	@Transactional
	public void deleteStudent(Long studentId) {
		if (!studentRepository.existsById(studentId)) {
			throw new StudentNotFoundException(studentId);
		}
		studentRepository.deleteById(studentId);
	}

	/**
	 * Removes all students. Succeeds even when there is nothing to delete.
	 */
	@Transactional
	public void deleteStudents() {
		studentRepository.deleteAllInBatch();
	}
}
