package at.ac.tuwien.sepr.assignment.individual.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import at.ac.tuwien.sepr.assignment.individual.TestBase;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseCreateDto;
import at.ac.tuwien.sepr.assignment.individual.entity.Horse;
import at.ac.tuwien.sepr.assignment.individual.exception.NotFoundException;
import at.ac.tuwien.sepr.assignment.individual.type.Sex;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Integration test for {@link HorseDao}, ensuring database operations function correctly.
 */
@ActiveProfiles({"test", "datagen"}) // Enables "test" Spring profile to load test data
@SpringBootTest
public class HorseDaoTest extends TestBase {

  @Autowired
  HorseDao horseDao;

  /**
   * Tests that retrieving all stored horses returns the expected dataset.
   */
  @Test
  public void getAllReturnsAllStoredHorses() {
    List<Horse> horses = horseDao.getAll();
    assertThat(horses)
        .hasSize(15)
        .extracting(Horse::id, Horse::name)
        .contains(tuple(-1L, "Wendy"));
  }

  /**
   * Tests that retrieving a horse by ID returns the expected entity.
   *
   * @throws NotFoundException if the horse is not found
   */
  @Test
  public void getByIdReturnsHorse() throws NotFoundException {
    Horse horse = horseDao.getById(-1L);

    assertThat(horse).isNotNull();
    assertThat(horse.id()).isEqualTo(-1L);
    assertThat(horse.name()).isEqualTo("Wendy");
    assertThat(horse.sex()).isEqualTo(Sex.FEMALE);
    assertThat(horse.ownerId()).isEqualTo(-1L);
    assertThat(horse.parent1Id()).isEqualTo(-3L);
    assertThat(horse.parent2Id()).isEqualTo(-2L);
  }

  /**
   * Tests creating a horse through the DAO.
   */
  @Test
  public void createPersistsHorse() throws NotFoundException {
    Horse createdHorse = horseDao.create(new HorseCreateDto(
        "Persistence Test Horse",
        "Created through the persistence integration test.",
        LocalDate.of(2021, 3, 5),
        Sex.MALE,
        -2L,
        null,
        null,
        null
    ));

    assertThat(createdHorse).isNotNull();
    assertThat(createdHorse.id()).isPositive();
    assertThat(createdHorse.name()).isEqualTo("Persistence Test Horse");
    assertThat(createdHorse.description()).isEqualTo("Created through the persistence integration test.");
    assertThat(createdHorse.dateOfBirth()).isEqualTo(LocalDate.of(2021, 3, 5));
    assertThat(createdHorse.sex()).isEqualTo(Sex.MALE);
    assertThat(createdHorse.ownerId()).isEqualTo(-2L);

    Horse loadedHorse = horseDao.getById(createdHorse.id());
    assertThat(loadedHorse.name()).isEqualTo("Persistence Test Horse");
  }

  /**
   * Tests that retrieving a horse with a nonexistent ID fails.
   */
  @Test
  public void getByIdWithNonexistentIdThrowsNotFound() {
    assertThatThrownBy(() -> horseDao.getById(999999L))
        .isInstanceOf(NotFoundException.class)
        .hasMessageContaining("999999");
  }
}
