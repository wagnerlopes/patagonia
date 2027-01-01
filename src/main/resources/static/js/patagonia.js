/*!
* ==========================================================================
* Patagônia | Sistema de Informações Municipais
* ==========================================================================
* Arquivo : patagonia.js
* Autor   : WagnerSoft IT Solutions
* Versão  : 0.9.1-beta
* Função  : Inicializa os componentes button e adiciona eventos seus eventos.
* ==========================================================================
*/

// Constantes simbólicas
const DEFAULT_USER = 'Usuário';
const DEFAULT_MUNICIPIO = '3524006';

// Função utilitária acesso ao localStorage
const storage = {
  get(key, defaultValue = null) {
    return localStorage.getItem(key) || defaultValue;
  },

  set(key, value) {
    localStorage.setItem(key, value);
  },

  remove(key) {
    localStorage.removeItem(key);
  }
};

// Evento carregameto da página
document.addEventListener('DOMContentLoaded', init);

// Eventos adicionados ao carregar a pagina
function init(){
	
  // Configura Botão favoritos
  initFavoritos();

  // Configura Botão tema claro/escuro 	
  initButtonTheme();
  
  // Configura Botão de usuário 	
  initUsuario();

}

// Inicializa botão favoritos
function initFavoritos() {
  const btnFavoritos = document.getElementById('favoritos');
  const form = document.getElementById('form1');
  const municipio = document.getElementById('municipio');
  const favorito = document.getElementById('favorito');
	
  btnFavoritos?.addEventListener('click', () => {
	municipio.value = storage.get('munId', DEFAULT_MUNICIPIO);
	form?.requestSubmit();
  });
  
  favorito?.addEventListener('change', ({target}) => {
    if (target.checked && municipio.value) {
      storage.set('munId', municipio.value);
	  return;
    }
    storage.remove('munId');
  });
  
}

// Inicializa botão de usuário
function initUsuario() {

  // Configura nome de usuário se estiver na sessão	
  const nomeUsuario = document.getElementById('nomeUsuario');
  const sessionUser = sessionStorage.getItem('usuarioNome');
  if (sessionUser) {
    nomeUsuario.textContent = sessionUser;
  }

  // Configura Janela Modal		
  const btnUsuario = document.getElementById('usuario');
  const btnSalvar = document.getElementById('btnSalvarUsuario');
  const modalUsuario = document.getElementById('usuarioModal');
  const nome = document.getElementById('usuarioNome');

  // Instanciar Janela Modal  
  if (!modalUsuario || typeof bootstrap === 'undefined') {
    return;
  }
  const modal = new bootstrap.Modal(modalUsuario);

  modalUsuario?.addEventListener('shown.bs.modal', () => {
    nome.value = sessionStorage.getItem('usuarioNome') || DEFAULT_USER;
    nome.focus();
    nome.select();
  });
    	
  btnUsuario?.addEventListener('click', () => {
	modal.show();
  });

  btnSalvar?.addEventListener('click', () => {
	const novoNome = nome.value.trim() || DEFAULT_USER;
    sessionStorage.setItem('usuarioNome', novoNome);
	nomeUsuario.textContent = nome.value || DEFAULT_USER;
    modal.hide();
  });
}

// Inicializa botão de tema claro/escuro
function initButtonTheme() {
	
  const html = document.documentElement;
  const themeIcon = document.getElementById('themeIcon');
  const themeToggle = document.getElementById('themeToggle');
  
  const savedTheme = storage.get('theme', 'light');
  html.setAttribute('data-bs-theme', savedTheme);
  themeIcon.className = savedTheme === 'dark' ? 'bi bi-sun' : 'bi bi-moon';
	
  themeToggle?.addEventListener('click', () => {
    const next = html.getAttribute('data-bs-theme') === 'dark' ? 'light' : 'dark';
    html.setAttribute('data-bs-theme', next);
    storage.set('theme', next);
	themeIcon.className = next === 'dark' ? 'bi bi-sun' : 'bi bi-moon';
  });

}
