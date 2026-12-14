import { Routes } from '@angular/router';
import { DashboardComponent } from './dashboard/dashboard.component';
import { ShopComponent } from './shop/shop.component';

export const routes: Routes = [
  { path: '', component: DashboardComponent },
  { path: 'shop', component: ShopComponent },
  { path: '**', redirectTo: '' }
];
