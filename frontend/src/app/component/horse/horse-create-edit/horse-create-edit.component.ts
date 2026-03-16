import {Component, OnInit} from '@angular/core';
import {HttpErrorResponse} from '@angular/common/http';
import {FormsModule, NgForm, NgModel} from '@angular/forms';
import {ActivatedRoute, Router} from '@angular/router';
import {ToastrService} from 'ngx-toastr';
import {map, Observable, of} from 'rxjs';
import {AutocompleteComponent} from 'src/app/component/autocomplete/autocomplete.component';
import {Horse, convertFromHorseToCreate, convertFromHorseToPatch} from 'src/app/dto/horse';
import {Owner} from 'src/app/dto/owner';
import {Sex} from 'src/app/dto/sex';
import {environment} from 'src/environments/environment';
import {HorseService} from 'src/app/service/horse.service';
import {OwnerService} from 'src/app/service/owner.service';

export enum HorseCreateEditMode {
  create,
  edit,
};

@Component({
  selector: 'app-horse-create-edit',
  templateUrl: './horse-create-edit.component.html',
  imports: [
    FormsModule,
    AutocompleteComponent,
    FormsModule
  ],
  styleUrls: ['./horse-create-edit.component.scss']
})
export class HorseCreateEditComponent implements OnInit {
  mode: HorseCreateEditMode = HorseCreateEditMode.create;
  shouldDeleteImage = false;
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
    switch (this.mode) {
      case HorseCreateEditMode.create:
        return 'Create New Horse';
      case HorseCreateEditMode.edit:
        return 'Edit Horse';
      default:
        return '?';
    }
  }

  public get submitButtonText(): string {
    switch (this.mode) {
      case HorseCreateEditMode.create:
        return 'Create';
      case HorseCreateEditMode.edit:
        return 'Save Changes';
      default:
        return '?';
    }
  }

  get modeIsCreate(): boolean {
    return this.mode === HorseCreateEditMode.create;
  }

  public get imagePreviewUrl(): string | null {
    if (!this.horse.imageUrl) {
      return null;
    }
    return this.horse.imageUrl.startsWith('http')
      ? this.horse.imageUrl
      : `${environment.backendUrl}${this.horse.imageUrl}`;
  }


  private get modeActionFinished(): string {
    switch (this.mode) {
      case HorseCreateEditMode.create:
        return 'created';
      case HorseCreateEditMode.edit:
        return 'updated';
      default:
        return '?';
    }
  }

  private get modeActionFailed(): string {
    switch (this.mode) {
      case HorseCreateEditMode.create:
        return 'Create';
      case HorseCreateEditMode.edit:
        return 'Update';
      default:
        return '?';
    }
  }

  ownerSuggestions = (input: string) => (input === '')
    ? of([])
    : this.ownerService.searchByName(input, 5);

  parent1Suggestions = (input: string) => this.parentSuggestions(input, this.horse.parent2?.id);

  parent2Suggestions = (input: string) => this.parentSuggestions(input, this.horse.parent1?.id);

  ngOnInit(): void {
    this.mode = this.route.snapshot.data['mode'] ?? HorseCreateEditMode.create;
    this.route.params.subscribe(params => {
      this.horse.id = params['id'] ? Number(params['id']) : undefined;
      if (this.mode === HorseCreateEditMode.edit && typeof this.horse.id !== 'undefined') {
        this.loadHorseForEdit(this.horse.id);
      }
    });
  }

  public dynamicCssClassesForInput(input: NgModel): any {
    return {
      'is-invalid': !input.valid && !input.pristine,
    };
  }

  public formatOwnerName(owner: Owner | null | undefined): string {
    return (owner == null)
      ? ''
      : `${owner.firstName} ${owner.lastName}`;
  }

  public formatParentName(horse: Horse | null | undefined): string {
    return (horse == null)
      ? ''
      : `${horse.name} (${horse.dateOfBirth})`;
  }


  public onSubmit(form: NgForm): void {
    console.log('is form valid?', form.valid, this.horse);
    if (form.valid) {
      if (this.horse.description === '') {
        delete this.horse.description;
      }
      let observable: Observable<Horse>;
      switch (this.mode) {
        case HorseCreateEditMode.create:
          observable = this.service.create(
            convertFromHorseToCreate(this.horse)
          );
          break;
        case HorseCreateEditMode.edit:
          if (typeof this.horse.id === 'undefined') {
            console.error('Cannot patch horse without id', this.horse);
            return;
          }
          observable = this.service.patch(
            this.horse.id,
            convertFromHorseToPatch(this.horse, this.shouldDeleteImage)
          );
          break;
        default:
          console.error('Unknown HorseCreateEditMode', this.mode);
          return;
      }
      observable.subscribe({
        next: data => {
          this.notification.success(`Horse ${this.horse.name} successfully ${this.modeActionFinished}.`);
          this.router.navigate(['/horses']);
        },
        error: error => {
          console.error('Error creating horse', error);
          this.notification.error(this.formatErrorMessage(error), `Could Not ${this.modeActionFailed} Horse`);
        }
      });
    }
  }

  public onFileSelected(event: Event) {
    let files = (event.target as HTMLInputElement).files;

    if (files && files.length > 0) {
      this.horse.image = files[0];
      this.shouldDeleteImage = false;
    } else {
      this.horse.image = undefined;
    }
  }

  public onDeleteImageChange(): void {
    if (this.shouldDeleteImage) {
      this.horse.image = undefined;
    }
  }

  private loadHorseForEdit(id: number): void {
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

  private parentSuggestions(input: string, otherParentId: number | undefined): Observable<Horse[]> {
    if (input === '') {
      return of([]);
    }

    return this.service.search({
      name: input,
      limit: 5
    }).pipe(
      map(horses => horses.filter(horse =>
        horse.id !== this.horse.id
        && horse.id !== otherParentId
      ))
    );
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
