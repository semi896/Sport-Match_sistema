import { Component } from '@angular/core';
import { TraducirPipe } from '../../pipes/traducir';

@Component({
    selector: 'app-terminos',
    standalone: true,
    imports: [TraducirPipe],
    templateUrl: './terminos.html',
    styleUrl: './terminos.css'
})
export class Terminos {
    readonly secciones = ['s1', 's2', 's3', 's4', 's5', 's6'];
}
