package at.ac.tuwien.sepr.assignment.individual.service.impl;

import at.ac.tuwien.sepr.assignment.individual.dto.HorseCreateDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorsePatchDto;
import at.ac.tuwien.sepr.assignment.individual.entity.Horse;
import at.ac.tuwien.sepr.assignment.individual.exception.ConflictException;
import at.ac.tuwien.sepr.assignment.individual.exception.NotFoundException;
import at.ac.tuwien.sepr.assignment.individual.exception.ValidationException;
import at.ac.tuwien.sepr.assignment.individual.persistence.HorseDao;
import at.ac.tuwien.sepr.assignment.individual.persistence.OwnerDao;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * Validator for horse-related operations, ensuring that all horse data meets the required constraints.
 */
@Component
public class HorseValidator {
  private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
  private static final int MAX_NAME_LENGTH = 255;
  private static final int MAX_DESCRIPTION_LENGTH = 4095;
  private static final int MAX_OWNER_NAME_LENGTH = 511;
  private static final int MAX_CONTENT_TYPE_LENGTH = 255;
  private final OwnerDao ownerDao;
  private final HorseDao horseDao;

  @Autowired
  public HorseValidator(OwnerDao ownerDao, HorseDao horseDao) {
    this.ownerDao = ownerDao;
    this.horseDao = horseDao;
  }


  /**
   * Validates a horse before creation, ensuring all fields meet constraints and checking for conflicts.
   *
   * @param horse the {@link HorseCreateDto} to validate
   * @throws ValidationException if validation fails
   * @throws ConflictException   if conflicts with existing data are detected
   */
  public void validateForCreate(
       HorseCreateDto horse
  ) throws ValidationException, ConflictException {
    LOG.trace("validateForCreate({})", horse);
    if (horse == null) {
      throw new ValidationException("Validation of horse for create failed", List.of("Horse data must be provided"));
    }
    List<String> validationErrors = new ArrayList<>();
    validateHorseData(horse.name(), horse.description(), horse.dateOfBirth(), horse.sex(), validationErrors);
    validateImage(horse.image(), validationErrors);

    validateReferencedOwner(horse.ownerId());
    validateReferencedParents(horse.parent1Id(), horse.parent2Id(), horse.dateOfBirth());
    validateAcyclicParentReferences(null, horse.parent1Id(), horse.parent2Id());

    if (!validationErrors.isEmpty()) {
      throw new ValidationException("Validation of horse for create failed", validationErrors);
    }

  }

  /**
   * Validates a horse before patching, ensuring all fields meet constraints.
   *
   * @param horse the {@link HorsePatchDto} to validate
   * @throws ValidationException if validation fails
   * @throws ConflictException if validation fails because the referenced owner does not exist
   */
  public void validateForPatch(long horseId, HorsePatchDto horse) throws ValidationException, ConflictException {
    LOG.trace("validateForPatch({}, {})", horseId, horse);
    if (horse == null) {
      throw new ValidationException("Validation of horse for patch failed", List.of("Horse patch data must be provided"));
    }
    List<String> validationErrors = new ArrayList<>();
    validateHorseData(horse.name(), horse.description(), horse.dateOfBirth(), horse.sex(), validationErrors);
    validateImage(horse.image(), validationErrors);
    if (horse.shouldDeleteImage() == null) {
      validationErrors.add("Horse image deletion flag is required");
    }
    if (Boolean.TRUE.equals(horse.shouldDeleteImage()) && horse.image() != null && !horse.image().isEmpty()) {
      validationErrors.add("Horse image cannot be uploaded and deleted in the same request");
    }

    if (!validationErrors.isEmpty()) {
      throw new ValidationException("Validation of horse for patch failed", validationErrors);
    }

    validateReferencedOwner(horse.ownerId());
    validatePatchedHorseIsNotItsOwnParent(horseId, horse.parent1Id(), horse.parent2Id());
    validateReferencedParents(horse.parent1Id(), horse.parent2Id(), horse.dateOfBirth());
    validateAcyclicParentReferences(horseId, horse.parent1Id(), horse.parent2Id());
  }

  /**
   * Validates horse search parameters before they are passed to the persistence layer.
   *
   * @param searchParameters the search parameters to validate
   * @throws ValidationException if validation fails
   */
  public void validateSearch(at.ac.tuwien.sepr.assignment.individual.dto.HorseSearchDto searchParameters) throws ValidationException {
    LOG.trace("validateSearch({})", searchParameters);
    if (searchParameters == null) {
      throw new ValidationException("Validation of horse search failed", List.of("Horse search parameters must be provided"));
    }

    List<String> validationErrors = new ArrayList<>();
    validateOptionalSearchText(searchParameters.name(), "Horse search name", MAX_NAME_LENGTH, validationErrors);
    validateOptionalSearchText(searchParameters.description(), "Horse search description", MAX_DESCRIPTION_LENGTH, validationErrors);
    validateOptionalSearchText(searchParameters.ownerName(), "Horse search owner name", MAX_OWNER_NAME_LENGTH, validationErrors);

    if (searchParameters.limit() != null && searchParameters.limit() < 1) {
      validationErrors.add("Horse search limit must be greater than 0");
    }

    if (!validationErrors.isEmpty()) {
      throw new ValidationException("Validation of horse search failed", validationErrors);
    }
  }

  /**
   * Validates the generations parameter used for loading a family tree.
   *
   * @param generations the requested maximum number of generations
   * @throws ValidationException if the generations parameter is invalid
   */
  public void validateFamilyTreeGenerations(Integer generations) throws ValidationException {
    LOG.trace("validateFamilyTreeGenerations({})", generations);
    if (generations == null) {
      return;
    }
    if (generations < 1) {
      throw new ValidationException(
          "Validation of family tree request failed",
          Collections.singletonList("Generations must be greater than 0"));
    }
  }

  private void validatePatchedHorseIsNotItsOwnParent(long horseId, Long parent1Id, Long parent2Id) throws ValidationException {
    LOG.trace("validatePatchedHorseIsNotItsOwnParent({}, {}, {})", horseId, parent1Id, parent2Id);
    List<String> validationErrors = new ArrayList<>();
    if (parent1Id != null && parent1Id == horseId) {
      validationErrors.add("Horse cannot reference itself as parent1");
    }
    if (parent2Id != null && parent2Id == horseId) {
      validationErrors.add("Horse cannot reference itself as parent2");
    }
    if (!validationErrors.isEmpty()) {
      throw new ValidationException("Validation of horse parents failed", validationErrors);
    }
  }

  private void validateReferencedParents(Long parent1Id, Long parent2Id, java.time.LocalDate childDateOfBirth)
      throws ConflictException, ValidationException {
    LOG.trace("validateReferencedParents({}, {}, {})", parent1Id, parent2Id, childDateOfBirth);
    if (parent1Id == null && parent2Id == null) {
      return;
    }
    List<String> validationErrors = new ArrayList<>();
    if (parent1Id != null && parent2Id != null && parent1Id.equals(parent2Id)) {
      validationErrors.add("Horse cannot have the same parent twice");
    }

    Horse parent1 = null;
    Horse parent2 = null;
    if (parent1Id != null) {
      parent1 = getExistingParent(parent1Id, "parent1");
    }
    if (parent2Id != null) {
      parent2 = getExistingParent(parent2Id, "parent2");
    }

    if (childDateOfBirth != null) {
      if (parent1 != null && parent1.dateOfBirth() != null && !parent1.dateOfBirth().isBefore(childDateOfBirth)) {
        validationErrors.add("Parent1 must be born before the child");
      }
      if (parent2 != null && parent2.dateOfBirth() != null && !parent2.dateOfBirth().isBefore(childDateOfBirth)) {
        validationErrors.add("Parent2 must be born before the child");
      }
    }

    if (!validationErrors.isEmpty()) {
      throw new ValidationException("Validation of horse parents failed", validationErrors);
    }

    if (parent1 != null && parent2 != null && parent1.sex() == parent2.sex()) {
      throw new ConflictException(
          "Validation failed because parents have the same sex",
          Collections.singletonList("Parents must not have the same sex"));
    }
  }

  private Horse getExistingParent(Long parentId, String parentLabel) throws ConflictException {
    LOG.trace("getExistingParent({}, {})", parentId, parentLabel);
    try {
      return horseDao.getById(parentId);
    } catch (NotFoundException e) {
      throw new ConflictException(
          "Validation failed because referenced parent does not exist",
          Collections.singletonList("Referenced %s with ID %d does not exist".formatted(parentLabel, parentId))
      );
    }
  }

  private void validateAcyclicParentReferences(Long horseId, Long parent1Id, Long parent2Id) throws ValidationException {
    LOG.trace("validateAcyclicParentReferences({}, {}, {})", horseId, parent1Id, parent2Id);
    List<String> validationErrors = new ArrayList<>();

    if (parent1Id != null) {
      validateParentChainIsAcyclic(horseId, parent1Id, "parent1", validationErrors);
    }
    if (parent2Id != null) {
      validateParentChainIsAcyclic(horseId, parent2Id, "parent2", validationErrors);
    }

    if (!validationErrors.isEmpty()) {
      throw new ValidationException("Validation of horse parents failed", validationErrors);
    }
  }

  private void validateParentChainIsAcyclic(Long horseId, Long parentId, String parentLabel, List<String> validationErrors) {
    LOG.trace("validateParentChainIsAcyclic({}, {}, {})", horseId, parentId, parentLabel);
    Set<Long> visited = new HashSet<>();
    collectCycleErrors(horseId, parentId, parentLabel, visited, validationErrors);
  }

  private void collectCycleErrors(Long horseId, Long currentHorseId, String parentLabel, Set<Long> visited, List<String> validationErrors) {
    LOG.trace("collectCycleErrors({}, {}, {}, {})", horseId, currentHorseId, parentLabel, visited);
    if (!visited.add(currentHorseId)) {
      validationErrors.add("Referenced %s is part of a cyclic family tree".formatted(parentLabel));
      return;
    }

    if (horseId != null && currentHorseId.equals(horseId)) {
      validationErrors.add("Horse cannot reference one of its descendants as %s".formatted(parentLabel));
      return;
    }

    Horse currentHorse;
    try {
      currentHorse = horseDao.getById(currentHorseId);
    } catch (NotFoundException e) {
      return;
    }

    if (currentHorse.parent1Id() != null) {
      collectCycleErrors(horseId, currentHorse.parent1Id(), parentLabel, new HashSet<>(visited), validationErrors);
    }
    if (currentHorse.parent2Id() != null) {
      collectCycleErrors(horseId, currentHorse.parent2Id(), parentLabel, new HashSet<>(visited), validationErrors);
    }
  }

  private void validateReferencedOwner(Long ownerId) throws ConflictException {
    LOG.trace("validateReferencedOwner({})", ownerId);
    if (ownerId == null) {
      return;
    }
    try {
      ownerDao.getById(ownerId);
    } catch (NotFoundException e) {
      throw new ConflictException(
          "Validation failed because referenced owner does not exist",
          Collections.singletonList("Owner with ID %d does not exist".formatted(ownerId))
      );
    }
  }

  private void validateHorseData(String name, String description, java.time.LocalDate dateOfBirth,
                                 at.ac.tuwien.sepr.assignment.individual.type.Sex sex,
                                 List<String> validationErrors) {
    if (name == null || name.isBlank()) {
      validationErrors.add("Horse name is required");
    } else if (name.length() > MAX_NAME_LENGTH) {
      validationErrors.add("Horse name too long: longer than 255 characters");
    }

    if (description != null) {
      if (description.isBlank()) {
        validationErrors.add("Horse description is given but blank");
      }
      if (description.length() > MAX_DESCRIPTION_LENGTH) {
        validationErrors.add("Horse description too long: longer than 4095 characters");
      }
    }

    if (dateOfBirth == null) {
      validationErrors.add("Horse date of birth is required");
    }
    if (sex == null) {
      validationErrors.add("Horse sex is required");
    }
  }

  private void validateImage(MultipartFile image, List<String> validationErrors) {
    if (image == null || image.isEmpty()) {
      return;
    }

    String contentType = image.getContentType();
    if (contentType == null || contentType.isBlank()) {
      validationErrors.add("Horse image content type is required");
      return;
    }
    if (contentType.length() > MAX_CONTENT_TYPE_LENGTH) {
      validationErrors.add("Horse image content type too long: longer than 255 characters");
    }
    if (!contentType.startsWith("image/")) {
      validationErrors.add("Horse image content type must describe an image");
    }
  }

  private void validateOptionalSearchText(String value, String fieldName, int maxLength, List<String> validationErrors) {
    if (value != null && !value.isBlank() && value.length() > maxLength) {
      validationErrors.add("%s too long: longer than %d characters".formatted(fieldName, maxLength));
    }
  }

}
