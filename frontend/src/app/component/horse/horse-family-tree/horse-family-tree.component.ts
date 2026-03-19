import { HttpErrorResponse } from '@angular/common/http';
import { NgTemplateOutlet } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { combineLatest } from 'rxjs';
import { ConfirmDeleteDialogComponent } from 'src/app/component/confirm-delete-dialog/confirm-delete-dialog.component';
import { HorseFamilyTree } from 'src/app/dto/horse';
import { HorseService } from 'src/app/service/horse.service';

@Component({
  selector: 'app-horse-family-tree',
  templateUrl: './horse-family-tree.component.html',
  styleUrls: ['./horse-family-tree.component.scss'],
  imports: [
    FormsModule,
    RouterLink,
    NgTemplateOutlet,
    ConfirmDeleteDialogComponent
  ]
})
export class HorseFamilyTreeComponent implements OnInit {
  tree: HorseFamilyTree | null = null;
  horseForDeletion: HorseFamilyTree | undefined;
  bannerError: string | null = null;
  rootHorseId: number | undefined;
  generationInput: number | null = null;
  collapsedNodePaths = new Set<string>();

  constructor(
    private service: HorseService,
    private router: Router,
    private route: ActivatedRoute,
    private notification: ToastrService,
  ) {
  }

  public get heading(): string {
    return this.tree == null
      ? 'Family Tree'
      : `Family Tree of ${this.tree.name}`;
  }

  ngOnInit(): void {
    combineLatest([this.route.params, this.route.queryParams]).subscribe(([params, queryParams]) => {
      this.rootHorseId = this.parseIntegerParam(params['id']);
      this.generationInput = this.parseIntegerParam(queryParams['generations']) ?? null;

      if (typeof this.rootHorseId !== 'undefined') {
        this.loadFamilyTree(this.rootHorseId, this.generationInput);
      } else {
        this.notification.error('The requested horse does not have a valid ID.', 'Invalid Horse');
        this.router.navigate(['/horses']);
      }
    });
  }

  public hasParents(horse: HorseFamilyTree): boolean {
    return horse.parent1 != null || horse.parent2 != null;
  }

  public isCollapsed(nodePath: string): boolean {
    return this.collapsedNodePaths.has(nodePath);
  }

  public toggleCollapsed(nodePath: string): void {
    if (this.collapsedNodePaths.has(nodePath)) {
      this.collapsedNodePaths.delete(nodePath);
    } else {
      this.collapsedNodePaths.add(nodePath);
    }
  }

  public onApplyGenerations(): void {
    if (this.generationInput != null && (!Number.isInteger(this.generationInput) || this.generationInput < 1)) {
      this.notification.error('Max generations must be greater than 0.', 'Invalid Generations');
      return;
    }

    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: this.generationInput == null
        ? {}
        : {generations: this.generationInput}
    });
  }

  public deleteHorse(horse: HorseFamilyTree | undefined): void {
    if (!horse?.id) {
      return;
    }

    this.service.deleteById(horse.id)
      .subscribe({
        next: () => {
          this.notification.success(`Horse ${horse.name} successfully deleted.`, 'Successfully Deleted');
          this.horseForDeletion = undefined;
          if (horse.id === this.rootHorseId) {
            this.router.navigate(['/horses']);
            return;
          }
          if (typeof this.rootHorseId !== 'undefined') {
            this.loadFamilyTree(this.rootHorseId, this.generationInput);
          }
        },
        error: error => {
          console.error('Error deleting horse', error);
          this.notification.error(this.formatErrorMessage(error), 'Could Not Delete Horse');
          this.horseForDeletion = undefined;
        }
      });
  }

  private loadFamilyTree(id: number, generations: number | null): void {
    this.bannerError = null;
    this.collapsedNodePaths.clear();

    this.service.getFamilyTree(id, generations ?? undefined)
      .subscribe({
        next: tree => {
          this.tree = tree;
        },
        error: error => {
          console.error('Error loading family tree', error);
          this.tree = null;
          this.bannerError = this.formatErrorMessage(error);
          this.notification.error(this.bannerError, 'Could Not Load Family Tree');
          if (error.status === 404) {
            this.router.navigate(['/horses']);
          }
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

  private parseIntegerParam(value: string | null | undefined): number | undefined {
    if (value == null || value === '') {
      return undefined;
    }

    const parsed = Number(value);
    return Number.isInteger(parsed)
      ? parsed
      : undefined;
  }
}
