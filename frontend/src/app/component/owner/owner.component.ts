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
          this.bannerError = 'Could not fetch owners: ' + error.message;
          const errorMessage = error.status === 0
            ? 'Is the backend up?'
            : error.message.message;
          this.notification.error(errorMessage, 'Could Not Fetch Owners');
        }
      });
  }
}
