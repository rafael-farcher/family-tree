package at.ac.tuwien.sepr.assignment.individual.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import at.ac.tuwien.sepr.assignment.individual.TestBase;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseDetailDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseListDto;
import at.ac.tuwien.sepr.assignment.individual.rest.ValidationErrorRestDto;
import at.ac.tuwien.sepr.assignment.individual.type.Sex;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import tools.jackson.databind.json.JsonMapper;

/**
 * Integration tests for the Horse REST API endpoint.
 */
@ActiveProfiles({"test", "datagen"}) // Enables "test" Spring profile during test execution
@SpringBootTest
@EnableWebMvc
@WebAppConfiguration
public class HorseEndpointTest extends TestBase {

  @Autowired
  private WebApplicationContext webAppContext;
  private MockMvc mockMvc;

  @Autowired
  private JsonMapper jsonMapper;

  /**
   * Sets up the MockMvc instance before each test.
   */
  @BeforeEach
  public void setup() {
    this.mockMvc = MockMvcBuilders.webAppContextSetup(webAppContext).build();
  }

  /**
   * Tests retrieving all horses from the endpoint.
   *
   * @throws Exception if the request fails
   */
  @Test
  public void gettingAllHorses() throws Exception {
    byte[] body = mockMvc
        .perform(MockMvcRequestBuilders
            .get("/horses")
            .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk())
        .andReturn().getResponse().getContentAsByteArray();

    List<HorseListDto> horseResult = jsonMapper.readerFor(HorseListDto.class).<HorseListDto>readValues(body).readAll();

    assertThat(horseResult)
        .isNotNull()
        .hasSize(15)
        .extracting(HorseListDto::id, HorseListDto::name)
        .contains(tuple(-1L, "Wendy"));

  }

  /**
   * Tests retrieving a horse by its ID from the endpoint.
   *
   * @throws Exception if the request fails
   */
  @Test
  public void gettingHorseByIdReturnsHorseDetails() throws Exception {
    byte[] body = mockMvc
        .perform(MockMvcRequestBuilders
            .get("/horses/-1")
            .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk())
        .andReturn().getResponse().getContentAsByteArray();

    HorseDetailDto horse = jsonMapper.readValue(body, HorseDetailDto.class);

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
   * Tests that requesting a horse with a nonexistent ID returns a 404 status and an error payload.
   *
   * @throws Exception if the request fails
   */
  @Test
  public void gettingHorseByNonexistentIdReturns404() throws Exception {
    byte[] body = mockMvc
        .perform(MockMvcRequestBuilders
            .get("/horses/999999")
            .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isNotFound())
        .andReturn().getResponse().getContentAsByteArray();

    ValidationErrorRestDto error = jsonMapper.readValue(body, ValidationErrorRestDto.class);

    assertThat(error).isNotNull();
    assertThat(error.message()).contains("999999");
    assertThat(error.errors()).isEmpty();
  }

  /**
   * Tests creating a horse via the endpoint.
   *
   * @throws Exception if the request fails
   */
  @Test
  public void creatingHorseReturnsCreatedHorse() throws Exception {
    MockMultipartHttpServletRequestBuilder request = MockMvcRequestBuilders.multipart("/horses");
    request.file(new MockMultipartFile("image", "test.png", "image/png", new byte[]{1, 2, 3}));
    request.param("name", "Test Horse");
    request.param("description", "Created through the REST integration test.");
    request.param("dateOfBirth", "2021-01-15");
    request.param("sex", "MALE");
    request.param("ownerId", "-2");
    request.accept(MediaType.APPLICATION_JSON);

    byte[] body = mockMvc
        .perform(request)
        .andExpect(status().isCreated())
        .andReturn().getResponse().getContentAsByteArray();

    HorseDetailDto horse = jsonMapper.readValue(body, HorseDetailDto.class);

    assertThat(horse).isNotNull();
    assertThat(horse.id()).isPositive();
    assertThat(horse.name()).isEqualTo("Test Horse");
    assertThat(horse.description()).isEqualTo("Created through the REST integration test.");
    assertThat(horse.dateOfBirth()).isEqualTo(java.time.LocalDate.of(2021, 1, 15));
    assertThat(horse.sex()).isEqualTo(Sex.MALE);
    assertThat(horse.owner()).isNotNull();
    assertThat(horse.owner().id()).isEqualTo(-2L);
    assertThat(horse.parent1()).isNull();
    assertThat(horse.parent2()).isNull();
    assertThat(horse.imageUrl()).startsWith("/horses/%d/image?v=".formatted(horse.id()));
  }

}
