package at.ac.tuwien.sepr.assignment.individual.dto;

/**
 * Represents a Data Transfer Object (DTO) for the image information of a horse.
 */
public record HorseImageDto(
    long horseId,
    byte[] image,
    String contentType
) {
}
