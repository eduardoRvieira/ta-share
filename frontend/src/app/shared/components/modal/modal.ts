import { Component, input, output } from '@angular/core';

@Component({
  selector: 'app-modal',
  templateUrl: './modal.html'
})

/* Janela Pop-Up */
export class Modal {

  readonly aberto = input.required<boolean>();
  readonly titulo = input.required<string>();
  readonly subtitulo = input<string | null>(null);
  readonly mostrarAvisoObrigatorio = input(false);
  readonly tituloId = input('titulo-modal');
  readonly largura = input<'md' | 'lg'>('lg');

  /*  Clique no X ou Fora */
  readonly fechar = output<void>();
}