export interface Registro {
    nombre: string;
    email: string;
    contrasena: string;
    rol: string;
    nivel?: string;
    fechaNacimiento?: string | null;
    distrito?: string;
    deporteId?: number | null;
    organizacion?: string;
    telefono?: string;
}

export interface Perfil {
    usuarioId: number;
    nombre: string;
    email: string;
    rol: string;
    nivel: string;
    fechaNacimiento: string | null;
    edad: number | null;
    distrito: string | null;
    deporteId: number | null;
    deportePreferido: string | null;
    organizacion: string | null;
    telefono: string | null;
}
