import { Component, input, output } from '@angular/core';
import { Ronda } from '../../models/calendario';
import { Escudo } from '../../compartido/escudo/escudo';

@Component({
  selector: 'app-calendario',
  imports: [Escudo],
  templateUrl: './calendario.html',
  styleUrl: './calendario.scss',
})
export class Calendario {

  readonly rondas = input.required<Ronda[]>();
  readonly esOrganizador = input(false);
  readonly procesando = input(false);

  readonly victoriaRegistrada = output<{ serieId: number; ganadorId: number }>();
}