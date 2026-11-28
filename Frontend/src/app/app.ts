import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatToolbarModule } from '@angular/material/toolbar';
import { Component } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './services/auth';
import { I18nService } from './services/i18n';
import { TraducirPipe } from './pipes/traducir';
import { LANDING_URL } from './models/constantes';

@Component({
    selector: 'app-root',
    standalone: true,
    imports: [
        RouterOutlet,
        RouterLink,
        RouterLinkActive,
        MatToolbarModule,
        MatButtonModule,
        MatIconModule,
        MatMenuModule,
        TraducirPipe
    ],
    templateUrl: './app.html',
    styleUrl: './app.css'
})
export class App {
    readonly landingUrl = LANDING_URL;

    constructor(
        public readonly auth: AuthService,
        public readonly i18n: I18nService,
        private readonly router: Router
    ) {
    }

    cerrarSesion(): void {
        this.auth.cerrarSesion();
        this.router.navigate(['/login']);
    }
}
