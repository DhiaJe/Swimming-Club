import { Routes } from '@angular/router';
import { DashboardComponent } from './pages/dashboard/dashboard.component';
import { SwimmersComponent } from './pages/swimmers/swimmers.component';
import { CoachesComponent } from './pages/coaches/coaches.component';
import { CompetitionsComponent } from './pages/competitions/competitions.component';
import { SessionsComponent } from './pages/sessions/sessions.component';
import { ChatComponent } from './pages/chat/chat.component';
import { PoolMapComponent } from './pages/pool-map/pool-map.component';
import { PoolPrototypeComponent } from './pages/pool-prototype/pool-prototype.component';
import { LoginComponent } from './pages/login/login.component';
import { RegisterComponent } from './pages/register/register.component';
import { NewsComponent } from './pages/news/news.component';
import { AccessDeniedComponent } from './pages/access-denied/access-denied.component';
import { AuthGuard } from './guards/auth.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'access-denied', component: AccessDeniedComponent },

  // Routes protégées - Accessible par tous les utilisateurs authentifiés
  { path: 'dashboard', component: DashboardComponent, canActivate: [AuthGuard] },
  { path: 'swimmers', component: SwimmersComponent, canActivate: [AuthGuard] },
  { path: 'news', component: NewsComponent, canActivate: [AuthGuard] },
  { path: 'chat', component: ChatComponent, canActivate: [AuthGuard] },

  // Routes pour COACH et ADMIN
  {
    path: 'coaches',
    component: CoachesComponent,
    canActivate: [AuthGuard],
    data: { roles: ['ADMIN', 'COACH'] }
  },
  {
    path: 'sessions',
    component: SessionsComponent,
    canActivate: [AuthGuard],
    data: { roles: ['ADMIN', 'COACH'] }
  },

  // Routes ADMIN ONLY
  {
    path: 'competitions',
    component: CompetitionsComponent,
    canActivate: [AuthGuard],
    data: { roles: ['ADMIN'] }
  },
  {
    path: 'pool-map',
    component: PoolMapComponent,
    canActivate: [AuthGuard],
    data: { roles: ['ADMIN'] }
  },
  {
    path: 'pool-prototype',
    component: PoolPrototypeComponent,
    canActivate: [AuthGuard],
    data: { roles: ['ADMIN'] }
  }
];
