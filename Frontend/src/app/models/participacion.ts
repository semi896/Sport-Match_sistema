export interface Participante {
    usuarioId: number;
    nombre: string;
    nivel: string;
    edad: number | null;
    distrito: string | null;
    deportePreferido: string | null;
    estado: string;
    fechaInscripcion: string;
}

export interface MiParticipacion {
    actividadId: number;
    nombreActividad: string;
    nombreDeporte: string;
    fechaHora: string;
    direccionUbicacion: string;
    distrito: string;
    estadoParticipacion: string;
    estadoActividad: string;
    fechaInscripcion: string;
}

export interface Mensaje {
    mensaje: string;
}
