import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTableModule } from '@angular/material/table';
import { Component, OnInit, input, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { ActividadService } from '../../services/actividad';
import { ParticipacionService } from '../../services/participacion';
import { I18nService } from '../../services/i18n';
import { MensajesService } from '../../services/mensajes';
import { TraducirPipe } from '../../pipes/traducir';
import { FechaPipe } from '../../pipes/fecha';
import { Actividad } from '../../models/actividad';
import { Participante } from '../../models/participacion';

@Component({
    selector: 'app-gestion-participantes',
    standalone: true,
    imports: [RouterLink, MatTableModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule, TraducirPipe, FechaPipe],
    templateUrl: './gestion-participantes.html',
    styleUrl: './gestion-participantes.css'
})
export class GestionParticipantes implements OnInit {
    readonly id = input.required<string>();
    readonly columnas = ['nombre', 'nivel', 'edad', 'distrito', 'inscripcion', 'acciones'];
    readonly actividad = signal<Actividad | null>(null);
    readonly participantes = signal<Participante[]>([]);
    readonly cargando = signal(true);
    readonly error = signal('');

    constructor(
        private readonly actividadService: ActividadService,
        private readonly participacionService: ParticipacionService,
        private readonly i18n: I18nService,
        private readonly mensajes: MensajesService
    ) {
    }

    ngOnInit(): void {
        this.cargar();
    }

    cargar(): void {
        const actividadId = Number(this.id());
        this.actividadService.obtener(actividadId).subscribe({
            next: (actividad) => this.actividad.set(actividad),
            error: (err: HttpErrorResponse) => this.error.set(this.mensajes.textoError(err))
        });
        this.participacionService.participantes(actividadId).subscribe({
            next: (lista) => {
                this.participantes.set(lista);
                this.cargando.set(false);
            },
            error: (err: HttpErrorResponse) => {
                this.error.set(this.mensajes.textoError(err));
                this.cargando.set(false);
            }
        });
    }

    retirar(participante: Participante): void {
        if (!confirm(this.i18n.t('part.confirmar_retirar') + '\n' + participante.nombre)) {
            return;
        }
        this.participacionService.retirar(Number(this.id()), participante.usuarioId).subscribe({
            next: (respuesta) => {
                this.mensajes.mostrar(respuesta.mensaje);
                this.cargar();
            },
            error: (err: HttpErrorResponse) => this.mensajes.mostrarError(err)
        });
    }
}
