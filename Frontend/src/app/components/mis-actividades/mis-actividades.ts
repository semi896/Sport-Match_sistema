import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { Component, OnInit, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { ParticipacionService } from '../../services/participacion';
import { I18nService } from '../../services/i18n';
import { MensajesService } from '../../services/mensajes';
import { TraducirPipe } from '../../pipes/traducir';
import { FechaPipe } from '../../pipes/fecha';
import { MiParticipacion } from '../../models/participacion';

@Component({
    selector: 'app-mis-actividades',
    standalone: true,
    imports: [RouterLink, MatCardModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule, TraducirPipe, FechaPipe],
    templateUrl: './mis-actividades.html',
    styleUrl: './mis-actividades.css'
})
export class MisActividades implements OnInit {
    readonly participaciones = signal<MiParticipacion[]>([]);
    readonly cargando = signal(true);
    readonly error = signal('');

    constructor(
        private readonly participacionService: ParticipacionService,
        private readonly i18n: I18nService,
        private readonly mensajes: MensajesService
    ) {
    }

    ngOnInit(): void {
        this.cargar();
    }

    cargar(): void {
        this.cargando.set(true);
        this.participacionService.misParticipaciones().subscribe({
            next: (lista) => {
                this.participaciones.set(lista);
                this.cargando.set(false);
            },
            error: (err: HttpErrorResponse) => {
                this.error.set(this.mensajes.textoError(err));
                this.cargando.set(false);
            }
        });
    }

    puedeCancelar(p: MiParticipacion): boolean {
        return p.estadoParticipacion === 'Confirmado' && new Date(p.fechaHora) > new Date();
    }

    cancelar(p: MiParticipacion): void {
        if (!confirm(this.i18n.t('mis.confirmar_cancelar'))) {
            return;
        }
        this.participacionService.cancelar(p.actividadId).subscribe({
            next: (respuesta) => {
                this.mensajes.mostrar(respuesta.mensaje);
                this.cargar();
            },
            error: (err: HttpErrorResponse) => this.mensajes.mostrarError(err)
        });
    }

    claseEstado(estado: string): string {
        return 'estado estado-' + estado.toLowerCase().replace(' ', '-');
    }
}
