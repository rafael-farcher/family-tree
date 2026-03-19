import {Routes} from '@angular/router';
import {HorseCreateEditComponent, HorseCreateEditMode} from './component/horse/horse-create-edit/horse-create-edit.component';
import {HorseDetailComponent} from './component/horse/horse-detail/horse-detail.component';
import {HorseFamilyTreeComponent} from './component/horse/horse-family-tree/horse-family-tree.component';
import {HorseComponent} from './component/horse/horse.component';
import {OwnerComponent} from "./component/owner/owner.component";
import {
  OwnerCreateEditComponent,
  OwnerCreateEditMode
} from "./component/owner/owner-create-edit/owner-create-edit.component";

export const routes: Routes = [
  {path: 'horses', children: [
    {path: '', component: HorseComponent},
    {path: 'create', component: HorseCreateEditComponent, data: {mode: HorseCreateEditMode.create}},
    {path: ':id/edit', component: HorseCreateEditComponent, data: {mode: HorseCreateEditMode.edit}},
    {path: ':id/familytree', component: HorseFamilyTreeComponent},
    {path: ':id', component: HorseDetailComponent},
  ]},
  {path: 'owners', children: [
      {path: '', component: OwnerComponent},
      {path: 'create', component: OwnerCreateEditComponent, data: {mode: OwnerCreateEditMode.create}},
    ]},
  {path: '**', redirectTo: 'horses'},
];
