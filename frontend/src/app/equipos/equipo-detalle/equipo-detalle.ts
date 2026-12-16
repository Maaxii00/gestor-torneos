import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { EquipoService } from '../../services/equipo.service';
import { JugadorService } from '../../services/jugador.service';
import { AuthService } from '../../services/auth.service';
import { Equipo } from '../../models/equipo';
import { Jugador, JugadorRequest, POSICIONES, REGIONES } from '../../models/jugador';
import { Escudo } from '../../compartido/escudo/escudo';
import { PosicionPipe } from '../../pipes/posicion.pipe';
import { urlOpgg } from '../../utils/opgg';

@Component({
  selector: 'app-equipo-detalle',
  imports: [ReactiveFormsModule, Escudo, PosicionPipe],
  templateUrl: './equipo-detalle.html',
  styleUrl: './equipo-detalle.scss',
})
export class EquipoDetalle implements OnInit {

  readonly id = input.required<string>();

  private readonly fb = inject(FormBuilder);
  private readonly equipoService = inject(EquipoService);
  private readonly jugadorService = inject(JugadorService);
  private readonly auth = inject(AuthService);

  protected readonly equipo = signal<Equipo | null>(null);
  protected readonly jugadores = signal<Jugador[]>([]);
  protected readonly error = signal<string | null>(null);
  protected readonly errorFormulario = signal<string | null>(null);
  protected readonly enviando = signal(false);

  /** null = el formulario está cerrado; 'nuevo' = añadiendo; un número = editando ese jugador. */
  protected readonly editando = signal<'nuevo' | number | null>(null);

  protected readonly posiciones = POSICIONES;
  protected readonly regiones = REGIONES;
  protected readonly urlOpgg = urlOpgg;

  protected readonly esCapitan = computed(() => {
    const e = this.equipo();
    return e !== null && e.capitan.id === this.auth.usuarioId();
  });

  protected readonly formulario = this.fb.nonNullable.group({
    nick: ['', [Validators.required, Validators.maxLength(30)]],
    posicion: this.fb.nonNullable.control<JugadorRequest['posicion']>('TOP'),
    riotNombre: ['', [Validators.minLength(3), Validators.maxLength(16), Validators.pattern(/^[^#]*$/)]],
    riotTag: ['', Validators.pattern(/^[\p{L}\p{N}]{3,5}$/u)],
    region: this.fb.nonNullable.control<JugadorRequest['region']>('EUW'),
    aceptaEstadisticas: [false],
  });

  private get equipoId(): number {
    return Number(this.id());
  }

  ngOnInit(): void {
    this.equipoService.obtener(this.equipoId).subscribe({
      next: (equipo) => this.equipo.set(equipo),
      error: () => this.error.set('No se ha encontrado el equipo'),
    });
    this.cargarPlantilla();
  }

  abrirNuevo(): void {
    this.formulario.reset();
    this.errorFormulario.set(null);
    this.editando.set('nuevo');
  }

  abrirEdicion(jugador: Jugador): void {
    this.formulario.setValue({
      nick: jugador.nick,
      posicion: jugador.posicion,
      riotNombre: jugador.riotNombre ?? '',
      riotTag: jugador.riotTag ?? '',
      region: jugador.region,
      aceptaEstadisticas: jugador.aceptaEstadisticas,
    });
    this.errorFormulario.set(null);
    this.editando.set(jugador.id);
  }

  cerrarFormulario(): void {
    this.editando.set(null);
  }

  guardar(): void {
    const v = this.formulario.getRawValue();
    const riotIncompleto = !v.riotNombre.trim() !== !v.riotTag.trim();
    if (this.formulario.invalid || riotIncompleto) {
      this.formulario.markAllAsTouched();
      if (riotIncompleto) {
        this.errorFormulario.set('El Riot ID necesita nombre y tag (o déjalo vacío)');
      }
      return;
    }

    const datos: JugadorRequest = {
      ...v,
      nick: v.nick.trim(),
      riotNombre: v.riotNombre.trim() || null,
      riotTag: v.riotTag.trim() || null,
    };
    const editando = this.editando();
    const peticion = editando === 'nuevo'
      ? this.jugadorService.agregar(this.equipoId, datos)
      : this.jugadorService.editar(this.equipoId, editando as number, datos);

    this.enviando.set(true);
    this.errorFormulario.set(null);
    peticion.subscribe({
      next: () => {
        this.enviando.set(false);
        this.editando.set(null);
        this.cargarPlantilla();
      },
      error: (e: HttpErrorResponse) => {
        this.enviando.set(false);
        this.errorFormulario.set(e.error?.mensaje ?? 'No se pudo guardar el jugador');
      },
    });
  }

  quitar(jugador: Jugador): void {
    this.jugadorService.quitar(this.equipoId, jugador.id).subscribe({
      next: () => this.jugadores.update((lista) => lista.filter((j) => j.id !== jugador.id)),
      error: (e: HttpErrorResponse) => this.error.set(e.error?.mensaje ?? 'No se pudo quitar el jugador'),
    });
  }

  private cargarPlantilla(): void {
    this.jugadorService.deEquipo(this.equipoId).subscribe({
      next: (jugadores) => this.jugadores.set(jugadores),
    });
  }
}
