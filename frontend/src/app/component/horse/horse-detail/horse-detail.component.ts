import { HttpErrorResponse } from '@angular/common/http';
import {Component, OnInit} from '@angular/core';
import {FormsModule, NgForm, NgModel} from '@angular/forms';
import {ActivatedRoute, Router, RouterLink} from '@angular/router';
import {ToastrService} from 'ngx-toastr';
import {of} from 'rxjs';
import { ConfirmDeleteDialogComponent } from 'src/app/component/confirm-delete-dialog/confirm-delete-dialog.component';
import {Horse} from 'src/app/dto/horse';
import {Owner} from 'src/app/dto/owner';
import {Sex} from 'src/app/dto/sex';
import {environment} from 'src/environments/environment';
import {HorseService} from 'src/app/service/horse.service';
import {OwnerService} from 'src/app/service/owner.service';

@Component({
  selector: 'app-horse-detail',
  templateUrl: './horse-detail.component.html',
  imports: [
    FormsModule,
    RouterLink,
    ConfirmDeleteDialogComponent
  ],
  styleUrls: ['./horse-detail.component.scss']
})
export class HorseDetailComponent implements OnInit {
  shouldDeleteImage = false;
  horseForDeletion: Horse | undefined;
  horse: Horse = {
    id: undefined,
    name: '',
    description: '',
    dateOfBirth: '',
    sex: Sex.female,
    image: undefined,
    imageUrl: undefined,
  };

  constructor(
    private service: HorseService,
    private ownerService: OwnerService,
    private router: Router,
    private route: ActivatedRoute,
    private notification: ToastrService,
  ) {
  }

  public get heading(): string {
    return "View " + this.horse.name;
  }

  public get imagePreviewUrl(): string | null {
    if (!this.horse.imageUrl) {
      return null;
    }
    return this.horse.imageUrl.startsWith('http')
      ? this.horse.imageUrl
      : `${environment.backendUrl}${this.horse.imageUrl}`;
  }

  ownerSuggestions = (input: string) => (input === '')
    ? of([])
    : this.ownerService.searchByName(input, 5);

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      this.horse.id = params['id'] ? Number(params['id']) : undefined;
      if (typeof this.horse.id !== 'undefined') {
        this.loadHorse(this.horse.id);
      }
    });
  }

  public formatOwnerName(owner: Owner | null | undefined): string {
    return (owner == null)
      ? ''
      : `${owner.firstName} ${owner.lastName}`;
  }

  deleteHorse(horse: Horse | undefined): void {
    if (!horse?.id) {
      return;
    }

    this.service.deleteById(horse.id)
      .subscribe({
        next: () => {
          this.notification.success(`Horse ${horse.name} successfully deleted.`, 'Successfully Deleted');
          this.horseForDeletion = undefined;
          this.router.navigate(['/horses']);
        },
        error: error => {
          console.error('Error deleting horse', error);
          this.notification.error(this.formatErrorMessage(error), 'Could Not Delete Horse');
          this.horseForDeletion = undefined;
        }
      });
  }

  private loadHorse(id: number): void {
    this.service.getById(id).subscribe({
      next: horse => {
        this.shouldDeleteImage = false;
        this.horse = {
          ...horse,
          image: undefined,
        };
      },
      error: error => {
        console.error('Error loading horse for edit', error);
        this.notification.error('Could not load horse for editing.', 'Loading Failed');
        this.router.navigate(['/horses']);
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

}
