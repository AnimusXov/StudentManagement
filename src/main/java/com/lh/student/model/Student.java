package com.lh.student.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.time.Period;

@Entity
@Table(name = "student",
		uniqueConstraints = @UniqueConstraint(name = "uk_student_email", columnNames = "email"))
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Student {

	@Id
	@SequenceGenerator(name = "student_sequence", sequenceName = "student_sequence", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "student_sequence")
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	private Long id;

	@NotBlank
	@Size(max = 100)
	@Column(nullable = false, length = 100)
	private String name;

	@NotBlank
	@Size(max = 100)
	@Column(nullable = false, length = 100)
	private String surname;

	@NotBlank
	@Email
	@Size(max = 255)
	@Column(nullable = false)
	private String email;

	@NotNull
	@Past
	@Column(nullable = false)
	private LocalDate dob;

	public Student(String name, String surname, String email, LocalDate dob) {
		this.name = name;
		this.surname = surname;
		this.email = email;
		this.dob = dob;
	}

	/**
	 * Age in full years, computed from the date of birth. Not stored in the database.
	 */
	@Transient
	@JsonProperty(value = "age", access = JsonProperty.Access.READ_ONLY)
	public Integer getAge() {
		return dob == null ? null : Period.between(dob, LocalDate.now()).getYears();
	}
}
