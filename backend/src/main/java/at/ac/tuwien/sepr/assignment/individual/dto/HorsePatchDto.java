package at.ac.tuwien.sepr.assignment.individual.dto;

import at.ac.tuwien.sepr.assignment.individual.type.Sex;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

/**
 * Represents a Data Transfer Object (DTO) for patching a horse entry.
 * This record encapsulates all necessary details for patching a horse.
 */
public record HorsePatchDto(
        String name,
        String description,
        LocalDate dateOfBirth,
        Sex sex,
        Long ownerId,
        Long parent1Id,
        Long parent2Id,
        MultipartFile image,
        Boolean shouldDeleteImage
) {
}
