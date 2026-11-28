import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { Component, OnInit, computed, input, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { ActividadService } from '../../services/actividad';
import { ParticipacionService } from '../../services/participacion';
import { AuthService } from '../../services/auth';
import { I18nService } from '../../services/i18n';
import { MensajesService } from '../../services/mensajes';
import { TraducirPipe } from '../../pipes/traducir';
import { FechaPipe } from '../../pipes/fecha';
import { Actividad, Clima } from '../../models/actividad';
import { Participante } from '../../models/participacion';
import { ReporteDialogo } from '../reporte-dialogo/reporte-dialogo';

@Component({
    selector: 'app-detalle-actividad',
    standalone: true,
    imports: [RouterLink, MatCardModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule, TraducirPipe, FechaPipe],
    templateUrl: './detalle-actividad.html',
    styleUrl: './detalle-actividad.css'
})
export class DetalleActividad implements OnInit {
    readonly id = input.required<string>();
    readonly actividad = signal<Actividad | null>(null);
    readonly clima = signal<Clima | null>(null);
    readonly participantes = signal<Participante[]>([]);
    readonly inscrito = signal(false);
    readonly cargando = signal(true);
    readonly procesando = signal(false);
    readonly error = signal('');

    readonly esPropietario = computed(() =>
        this.auth.esOrganizador() && this.actividad()?.organizadorId === this.auth.sesion()?.usuarioId);

    constructor(
        public readonly auth: AuthService,
        private readonly actividadService: ActividadService,
        private readonly participacionService: ParticipacionService,
        private readonly i18n: I18nService,
        private readonly mensajes: MensajesService,
        private readonly dialogo: MatDialog
    ) {
    }

    ngOnInit(): void {
        this.cargar();
    }

    private numeroId(): number {
        return Number(this.id());
    }

    cargar(): void {
        this.cargando.set(true);
        this.actividadService.obtener(this.numeroId()).subscribe({
            next: (actividad) => {
                this.actividad.set(actividad);
                this.cargando.set(false);
                this.cargarClima();
                this.cargarParticipantes();
                this.verificarInscripcion();
            },
            error: (err: HttpErrorResponse) => {
                this.error.set(this.mensajes.textoError(err));
                this.cargando.set(false);
            }
        });
    }

    private cargarClima(): void {
        this.actividadService.clima(this.numeroId()).subscribe({
            next: (clima) => this.clima.set(clima)
        });
    }

    private cargarParticipantes(): void {
        if (!this.auth.estaLogueado()) {
            return;
        }
        this.participacionService.participantes(this.numeroId()).subscribe({
            next: (lista) => this.participantes.set(lista)
        });
    }

    private verificarInscripcion(): void {
        if (!this.auth.esJugador()) {
            return;
        }
        this.participacionService.misParticipaciones().subscribe({
            next: (lista) => this.inscrito.set(lista.some((p) =>
                p.actividadId === this.numeroId() && p.estadoParticipacion === 'Confirmado'))
        });
    }

    participar(): void {
        this.procesando.set(true);
        this.participacionService.unirse(this.numeroId()).subscribe({
            next: () => {
                this.procesando.set(false);
                this.mensajes.mostrar(this.i18n.t('actividad.unido'));
                this.cargar();
            },
            error: (err: HttpErrorResponse) => {
                this.procesando.set(false);
                this.mensajes.mostrarError(err);
            }
        });
    }

    cancelarInscripcion(): void {
        if (!confirm(this.i18n.t('mis.confirmar_cancelar'))) {
            return;
        }
        this.procesando.set(true);
        this.participacionService.cancelar(this.numeroId()).subscribe({
            next: (respuesta) => {
                this.procesando.set(false);
                this.mensajes.mostrar(respuesta.mensaje);
                this.cargar();
            },
            error: (err: HttpErrorResponse) => {
                this.procesando.set(false);
                this.mensajes.mostrarError(err);
            }
        });
    }

    reportar(tipo: 'ACTIVIDAD' | 'USUARIO', referenciaId: number, nombre: string): void {
        this.dialogo.open(ReporteDialogo, { data: { tipo, referenciaId, nombre }, autoFocus: 'first-tabbable' })
            .afterClosed().subscribe((mensaje?: string) => {
                if (mensaje) {
                    this.mensajes.mostrar(mensaje);
                }
            });
    }

    urlMapa(actividad: Actividad): string {
        return `https://www.google.com/maps/search/?api=1&query=${actividad.latitud},${actividad.longitud}`;
    }

    claseEstado(estado: string): string {
        return 'estado estado-' + estado.toLowerCase().replace(' ', '-');
    }

    textoClima(codigo: number | null): string {
        if (codigo === null) {
            return '';
        }
        if (codigo === 0) {
            return this.i18n.t('clima.despejado');
        }
        if (codigo <= 3) {
            return this.i18n.t('clima.nublado');
        }
        if (codigo <= 48) {
            return this.i18n.t('clima.niebla');
        }
        if (codigo <= 57) {
            return this.i18n.t('clima.llovizna');
        }
        if (codigo <= 67) {
            return this.i18n.t('clima.lluvia_texto');
        }
        if (codigo <= 77) {
            return this.i18n.t('clima.nieve');
        }
        if (codigo <= 82) {
            return this.i18n.t('clima.chubascos');
        }
        return this.i18n.t('clima.tormenta');
    }

    iconoClima(codigo: number | null): string {
        if (codigo === null || codigo === 0) {
            return 'wb_sunny';
        }
        if (codigo <= 3) {
            return 'cloud';
        }
        if (codigo <= 48) {
            return 'foggy';
        }
        if (codigo <= 82) {
            return 'water_drop';
        }
        return 'thunderstorm';
    }
}
