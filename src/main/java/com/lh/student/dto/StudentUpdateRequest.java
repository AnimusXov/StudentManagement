package com.lh.student.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Body of {@code PUT /students/{id}}. Every field is optional: fields that are
 * omitted (or null) keep their current value.
 */
public record StudentUpdateRequest(
		@Pattern(regexp = ".*\\S.*", message = "must not be blank") @Size(max = 100) String name,
		@Pattern(regexp = ".*\\S.*", message = "must not be blank") @Size(max = 100) String surname,
		@Pattern(regexp = ".*\\S.*", message = "must not be blank") @Email @Size(max = 255) String email,
		@Past LocalDate dob) {
}
