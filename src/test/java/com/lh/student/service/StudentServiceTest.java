package com.lh.student.service;

import com.lh.student.dto.StudentUpdateRequest;
import com.lh.student.exception.EmailTakenException;
import com.lh.student.exception.StudentNotFoundException;
import com.lh.student.model.Student;
import com.lh.student.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

	@Mock
	private StudentRepository repository;

	@InjectMocks
	private StudentService service;

	private Student existing;

	@BeforeEach
	void setUp() {
		existing = new Student("Jan", "Kowalski", "jan@mail.com", LocalDate.of(1998, 4, 11));
		existing.setId(1L);
	}

	@Test
	void addNewStudentSavesWhenEmailIsFree() {
		Student student = new Student("Anna", "Nowak", "anna@mail.com", LocalDate.of(2001, 1, 1));
		student.setId(99L);
		when(repository.existsByEmail("anna@mail.com")).thenReturn(false);
		when(repository.save(student)).thenReturn(student);

		service.addNewStudent(student);

		assertThat(student.getId()).as("client supplied id is ignored").isNull();
		verify(repository).save(student);
	}

	@Test
	void addNewStudentRejectsTakenEmail() {
		when(repository.existsByEmail("jan@mail.com")).thenReturn(true);

		assertThatThrownBy(() -> service.addNewStudent(
				new Student("X", "Y", "jan@mail.com", LocalDate.of(2000, 1, 1))))
				.isInstanceOf(EmailTakenException.class);
		verify(repository, never()).save(any());
	}

	@Test
	void getStudentThrowsWhenMissing() {
		when(repository.findById(5L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.getStudent(5L)).isInstanceOf(StudentNotFoundException.class);
	}

	@Test
	void updateChangesOnlyDobWhenOnlyDobIsGiven() {
		when(repository.findById(1L)).thenReturn(Optional.of(existing));
		LocalDate newDob = LocalDate.of(1999, 5, 20);

		Student updated = service.updateStudent(1L, new StudentUpdateRequest(null, null, null, newDob));

		assertThat(updated.getDob()).isEqualTo(newDob);
		assertThat(updated.getName()).isEqualTo("Jan");
		assertThat(updated.getSurname()).isEqualTo("Kowalski");
		assertThat(updated.getEmail()).isEqualTo("jan@mail.com");
		verify(repository, never()).existsByEmail(anyString());
	}

	@Test
	void updateAppliesAllGivenFields() {
		when(repository.findById(1L)).thenReturn(Optional.of(existing));
		when(repository.existsByEmail("new@mail.com")).thenReturn(false);

		Student updated = service.updateStudent(1L,
				new StudentUpdateRequest("Janusz", "Nowak", "new@mail.com", LocalDate.of(1997, 1, 1)));

		assertThat(updated.getName()).isEqualTo("Janusz");
		assertThat(updated.getSurname()).isEqualTo("Nowak");
		assertThat(updated.getEmail()).isEqualTo("new@mail.com");
		assertThat(updated.getDob()).isEqualTo(LocalDate.of(1997, 1, 1));
	}

	@Test
	void updateWithSameEmailDoesNotCheckUniqueness() {
		when(repository.findById(1L)).thenReturn(Optional.of(existing));

		service.updateStudent(1L, new StudentUpdateRequest(null, null, "jan@mail.com", null));

		verify(repository, never()).existsByEmail(anyString());
	}

	@Test
	void updateRejectsEmailOfAnotherStudent() {
		when(repository.findById(1L)).thenReturn(Optional.of(existing));
		when(repository.existsByEmail("taken@mail.com")).thenReturn(true);

		assertThatThrownBy(() -> service.updateStudent(1L,
				new StudentUpdateRequest(null, null, "taken@mail.com", null)))
				.isInstanceOf(EmailTakenException.class);
		assertThat(existing.getEmail()).isEqualTo("jan@mail.com");
	}

	@Test
	void updateThrowsWhenStudentMissing() {
		when(repository.findById(7L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.updateStudent(7L, new StudentUpdateRequest("A", null, null, null)))
				.isInstanceOf(StudentNotFoundException.class);
	}

	@Test
	void deleteStudentThrowsWhenMissing() {
		when(repository.existsById(3L)).thenReturn(false);

		assertThatThrownBy(() -> service.deleteStudent(3L)).isInstanceOf(StudentNotFoundException.class);
		verify(repository, never()).deleteById(any());
	}

	@Test
	void deleteStudentsDeletesEverything() {
		service.deleteStudents();

		verify(repository).deleteAllInBatch();
	}
}
