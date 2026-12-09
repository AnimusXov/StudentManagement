package com.lh.student.configuration;

import com.lh.student.model.Student;
import com.lh.student.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.time.Month;
import java.util.List;

@Configuration
public class StudentConfiguration {

	/**
	 * Inserts a couple of demo students when {@code app.seed-demo-data=true}
	 * and the table is still empty.
	 */
	@Bean
	@ConditionalOnProperty(name = "app.seed-demo-data", havingValue = "true")
	CommandLineRunner seedDemoStudents(StudentRepository repository) {
		return args -> {
			if (repository.count() > 0) {
				return;
			}
			repository.saveAll(List.of(
					new Student("Jan", "Kowalski", "jan.kowalski@mail.com", LocalDate.of(1998, Month.APRIL, 11)),
					new Student("Kamil", "Nowak", "kamil.nowak@mail.com", LocalDate.of(2000, Month.APRIL, 15))));
		};
	}
}
