import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Mensaje, MiParticipacion, Participante } from '../models/participacion';
import { API_URL } from '../models/constantes';

@Injectable({
  providedIn: 'root',
})
export class ParticipacionService {
    private readonly url = `${API_URL}/participaciones`;

    constructor(private readonly http: HttpClient) {
    }

    unirse(actividadId: number): Observable<MiParticipacion> {
        return this.http.post<MiParticipacion>(`${this.url}/unirse`, { actividadId });
    }

    cancelar(actividadId: number): Observable<Mensaje> {
        return this.http.delete<Mensaje>(`${this.url}/actividad/${actividadId}`);
    }

    participantes(actividadId: number): Observable<Participante[]> {
        return this.http.get<Participante[]>(`${this.url}/actividad/${actividadId}`);
    }

    misParticipaciones(): Observable<MiParticipacion[]> {
        return this.http.get<MiParticipacion[]>(`${this.url}/mis_participaciones`);
    }

    retirar(actividadId: number, jugadorId: number): Observable<Mensaje> {
        return this.http.put<Mensaje>(`${this.url}/actividad/${actividadId}/jugador/${jugadorId}/retirar`, {});
    }
}
