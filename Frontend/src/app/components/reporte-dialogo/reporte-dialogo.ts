import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { Component, Inject, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { CatalogoService } from '../../services/catalogo';
import { MensajesService } from '../../services/mensajes';
import { TraducirPipe } from '../../pipes/traducir';
import { MOTIVOS_REPORTE } from '../../models/constantes';

export interface DatosReporte {
    tipo: 'ACTIVIDAD' | 'USUARIO';
    referenciaId: number;
    nombre: string;
}

@Component({
    selector: 'app-reporte-dialogo',
    standalone: true,
    imports: [FormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, TraducirPipe],
    templateUrl: './reporte-dialogo.html',
    styleUrl: './reporte-dialogo.css'
})
export class ReporteDialogo {
    readonly motivos = MOTIVOS_REPORTE;
    readonly enviando = signal(false);
    readonly error = signal('');
    motivo = '';
    descripcion = '';

    constructor(
        @Inject(MAT_DIALOG_DATA) public readonly datos: DatosReporte,
        private readonly referencia: MatDialogRef<ReporteDialogo>,
        private readonly catalogo: CatalogoService,
        private readonly mensajes: MensajesService
    ) {
    }

    enviar(formulario: NgForm): void {
        if (formulario.invalid) {
            formulario.control.markAllAsTouched();
            return;
        }
        this.enviando.set(true);
        this.catalogo.reportar({
            tipo: this.datos.tipo,
            referenciaId: this.datos.referenciaId,
            motivo: this.motivo,
            descripcion: this.descripcion
        }).subscribe({
            next: (respuesta) => this.referencia.close(respuesta.mensaje),
            error: (err: HttpErrorResponse) => {
                this.enviando.set(false);
                this.error.set(this.mensajes.textoError(err));
            }
        });
    }
}
