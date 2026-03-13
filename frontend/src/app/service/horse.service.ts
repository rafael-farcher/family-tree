import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import { Horse, HorseCreate, HorsePatch } from '../dto/horse';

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
   * Get a single horse by its ID.
   *
   * @param id the horse ID
   * @return an Observable for the requested horse
   */
  getById(id: number): Observable<Horse> {
    return this.http.get<Horse>(`${baseUri}/${id}`);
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
