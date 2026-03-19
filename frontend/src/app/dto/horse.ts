import {Owner} from './owner';
import {Sex} from './sex';

/* In this template we use strings for representating date fields because
 * date input fields provide their value as ISO-formatted string and
 * the backend both expects and delivers the date also in this format.
 * Parsing and formatting of the date is therefore almost never necessary.
 */

export interface Horse {
  id?: number;
  name: string;
  description?: string;
  dateOfBirth: string; // See above comment for why this is a string
  sex: Sex;
  owner?: Owner;
  parent1?: Horse;
  parent2?: Horse;
  image?: File;
  imageUrl?: string;
}

export interface HorseFamilyTree {
  id: number;
  name: string;
  dateOfBirth: string;
  parent1?: HorseFamilyTree;
  parent2?: HorseFamilyTree;
}

export interface HorseSearch {
  name?: string;
  description?: string;
  bornBefore?: string;
  sex?: Sex;
  ownerName?: string;
  limit?: number;
}

export interface HorseCreate {
  name: string;
  description?: string;
  dateOfBirth: string;
  sex: Sex;
  ownerId?: number;
  parent1Id?: number;
  parent2Id?: number;
  image?: File;
}

export interface HorsePatch {
  name: string;
  description?: string;
  dateOfBirth: string;
  sex: Sex;
  ownerId?: number;
  parent1Id?: number;
  parent2Id?: number;
  image?: File;
  shouldDeleteImage: boolean;
}

export function convertFromHorseToCreate(horse: Horse): HorseCreate {
  return {
    name: horse.name,
    description: horse.description,
    dateOfBirth: horse.dateOfBirth,
    sex: horse.sex,
    ownerId: horse.owner?.id,
    parent1Id: horse.parent1?.id,
    parent2Id: horse.parent2?.id,
    image: horse.image,
  };
}

export function convertFromHorseToPatch(horse: Horse, shouldDeleteImage: boolean): HorsePatch {
  return {
    name: horse.name,
    description: horse.description,
    dateOfBirth: horse.dateOfBirth,
    sex: horse.sex,
    ownerId: horse.owner?.id,
    parent1Id: horse.parent1?.id,
    parent2Id: horse.parent2?.id,
    image: horse.image,
    shouldDeleteImage: shouldDeleteImage,
  };
}
