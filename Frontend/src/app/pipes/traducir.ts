import { Pipe, PipeTransform } from '@angular/core';
import { I18nService } from '../services/i18n';

@Pipe({
    name: 't',
    standalone: true,
    pure: false
})
export class TraducirPipe implements PipeTransform {
    constructor(private readonly i18n: I18nService) {
    }

    transform(clave: string, prefijo?: string): string {
        if (prefijo) {
            return this.i18n.valor(prefijo, clave);
        }
        return this.i18n.t(clave);
    }
}
