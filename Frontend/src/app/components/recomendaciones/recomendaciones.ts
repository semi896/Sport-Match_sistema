import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { Component, OnInit, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { JugadorService } from '../../services/jugador';
import { MensajesService } from '../../services/mensajes';
import { TraducirPipe } from '../../pipes/traducir';
import { Recomendacion } from '../../models/actividad';
import { TarjetaActividad } from '../tarjeta-actividad/tarjeta-actividad';

@Component({
    selector: 'app-recomendaciones',
    standalone: true,
    imports: [RouterLink, MatButtonModule, MatIconModule, MatProgressSpinnerModule, TraducirPipe, TarjetaActividad],
    templateUrl: './recomendaciones.html',
    styleUrl: './recomendaciones.css'
})
export class Recomendaciones implements OnInit {
    readonly recomendaciones = signal<Recomendacion[]>([]);
    readonly cargando = signal(true);
    readonly error = signal('');

    constructor(private readonly jugadorService: JugadorService, private readonly mensajes: MensajesService) {
    }

    ngOnInit(): void {
        this.jugadorService.recomendaciones().subscribe({
            next: (lista) => {
                this.recomendaciones.set(lista);
                this.cargando.set(false);
            },
            error: (err: HttpErrorResponse) => {
                this.error.set(this.mensajes.textoError(err));
                this.cargando.set(false);
            }
        });
    }

    porcentaje(puntaje: number): number {
        return Math.round((puntaje / 8) * 100);
    }
}
