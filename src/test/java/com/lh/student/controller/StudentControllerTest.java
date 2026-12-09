package com.lh.student.controller;

import com.lh.student.model.Student;
import com.lh.student.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StudentControllerTest {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private StudentRepository repository;

	private Student jan;

	@BeforeEach
	void setUp() {
		repository.deleteAll();
		jan = repository.save(new Student("Jan", "Kowalski", "jan@mail.com", LocalDate.of(1998, 4, 11)));
	}

	@Test
	void listStudents() throws Exception {
		mvc.perform(get("/students"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].email").value("jan@mail.com"))
				.andExpect(jsonPath("$[0].age").isNumber());
	}

	@Test
	void getExistingStudent() throws Exception {
		mvc.perform(get("/students/{id}", jan.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(jan.getId()))
				.andExpect(jsonPath("$.name").value("Jan"));
	}

	@Test
	void getMissingStudentReturns404() throws Exception {
		mvc.perform(get("/students/{id}", 123456))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.detail").value("Student with id 123456 does not exist"));
	}

	@Test
	void getWithNonNumericIdReturns400() throws Exception {
		mvc.perform(get("/students/abc")).andExpect(status().isBadRequest());
	}

	@Test
	void createStudentReturns201WithLocation() throws Exception {
		mvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"id": 999, "name": "Anna", "surname": "Nowak",
								 "email": "anna@mail.com", "dob": "2001-02-03", "age": 99}
								"""))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", endsWith("/students/" + (jan.getId() + 1))))
				.andExpect(jsonPath("$.id").value(jan.getId() + 1))
				.andExpect(jsonPath("$.name").value("Anna"));

		assertThat(repository.existsById(999L)).isFalse();
		assertThat(repository.count()).isEqualTo(2);
	}

	@Test
	void createWithTakenEmailReturns409() throws Exception {
		mvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name": "Other", "surname": "Person", "email": "jan@mail.com", "dob": "2000-01-01"}
								"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409));
	}

	@Test
	void createInvalidStudentReturns400WithFieldErrors() throws Exception {
		mvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name": " ", "email": "not-an-email", "dob": "2999-01-01"}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.name").exists())
				.andExpect(jsonPath("$.errors.surname").exists())
				.andExpect(jsonPath("$.errors.email").exists())
				.andExpect(jsonPath("$.errors.dob").exists());
	}

	@Test
	void createWithMalformedJsonReturns400() throws Exception {
		mvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON).content("{not json"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void updateOnlyDob() throws Exception {
		mvc.perform(put("/students/{id}", jan.getId()).contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"dob": "1999-05-20"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.dob").value("1999-05-20"))
				.andExpect(jsonPath("$.name").value("Jan"))
				.andExpect(jsonPath("$.email").value("jan@mail.com"));

		Student reloaded = repository.findById(jan.getId()).orElseThrow();
		assertThat(reloaded.getDob()).isEqualTo(LocalDate.of(1999, 5, 20));
	}

	@Test
	void updateWithTakenEmailReturns409() throws Exception {
		repository.save(new Student("Kamil", "Nowak", "kamil@mail.com", LocalDate.of(2000, 4, 15)));

		mvc.perform(put("/students/{id}", jan.getId()).contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email": "kamil@mail.com"}
								"""))
				.andExpect(status().isConflict());
	}

	@Test
	void updateWithBlankNameReturns400() throws Exception {
		mvc.perform(put("/students/{id}", jan.getId()).contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name": "  "}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.name").exists());
	}

	@Test
	void updateMissingStudentReturns404() throws Exception {
		mvc.perform(put("/students/{id}", 123456).contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\": \"X\"}"))
				.andExpect(status().isNotFound());
	}

	@Test
	void deleteStudent() throws Exception {
		mvc.perform(delete("/students/{id}", jan.getId())).andExpect(status().isNoContent());
		mvc.perform(delete("/students/{id}", jan.getId())).andExpect(status().isNotFound());
	}

	@Test
	void deleteAllStudents() throws Exception {
		mvc.perform(delete("/students")).andExpect(status().isNoContent());
		assertThat(repository.count()).isZero();
		mvc.perform(delete("/students")).andExpect(status().isNoContent());
	}

	@Test
	void corsAllowsConfiguredOrigin() throws Exception {
		mvc.perform(options("/students")
						.header("Origin", "http://localhost:4200")
						.header("Access-Control-Request-Method", "GET"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));

		mvc.perform(options("/students")
						.header("Origin", "http://evil.example")
						.header("Access-Control-Request-Method", "GET"))
				.andExpect(status().isForbidden());
	}
}
