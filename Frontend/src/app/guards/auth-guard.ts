import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth';

export const authGuard: CanActivateFn = () => {
    const auth = inject(AuthService);
    const router = inject(Router);
    return auth.estaLogueado() ? true : router.createUrlTree(['/login']);
};

export const rolGuard: CanActivateFn = (route) => {
    const auth = inject(AuthService);
    const router = inject(Router);
    if (!auth.estaLogueado()) {
        return router.createUrlTree(['/login']);
    }
    return auth.sesion()?.rol === route.data['rol'] ? true : router.createUrlTree([auth.rutaInicio()]);
};

export const invitadoGuard: CanActivateFn = () => {
    const auth = inject(AuthService);
    const router = inject(Router);
    return auth.estaLogueado() ? router.createUrlTree([auth.rutaInicio()]) : true;
};
