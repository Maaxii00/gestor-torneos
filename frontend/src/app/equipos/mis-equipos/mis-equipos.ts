import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { EquipoService } from '../../services/equipo.service';
import { Equipo } from '../../models/equipo';
import { Escudo } from '../../compartido/escudo/escudo';
import { problemaConLogo } from './validar-logo';

@Component({
  selector: 'app-mis-equipos',
  imports: [ReactiveFormsModule, RouterLink, Escudo],
  templateUrl: './mis-equipos.html',
  styleUrl: './mis-equipos.scss',
})
export class MisEquipos implements OnInit {

  private readonly fb = inject(FormBuilder);
  private readonly equipoService = inject(EquipoService);

  protected readonly equipos = signal<Equipo[]>([]);
  protected readonly error = signal<string | null>(null);
  protected readonly enviando = signal(false);

  /** Id del equipo cuyo logo se está subiendo (para desactivar sus botones). */
  protected readonly subiendoLogo = signal<number | null>(null);
  protected readonly errorLogo = signal<{ equipoId: number; mensaje: string } | null>(null);

  protected readonly formulario = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(60)]],
    tag: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(5)]],
  });

  ngOnInit(): void {
    this.equipoService.mios().subscribe({
      next: (equipos) => this.equipos.set(equipos),
    });
  }

  crear(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }

    this.enviando.set(true);
    this.error.set(null);

    const { nombre, tag } = this.formulario.getRawValue();

    this.equipoService.crear({ nombre: nombre.trim(), tag: tag.trim().toUpperCase() }).subscribe({
      next: (nuevo) => {
        this.equipos.update((lista) => [...lista, nuevo]);
        this.formulario.reset();
        this.enviando.set(false);
      },
      error: (e: HttpErrorResponse) => {
        this.error.set(e.error?.mensaje ?? 'No se pudo crear el equipo');
        this.enviando.set(false);
      },
    });
  }

  elegirLogo(equipo: Equipo, evento: Event): void {
    const selector = evento.target as HTMLInputElement;
    const archivo = selector.files?.[0];
    // Vaciamos el selector para que se pueda volver a elegir el mismo archivo
    selector.value = '';
    if (!archivo) {
      return;
    }

    const problema = problemaConLogo(archivo);
    if (problema) {
      this.errorLogo.set({ equipoId: equipo.id, mensaje: problema });
      return;
    }

    this.subiendoLogo.set(equipo.id);
    this.errorLogo.set(null);

    this.equipoService.subirLogo(equipo.id, archivo).subscribe({
      next: (actualizado) => this.terminarCambioDeLogo(actualizado),
      error: (e: HttpErrorResponse) => this.fallarCambioDeLogo(equipo, e, 'No se pudo subir el logo'),
    });
  }

  quitarLogo(equipo: Equipo): void {
    this.subiendoLogo.set(equipo.id);
    this.errorLogo.set(null);

    this.equipoService.quitarLogo(equipo.id).subscribe({
      next: () => this.terminarCambioDeLogo({ ...equipo, logoUrl: null, logoTono: null }),
      error: (e: HttpErrorResponse) => this.fallarCambioDeLogo(equipo, e, 'No se pudo quitar el logo'),
    });
  }

  private terminarCambioDeLogo(actualizado: Equipo): void {
    this.equipos.update((lista) => lista.map((e) => (e.id === actualizado.id ? actualizado : e)));
    this.subiendoLogo.set(null);
  }

  private fallarCambioDeLogo(equipo: Equipo, e: HttpErrorResponse, porDefecto: string): void {
    this.errorLogo.set({ equipoId: equipo.id, mensaje: e.error?.mensaje ?? porDefecto });
    this.subiendoLogo.set(null);
  }
}
