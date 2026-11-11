import { createRouter, createWebHistory } from 'vue-router'
import LoginPage from '../pages/LoginPage.vue'
import PainelLayout from '../components/PainelLayout.vue'
import UsuariosPage from '../pages/UsuariosPage.vue'
import CaixaPage from '../pages/CaixaPage.vue'
import CadastroPage from '../pages/CadastroPage.vue'

// Mesmas rotas do painel em React: "/" (login), "/painel" -> "/painel/usuarios",
// e as páginas do painel dentro do PainelLayout.
export default createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', component: LoginPage },
    {
      path: '/painel',
      component: PainelLayout,
      redirect: '/painel/usuarios',
      children: [
        { path: 'usuarios', component: UsuariosPage },
        { path: 'caixa', component: CaixaPage },
        { path: 'cadastro', component: CadastroPage },
      ],
    },
  ],
})
