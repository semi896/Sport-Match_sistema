export interface Sesion {
    token: string;
    usuarioId: number;
    nombre: string;
    email: string;
    rol: 'JUGADOR' | 'ORGANIZADOR';
}
