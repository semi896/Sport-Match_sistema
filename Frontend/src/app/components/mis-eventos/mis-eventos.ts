import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTableModule } from '@angular/material/table';
import { Component, OnInit, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { ActividadService } from '../../services/actividad';
import { MensajesService } from '../../services/mensajes';
import { TraducirPipe } from '../../pipes/traducir';
import { FechaPipe } from '../../pipes/fecha';
import { Actividad } from '../../models/actividad';

@Component({
    selector: 'app-mis-eventos',
    standalone: true,
    imports: [RouterLink, MatTableModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule, TraducirPipe, FechaPipe],
    templateUrl: './mis-eventos.html',
    styleUrl: './mis-eventos.css'
})
export class MisEventos implements OnInit {
    readonly columnas = ['nombre', 'fecha', 'deporte', 'inscritos', 'estado', 'acciones'];
    readonly actividades = signal<Actividad[]>([]);
    readonly cargando = signal(true);
    readonly error = signal('');

    constructor(private readonly actividadService: ActividadService, private readonly mensajes: MensajesService) {
    }

    ngOnInit(): void {
        this.actividadService.misActividades().subscribe({
            next: (lista) => {
                this.actividades.set(lista);
                this.cargando.set(false);
            },
            error: (err: HttpErrorResponse) => {
                this.error.set(this.mensajes.textoError(err));
                this.cargando.set(false);
            }
        });
    }

    claseEstado(estado: string): string {
        return 'estado estado-' + estado.toLowerCase().replace(' ', '-');
    }
}
