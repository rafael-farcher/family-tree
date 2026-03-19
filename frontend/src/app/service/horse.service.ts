import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import { Horse, HorseCreate, HorseFamilyTree, HorsePatch, HorseSearch } from '../dto/horse';

const baseUri = environment.backendUrl + '/horses';

@Injectable({
  providedIn: 'root'
})
export class HorseService {

  constructor(
    private http: HttpClient
  ) { }

  /**
   * Get all horses stored in the system
   *
   * @return observable list of found horses.
   */
  getAll(): Observable<Horse[]> {
    return this.http.get<Horse[]>(baseUri);
  }

  /**
   * Search for horses matching the given criteria.
   *
   * @param search the search criteria
   * @return observable list of found horses.
   */
  search(search: HorseSearch): Observable<Horse[]> {
    let params = new HttpParams();

    if (search.name && search.name.trim().length > 0) {
      params = params.set('name', search.name.trim());
    }
    if (search.description && search.description.trim().length > 0) {
      params = params.set('description', search.description.trim());
    }
    if (search.bornBefore && search.bornBefore.trim().length > 0) {
      params = params.set('bornBefore', search.bornBefore.trim());
    }
    if (search.sex) {
      params = params.set('sex', search.sex);
    }
    if (search.ownerName && search.ownerName.trim().length > 0) {
      params = params.set('ownerName', search.ownerName.trim());
    }
    if (typeof search.limit === 'number') {
      params = params.set('limit', String(search.limit));
    }

    return this.http.get<Horse[]>(baseUri, { params });
  }

  /**
   * Get a single horse by its ID.
   *
   * @param id the horse ID
   * @return an Observable for the requested horse
   */
  getById(id: number): Observable<Horse> {
    return this.http.get<Horse>(`${baseUri}/${id}`);
  }

  /**
   * Get the family tree of a horse.
   *
   * @param id the root horse ID
   * @param generations the maximum number of generations to include
   * @return an Observable for the requested family tree
   */
  getFamilyTree(id: number, generations?: number): Observable<HorseFamilyTree> {
    let params = new HttpParams();

    if (typeof generations === 'number') {
      params = params.set('generations', String(generations));
    }

    return this.http.get<HorseFamilyTree>(`${baseUri}/${id}/familytree`, { params });
  }


  /**
   * Create a new horse in the system.
   *
   * @param horse the data for the horse that should be created
   * @return an Observable for the created horse
   */
  create(horse: HorseCreate
  ): Observable<Horse> {
    const formData = new FormData();

    formData.append("name", horse.name);
    formData.append("dateOfBirth", horse.dateOfBirth);
    formData.append("sex", horse.sex);

    if (horse.description) {
      formData.append("description", horse.description);
    }

    if (horse.ownerId) {
      formData.append("ownerId", horse.ownerId.toString());
    }

    if (horse.parent1Id) {
      formData.append("parent1Id", horse.parent1Id.toString());
    }

    if (horse.parent2Id) {
      formData.append("parent2Id", horse.parent2Id.toString());
    }

    if (horse.image) {
      formData.append("image", horse.image);
    }

    return this.http.post<Horse>(
      baseUri,
      formData
    );
  }

  /**
   * Patch a horse in the system.
   *
   * @param horse the data for how the horse data is patched
   * @return an Observable for the patched horse
   */
  patch(id: number, horse: HorsePatch): Observable<Horse> {
    const formData = new FormData();

    formData.append("name", horse.name);
    formData.append("dateOfBirth", horse.dateOfBirth);
    formData.append("sex", horse.sex);
    formData.append("shouldDeleteImage", horse.shouldDeleteImage.toString());

    if (horse.description) {
      formData.append("description", horse.description);
    }

    if (horse.ownerId) {
      formData.append("ownerId", horse.ownerId.toString());
    }

    if (horse.parent1Id) {
      formData.append("parent1Id", horse.parent1Id.toString());
    }

    if (horse.parent2Id) {
      formData.append("parent2Id", horse.parent2Id.toString());
    }

    if (horse.image) {
      formData.append("image", horse.image);
    }

    return this.http.patch<Horse>(
      `${baseUri}/${id}`,
      formData
    );
  }

  /**
   * Delete a horse by its ID.
   *
   * @param id the horse ID
   * @return an Observable that completes when the horse was deleted
   */
  deleteById(id: number): Observable<void> {
    return this.http.delete<void>(`${baseUri}/${id}`);
  }
}
