import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSelectModule } from '@angular/material/select';
import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { ActividadService } from '../../services/actividad';
import { CatalogoService } from '../../services/catalogo';
import { MensajesService } from '../../services/mensajes';
import { TraducirPipe } from '../../pipes/traducir';
import { Actividad, FiltroActividad } from '../../models/actividad';
import { Deporte } from '../../models/catalogo';
import { DISTRITOS, NIVELES } from '../../models/constantes';
import { TarjetaActividad } from '../tarjeta-actividad/tarjeta-actividad';

@Component({
    selector: 'app-buscar-actividades',
    standalone: true,
    imports: [
        FormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatCheckboxModule,
        MatButtonModule, MatIconModule, MatProgressSpinnerModule, TraducirPipe, TarjetaActividad
    ],
    templateUrl: './buscar-actividades.html',
    styleUrl: './buscar-actividades.css'
})
export class BuscarActividades implements OnInit {
    readonly niveles = NIVELES;
    readonly distritos = DISTRITOS;
    readonly deportes = signal<Deporte[]>([]);
    readonly actividades = signal<Actividad[]>([]);
    readonly cargando = signal(false);
    readonly error = signal('');

    filtro: FiltroActividad = this.filtroVacio();

    constructor(
        private readonly actividadService: ActividadService,
        private readonly catalogo: CatalogoService,
        private readonly mensajes: MensajesService
    ) {
    }

    ngOnInit(): void {
        this.catalogo.deportes().subscribe({ next: (lista) => this.deportes.set(lista) });
        this.buscar();
    }

    private filtroVacio(): FiltroActividad {
        return { texto: '', deporteId: null, distrito: '', fecha: '', nivel: '', soloConCupos: false };
    }

    buscar(): void {
        this.cargando.set(true);
        this.error.set('');
        this.actividadService.buscar(this.filtro).subscribe({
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

    elegirDeporte(deporteId: number | null): void {
        this.filtro.deporteId = deporteId;
        this.buscar();
    }

    limpiar(): void {
        this.filtro = this.filtroVacio();
        this.buscar();
    }
}
