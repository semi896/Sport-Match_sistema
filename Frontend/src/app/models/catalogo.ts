export interface Deporte {
    deporteId: number;
    nombre: string;
    descripcion: string;
}

export interface Ubicacion {
    ubicacionId: number;
    direccion: string;
    distrito: string;
    ciudad: string;
    latitud: number;
    longitud: number;
}

export interface Disponibilidad {
    disponibilidadId?: number;
    diaSemana: string;
    horaInicio: string;
    horaFin: string;
}

export interface Reporte {
    tipo: 'ACTIVIDAD' | 'USUARIO';
    referenciaId: number;
    motivo: string;
    descripcion: string;
}

export interface ReporteRespuesta extends Reporte {
    reporteId: number;
    estado: string;
    fecha: string;
    mensaje: string;
}
