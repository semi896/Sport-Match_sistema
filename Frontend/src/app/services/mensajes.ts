import { Injectable } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { MatSnackBar } from '@angular/material/snack-bar';
import { I18nService } from './i18n';

@Injectable({
  providedIn: 'root',
})
export class MensajesService {
    constructor(private readonly snackBar: MatSnackBar, private readonly i18n: I18nService) {
    }

    textoError(error: HttpErrorResponse): string {
        if (error.status === 0) {
            return this.i18n.t('general.error_conexion');
        }
        return error.error?.mensaje ?? this.i18n.t('general.error_conexion');
    }

    mostrar(texto: string): void {
        this.snackBar.open(texto, this.i18n.t('general.cerrar'), { duration: 4000, politeness: 'polite' });
    }

    mostrarError(error: HttpErrorResponse): void {
        this.snackBar.open(this.textoError(error), this.i18n.t('general.cerrar'), { duration: 6000, politeness: 'assertive' });
    }
}
