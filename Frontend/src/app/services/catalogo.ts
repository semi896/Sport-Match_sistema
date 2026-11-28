import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Deporte, Reporte, ReporteRespuesta, Ubicacion } from '../models/catalogo';
import { API_URL } from '../models/constantes';

@Injectable({
  providedIn: 'root',
})
export class CatalogoService {
    constructor(private readonly http: HttpClient) {
    }

    deportes(): Observable<Deporte[]> {
        return this.http.get<Deporte[]>(`${API_URL}/deportes/listar`);
    }

    ubicaciones(): Observable<Ubicacion[]> {
        return this.http.get<Ubicacion[]>(`${API_URL}/ubicaciones/listar`);
    }

    reportar(datos: Reporte): Observable<ReporteRespuesta> {
        return this.http.post<ReporteRespuesta>(`${API_URL}/reportes/registrar`, datos);
    }
}
