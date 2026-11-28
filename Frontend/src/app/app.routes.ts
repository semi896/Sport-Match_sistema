import { Routes } from '@angular/router';
import { authGuard, invitadoGuard, rolGuard } from './guards/auth-guard';
import { Login } from './components/login/login';
import { RegistroUsuario } from './components/registro-usuario/registro-usuario';
import { BuscarActividades } from './components/buscar-actividades/buscar-actividades';
import { DetalleActividad } from './components/detalle-actividad/detalle-actividad';
import { MisActividades } from './components/mis-actividades/mis-actividades';
import { Recomendaciones } from './components/recomendaciones/recomendaciones';
import { MiPerfil } from './components/mi-perfil/mi-perfil';
import { MisEventos } from './components/mis-eventos/mis-eventos';
import { FormularioActividad } from './components/formulario-actividad/formulario-actividad';
import { GestionParticipantes } from './components/gestion-participantes/gestion-participantes';
import { Terminos } from './components/terminos/terminos';

export const routes: Routes = [
    { path: '', redirectTo: 'actividades', pathMatch: 'full' },
    { path: 'login', component: Login, canActivate: [invitadoGuard], title: 'Sport Match | Login' },
    { path: 'registro', component: RegistroUsuario, canActivate: [invitadoGuard], title: 'Sport Match | Registro' },
    { path: 'terminos', component: Terminos, title: 'Sport Match | Términos' },
    { path: 'actividades', component: BuscarActividades, title: 'Sport Match | Actividades' },
    { path: 'actividades/:id', component: DetalleActividad, title: 'Sport Match | Detalle' },
    { path: 'mis-actividades', component: MisActividades, canActivate: [rolGuard], data: { rol: 'JUGADOR' }, title: 'Sport Match | Mis actividades' },
    { path: 'recomendaciones', component: Recomendaciones, canActivate: [rolGuard], data: { rol: 'JUGADOR' }, title: 'Sport Match | Recomendaciones' },
    { path: 'perfil', component: MiPerfil, canActivate: [authGuard], title: 'Sport Match | Mi perfil' },
    { path: 'organizador/actividades', component: MisEventos, canActivate: [rolGuard], data: { rol: 'ORGANIZADOR' }, title: 'Sport Match | Mis eventos' },
    { path: 'organizador/actividades/nueva', component: FormularioActividad, canActivate: [rolGuard], data: { rol: 'ORGANIZADOR' }, title: 'Sport Match | Crear evento' },
    { path: 'organizador/actividades/:id/editar', component: FormularioActividad, canActivate: [rolGuard], data: { rol: 'ORGANIZADOR' }, title: 'Sport Match | Editar evento' },
    { path: 'organizador/actividades/:id/participantes', component: GestionParticipantes, canActivate: [rolGuard], data: { rol: 'ORGANIZADOR' }, title: 'Sport Match | Participantes' },
    { path: '**', redirectTo: 'actividades' }
];
