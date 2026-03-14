import { Component, OnInit } from '@angular/core';
import {HttpErrorResponse} from "@angular/common/http";
import {ActivatedRoute} from "@angular/router";
import {Router} from "@angular/router";
import {FormsModule, NgForm, NgModel} from "@angular/forms";
import {ToastrService} from "ngx-toastr";
import {Owner} from "../../../dto/owner";
import {OwnerService} from "../../../service/owner.service";

export enum OwnerCreateEditMode {
  create,
  edit,
};

@Component({
  selector: 'app-owner-create-edit',
  imports: [
    FormsModule
  ],
  templateUrl: './owner-create-edit.component.html',
  styleUrls: ['./owner-create-edit.component.scss'],
})
export class OwnerCreateEditComponent implements OnInit {
  owner: Owner = {
    id: undefined,
    email: undefined,
    lastName: '',
    firstName: ''
  };

  mode: OwnerCreateEditMode = OwnerCreateEditMode.create;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private service: OwnerService,
    private notification: ToastrService,
  ) {
  }

  ngOnInit(): void {
    this.mode = this.route.snapshot.data['mode'] ?? OwnerCreateEditMode.create;
  }

  public get heading(): string {
    switch (this.mode) {
      case OwnerCreateEditMode.create:
        return 'Create New Owner';
      case OwnerCreateEditMode.edit:
        return 'Edit Owner';
      default:
        return '?';
    }
  }

  public get submitButtonText(): string {
    switch (this.mode) {
      case OwnerCreateEditMode.create:
        return 'Create';
      case OwnerCreateEditMode.edit:
        return 'Save Changes';
      default:
        return '?';
    }
  }

  public dynamicCssClassesForInput(input: NgModel): any {
    return {
      'is-invalid': !input.valid && !input.pristine,
    };
  }

  public onSubmit(form: NgForm): void {
    if (!form.valid) {
      return;
    }

    if (this.owner.email === '') {
      delete this.owner.email;
    }

    switch (this.mode) {
      case OwnerCreateEditMode.create:
        this.service.create({
          firstName: this.owner.firstName,
          lastName: this.owner.lastName,
          email: this.owner.email,
        }).subscribe({
          next: () => {
            this.notification.success(
              `Owner ${this.owner.firstName} ${this.owner.lastName} successfully created.`
            );
            this.router.navigate(['/owners']);
          },
          error: error => {
            console.error('Error creating owner', error);
            this.notification.error(this.formatErrorMessage(error), 'Could Not Create Owner');
          }
        });
        break;
      case OwnerCreateEditMode.edit:
        console.error('Owner edit mode is not implemented yet', this.owner);
        break;
      default:
        console.error('Unknown OwnerCreateEditMode', this.mode);
    }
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
