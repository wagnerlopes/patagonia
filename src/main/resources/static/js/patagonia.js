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
	const munId = localStorage.getItem('munId') || '3524006';
	municipio.value = munId;
	form.requestSubmit();
  });
  
  favorito?.addEventListener('change', () => {
    if (favorito.checked && municipio.value) {
      localStorage.setItem('munId', municipio.value);
    } else {
      localStorage.removeItem('munId');
    }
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
  const modal = new bootstrap.Modal(modalUsuario);

  modalUsuario.addEventListener('shown.bs.modal', () => {
    nome.value = sessionStorage.getItem('usuarioNome') || 'Usuário';
    nome.focus();
    nome.select();
  });
    	
  btnUsuario?.addEventListener('click', () => {
	modal.show();
  });

  btnSalvar.addEventListener('click', () => {
    sessionStorage.setItem('usuarioNome', nome.value);
	nomeUsuario.textContent = nome.value || 'Usuário';
    modal.hide();
  });
}

// Inicializa botão de tema claro/escuro
function initButtonTheme() {
  const html = document.documentElement;
  localStorage.setItem('theme', html.getAttribute('data-bs-theme'));

  document.getElementById('themeToggle').addEventListener('click', () => {
    const current = html.getAttribute('data-bs-theme') || 'light';
    const next = current === 'dark' ? 'light' : 'dark';
    html.setAttribute('data-bs-theme', next);
    localStorage.setItem('theme', next);
	document.getElementById('themeIcon').className = next === 'dark' ? 'bi bi-sun' : 'bi bi-moon';
  });
}
