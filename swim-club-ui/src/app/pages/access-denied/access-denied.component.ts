import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-access-denied',
  standalone: true,
  imports: [RouterLink],
  template: `
    <div class="min-h-screen flex items-center justify-center bg-gradient-to-br from-slate-900 to-slate-800">
      <div class="text-center">
        <h1 class="text-6xl font-bold text-red-500 mb-4">403</h1>
        <h2 class="text-3xl font-bold text-white mb-2">Access Denied</h2>
        <p class="text-slate-400 mb-8">You don't have permission to access this page.</p>
        <a routerLink="/dashboard" class="px-6 py-3 bg-pool text-white rounded-lg hover:bg-pool-dark transition-colors inline-block">
          Go to Dashboard
        </a>
      </div>
    </div>
  `,
  styles: []
})
export class AccessDeniedComponent {}
