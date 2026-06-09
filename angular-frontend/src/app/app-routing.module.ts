import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LoginComponent } from './pages/login/login.component';
import { RegisterComponent } from './pages/register/register.component';
import { CatalogsComponent } from './pages/catalogs/catalogs.component';
import { CreateCatalogComponent } from './pages/create-catalog/create-catalog.component';

const routes: Routes = [
  { path: '', component: CatalogsComponent },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'catalogs', component: CatalogsComponent },
  { path: 'create-catalog', component: CreateCatalogComponent },
  { path: '**', redirectTo: '' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes, { scrollPositionRestoration: 'enabled' })],
  exports: [RouterModule]
})
export class AppRoutingModule {}
