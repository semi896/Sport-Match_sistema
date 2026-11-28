import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Actividad, ActividadRequest, Clima, FiltroActividad } from '../models/actividad';
import { API_URL } from '../models/constantes';

@Injectable({
  providedIn: 'root',
})
export class ActividadService {
    private readonly url = `${API_URL}/actividades`;

    constructor(private readonly http: HttpClient) {
    }

    buscar(filtro: FiltroActividad): Observable<Actividad[]> {
        let parametros = new HttpParams();
        if (filtro.texto.trim()) {
            parametros = parametros.set('texto', filtro.texto.trim());
        }
        if (filtro.deporteId) {
            parametros = parametros.set('deporteId', filtro.deporteId);
        }
        if (filtro.distrito) {
            parametros = parametros.set('distrito', filtro.distrito);
        }
        if (filtro.fecha) {
            parametros = parametros.set('fecha', filtro.fecha);
        }
        if (filtro.nivel) {
            parametros = parametros.set('nivel', filtro.nivel);
        }
        if (filtro.soloConCupos) {
            parametros = parametros.set('soloConCupos', true);
        }
        return this.http.get<Actividad[]>(`${this.url}/buscar`, { params: parametros });
    }

    obtener(id: number): Observable<Actividad> {
        return this.http.get<Actividad>(`${this.url}/${id}`);
    }

    clima(id: number): Observable<Clima> {
        return this.http.get<Clima>(`${this.url}/${id}/clima`);
    }

    registrar(datos: ActividadRequest): Observable<Actividad> {
        return this.http.post<Actividad>(`${this.url}/registrar`, datos);
    }

    actualizar(id: number, datos: Partial<ActividadRequest>): Observable<Actividad> {
        return this.http.put<Actividad>(`${this.url}/${id}`, datos);
    }

    misActividades(): Observable<Actividad[]> {
        return this.http.get<Actividad[]>(`${this.url}/organizador/mis_actividades`);
    }
}
