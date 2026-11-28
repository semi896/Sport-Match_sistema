export interface Actividad {
    actividadId: number;
    nombre: string;
    descripcion: string;
    fechaHora: string;
    cupos: number;
    inscritos: number;
    cuposDisponibles: number;
    nivel: string;
    estado: string;
    deporteId: number;
    nombreDeporte: string;
    organizadorId: number;
    nombreOrganizacion: string;
    ubicacionId: number;
    direccionUbicacion: string;
    distrito: string;
    latitud: number | null;
    longitud: number | null;
}

export interface ActividadRequest {
    nombre: string;
    descripcion: string;
    fechaHora: string;
    cupos: number | null;
    nivel: string;
    deporteId: number | null;
    ubicacionId: number | null;
    estado?: string;
}

export interface FiltroActividad {
    texto: string;
    deporteId: number | null;
    distrito: string;
    fecha: string;
    nivel: string;
    soloConCupos: boolean;
}

export interface Clima {
    disponible: boolean;
    mensaje: string;
    fecha: string;
    temperaturaMaxima: number | null;
    temperaturaMinima: number | null;
    probabilidadLluvia: number | null;
    codigoClima: number | null;
    fuente: string;
}

export interface Recomendacion {
    actividad: Actividad;
    puntaje: number;
    motivos: string[];
}
