package at.ac.tuwien.sepr.assignment.individual.mapper;

import at.ac.tuwien.sepr.assignment.individual.dto.HorseDetailDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseFamilyTreeDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseImageDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseListDto;
import at.ac.tuwien.sepr.assignment.individual.dto.OwnerDto;
import at.ac.tuwien.sepr.assignment.individual.entity.Horse;
import at.ac.tuwien.sepr.assignment.individual.exception.FatalException;
import java.lang.invoke.MethodHandles;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Mapper class responsible for converting {@link Horse} entities into various DTOs.
 */
@Component
public class HorseMapper {
  private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
  private static final String HORSE_IMAGE_PATH_TEMPLATE = "/horses/%d/image";


  /**
   * Converts a {@link Horse} entity into a {@link HorseListDto}.
   * The given map of owners must contain the owner referenced by the horse.
   *
   * @param horse  the horse entity to convert
   * @param owners a map of horse owners by their ID
   * @return the converted {@link HorseListDto}
   */
  public HorseListDto entityToListDto(Horse horse, Map<Long, OwnerDto> owners) {
    LOG.trace("entityToDto({})", horse);
    if (horse == null) {
      return null;
    }

    return new HorseListDto(
        horse.id(),
        horse.name(),
        horse.description(),
        horse.dateOfBirth(),
        horse.sex(),
        getOwner(horse, owners)
    );
  }

  /**
   * Converts a {@link Horse} entity into a {@link HorseDetailDto}.
   * The given maps must contain the owners and parents referenced by the horse.
   *
   * @param horse   the horse entity to convert
   * @param owners  a map of horse owners by their ID
   * @return the converted {@link HorseDetailDto}
   */
  public HorseDetailDto entityToDetailDto(
      Horse horse,
      Map<Long, OwnerDto> owners,
      Map<Long, Horse> parents) {
    LOG.trace("entityToDto({})", horse);
    if (horse == null) {
      return null;
    }

    return new HorseDetailDto(
        horse.id(),
        horse.name(),
        horse.description(),
        horse.dateOfBirth(),
        horse.sex(),
        getOwner(horse, owners),
        getParent(horse.parent1Id(), parents, owners),
        getParent(horse.parent2Id(), parents, owners),
        imageUrl(horse)
    );
  }

  /**
   * Converts a {@link Horse} entity containing image data into a {@link HorseImageDto}.
   *
   * @param horse the horse entity to convert
   * @return the converted {@link HorseImageDto}
   */
  public HorseImageDto entityToImageDto(Horse horse) {
    LOG.trace("entityToImageDto({})", horse);
    if (horse == null) {
      return null;
    }
    return new HorseImageDto(
        horse.id(),
        horse.image(),
        horse.imageContentType());
  }

  /**
   * Converts a {@link Horse} entity into a {@link HorseFamilyTreeDto}.
   *
   * @param horse the horse entity to convert
   * @param parent1 the first parent subtree
   * @param parent2 the second parent subtree
   * @return the converted {@link HorseFamilyTreeDto}
   */
  public HorseFamilyTreeDto entityToFamilyTreeDto(Horse horse, HorseFamilyTreeDto parent1, HorseFamilyTreeDto parent2) {
    LOG.trace("entityToFamilyTreeDto({})", horse);
    if (horse == null) {
      return null;
    }

    return new HorseFamilyTreeDto(
        horse.id(),
        horse.name(),
        horse.dateOfBirth(),
        parent1,
        parent2
    );
  }

  private OwnerDto getOwner(Horse horse, Map<Long, OwnerDto> owners) {
    OwnerDto owner = null;
    var ownerId = horse.ownerId();
    if (ownerId != null) {
      if (!owners.containsKey(ownerId)) {
        throw new FatalException("Given owner map does not contain owner of this Horse (%d)".formatted(horse.id()));
      }
      owner = owners.get(ownerId);
    }
    return owner;
  }

  private HorseListDto getParent(Long parentId, Map<Long, Horse> parents, Map<Long, OwnerDto> owners) {
    if (parentId == null) {
      return null;
    }
    if (!parents.containsKey(parentId)) {
      throw new FatalException("Given parent map does not contain parent with ID %d".formatted(parentId));
    }
    return entityToListDto(parents.get(parentId), owners);
  }

  private String imageUrl(Horse horse) {
    return horse.imageContentType() == null
        ? null
        : "%s?v=%d".formatted(
        HORSE_IMAGE_PATH_TEMPLATE.formatted(horse.id()),
        horse.imageVersion() == null ? horse.id() : horse.imageVersion());
  }

}
