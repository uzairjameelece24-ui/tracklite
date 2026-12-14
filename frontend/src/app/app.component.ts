import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <header>
      <div class="header-inner">
        <a routerLink="/" class="brand">TrackLite</a>
        <nav>
          <a routerLink="/" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }">Dashboard</a>
          <a routerLink="/shop" routerLinkActive="active">Demo Shop</a>
        </nav>
      </div>
    </header>
    <main class="container">
      <router-outlet />
    </main>
  `
})
export class AppComponent {}
