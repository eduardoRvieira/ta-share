import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

/* Controla se essa rota pode ser, ou não, aberta */
export const authGuard: CanActivateFn = () => {

  /* Acesso ao serviço de autenticação e ao gerencimaneto de rotas */
  const auth = inject(AuthService);
  const router = inject(Router);

  /* Libera a passagem se estiver o usuário estiver logado */
  if (auth.estaLogado()) {
    return true;
  }

  /* Redireciona automaticamente para a tela de login */
  return router.createUrlTree(['/login']);
};