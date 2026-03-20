package at.ac.tuwien.sepr.assignment.individual.rest;


import at.ac.tuwien.sepr.assignment.individual.dto.HorseCreateDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorsePatchDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseDetailDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseFamilyTreeDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseImageDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseListDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseSearchDto;
import at.ac.tuwien.sepr.assignment.individual.exception.ConflictException;
import at.ac.tuwien.sepr.assignment.individual.exception.NotFoundException;
import at.ac.tuwien.sepr.assignment.individual.exception.ValidationException;
import at.ac.tuwien.sepr.assignment.individual.service.HorseService;
import java.lang.invoke.MethodHandles;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * REST controller for managing horse-related operations.
 * Provides endpoints for searching, retrieving, creating, updating, and deleting horses,
 * as well as fetching their family tree.
 */
@RestController
@RequestMapping(path = HorseEndpoint.BASE_PATH)
public class HorseEndpoint {
  private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
  static final String BASE_PATH = "/horses";

  private final HorseService service;

  @Autowired
  public HorseEndpoint(HorseService service) {
    this.service = service;
  }

  /**
   * Searches for horses based on the given search parameters.
   *
   * @param searchParameters the parameters to filter the horse search
   * @return a stream of {@link HorseListDto} matching the search criteria
   * @throws ValidationException if the search parameters are invalid
   */
  @GetMapping
  public Stream<HorseListDto> searchHorses(HorseSearchDto searchParameters) throws ValidationException {
    LOG.info("GET " + BASE_PATH);
    LOG.debug("request parameters: {}", searchParameters);
    if (isEmptySearch(searchParameters)) {
      return service.allHorses();
    }
    return service.search(searchParameters);
  }

  /**
   * Retrieves the details of a horse by its ID.
   *
   * @param id the unique identifier of the horse
   * @return the detailed information of the requested horse
   * @throws NotFoundException if the horse is not found
   */
  @GetMapping("{id}")
  public HorseDetailDto getById(@PathVariable("id") long id) throws NotFoundException {
    LOG.info("GET " + BASE_PATH + "/{}", id);
    return service.getById(id);
  }

  /**
   * Retrieves the family tree of a horse by its ID.
   *
   * @param id the unique identifier of the horse
   * @param generations the maximum number of generations to return, counting the root horse
   * @return the family tree rooted at the requested horse
   * @throws NotFoundException if the horse is not found
   * @throws ValidationException if the generations parameter is invalid
   */
  @GetMapping("{id}/familytree")
  public HorseFamilyTreeDto getFamilyTree(
      @PathVariable("id") long id,
      @RequestParam(value = "generations", required = false) Integer generations
  ) throws NotFoundException, ValidationException {
    LOG.info("GET " + BASE_PATH + "/{}/familytree", id);
    LOG.debug("request parameters: generations={}", generations);
    return service.getFamilyTree(id, generations);
  }

  /**
   * Retrieves the image of a horse by its ID.
   *
   * @param id the unique identifier of the horse
   * @return the image data of the requested horse
   * @throws NotFoundException if the horse or image is not found
   */
  @GetMapping("{id}/image")
  public ResponseEntity<byte[]> getImageById(@PathVariable("id") long id) throws NotFoundException {
    LOG.info("GET " + BASE_PATH + "/{}/image", id);
    HorseImageDto image = service.getImageById(id);
    return ResponseEntity.ok()
        .contentType(MediaType.parseMediaType(image.contentType()))
        .body(image.image());
  }

  /**
   * Creates a new horse entry in the system.
   *
   * @param toCreate the horse data to be created
   * @return the created horse details
   * @throws ValidationException if the input data is invalid
   * @throws ConflictException if a conflict occurs while creating the horse
   */
  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @ResponseStatus(HttpStatus.CREATED)
  public HorseDetailDto create(
      @ModelAttribute HorseCreateDto toCreate
  ) throws ValidationException, ConflictException {
    LOG.info("POST " + BASE_PATH);
    LOG.debug("Request body: {}", toCreate);
    return service.create(
        toCreate
    );
  }

  /**
   * Deletes a horse entry from the system.
   *
   * @param id the unique identifier of the horse to delete
   */
  @DeleteMapping("{id}")
  public ResponseEntity<Void> deleteById(@PathVariable("id") long id) throws NotFoundException {
    LOG.info("DELETE " + BASE_PATH + "/{}", id);
    service.deleteById(id);
    return ResponseEntity.noContent().build();
  }

  /**
   * Patch a horse entry in the system.
   *
   * @param id the unique identifier of the horse to patch
   * @param toPatch patch data for the horse
   * @return the patched horse details
   * @throws ValidationException if the input data is invalid
   * @throws ConflictException if a conflict occurs while patching the horse
   */
  @PatchMapping(path = "{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public HorseDetailDto patch(
          @PathVariable("id") long id,
          @ModelAttribute HorsePatchDto toPatch
  ) throws ValidationException, ConflictException, NotFoundException {
    LOG.info("PATCH " + BASE_PATH + "/{}", id);
    LOG.debug("Request body: {}", toPatch);
    return service.patch(
        id,
        toPatch
    );
  }

  private boolean isEmptySearch(HorseSearchDto searchParameters) {
    return (searchParameters.name() == null || searchParameters.name().isBlank())
        && (searchParameters.description() == null || searchParameters.description().isBlank())
        && searchParameters.bornBefore() == null
        && searchParameters.sex() == null
        && (searchParameters.ownerName() == null || searchParameters.ownerName().isBlank())
        && searchParameters.limit() == null;
  }

}
