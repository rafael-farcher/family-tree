package at.ac.tuwien.sepr.assignment.individual.persistence.impl;

import at.ac.tuwien.sepr.assignment.individual.dto.HorseCreateDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorsePatchDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseSearchDto;
import at.ac.tuwien.sepr.assignment.individual.entity.Horse;
import at.ac.tuwien.sepr.assignment.individual.exception.FatalException;
import at.ac.tuwien.sepr.assignment.individual.exception.NotFoundException;
import at.ac.tuwien.sepr.assignment.individual.persistence.HorseDao;
import at.ac.tuwien.sepr.assignment.individual.type.Sex;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

/**
 * JDBC implementation of {@link HorseDao} for interacting with the database.
 */
@Repository
public class HorseJdbcDao implements HorseDao {
  private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  private static final String TABLE_NAME = "horse";

  private static final String SQL_SELECT_ALL =
      "SELECT id, name, description, date_of_birth, sex, owner_id, parent1_id, parent2_id FROM " + TABLE_NAME;

  private static final String SQL_SEARCH_BASE =
      "SELECT h.id, h.name, h.description, h.date_of_birth, h.sex, h.owner_id, h.parent1_id, h.parent2_id FROM "
          + TABLE_NAME + " h"
          + " LEFT JOIN owner o ON h.owner_id = o.id";

  private static final String SQL_SELECT_BY_ID =
      "SELECT id, name, description, date_of_birth, sex, owner_id, parent1_id, parent2_id, image_content_type, image_version FROM "
          + TABLE_NAME
              + " WHERE ID = :id";

  private static final String SQL_SELECT_IMAGE_BY_ID =
      "SELECT id, image, image_content_type FROM " + TABLE_NAME
          + " WHERE ID = :id";

  private static final String SQL_DELETE_BY_ID =
      "DELETE FROM " + TABLE_NAME + " WHERE id = :id";

  private static final String SQL_CLEAR_PARENT1_REFERENCES =
      "UPDATE " + TABLE_NAME + " SET parent1_id = NULL WHERE parent1_id = :id";

  private static final String SQL_CLEAR_PARENT2_REFERENCES =
      "UPDATE " + TABLE_NAME + " SET parent2_id = NULL WHERE parent2_id = :id";

  // Note: The weird formatting below is related to how we generate the template. You can remove the literal concatenations.
  private static final String SQL_INSERT =
      "INSERT INTO " + TABLE_NAME + """ 
      (name,
       description,
       date_of_birth,
       sex,
       owner_id,
       parent1_id,
       parent2_id,
       image,
       image_content_type,
       image_version
      """
      + """  
          )
          VALUES (
          :name,
          :description,
          :date_of_birth,
          :sex,
          :owner_id,
          :parent1_id,
          :parent2_id,
          :image,
          :image_content_type,
          :image_version)
          """;

  private static final String SQL_PATCH =
      "UPDATE " + TABLE_NAME + " " + """
      SET name = :name,
          description = :description,
          date_of_birth = :date_of_birth,
          sex = :sex,
          owner_id = :owner_id,
          parent1_id = :parent1_id,
          parent2_id = :parent2_id
      WHERE id = :id
      """;

  private static final String SQL_PATCH_WITH_IMAGE =
      "UPDATE " + TABLE_NAME + " " + """
      SET name = :name,
          description = :description,
          date_of_birth = :date_of_birth,
          sex = :sex,
          owner_id = :owner_id,
          parent1_id = :parent1_id,
          parent2_id = :parent2_id,
          image = :image,
          image_content_type = :image_content_type,
          image_version = :image_version
      WHERE id = :id
      """;

  private static final String SQL_PATCH_REMOVE_IMAGE =
      "UPDATE " + TABLE_NAME + " " + """
      SET name = :name,
          description = :description,
          date_of_birth = :date_of_birth,
          sex = :sex,
          owner_id = :owner_id,
          parent1_id = :parent1_id,
          parent2_id = :parent2_id,
          image = NULL,
          image_content_type = NULL,
          image_version = NULL
      WHERE id = :id
      """;


  private final JdbcClient jdbcClient;

  @Autowired
  public HorseJdbcDao(JdbcClient jdbcClient) {
    this.jdbcClient = jdbcClient;
  }

  @Override
  public List<Horse> getAll() {
    LOG.trace("getAll()");
    return jdbcClient
        .sql(SQL_SELECT_ALL)
        .query(this::mapRowWithoutImage)
        .list();
  }

  @Override
  public List<Horse> search(HorseSearchDto searchParameters) {
    LOG.trace("search({})", searchParameters);
    List<String> conditions = new ArrayList<>();
    Map<String, Object> params = new HashMap<>();

    if (searchParameters.name() != null && !searchParameters.name().isBlank()) {
      conditions.add("UPPER(h.name) LIKE UPPER('%%' || :name || '%%')");
      params.put("name", searchParameters.name());
    }

    if (searchParameters.description() != null && !searchParameters.description().isBlank()) {
      conditions.add("UPPER(h.description) LIKE UPPER('%%' || :description || '%%')");
      params.put("description", searchParameters.description());
    }

    if (searchParameters.bornBefore() != null) {
      conditions.add("h.date_of_birth <= :bornBefore");
      params.put("bornBefore", searchParameters.bornBefore());
    }

    if (searchParameters.sex() != null) {
      conditions.add("h.sex = :sex");
      params.put("sex", searchParameters.sex().toString());
    }

    if (searchParameters.ownerName() != null && !searchParameters.ownerName().isBlank()) {
      conditions.add("UPPER(o.first_name || ' ' || o.last_name) LIKE UPPER('%%' || :ownerName || '%%')");
      params.put("ownerName", searchParameters.ownerName());
    }

    StringBuilder query = new StringBuilder(SQL_SEARCH_BASE);
    if (!conditions.isEmpty()) {
      query.append(" WHERE ").append(String.join(" AND ", conditions));
    }

    if (searchParameters.limit() != null) {
      query.append(" LIMIT :limit");
      params.put("limit", searchParameters.limit());
    }

    return jdbcClient
        .sql(query.toString())
        .params(params)
        .query(this::mapRowWithoutImage)
        .list();
  }

  @Override
  public Horse getById(long id) throws NotFoundException {
    LOG.trace("getById({})", id);
    List<Horse> horses = jdbcClient
        .sql(SQL_SELECT_BY_ID)
        .param("id", id)
        .query(this::mapRowWithoutImageWithMetadata)
        .list();

    if (horses.isEmpty()) {
      throw new NotFoundException("No horse with ID %d found".formatted(id));
    }
    if (horses.size() > 1) {
      // This should never happen!!
      throw new FatalException("Too many horses with ID %d found".formatted(id));
    }

    return horses.getFirst();
  }


  @Override
  public Horse create(HorseCreateDto horse) {
    LOG.trace("create({})", horse);

    GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
    byte[] image = null;
    String imageContentType = null;
    Long imageVersion = null;

    if (horse.image() != null && !horse.image().isEmpty()) {
      try {
        image = horse.image().getBytes();
      } catch (IOException e) {
        throw new FatalException("Could not read uploaded horse image", e);
      }
      imageContentType = horse.image().getContentType();
      imageVersion = System.currentTimeMillis();
    }

    int created = jdbcClient
        .sql(SQL_INSERT)
        .param("name", horse.name())
        .param("description", horse.description())
        .param("date_of_birth", horse.dateOfBirth())
        .param("sex", horse.sex().toString())
        .param("owner_id", horse.ownerId())
        .param("parent1_id", horse.parent1Id())
        .param("parent2_id", horse.parent2Id())
        .param("image", image)
        .param("image_content_type", imageContentType)
        .param("image_version", imageVersion)
        .update(keyHolder);

    if (created != 1) {
      throw new FatalException("%d horses inserted, expected exactly 1".formatted(created));
    }

    Number key = keyHolder.getKey();

    if (key == null) {
      throw new FatalException("No generated key returned for inserted horse.");
    }

    long generatedId = key.longValue();
    return new Horse(
        generatedId,
        horse.name(),
        horse.description(),
        horse.dateOfBirth(),
        horse.sex(),
        horse.ownerId(),
        horse.parent1Id(),
        horse.parent2Id(),
        image,
        imageContentType,
        imageVersion);
  }

  @Override
  public Horse getImageById(long id) throws NotFoundException {
    LOG.trace("getImageById({})", id);
    List<Horse> images = jdbcClient
        .sql(SQL_SELECT_IMAGE_BY_ID)
        .param("id", id)
        .query(this::mapImageRow)
        .list();

    if (images.isEmpty()) {
      throw new NotFoundException("No horse with ID %d found".formatted(id));
    }
    if (images.size() > 1) {
      throw new FatalException("Too many horses with ID %d found".formatted(id));
    }

    Horse horse = images.getFirst();
    if (horse.image() == null || horse.imageContentType() == null) {
      throw new NotFoundException("No image for horse with ID %d found".formatted(id));
    }
    return horse;
  }

  @Override
  public void deleteById(long id) throws NotFoundException {
    LOG.trace("deleteById({})", id);
    jdbcClient
        .sql(SQL_CLEAR_PARENT1_REFERENCES)
        .param("id", id)
        .update();
    jdbcClient
        .sql(SQL_CLEAR_PARENT2_REFERENCES)
        .param("id", id)
        .update();

    int deleted = jdbcClient
        .sql(SQL_DELETE_BY_ID)
        .param("id", id)
        .update();

    if (deleted == 0) {
      throw new NotFoundException("No horse with ID %d found".formatted(id));
    }
    if (deleted > 1) {
      throw new FatalException("%d horses deleted, expected exactly 1".formatted(deleted));
    }
  }

  @Override
  public Horse patch(long id, HorsePatchDto horse) throws NotFoundException {
    LOG.trace("patch({}, {})", id, horse);

    int updated;
    if (Boolean.TRUE.equals(horse.shouldDeleteImage())) {
      updated = jdbcClient
          .sql(SQL_PATCH_REMOVE_IMAGE)
          .param("id", id)
          .param("name", horse.name())
          .param("description", horse.description())
          .param("date_of_birth", horse.dateOfBirth())
          .param("sex", horse.sex().toString())
          .param("owner_id", horse.ownerId())
          .param("parent1_id", horse.parent1Id())
          .param("parent2_id", horse.parent2Id())
          .update();
    } else if (horse.image() != null && !horse.image().isEmpty()) {
      byte[] image;
      long imageVersion;
      try {
        image = horse.image().getBytes();
      } catch (IOException e) {
        throw new FatalException("Could not read uploaded horse image", e);
      }
      imageVersion = System.currentTimeMillis();

      updated = jdbcClient
          .sql(SQL_PATCH_WITH_IMAGE)
          .param("id", id)
          .param("name", horse.name())
          .param("description", horse.description())
          .param("date_of_birth", horse.dateOfBirth())
          .param("sex", horse.sex().toString())
          .param("owner_id", horse.ownerId())
          .param("parent1_id", horse.parent1Id())
          .param("parent2_id", horse.parent2Id())
          .param("image", image)
          .param("image_content_type", horse.image().getContentType())
          .param("image_version", imageVersion)
          .update();
    } else {
      updated = jdbcClient
          .sql(SQL_PATCH)
          .param("id", id)
          .param("name", horse.name())
          .param("description", horse.description())
          .param("date_of_birth", horse.dateOfBirth())
          .param("sex", horse.sex().toString())
          .param("owner_id", horse.ownerId())
          .param("parent1_id", horse.parent1Id())
          .param("parent2_id", horse.parent2Id())
          .update();
    }

    if (updated == 0) {
      throw new NotFoundException("No horse with ID %d found".formatted(id));
    }
    if (updated > 1) {
      throw new FatalException("%d horses updated, expected exactly 1".formatted(updated));
    }

    return getById(id);
  }


  private Horse mapRow(ResultSet result, int rownum) throws SQLException {
    return new Horse(
        result.getLong("id"),
        result.getString("name"),
        result.getString("description"),
        result.getDate("date_of_birth").toLocalDate(),
        Sex.valueOf(result.getString("sex")),
        result.getObject("owner_id", Long.class),
        result.getObject("parent1_id", Long.class),
        result.getObject("parent2_id", Long.class),
        result.getBytes("image"),
        result.getString("image_content_type"),
        result.getObject("image_version", Long.class));
  }

  private Horse mapRowWithoutImage(ResultSet result, int rownum) throws SQLException {
    return new Horse(
        result.getLong("id"),
        result.getString("name"),
        result.getString("description"),
        result.getDate("date_of_birth").toLocalDate(),
        Sex.valueOf(result.getString("sex")),
        result.getObject("owner_id", Long.class),
        result.getObject("parent1_id", Long.class),
        result.getObject("parent2_id", Long.class),
        null,
        null,
        null);
  }

  private Horse mapRowWithoutImageWithMetadata(ResultSet result, int rownum) throws SQLException {
    return new Horse(
        result.getLong("id"),
        result.getString("name"),
        result.getString("description"),
        result.getDate("date_of_birth").toLocalDate(),
        Sex.valueOf(result.getString("sex")),
        result.getObject("owner_id", Long.class),
        result.getObject("parent1_id", Long.class),
        result.getObject("parent2_id", Long.class),
        null,
        result.getString("image_content_type"),
        result.getObject("image_version", Long.class));
  }

  private Horse mapImageRow(ResultSet result, int rownum) throws SQLException {
    return new Horse(
        result.getLong("id"),
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        result.getBytes("image"),
        result.getString("image_content_type"),
        null);
  }
}
