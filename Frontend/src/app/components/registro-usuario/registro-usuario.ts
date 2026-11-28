import { MatButtonModule } from '@angular/material/button';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatCardModule } from '@angular/material/card';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { Component, OnInit, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Router, RouterLink } from '@angular/router';
import { switchMap } from 'rxjs';
import { AuthService } from '../../services/auth';
import { CatalogoService } from '../../services/catalogo';
import { MensajesService } from '../../services/mensajes';
import { I18nService } from '../../services/i18n';
import { TraducirPipe } from '../../pipes/traducir';
import { Registro } from '../../models/usuario';
import { Deporte } from '../../models/catalogo';
import { DISTRITOS, NIVELES } from '../../models/constantes';

@Component({
    selector: 'app-registro-usuario',
    standalone: true,
    imports: [
        FormsModule, RouterLink, MatCardModule, MatFormFieldModule, MatInputModule, MatSelectModule,
        MatButtonModule, MatButtonToggleModule, MatCheckboxModule, TraducirPipe
    ],
    templateUrl: './registro-usuario.html',
    styleUrl: './registro-usuario.css'
})
export class RegistroUsuario implements OnInit {
    readonly niveles = NIVELES;
    readonly distritos = DISTRITOS;
    readonly deportes = signal<Deporte[]>([]);
    readonly enviando = signal(false);
    readonly error = signal('');
    aceptaTerminos = false;

    datos: Registro = {
        nombre: '',
        email: '',
        contrasena: '',
        rol: 'JUGADOR',
        nivel: 'Principiante',
        fechaNacimiento: null,
        distrito: '',
        deporteId: null,
        organizacion: '',
        telefono: ''
    };

    constructor(
        private readonly auth: AuthService,
        private readonly catalogo: CatalogoService,
        private readonly mensajes: MensajesService,
        private readonly i18n: I18nService,
        private readonly router: Router
    ) {
    }

    ngOnInit(): void {
        this.catalogo.deportes().subscribe({
            next: (lista) => this.deportes.set(lista),
            error: (err: HttpErrorResponse) => this.error.set(this.mensajes.textoError(err))
        });
    }

    registrar(formulario: NgForm): void {
        this.error.set('');
        if (formulario.invalid) {
            formulario.control.markAllAsTouched();
            this.error.set(this.i18n.t('validacion.formulario'));
            return;
        }
        if (!this.aceptaTerminos) {
            this.error.set(this.i18n.t('registro.terminos_requerido'));
            return;
        }
        this.enviando.set(true);
        const datos: Registro = { ...this.datos, fechaNacimiento: this.datos.fechaNacimiento || null };
        this.auth.registrar(datos).pipe(
            switchMap(() => this.auth.login(this.datos.email, this.datos.contrasena))
        ).subscribe({
            next: () => {
                this.enviando.set(false);
                this.router.navigate([this.auth.esJugador() ? '/perfil' : this.auth.rutaInicio()]);
            },
            error: (err: HttpErrorResponse) => {
                this.enviando.set(false);
                this.error.set(this.mensajes.textoError(err));
            }
        });
    }
}
