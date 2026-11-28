import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Perfil } from '../models/usuario';
import { API_URL } from '../models/constantes';

@Injectable({
  providedIn: 'root',
})
export class UsuarioService {
    private readonly url = `${API_URL}/usuarios`;

    constructor(private readonly http: HttpClient) {
    }

    miPerfil(): Observable<Perfil> {
        return this.http.get<Perfil>(`${this.url}/perfil`);
    }

    actualizarPerfil(datos: Partial<Perfil>): Observable<Perfil> {
        return this.http.put<Perfil>(`${this.url}/perfil`, datos);
    }
}
