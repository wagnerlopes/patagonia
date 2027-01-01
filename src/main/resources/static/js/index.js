/*!
* ==========================================================================
* Patagônia | Sistema de Informações Municipais
* ==========================================================================
* Arquivo : index.js
* Autor   : WagnerSoft IT Solutions
* Versão  : 0.9.1-beta
* Função  : Inicializa componentes, carrega os gráficos e chamadas API IBGE.
* ==========================================================================
*/

document.addEventListener('DOMContentLoaded', init);

// Eventos adicionados ao carregar a pagina
function init(){
	
  // Inicializa gráficos quando tem id com 7 dígitos
  const id = new URLSearchParams(window.location.search).get("id") || '3524006';
  
  const municipioValido = id && /^\d{7}$/.test(id); // existe id com 7 dígitos
  
  if (municipioValido) {
    initCharts(id);
  } else {
    console.error("Código de município inválido:", id);
  }
	
  // Esconde botão favoritos
  const btnFavoritos = document.getElementById('favoritos');
  if (btnFavoritos) {
    btnFavoritos.classList.remove('d-none');
  }
  
}
  
// Inicializa graficos quando tem id de município válido
function initCharts(munId) {
	
  // Placeholder visual
  const popChartHtml = document.getElementById('popChart');
  const pibChartHtml = document.getElementById('pibChart');

  if (!popChartHtml || !pibChartHtml) {
    console.error("Elementos dos gráficos não encontrados.");
    return;
  }
    
  // Gráfico de população
  const popChart = criarGrafico(
    popChartHtml,
    'rgba(54, 162, 235, 0.7)',
    context =>
      context.raw.toLocaleString('pt-BR') + ' habitantes'
  );
  
  // Gráfico de PIB
  const pibChart = criarGrafico(
    pibChartHtml,
    'rgba(40, 167, 69, 0.7)',
    context =>
      'R$ ' +
      context.raw.toLocaleString('pt-BR', {
        minimumFractionDigits: 1,
        maximumFractionDigits: 1
      }) +
      ' milhões'
  );

  // Chamada API SIDRA IBGE - Série População do Município
  carregarDados(munId, popChart, '6579', '9324');

  // Chamada API SIDRA IBGE - Série PIB do Município
  carregarDados(munId, pibChart, '5938', '37', 1000);
}

// Função genérica para criar gráficos
function criarGrafico(elemento, cor, formatarTooltip = null) {

  const graficoExistente = Chart.getChart(elemento);

  if (graficoExistente) {
    graficoExistente.destroy();
  }

  return new Chart(elemento, {
    type: 'bar',

    data: {
      labels: [],
      datasets: [{
        data: [],
        backgroundColor: cor,
        borderColor: cor,
        borderWidth: 1
      }]
    },

    options: {
      responsive: true,
      maintainAspectRatio: false,

      plugins: {
        legend: {
          display: false
        },

        tooltip: {
          boxPadding: 3,
          callbacks: formatarTooltip ? { label: formatarTooltip } : {}
        }
      }
    }
  });
}

// Função genérica para carremento de dados API SIDRA IBGE
async function carregarDados(munId, chart, tabela, variavel, divisor = 1) {
	
  try {

    const response = await fetch(getUri(tabela, variavel, munId));

    if (!response.ok) {
      throw new Error(`Erro HTTP: ${response.status}`);
    }

    const dados = await response.json();

    if (!Array.isArray(dados) || dados.length < 2) {
      throw new Error("Nenhum dado disponível.");
    }

    const serieValida = dados.slice(1)
      .map(item => ({
        ano: item.D3N,
        valor: Number(item.V) / divisor
      }))
      .filter(item =>
        item.ano &&
        Number.isFinite(item.valor)
      )
	  .sort((a, b) =>
        Number(a.ano) - Number(b.ano)
      );
	  
    chart.data.labels = serieValida.map(item => item.ano);

    chart.data.datasets[0].data = serieValida.map(item => item.valor);

    chart.update();

    return serieValida;

  } catch (error) {
    console.error("Erro ao carregar dados:", error);
    return null;
  }
}

const getUri = (tab, valor, munId) => `https://apisidra.ibge.gov.br/values/t/${tab}/n6/${munId}/v/${valor}/p/all`;
