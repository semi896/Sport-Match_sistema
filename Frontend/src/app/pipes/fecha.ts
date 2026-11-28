import { Pipe, PipeTransform } from '@angular/core';
import { I18nService } from '../services/i18n';

@Pipe({
    name: 'fecha',
    standalone: true,
    pure: false
})
export class FechaPipe implements PipeTransform {
    constructor(private readonly i18n: I18nService) {
    }

    transform(valor: string | null | undefined, conHora = true): string {
        if (!valor) {
            return '-';
        }
        const fecha = new Date(valor.length === 10 ? valor + 'T00:00:00' : valor);
        const opciones: Intl.DateTimeFormatOptions = conHora
            ? { weekday: 'short', day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit' }
            : { day: '2-digit', month: 'short', year: 'numeric' };
        return fecha.toLocaleString(this.i18n.localeFecha(), opciones);
    }
}
