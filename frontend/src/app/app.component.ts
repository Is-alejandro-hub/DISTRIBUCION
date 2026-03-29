import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from './services/auth.service';

@Component({
  standalone: false,
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent {
  constructor(public authService: AuthService, public router: Router) {}

  shouldShowNavbar(): boolean {
    if (!this.authService.isAuthenticated()) {
      return false;
    }

    return this.router.url !== '/login' && this.router.url !== '/articulos';
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
