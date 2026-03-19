package at.ac.tuwien.sepr.assignment.individual.dto;

import java.time.LocalDate;

/**
 * Represents one node in a horse family tree.
 * Each node contains the horse itself and its direct parents as child nodes.
 */
public record HorseFamilyTreeDto(
    Long id,
    String name,
    LocalDate dateOfBirth,
    HorseFamilyTreeDto parent1,
    HorseFamilyTreeDto parent2
) {
}
