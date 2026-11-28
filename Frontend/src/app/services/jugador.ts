import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Disponibilidad } from '../models/catalogo';
import { Recomendacion } from '../models/actividad';
import { Mensaje } from '../models/participacion';
import { API_URL } from '../models/constantes';

@Injectable({
  providedIn: 'root',
})
export class JugadorService {
    private readonly url = `${API_URL}/jugadores`;

    constructor(private readonly http: HttpClient) {
    }

    disponibilidad(): Observable<Disponibilidad[]> {
        return this.http.get<Disponibilidad[]>(`${this.url}/disponibilidad`);
    }

    agregarDisponibilidad(datos: Disponibilidad): Observable<Disponibilidad> {
        return this.http.post<Disponibilidad>(`${this.url}/disponibilidad`, datos);
    }

    actualizarDisponibilidad(id: number, datos: Disponibilidad): Observable<Disponibilidad> {
        return this.http.put<Disponibilidad>(`${this.url}/disponibilidad/${id}`, datos);
    }

    eliminarDisponibilidad(id: number): Observable<Mensaje> {
        return this.http.delete<Mensaje>(`${this.url}/disponibilidad/${id}`);
    }

    recomendaciones(): Observable<Recomendacion[]> {
        return this.http.get<Recomendacion[]>(`${this.url}/recomendaciones`);
    }
}
