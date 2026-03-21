import { HttpErrorResponse } from '@angular/common/http';
import { Component } from '@angular/core';
import {AutocompleteComponent} from "../autocomplete/autocomplete.component";
import {ConfirmDeleteDialogComponent} from "../confirm-delete-dialog/confirm-delete-dialog.component";
import {FormsModule} from "@angular/forms";
import {RouterLink} from "@angular/router";
import {ToastrService} from "ngx-toastr";
import {OwnerService} from "../../service/owner.service";
import {Owner} from "../../dto/owner";

@Component({
  selector: 'app-owner',
  imports: [
    AutocompleteComponent,
    ConfirmDeleteDialogComponent,
    FormsModule,
    RouterLink
  ],
  templateUrl: './owner.component.html',
  styleUrl: './owner.component.scss',
})
export class OwnerComponent {
  owners: Owner[] = [];
  bannerError: string | null = null;

  constructor(
    private service: OwnerService,
    private notification: ToastrService,
  ) { }

  ngOnInit(): void {
    this.reloadOwners();
  }

  reloadOwners() {
    this.service.getAll()
      .subscribe({
        next: data => {
          this.owners = data;
        },
        error: error => {
          console.error('Error fetching owners', error);
          const errorMessage = this.formatErrorMessage(error);
          this.bannerError = errorMessage;
          this.notification.error(errorMessage, 'Could Not Fetch Owners');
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
