import { Injectable, computed, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { Sesion } from '../models/sesion';
import { Registro } from '../models/usuario';
import { API_URL } from '../models/constantes';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
    private readonly url = `${API_URL}/usuarios`;

    readonly sesion = signal<Sesion | null>(this.leerSesion());
    readonly estaLogueado = computed(() => this.sesion() !== null);
    readonly esJugador = computed(() => this.sesion()?.rol === 'JUGADOR');
    readonly esOrganizador = computed(() => this.sesion()?.rol === 'ORGANIZADOR');

    constructor(private readonly http: HttpClient) {
    }

    private leerSesion(): Sesion | null {
        const guardada = localStorage.getItem('sesion');
        return guardada ? JSON.parse(guardada) as Sesion : null;
    }

    login(email: string, contrasena: string): Observable<Sesion> {
        return this.http.post<Sesion>(`${this.url}/login`, { email, contrasena }).pipe(
            tap((sesion) => {
                localStorage.setItem('sesion', JSON.stringify(sesion));
                this.sesion.set(sesion);
            })
        );
    }

    registrar(datos: Registro): Observable<unknown> {
        return this.http.post(`${this.url}/registrar`, datos);
    }

    cerrarSesion(): void {
        localStorage.removeItem('sesion');
        this.sesion.set(null);
    }

    token(): string | null {
        return this.sesion()?.token ?? null;
    }

    rutaInicio(): string {
        return this.esOrganizador() ? '/organizador/actividades' : '/actividades';
    }
}
