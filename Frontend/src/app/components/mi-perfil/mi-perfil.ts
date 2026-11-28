import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSelectModule } from '@angular/material/select';
import { Component, OnInit, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../services/auth';
import { UsuarioService } from '../../services/usuario';
import { JugadorService } from '../../services/jugador';
import { CatalogoService } from '../../services/catalogo';
import { I18nService } from '../../services/i18n';
import { MensajesService } from '../../services/mensajes';
import { TraducirPipe } from '../../pipes/traducir';
import { Perfil } from '../../models/usuario';
import { Deporte, Disponibilidad } from '../../models/catalogo';
import { DIAS, DISTRITOS, NIVELES } from '../../models/constantes';

@Component({
    selector: 'app-mi-perfil',
    standalone: true,
    imports: [
        FormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule,
        MatIconModule, MatProgressSpinnerModule, TraducirPipe
    ],
    templateUrl: './mi-perfil.html',
    styleUrl: './mi-perfil.css'
})
export class MiPerfil implements OnInit {
    readonly niveles = NIVELES;
    readonly distritos = DISTRITOS;
    readonly dias = DIAS;
    readonly deportes = signal<Deporte[]>([]);
    readonly perfil = signal<Perfil | null>(null);
    readonly horarios = signal<Disponibilidad[]>([]);
    readonly editandoId = signal<number | null>(null);
    readonly guardando = signal(false);
    readonly error = signal('');

    horario: Disponibilidad = this.horarioVacio();

    constructor(
        public readonly auth: AuthService,
        private readonly usuarioService: UsuarioService,
        private readonly jugadorService: JugadorService,
        private readonly catalogo: CatalogoService,
        private readonly i18n: I18nService,
        private readonly mensajes: MensajesService
    ) {
    }

    ngOnInit(): void {
        this.usuarioService.miPerfil().subscribe({
            next: (perfil) => this.perfil.set(perfil),
            error: (err: HttpErrorResponse) => this.error.set(this.mensajes.textoError(err))
        });
        if (this.auth.esJugador()) {
            this.catalogo.deportes().subscribe({ next: (lista) => this.deportes.set(lista) });
            this.cargarHorarios();
        }
    }

    private horarioVacio(): Disponibilidad {
        return { diaSemana: '', horaInicio: '', horaFin: '' };
    }

    private cargarHorarios(): void {
        this.jugadorService.disponibilidad().subscribe({
            next: (lista) => this.horarios.set(lista)
        });
    }

    guardarPerfil(formulario: NgForm, perfil: Perfil): void {
        if (formulario.invalid) {
            formulario.control.markAllAsTouched();
            return;
        }
        this.guardando.set(true);
        this.usuarioService.actualizarPerfil({
            nombre: perfil.nombre,
            nivel: perfil.nivel,
            fechaNacimiento: perfil.fechaNacimiento || null,
            distrito: perfil.distrito,
            deporteId: perfil.deporteId,
            organizacion: perfil.organizacion,
            telefono: perfil.telefono
        }).subscribe({
            next: (actualizado) => {
                this.perfil.set(actualizado);
                this.guardando.set(false);
                this.mensajes.mostrar(this.i18n.t('perfil.guardado'));
            },
            error: (err: HttpErrorResponse) => {
                this.guardando.set(false);
                this.mensajes.mostrarError(err);
            }
        });
    }

    guardarHorario(formulario: NgForm): void {
        if (formulario.invalid) {
            formulario.control.markAllAsTouched();
            return;
        }
        const id = this.editandoId();
        const peticion = id === null
            ? this.jugadorService.agregarDisponibilidad(this.horario)
            : this.jugadorService.actualizarDisponibilidad(id, this.horario);

        peticion.subscribe({
            next: () => {
                this.mensajes.mostrar(this.i18n.t('disp.guardado'));
                this.cancelarEdicion(formulario);
                this.cargarHorarios();
            },
            error: (err: HttpErrorResponse) => this.mensajes.mostrarError(err)
        });
    }

    editarHorario(horario: Disponibilidad): void {
        this.editandoId.set(horario.disponibilidadId ?? null);
        this.horario = {
            diaSemana: horario.diaSemana,
            horaInicio: horario.horaInicio.substring(0, 5),
            horaFin: horario.horaFin.substring(0, 5)
        };
    }

    cancelarEdicion(formulario: NgForm): void {
        this.editandoId.set(null);
        formulario.resetForm();
        this.horario = this.horarioVacio();
    }

    eliminarHorario(horario: Disponibilidad): void {
        if (!horario.disponibilidadId) {
            return;
        }
        this.jugadorService.eliminarDisponibilidad(horario.disponibilidadId).subscribe({
            next: (respuesta) => {
                this.mensajes.mostrar(respuesta.mensaje);
                this.cargarHorarios();
            },
            error: (err: HttpErrorResponse) => this.mensajes.mostrarError(err)
        });
    }
}
