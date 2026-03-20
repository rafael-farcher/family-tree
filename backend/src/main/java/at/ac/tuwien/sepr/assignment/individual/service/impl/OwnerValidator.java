package at.ac.tuwien.sepr.assignment.individual.service.impl;

import at.ac.tuwien.sepr.assignment.individual.dto.OwnerCreateDto;
import at.ac.tuwien.sepr.assignment.individual.dto.OwnerSearchDto;
import at.ac.tuwien.sepr.assignment.individual.exception.ConflictException;
import at.ac.tuwien.sepr.assignment.individual.exception.ValidationException;
import at.ac.tuwien.sepr.assignment.individual.persistence.OwnerDao;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Validator for owner-related operations, ensuring that all owner data meets the required constraints.
 */
@Component
public class OwnerValidator {
  private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
  private static final int MAX_TEXT_LENGTH = 255;
  private static final int MAX_SEARCH_NAME_LENGTH = 511;
  private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
  private final OwnerDao ownerDao;

  public OwnerValidator(OwnerDao ownerDao) {
    this.ownerDao = ownerDao;
  }

  /**
   * Validates an owner before creation, ensuring all fields meet constraints.
   *
   * @param owner the {@link OwnerCreateDto} to validate
   * @throws ValidationException if validation fails
   * @throws ConflictException if validation fails because another owner with the same email already exists
   */
  public void validateForCreate(OwnerCreateDto owner) throws ValidationException, ConflictException {
    LOG.trace("validateForCreate({})", owner);
    if (owner == null) {
      throw new ValidationException("Validation of owner for create failed", List.of("Owner data must be provided"));
    }
    List<String> validationErrors = new ArrayList<>();

    if (owner.firstName() == null || owner.firstName().isBlank()) {
      validationErrors.add("Owner first name is required");
    } else if (owner.firstName().length() > MAX_TEXT_LENGTH) {
      validationErrors.add("Owner first name too long: longer than 255 characters");
    }

    if (owner.lastName() == null || owner.lastName().isBlank()) {
      validationErrors.add("Owner last name is required");
    } else if (owner.lastName().length() > MAX_TEXT_LENGTH) {
      validationErrors.add("Owner last name too long: longer than 255 characters");
    }

    if (owner.email() != null) {
      if (owner.email().isBlank()) {
        validationErrors.add("Owner email is given but blank");
      } else {
        if (owner.email().length() > MAX_TEXT_LENGTH) {
          validationErrors.add("Owner email too long: longer than 255 characters");
        }
        if (!EMAIL_PATTERN.matcher(owner.email()).matches()) {
          validationErrors.add("Owner email has invalid format");
        }
      }
    }

    if (!validationErrors.isEmpty()) {
      throw new ValidationException("Validation of owner for create failed", validationErrors);
    }

    validateUniqueEmail(owner.email());
  }

  /**
   * Validates owner search parameters before they are passed to the persistence layer.
   *
   * @param searchParameters the search parameters to validate
   * @throws ValidationException if validation fails
   */
  public void validateSearch(OwnerSearchDto searchParameters) throws ValidationException {
    LOG.trace("validateSearch({})", searchParameters);
    if (searchParameters == null) {
      throw new ValidationException("Validation of owner search failed", List.of("Owner search parameters must be provided"));
    }

    List<String> validationErrors = new ArrayList<>();

    if (searchParameters.name() != null
        && !searchParameters.name().isBlank()
        && searchParameters.name().length() > MAX_SEARCH_NAME_LENGTH) {
      validationErrors.add("Owner search name too long: longer than 511 characters");
    }

    if (searchParameters.maxAmount() != null && searchParameters.maxAmount() < 1) {
      validationErrors.add("Owner search max amount must be greater than 0");
    }

    if (!validationErrors.isEmpty()) {
      throw new ValidationException("Validation of owner search failed", validationErrors);
    }
  }

  private void validateUniqueEmail(String email) throws ConflictException {
    LOG.trace("validateUniqueEmail({})", email);
    if (email == null) {
      return;
    }
    if (ownerDao.existsByEmail(email)) {
      throw new ConflictException(
          "Validation of owner for create failed because email is already used",
          Collections.singletonList("Owner email '%s' is already used".formatted(email))
      );
    }
  }
}
