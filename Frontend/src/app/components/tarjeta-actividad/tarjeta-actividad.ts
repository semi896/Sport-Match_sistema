import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Actividad } from '../../models/actividad';
import { TraducirPipe } from '../../pipes/traducir';
import { FechaPipe } from '../../pipes/fecha';

@Component({
    selector: 'app-tarjeta-actividad',
    standalone: true,
    imports: [RouterLink, MatCardModule, MatButtonModule, MatIconModule, TraducirPipe, FechaPipe],
    templateUrl: './tarjeta-actividad.html',
    styleUrl: './tarjeta-actividad.css'
})
export class TarjetaActividad {
    readonly actividad = input.required<Actividad>();

    icono(deporte: string): string {
        const iconos: Record<string, string> = {
            'Fútbol': 'sports_soccer',
            'Básquetbol': 'sports_basketball',
            'Tenis': 'sports_tennis',
            'Vóley': 'sports_volleyball',
            'Running': 'directions_run'
        };
        return iconos[deporte] ?? 'sports';
    }

    claseEstado(estado: string): string {
        return 'estado estado-' + estado.toLowerCase().replace(' ', '-');
    }
}
