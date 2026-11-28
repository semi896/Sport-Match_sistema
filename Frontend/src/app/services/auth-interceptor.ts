import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth';
import { I18nService } from './i18n';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
    const auth = inject(AuthService);
    const i18n = inject(I18nService);
    const router = inject(Router);
    const token = auth.token();

    let cabeceras = req.headers.set('Accept-Language', i18n.cabeceraIdioma());
    if (token) {
        cabeceras = cabeceras.set('Authorization', `Bearer ${token}`);
    }

    return next(req.clone({ headers: cabeceras })).pipe(
        catchError((error: HttpErrorResponse) => {
            if (error.status === 401 && token) {
                auth.cerrarSesion();
                router.navigate(['/login']);
            }
            return throwError(() => error);
        })
    );
};
