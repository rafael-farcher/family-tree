package at.ac.tuwien.sepr.assignment.individual.service.impl;

import at.ac.tuwien.sepr.assignment.individual.dto.HorseCreateDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseDetailDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseFamilyTreeDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseImageDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseListDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorsePatchDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseSearchDto;
import at.ac.tuwien.sepr.assignment.individual.dto.OwnerDto;
import at.ac.tuwien.sepr.assignment.individual.entity.Horse;
import at.ac.tuwien.sepr.assignment.individual.exception.ConflictException;
import at.ac.tuwien.sepr.assignment.individual.exception.FatalException;
import at.ac.tuwien.sepr.assignment.individual.exception.NotFoundException;
import at.ac.tuwien.sepr.assignment.individual.exception.ValidationException;
import at.ac.tuwien.sepr.assignment.individual.mapper.HorseMapper;
import at.ac.tuwien.sepr.assignment.individual.persistence.HorseDao;
import at.ac.tuwien.sepr.assignment.individual.service.HorseService;
import at.ac.tuwien.sepr.assignment.individual.service.OwnerService;
import java.lang.invoke.MethodHandles;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of {@link HorseService} for handling image storage and retrieval.
 */
@Service
public class HorseServiceImpl implements HorseService {
  private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
  private final HorseDao dao;
  private final HorseMapper mapper;
  private final HorseValidator validator;
  private final OwnerService ownerService;


  @Autowired
  public HorseServiceImpl(HorseDao dao,
                          HorseMapper mapper,
                          HorseValidator validator,
                          OwnerService ownerService) {
    this.dao = dao;
    this.mapper = mapper;
    this.validator = validator;
    this.ownerService = ownerService;
  }

  @Override
  public Stream<HorseListDto> allHorses() {
    LOG.trace("allHorses()");
    var horses = dao.getAll();
    var ownerIds = horses.stream()
        .map(Horse::ownerId)
        .filter(Objects::nonNull)
        .collect(Collectors.toUnmodifiableSet());
    Map<Long, OwnerDto> ownerMap;
    try {
      ownerMap = ownerService.getAllById(ownerIds);
    } catch (NotFoundException e) {
      throw new FatalException("Horse, that is already persisted, refers to non-existing owner", e);
    }
    return horses.stream()
        .map(horse -> mapper.entityToListDto(horse, ownerMap));
  }

  @Override
  public Stream<HorseListDto> search(HorseSearchDto searchParameters) throws ValidationException {
    LOG.trace("search({})", searchParameters);
    validator.validateSearch(searchParameters);
    var horses = dao.search(searchParameters);
    var ownerIds = horses.stream()
        .map(Horse::ownerId)
        .filter(Objects::nonNull)
        .collect(Collectors.toUnmodifiableSet());
    Map<Long, OwnerDto> ownerMap;
    try {
      ownerMap = ownerService.getAllById(ownerIds);
    } catch (NotFoundException e) {
      throw new FatalException("Horse, that is already persisted, refers to non-existing owner", e);
    }
    return horses.stream()
        .map(horse -> mapper.entityToListDto(horse, ownerMap));
  }

  @Override
  public HorseDetailDto create(
      HorseCreateDto horse
  ) throws ValidationException, ConflictException {
    LOG.trace("create({})", horse);
    validator.validateForCreate(horse);
    var newHorse = dao.create(
        horse
    );
    var parentMap = parentMapForHorse(newHorse);
    var ownerMap = ownerMapForHorseAndParents(newHorse, parentMap);
    return mapper.entityToDetailDto(
        newHorse,
        ownerMap,
        parentMap);
  }

  @Override
  public HorseDetailDto getById(long id) throws NotFoundException {
    LOG.trace("details({})", id);
    Horse horse = dao.getById(id);
    var parentMap = parentMapForHorse(horse);
    return mapper.entityToDetailDto(
        horse,
        ownerMapForHorseAndParents(horse, parentMap),
        parentMap);
  }

  @Override
  public HorseImageDto getImageById(long id) throws NotFoundException {
    LOG.trace("getImageById({})", id);
    return mapper.entityToImageDto(dao.getImageById(id));
  }

  @Override
  public HorseFamilyTreeDto getFamilyTree(long id, Integer generations) throws NotFoundException, ValidationException {
    LOG.trace("getFamilyTree({}, {})", id, generations);
    validator.validateFamilyTreeGenerations(generations);
    return familyTreeForHorse(id, generations, new HashMap<>(), new HashSet<>());
  }

  @Override
  @Transactional
  public void deleteById(long id) throws NotFoundException {
    LOG.trace("deleteById({})", id);
    dao.deleteById(id);
  }

  @Override
  public HorseDetailDto patch(long id, HorsePatchDto horse) throws ValidationException, ConflictException, NotFoundException {
    LOG.trace("patch({}, {})", id, horse);
    dao.getById(id);
    validator.validateForPatch(id, horse);
    var patchedHorse = dao.patch(id, horse);
    var parentMap = parentMapForHorse(patchedHorse);
    return mapper.entityToDetailDto(
        patchedHorse,
        ownerMapForHorseAndParents(patchedHorse, parentMap),
        parentMap);
  }

  private HorseFamilyTreeDto familyTreeForHorse(long horseId, Integer generations, Map<Long, Horse> horseCache, Set<Long> visitedHorseIds)
      throws NotFoundException {
    if (!visitedHorseIds.add(horseId)) {
      throw new FatalException("Horse family tree contains a cycle at horse %d".formatted(horseId));
    }

    Horse horse = horseByIdCached(horseId, horseCache);

    if (generations != null && generations <= 1) {
      return mapper.entityToFamilyTreeDto(horse, null, null);
    }

    Integer remainingGenerations = generations == null ? null : generations - 1;
    HorseFamilyTreeDto parent1 = horse.parent1Id() == null
        ? null
        : familyTreeForHorse(horse.parent1Id(), remainingGenerations, horseCache, new HashSet<>(visitedHorseIds));
    HorseFamilyTreeDto parent2 = horse.parent2Id() == null
        ? null
        : familyTreeForHorse(horse.parent2Id(), remainingGenerations, horseCache, new HashSet<>(visitedHorseIds));

    return mapper.entityToFamilyTreeDto(horse, parent1, parent2);
  }

  private Horse horseByIdCached(long horseId, Map<Long, Horse> horseCache) throws NotFoundException {
    Horse cachedHorse = horseCache.get(horseId);
    if (cachedHorse != null) {
      return cachedHorse;
    }

    Horse loadedHorse = dao.getById(horseId);
    horseCache.put(horseId, loadedHorse);
    return loadedHorse;
  }


  private Map<Long, Horse> parentMapForHorse(Horse horse) {
    Map<Long, Horse> parents = new HashMap<>();
    if (horse.parent1Id() != null) {
      parents.put(horse.parent1Id(), getExistingParent(horse.parent1Id()));
    }
    if (horse.parent2Id() != null) {
      parents.put(horse.parent2Id(), getExistingParent(horse.parent2Id()));
    }
    return Map.copyOf(parents);
  }

  private Horse getExistingParent(Long parentId) {
    try {
      return dao.getById(parentId);
    } catch (NotFoundException e) {
      throw new FatalException("Parent %d referenced by horse not found".formatted(parentId), e);
    }
  }

  private Map<Long, OwnerDto> ownerMapForHorseAndParents(Horse horse, Map<Long, Horse> parents) {
    Set<Long> ownerIds = new HashSet<>();
    if (horse.ownerId() != null) {
      ownerIds.add(horse.ownerId());
    }
    for (Horse parent : parents.values()) {
      if (parent.ownerId() != null) {
        ownerIds.add(parent.ownerId());
      }
    }
    if (ownerIds.isEmpty()) {
      return Collections.emptyMap();
    }
    try {
      return ownerService.getAllById(ownerIds);
    } catch (NotFoundException e) {
      throw new FatalException("Horse, that is already persisted, refers to non-existing owner", e);
    }
  }

}
