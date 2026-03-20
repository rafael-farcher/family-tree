package at.ac.tuwien.sepr.assignment.individual.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import at.ac.tuwien.sepr.assignment.individual.TestBase;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseCreateDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseDetailDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseListDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseSearchDto;
import at.ac.tuwien.sepr.assignment.individual.exception.ConflictException;
import at.ac.tuwien.sepr.assignment.individual.exception.NotFoundException;
import at.ac.tuwien.sepr.assignment.individual.exception.ValidationException;
import at.ac.tuwien.sepr.assignment.individual.type.Sex;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Integration test for {@link HorseService}.
 */
@ActiveProfiles({"test", "datagen"}) // Enables "test" Spring profile during test execution
@SpringBootTest
public class HorseServiceTest extends TestBase {

  @Autowired
  HorseService horseService;

  /**
   * Tests whether retrieving all stored horses returns the expected number and specific entries.
   */
  @Test
  public void getAllReturnsAllStoredHorses() {
    List<HorseListDto> horses = horseService.allHorses()
        .toList();

    assertThat(horses)
        .hasSize(15)
        .map(HorseListDto::id, HorseListDto::sex)
        .contains(tuple(-1L, Sex.FEMALE));
  }

  /**
   * Tests whether retrieving a horse by its ID returns the expected details.
   *
   * @throws NotFoundException if the horse cannot be found
   */
  @Test
  public void getByIdReturnsHorseDetails() throws NotFoundException {
    HorseDetailDto horse = horseService.getById(-1L);

    assertThat(horse).isNotNull();
    assertThat(horse.id()).isEqualTo(-1L);
    assertThat(horse.name()).isEqualTo("Wendy");
    assertThat(horse.sex()).isEqualTo(Sex.FEMALE);
    assertThat(horse.owner()).isNotNull();
    assertThat(horse.owner().id()).isEqualTo(-1L);
    assertThat(horse.parent1()).isNotNull();
    assertThat(horse.parent1().id()).isEqualTo(-3L);
    assertThat(horse.parent2()).isNotNull();
    assertThat(horse.parent2().id()).isEqualTo(-2L);
  }

  /**
   * Tests creating a horse through the service layer.
   *
   * @throws ValidationException if validation fails
   * @throws ConflictException if the horse conflicts with existing data
   */
  @Test
  public void createPersistsHorse() throws ValidationException, ConflictException, NotFoundException {
    HorseDetailDto createdHorse = horseService.create(new HorseCreateDto(
        "Service Test Horse",
        "Created through the service integration test.",
        LocalDate.of(2021, 2, 20),
        Sex.MALE,
        -2L,
        null,
        null,
        null
    ));

    assertThat(createdHorse).isNotNull();
    assertThat(createdHorse.id()).isPositive();
    assertThat(createdHorse.name()).isEqualTo("Service Test Horse");
    assertThat(createdHorse.description()).isEqualTo("Created through the service integration test.");
    assertThat(createdHorse.dateOfBirth()).isEqualTo(LocalDate.of(2021, 2, 20));
    assertThat(createdHorse.sex()).isEqualTo(Sex.MALE);
    assertThat(createdHorse.owner()).isNotNull();
    assertThat(createdHorse.owner().id()).isEqualTo(-2L);

    HorseDetailDto loadedHorse = horseService.getById(createdHorse.id());
    assertThat(loadedHorse.name()).isEqualTo("Service Test Horse");
  }

  /**
   * Tests that retrieving a horse with a nonexistent ID fails.
   */
  @Test
  public void getByIdWithNonexistentIdThrowsNotFound() {
    assertThatThrownBy(() -> horseService.getById(999999L))
        .isInstanceOf(NotFoundException.class)
        .hasMessageContaining("999999");
  }

  /**
   * Tests that invalid horse search parameters are rejected in the service layer.
   */
  @Test
  public void searchWithNonPositiveLimitThrowsValidation() {
    assertThatThrownBy(() -> horseService.search(new HorseSearchDto(
        null,
        null,
        null,
        null,
        null,
        0
    )))
        .isInstanceOf(ValidationException.class)
        .hasMessageContaining("horse search");
  }
}
