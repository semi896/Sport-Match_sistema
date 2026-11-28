import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { Component, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth';
import { MensajesService } from '../../services/mensajes';
import { I18nService } from '../../services/i18n';
import { TraducirPipe } from '../../pipes/traducir';

@Component({
    selector: 'app-login',
    standalone: true,
    imports: [FormsModule, RouterLink, MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatIconModule, TraducirPipe],
    templateUrl: './login.html',
    styleUrl: './login.css'
})
export class Login {
    email = '';
    contrasena = '';
    readonly verContrasena = signal(false);
    readonly enviando = signal(false);
    readonly error = signal('');

    constructor(
        private readonly auth: AuthService,
        private readonly mensajes: MensajesService,
        private readonly i18n: I18nService,
        private readonly router: Router
    ) {
    }

    ingresar(formulario: NgForm): void {
        this.error.set('');
        if (formulario.invalid) {
            formulario.control.markAllAsTouched();
            this.error.set(this.i18n.t('validacion.formulario'));
            return;
        }
        this.enviando.set(true);
        this.auth.login(this.email, this.contrasena).subscribe({
            next: () => {
                this.enviando.set(false);
                this.router.navigate([this.auth.rutaInicio()]);
            },
            error: (err: HttpErrorResponse) => {
                this.enviando.set(false);
                this.error.set(this.mensajes.textoError(err));
            }
        });
    }
}
