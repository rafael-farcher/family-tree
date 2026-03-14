package at.ac.tuwien.sepr.assignment.individual.persistence;

import at.ac.tuwien.sepr.assignment.individual.dto.HorseCreateDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorsePatchDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseSearchDto;
import at.ac.tuwien.sepr.assignment.individual.entity.Horse;
import at.ac.tuwien.sepr.assignment.individual.exception.NotFoundException;
import java.util.List;

/**
 * Data Access Object for horses.
 * Implements access functionality to the application's persistent data store regarding horses.
 */
public interface HorseDao {
  /**
   * Get all horses stored in the persistent data store.
   *
   * @return a list of all stored horses
   */
  List<Horse> getAll();

  /**
   * Search for horses matching the given criteria.
   *
   * @param searchParameters the parameters used to filter the horses
   * @return a list of horses matching the search parameters
   */
  List<Horse> search(HorseSearchDto searchParameters);

  /**
   * Create a horse with the data given in {@code horse}
   *  in the persistent data store.
   *
   * @param horse the data to use to create the horse
   * @return the created horse
   */
  Horse create(HorseCreateDto horse);


  /**
   * Get a horse by its ID from the persistent data store.
   *
   * @param id the ID of the horse to get
   * @return the horse
   * @throws NotFoundException if the Horse with the given ID does not exist in the persistent data store
   */
  Horse getById(long id) throws NotFoundException;

  /**
   * Get the image data of a horse by its ID from the persistent data store.
   *
   * @param id the ID of the horse whose image to get
   * @return the image data of the horse
   * @throws NotFoundException if the Horse with the given ID does not exist
   *                           or if no image is stored for that horse
   */
  Horse getImageById(long id) throws NotFoundException;

  /**
   * Delete a horse by its ID from the persistent data store.
   *
   * @param id the ID of the horse to delete
   * @throws NotFoundException if the horse with the given ID does not exist
   */
  void deleteById(long id) throws NotFoundException;

  /**
   * Patch a horse by its ID in the persistent data store.
   *
   * @param id the ID of the horse to patch
   * @param horse the patch data to apply
   * @return the patched horse
   * @throws NotFoundException if the horse with the given ID does not exist
   */
  Horse patch(long id, HorsePatchDto horse) throws NotFoundException;
}
