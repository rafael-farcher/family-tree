package at.ac.tuwien.sepr.assignment.individual.service;

import at.ac.tuwien.sepr.assignment.individual.dto.HorseCreateDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseDetailDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseFamilyTreeDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseImageDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseListDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorsePatchDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseSearchDto;
import at.ac.tuwien.sepr.assignment.individual.exception.ConflictException;
import at.ac.tuwien.sepr.assignment.individual.exception.NotFoundException;
import at.ac.tuwien.sepr.assignment.individual.exception.ValidationException;
import java.util.stream.Stream;

/**
 * Service for working with horses.
 */
public interface HorseService {
  /**
   * Lists all horses stored in the system.
   *
   * @return list of all stored horses
   */
  Stream<HorseListDto> allHorses();

  /**
   * Searches for horses using the given search parameters.
   *
   * @param searchParameters the parameters used to filter the horses
   * @return a stream of matching horses
   * @throws ValidationException if the search parameters are invalid
   */
  Stream<HorseListDto> search(HorseSearchDto searchParameters) throws ValidationException;

  /**
   * Creates a horse with the data given in {@code horse}
   * in the persistent data store.
   *
   * @param horse the horse to create
   * @return the created horse
   * @throws ValidationException if the horse could not be created because the data given is in itself incorrect (description too long, no name, …)
   * @throws ConflictException if the update data given for the horse is in conflict the data currently in the system (owner does not exist, …)
   */
  HorseDetailDto create(
      HorseCreateDto horse
  ) throws ValidationException, ConflictException;

  /**
   * Get the horse with given ID, with more detail information.
   * This includes the owner of the horse, and its parents.
   * The parents of the parents are not included.
   *
   * @param id the ID of the horse to get
   * @return the horse with ID {@code id}
   * @throws NotFoundException if the horse with the given ID does not exist in the persistent data store
   */
  HorseDetailDto getById(long id) throws NotFoundException;

  /**
   * Get the family tree for the horse with the given ID.
   * The returned tree contains only ancestors, never descendants.
   *
   * @param id the ID of the horse whose family tree to get
   * @param generations the maximum number of generations to include, counting the root horse; {@code null} means unlimited
   * @return the family tree rooted at the horse with the given ID
   * @throws NotFoundException if the horse with the given ID does not exist
   * @throws ValidationException if the generations parameter is invalid
   */
  HorseFamilyTreeDto getFamilyTree(long id, Integer generations) throws NotFoundException, ValidationException;

  /**
   * Get the image data of the horse with given ID.
   *
   * @param id the ID of the horse whose image to get
   * @return the image data and content type of the horse
   * @throws NotFoundException if the horse with the given ID does not exist
   *                           or if no image is stored for that horse
   */
  HorseImageDto getImageById(long id) throws NotFoundException;

  /**
   * Deletes the horse with the given ID.
   *
   * @param id the ID of the horse to delete
   * @throws NotFoundException if the horse with the given ID does not exist
   */
  void deleteById(long id) throws NotFoundException;

  /**
   * Patches the horse with the given ID using the supplied data.
   *
   * @param id the ID of the horse to patch
   * @param horse the patch data to apply
   * @return the patched horse
   * @throws ValidationException if the patch data is invalid
   * @throws ConflictException if the patch data conflicts with the current system state
   * @throws NotFoundException if the horse with the given ID does not exist
   */
  HorseDetailDto patch(long id, HorsePatchDto horse) throws ValidationException, ConflictException, NotFoundException;
}
