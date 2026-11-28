import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { Component, OnInit, computed, input, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Router, RouterLink } from '@angular/router';
import { ActividadService } from '../../services/actividad';
import { CatalogoService } from '../../services/catalogo';
import { I18nService } from '../../services/i18n';
import { MensajesService } from '../../services/mensajes';
import { TraducirPipe } from '../../pipes/traducir';
import { ActividadRequest } from '../../models/actividad';
import { Deporte, Ubicacion } from '../../models/catalogo';
import { NIVELES } from '../../models/constantes';

@Component({
    selector: 'app-formulario-actividad',
    standalone: true,
    imports: [
        FormsModule, RouterLink, MatCardModule, MatFormFieldModule, MatInputModule, MatSelectModule,
        MatButtonModule, MatIconModule, TraducirPipe
    ],
    templateUrl: './formulario-actividad.html',
    styleUrl: './formulario-actividad.css'
})
export class FormularioActividad implements OnInit {
    readonly id = input<string>();
    readonly esEdicion = computed(() => !!this.id());
    readonly niveles = NIVELES;
    readonly deportes = signal<Deporte[]>([]);
    readonly ubicaciones = signal<Ubicacion[]>([]);
    readonly enviando = signal(false);
    readonly error = signal('');
    readonly estadoActual = signal('');

    datos: ActividadRequest = {
        nombre: '',
        descripcion: '',
        fechaHora: '',
        cupos: 10,
        nivel: 'Principiante',
        deporteId: null,
        ubicacionId: null
    };

    constructor(
        private readonly actividadService: ActividadService,
        private readonly catalogo: CatalogoService,
        private readonly i18n: I18nService,
        private readonly mensajes: MensajesService,
        private readonly router: Router
    ) {
    }

    ngOnInit(): void {
        this.catalogo.deportes().subscribe({ next: (lista) => this.deportes.set(lista) });
        this.catalogo.ubicaciones().subscribe({ next: (lista) => this.ubicaciones.set(lista) });

        if (this.esEdicion()) {
            this.actividadService.obtener(Number(this.id())).subscribe({
                next: (actividad) => {
                    this.estadoActual.set(actividad.estado);
                    this.datos = {
                        nombre: actividad.nombre,
                        descripcion: actividad.descripcion ?? '',
                        fechaHora: actividad.fechaHora.substring(0, 16),
                        cupos: actividad.cupos,
                        nivel: actividad.nivel,
                        deporteId: actividad.deporteId,
                        ubicacionId: actividad.ubicacionId
                    };
                },
                error: (err: HttpErrorResponse) => this.error.set(this.mensajes.textoError(err))
            });
        }
    }

    fechaMinima(): string {
        const ahora = new Date();
        ahora.setMinutes(ahora.getMinutes() - ahora.getTimezoneOffset());
        return ahora.toISOString().substring(0, 16);
    }

    guardar(formulario: NgForm): void {
        this.error.set('');
        if (formulario.invalid) {
            formulario.control.markAllAsTouched();
            this.error.set(this.i18n.t('validacion.formulario'));
            return;
        }
        this.enviando.set(true);
        const peticion = this.esEdicion()
            ? this.actividadService.actualizar(Number(this.id()), this.datos)
            : this.actividadService.registrar(this.datos);

        peticion.subscribe({
            next: (actividad) => {
                this.enviando.set(false);
                this.mensajes.mostrar(this.i18n.t(this.esEdicion() ? 'form.actualizada' : 'form.publicada'));
                this.router.navigate(['/actividades', actividad.actividadId]);
            },
            error: (err: HttpErrorResponse) => {
                this.enviando.set(false);
                this.error.set(this.mensajes.textoError(err));
            }
        });
    }

    cancelarActividad(): void {
        if (!confirm(this.i18n.t('form.confirmar_cancelar'))) {
            return;
        }
        this.actividadService.actualizar(Number(this.id()), { estado: 'Cancelada' }).subscribe({
            next: () => {
                this.mensajes.mostrar(this.i18n.t('form.actualizada'));
                this.router.navigate(['/organizador/actividades']);
            },
            error: (err: HttpErrorResponse) => this.mensajes.mostrarError(err)
        });
    }
}
