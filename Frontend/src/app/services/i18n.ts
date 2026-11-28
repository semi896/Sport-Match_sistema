import { Injectable, signal } from '@angular/core';
import { ES } from '../i18n/es';
import { EN } from '../i18n/en';

@Injectable({
  providedIn: 'root',
})
export class I18nService {
    readonly idioma = signal<'es' | 'en'>(this.leerIdioma());

    constructor() {
        this.aplicarAtributoHtml();
    }

    private leerIdioma(): 'es' | 'en' {
        return localStorage.getItem('idioma') === 'en' ? 'en' : 'es';
    }

    private aplicarAtributoHtml(): void {
        document.documentElement.lang = this.idioma() === 'en' ? 'en-US' : 'es-419';
    }

    cambiar(): void {
        this.idioma.set(this.idioma() === 'es' ? 'en' : 'es');
        localStorage.setItem('idioma', this.idioma());
        this.aplicarAtributoHtml();
    }

    t(clave: string): string {
        const diccionario = this.idioma() === 'en' ? EN : ES;
        return diccionario[clave] ?? clave;
    }

    valor(prefijo: string, valor: string | null | undefined): string {
        if (!valor) {
            return '-';
        }
        const clave = prefijo + '.' + valor;
        const texto = this.t(clave);
        return texto === clave ? valor : texto;
    }

    cabeceraIdioma(): string {
        return this.idioma() === 'en' ? 'en-US' : 'es-419';
    }

    localeFecha(): string {
        return this.idioma() === 'en' ? 'en-US' : 'es-PE';
    }
}
