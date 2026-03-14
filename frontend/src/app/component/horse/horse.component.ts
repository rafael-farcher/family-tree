import { Component, OnInit } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { AutocompleteComponent } from 'src/app/component/autocomplete/autocomplete.component';
import { HorseService } from 'src/app/service/horse.service';
import { Horse, HorseSearch } from 'src/app/dto/horse';
import { Owner } from 'src/app/dto/owner';
import { ConfirmDeleteDialogComponent } from 'src/app/component/confirm-delete-dialog/confirm-delete-dialog.component';
import { OwnerService } from 'src/app/service/owner.service';
import { map, of } from 'rxjs';

@Component({
  selector: 'app-horse',
  templateUrl: './horse.component.html',
  imports: [
    RouterLink,
    FormsModule,
    AutocompleteComponent,
    ConfirmDeleteDialogComponent
],
  styleUrls: ['./horse.component.scss']
})
export class HorseComponent implements OnInit {
  horses: Horse[] = [];
  bannerError: string | null = null;
  horseForDeletion: Horse | undefined;
  search: HorseSearch = {};

  constructor(
    private service: HorseService,
    private ownerService: OwnerService,
    private notification: ToastrService,
  ) { }

  ngOnInit(): void {
    this.reloadHorses();
  }

  reloadHorses() {
    const request = this.isSearchEmpty()
      ? this.service.getAll()
      : this.service.search(this.search);
    const failureTitle = this.isSearchEmpty()
      ? 'Could Not Fetch Horses'
      : 'Could Not Search Horses';

    request.subscribe({
      next: data => {
        this.horses = data;
      },
      error: error => {
        console.error('Error fetching horses', error);
        this.bannerError = 'Could not fetch horses: ' + error.message;
        const errorMessage = error.status === 0
          ? 'Is the backend up?'
          : error.message.message;
        this.notification.error(errorMessage, failureTitle);
      }
    });
  }

  ownerSuggestions = (input: string) => (input === '')
    ? of([])
    : this.ownerService.searchByName(input, 5).pipe(
        map(owners => owners.map(owner => `${owner.firstName} ${owner.lastName}`))
      );

  ownerName(owner: Owner | null): string {
    return owner
      ? `${owner.firstName} ${owner.lastName}`
      : '';
  }

  formatOwnerNameInput(ownerName: string | null | undefined): string {
    return ownerName ?? '';
  }

  dateOfBirthAsLocaleDate(horse: Horse): string {
    return new Date(horse.dateOfBirth).toLocaleDateString();
  }

  onSearch(): void {
    this.reloadHorses();
  }

  deleteHorse(horse: Horse | undefined) {
    if (!horse?.id) {
      return;
    }

    this.service.deleteById(horse.id)
      .subscribe({
        next: () => {
          this.notification.success(`Horse ${horse.name} successfully deleted.`, 'Successfully Deleted');
          this.horses = this.horses.filter(candidate => candidate.id !== horse.id);
          this.horseForDeletion = undefined;
        },
        error: error => {
          console.error('Error deleting horse', error);
          this.notification.error(this.formatErrorMessage(error), 'Could Not Delete Horse');
          this.horseForDeletion = undefined;
        }
      });
  }

  private formatErrorMessage(error: HttpErrorResponse): string {
    if (error.status === 0) {
      return 'Is the backend up?';
    }

    if (typeof error.error?.message === 'string') {
      const details = Array.isArray(error.error?.errors) && error.error.errors.length > 0
        ? ` ${error.error.errors.join(' ')}`
        : '';
      return `${error.error.message}${details}`;
    }

    if (typeof error.message === 'string' && error.message.length > 0) {
      return error.message;
    }

    return 'An unexpected error occurred.';
  }

  private isSearchEmpty(): boolean {
    return (!this.search.name || this.search.name.trim().length === 0)
      && (!this.search.description || this.search.description.trim().length === 0)
      && (!this.search.bornBefore || this.search.bornBefore.trim().length === 0)
      && !this.search.sex
      && (!this.search.ownerName || this.search.ownerName.trim().length === 0)
      && typeof this.search.limit !== 'number';
  }
}
