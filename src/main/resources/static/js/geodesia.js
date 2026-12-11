/*******************************
 * Geodesia
 * - Inicializa Open Street Map
 * - Configura evento dos botões
 * - Chamada de API remota 
 *******************************/

const App = {
	
  map: null,
  layerLocais: null,
  layerEstacoes: null,
  localizacaoAtual: null,
  localOrigem: null,
  localDestino: null,
    
  dom: {}

};

document.addEventListener('DOMContentLoaded', init);

function init() {
  initMap();
  cacheDom();
  bindEvents();
}

/* ------------------- */
/* Objetos do DOM      */
/* ------------------- */
function cacheDom() {

  App.dom = {
	
    btAzimuteDistancia: document.getElementById('btAzimuteDistancia'),
	btDistancia: document.getElementById('btDistancia'),
	btLimpar: document.getElementById('btLimpar'),
	btNavegar: document.getElementById('btNavegar'),

	munOrigem: document.getElementById('munOrigem'),
	munDestino: document.getElementById('munDestino'),
	
    origemId: document.getElementById('origemId'),
    destinoId: document.getElementById('destinoId'),

	spanOrigem: document.getElementById('spanOrigem'),
	spanDestino: document.getElementById('spanDestino'),
			
    lat1: document.getElementById('lat1'),
    lon1: document.getElementById('lon1'),
    lat2: document.getElementById('lat2'),
    lon2: document.getElementById('lon2')
  };
}

// Inicializa o Mapa
function initMap() {

  // Lista de locais padrão
  const locais_array = [
	{
	  nome: "Brasília",
	  coords: [-15.800800, -47.859910],
	  descricao: "Capital Federal - Bandeira Nacional",
	  observacao: "Alt 1.100 m"
	},
	{
	  nome: "São Paulo",
	  coords: [ -23.550385,  -46.633956],
	  descricao: "Marco zero da Cidade de São Paulo",
	  observacao: "Alt 760 m"
	},
	{
	  nome: "Itupeva",
	  coords: [-23.157090,  -47.051050],
	  descricao: "Prefeitura Municipal de Itupeva",
	  observacao: "Alt 623 m"
	},
	{
	  nome: "Estação Geodésica 1730",
	  coords: [-23.2446210136, -46.9411063039],
	  descricao: "Jundiaí - Serra do Japi",
	  observacao: "SIRGAS2000 - Altitude 1.216 m"
	},
	{
	  nome: "Estação Geodésica 2852Z",
	  coords: [-22.8511111111, -47.1166666667],
	  descricao: "Campinas - SP-340",
	  observacao: "SIRGAS2000 - Altitude 599 m"
	},
	{
	  nome: "Estação Geodésica 2862Z",
	  coords: [-23.1888888889, -46.8847222222],
	  descricao: "Jundiaí - Catedral Nossa Senhora do Desterro",
	  observacao: "SIRGAS2000 - Altitude 752 m"
    },
    {
      nome: "Estação Geodésica 93807",
      coords: [-23.1367396089, -47.1668108481],
      descricao: "Indaiatuba - Bairro Videiras",
      observacao: "SIRGAS2000 - Alt 637 m"
    },
    {
      nome: "Estação Geodésica 93945",
      coords: [-23.1796478483, -47.3030324261],
      descricao: "Salto - Jardim São Gabriel",
      observacao: "SIRGAS2000 - Altitude 558 m"
    }
  ];

  // Inicia o mapa e centraliza mapa no ponto default view nivel 10
  App.map = L.map('map').setView(locais_array[1].coords, 10);
  
  if (!(App.map instanceof L.Map)) {
      throw new Error('Falha ao inicializar o mapa');
  }
  
  const m = App.map;

  // Cria grupo de camadas de pontos relevantes
  App.layerEstacoes = L.layerGroup().addTo(m);
  App.layerLocais = L.layerGroup().addTo(m);
  
  // Cria as camadas de tiles do mapa
  const osm = L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '© OpenStreetMap contributors',
    maxZoom: 19
  });

  const esriSat = L.tileLayer('https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}', {
    attribution: 'Tiles © Esri, USGS, NOAA',
    maxZoom: 19
  });

  const cartoLight = L.tileLayer('https://{s}.basemaps.cartocdn.com/light_all/{z}/{x}/{y}{r}.png', {
    attribution: '© OSM & © CARTO',
    subdomains: 'abcd',
    maxZoom: 20
  });

  // Controle lateral de camadas do mapa
  const baseMaps = {
    "OpenStreetMap": osm,
    "Esri Satélite": esriSat,
	"Carto Light": cartoLight
  };
  
  // Adiciona camada padrão (OSM)
  osm.addTo(m);

  // Marcadores padrão e rota entre eles
  const marcadorDF = L.marker(locais_array[0].coords).bindPopup("<b>" + locais_array[0].nome + "</b><br>" + locais_array[0].descricao + "</b><br>" + locais_array[0].observacao);
  const marcadorSP = L.marker(locais_array[1].coords).bindPopup("<b>" + locais_array[1].nome + "</b><br>" + locais_array[1].descricao + "</b><br>" + locais_array[1].observacao);
  const marcadorIT = L.marker(locais_array[2].coords).bindPopup("<b>" + locais_array[2].nome + "</b><br>" + locais_array[2].descricao + "</b><br>" + locais_array[2].observacao);
  var distanciaMetros = App.map.distance(locais_array[0].coords, locais_array[1].coords);
  var distanciaKm = (distanciaMetros / 1000).toFixed(1);

  const rota = L.polyline([marcadorDF.getLatLng(), marcadorSP.getLatLng()], {color: 'red'}).bindPopup(`Rota Brasília → São Paulo<br>Distância: ${distanciaKm} Km`);

  // Adiciona marcadores padrão ao mapa
  marcadorIT.addTo(m);
  marcadorDF.addTo(m);
  marcadorSP.addTo(m);
  rota.addTo(m);

  // Adiciona estações geodésicas e suas informações
  locais_array.slice(3).forEach(function(local) {
    L.marker(local.coords)
     .addTo(App.layerEstacoes)
     .bindPopup("<b>" + local.nome + "</b><br>" + local.descricao + "</b><br>" + local.observacao);
  });

  // Raio de 1km do local padrão
  const circulo = L.circle(marcadorIT.getLatLng(), {
      radius: 1000,
      color: 'red',
      fillColor: '#f03',
      fillOpacity: 0.5
  }).addTo(m);
    
  // Controle lateral de pontos
  const overlayMaps = {
	"Brasília": marcadorDF,
	"São Paulo": marcadorSP,
	"Itupeva": marcadorIT,
    "Rota Brasília-São Paulo": rota,
	"Estações Geodésicas": App.layerEstacoes,
    "Raio de 1 Km": circulo
  };

  L.control.layers(baseMaps, overlayMaps).addTo(m);

  // Adiciona escala gráfica ao mapa
  L.control.scale({
    position: 'bottomleft', // opções: 'topleft', 'topright', 'bottomleft', 'bottomright'
    imperial: false,        // desativa milhas/pés
    metric: true            // ativa metros/km
  }).addTo(m);

  // Obtendo localização aproximada pelo navegador
  m.locate({setView: true, maxZoom: 16, enableHighAccuracy: true});

  m.on('locationfound', function(e) {
    L.marker(e.latlng)
     .addTo(m)
     .bindPopup('Local atual aproximado')
     .openPopup();
    App.localizacaoAtual = e.latlng;
  });

  m.on('locationerror', function(e) {
    alert(e.message);
  });

}

/* ------------------- */
/* Registro de Eventos */
/* ------------------- */
function bindEvents() {

  const d = App.dom;
  
  d.btAzimuteDistancia?.addEventListener('click', onAzimuteDistanciaClick);
  d.btDistancia?.addEventListener('click', onDistanciaClick);
  d.btLimpar?.addEventListener('click', onLimparClick);
  d.btNavegar?.addEventListener('click', onNavegarClick);
  d.munOrigem?.addEventListener('change', onMunicipioChange);
  d.munDestino?.addEventListener('change', onMunicipioChange);
  d.origemId?.addEventListener('change', onLocalidadeChange);
  d.destinoId?.addEventListener('change', onLocalidadeChange);
  d.spanOrigem?.addEventListener('click', onSpanClick);
  d.spanDestino?.addEventListener('click', onSpanClick);

  App.map.on('click', onMapClick);
}

function onSpanClick(e) {
  console.log(`Clicado: ${e.currentTarget.id}`);
  const inputGroup = e.currentTarget.closest('.input-group'); 
  const id = inputGroup.querySelector('select').dataset.info;
  console.log(id);
  if (id === 'localOrigem')
    App.map.setView(App.localOrigem?.coords, 10);
  if (id === 'localDestino')
    App.map.setView(App.localDestino?.coords, 10);
}

// Limpeza da tela do mapa
function onLimparClick(e) {
  App?.layerLocais?.clearLayers();
  App.localOrigem = null;
  App.localDestino = null;
  App.dom.origemId.selectedIndex = 0;
  App.dom.destinoId.selectedIndex = 0;
  document.querySelectorAll('.coord').forEach(input => input.value = '');	
  console.clear();
  console.log(`Clicado: ${e.currentTarget.textContent.trim()}`);
}

// Ao selecionar um municipio carrega a lista de localidades
async function onMunicipioChange(e) {
  try {
	const ibgeId = e.currentTarget.value;
	console.log(`IBGE ID: ${ibgeId}`);
	
	const localidades = await listarLocalidadesMunicipio(ibgeId);

    const select = document.getElementById(e.target.dataset.localidade);

    // Limpa opções existentes
    select.innerHTML = '<option value="">Selecione a localidade...</option>';

    // Adiciona novas opções
    Object.entries(localidades)
      .sort(([, x], [, y]) => x.localeCompare(y, 'pt-BR'))
      .forEach(([id, descricao]) => {
        const option = document.createElement('option');
        option.value = id;
        option.textContent = descricao;
        select.appendChild(option);
      });
  } catch (erro) {
    console.error('Erro listando localidades:', erro);
  }
}

// Ao selecionar localidade na lista navega para o local
async function onLocalidadeChange(e) {
  try {
    const id = e.target.value;
    console.log("Origem (ID) = " + id);
	
    const local = await consultarLocal(id);

    if (!local?.coords) {
      alert('Localidade não encontrada.');
      return;
    }

    console.log(local);

    // Centraliza no ponto
    App.map.flyTo(local.coords, 10);

    // Adiciona marcador
    L.marker(local.coords)
     .addTo(App.layerLocais)
     .bindPopup(`<b>Localidade: ${local.nome}</b><br>Município: ${local.municipio} - ${local.uf} (${local.munIbgeId})<br>Distrito: ${local.distrito}<br>Microrregião: ${local.microrregiao}<br>Mesorregião: ${local.mesorregiao}`)
     .openPopup();

	 if (e.target.dataset.info === 'localOrigem') App.localOrigem = local;
     if (e.target.dataset.info === 'localDestino') App.localDestino = local;
  } catch (erro){
    console.error("Erro alterando localidade:", erro);
  }
}

// Função chamada ao clicar no botão azimute e distância (entre os pontos clicados)
async function onAzimuteDistanciaClick(e) {
  try {

	console.log(`Clicado: ${e.currentTarget.textContent.trim()}`);
	
	const d = App.dom;
    const lat1 = d.lat1.value.trim();
    const lon1 = d.lon1.value.trim();
    const lat2 = d.lat2.value.trim();
	const lon2 = d.lon2.value.trim();
	
	if (!lat1 || !lon1 || !lat2 || !lon2) {
	  alert("Clique na origem e no destino.");
	  return;
	}
	
    const data = await consultarDistanciaEntrePontos(lat1, lon1, lat2, lon2);
	
    if (data) {
	  console.log("Info: ", data);
	  const azv = Number.isNaN(data.azv) ? "Valor inválido" : Number(data.azv).toFixed(1);
	  const azm = Number.isNaN(data.azm) ? "Valor inválido" : Number(data.azm).toFixed(1);
 	  const rota = L.polyline([[lat1, lon1], [lat2, lon2]], {color: 'red'}).bindPopup(`<ul><li>Distância: ${(data.distancia/1000).toFixed(1)} Km<li>AzV: ${azv}°<li>AzM:${azm}°</ul>`);
	  rota.addTo(App.layerLocais);
	  App.map.fitBounds(rota.getBounds());
	  rota.openPopup();
    }
  } catch (erro) {
    console.error('Erro ao consultar distância:', erro);
  }	
  
}

// Ao clicar no botão distancia
async function onDistanciaClick(e) {
  try {

	console.log(`Clicado: ${e.currentTarget.textContent.trim()}`);
	
	const origemId = App.dom.origemId?.value.trim();
    const destinoId = App.dom.destinoId?.value.trim();
	
    if (!origemId || !destinoId) {
      alert("Informe a origem e o destino.");
      return;
    }
	
    const data = await consultarDistancia(origemId, destinoId);

	if (!data?.origem || !data?.destino || typeof data?.distancia !== 'number') {
	  alert('Não foi possível calcular a distância.');
	  return;
	}
			
    console.log("Distância = ", data);
    const info = `<ul><li>Origem: ${data.origem}</li><li>Destino: ${data.destino}</li><li>Distância: ${data.distancia.toLocaleString('pt-BR')} ${data.unidade}</li></ul>`
    const rota = L.polyline([App.localOrigem.coords, App.localDestino.coords], {color: 'red'}).bindPopup(info);
    rota.addTo(App.layerLocais);
    App.map.fitBounds(rota.getBounds());
    rota.openPopup();

  } catch (erro) {
    console.error('Erro ao consultar distância:', erro);
  }	

}

// Determina rota para navegar ao destino informando Azm/Dist
async function onNavegarClick(e) {

  console.log(`Clicado: ${e.currentTarget.textContent.trim()}`);
  
  const d = App.dom;
  const latitude = d.lat2.value.trim() || App.localizacaoAtual.lat;
  const longitude = d.lon2.value.trim() || App.localizacaoAtual.lng;

  const azimute = parseFloat(prompt("Informe o azimute magnético:"));
  if (isNaN(azimute)) {
    alert("Azimute inválido");
    return;
  }

  const distancia = parseFloat(prompt("Informe a distância (km):"));
  if (isNaN(distancia)) {
    alert("Distância inválida");
    return;
  }
  
  try {
    const data = await consultarPontoRemoto(latitude, longitude, azimute, distancia);
    if (data) {
  	  console.log("Destino: ", data);
	  const lat2 = Number.isNaN(data.lat) ? "Valor inválido" : Number(data.lat).toFixed(6);
	  const lon2 = Number.isNaN(data.lon) ? "Valor inválido" : Number(data.lon).toFixed(6);
      const fim = L.marker([lat2, lon2]);
      const linha = L.polyline([[latitude, longitude], fim.getLatLng()], {color: 'red'});
      fim.addTo(App.layerLocais);
      linha.addTo(App.layerLocais);
    }
  } catch (erro) {
    console.error('Erro ao consultar ponto remoto:', erro);
  }	
  
}

function onMapClick(e) {
	
  const lat = e.latlng.lat;
  const lng = e.latlng.lng;

  // mostra no console
  console.log("Coordenadas clicadas:", lat, lng);

  const d = App.dom;
  
  // Salva coordenadas anteriores
  d.lat1.value = d.lat2.value;
  d.lon1.value = d.lon2.value;

  // Coordenadas atuais do ponto clicado  	
  d.lat2.value = lat;
  d.lon2.value = lng;

  // Cria marcador no ponto clicado
  L.marker([lat, lng])
    .bindPopup(`Coordenadas: ${lat.toFixed(5)}, ${lng.toFixed(5)}`)
    .addTo(App.layerLocais)
    .openPopup();
}

/* ------------------------- */
/* Chamadas da API Babilonia */
/* ------------------------- */

// Chamada assincrona da api remota localidade por ID
async function consultarLocal(id) {
  try {
    const response = await fetch(`https://babilonia.local/api/v1/localidade/id?id=${id}`, {
      method: "GET",
      headers: {
        "x-api-key": "3f6988fd-feff-477a-9772-c2ceefda3b39"
      }   
    });
    if (!response.ok) {
      throw new Error("Erro na requisição: " + response.status);
    }
    
    const data = await response.json();

    const local = { 
      nome: data.properties.localidade,
      coords: [data.geometry.coordinates[0], data.geometry.coordinates[1]], // Leaflet espera [lat, lon]
	  municipio: data.properties.municipio,
	  munIbgeId: data.properties.munIbgeID,
      distrito: data.properties.distrito,
      microrregiao: data.properties.microrregiao,
      mesorregiao: data.properties.mesorregiao,
      uf: data.properties.uf
    };

    return local;
  } catch (error) {
    console.error("Erro ao buscar localidade: ", error);
    return null;
  }
}

// Chamada da api remota distancia entre localidades por ID
async function consultarDistancia(origemId, destinoId) {
	
    const response = await fetch(`https://babilonia.local/api/v1/localidade/distancia?origem=${origemId}&destino=${destinoId}`, {
      method: "GET",
      headers: {
        "x-api-key": "3f6988fd-feff-477a-9772-c2ceefda3b39"
      }   
    });
	
	if (!response.ok) {
	    throw new Error(`Erro HTTP ${response.status}`);
	}
	    
    return response.json();
}

// Chamada da api remota localidades de municipio por IBGE_ID
async function listarLocalidadesMunicipio(ibgeId) {
  const response = await fetch(`https://babilonia.local/api/v1/localidade/municipio?ibgeId=${ibgeId}`, {
    method: "GET",
    headers: {
      "x-api-key": "3f6988fd-feff-477a-9772-c2ceefda3b39"
    }   
  });
	
  if (!response.ok) {
    throw new Error(`Erro HTTP ${response.status}`);
  }
    
  return response.json();
}

/* ------------------------- */
/* Chamadas da API Patagonia */
/* ------------------------- */

// Chamada da API Local: distancia entre dois pontos
async function consultarDistanciaEntrePontos(lat1, lon1, lat2, lon2) {
    
  const response = await fetch(`https://patagonia.local:8443/distancias/vincenty?lat1=${lat1}&lon1=${lon1}&alt1=1&lat2=${lat2}&lon2=${lon2}&alt2=1`, {
    method: "GET"
  });
	
  if (!response.ok) {
    throw new Error(`Erro HTTP ${response.status}`);
  }
    
  return response.json();
}

// Chamada da API Local: ponto remoto (origem, azm, dist)
async function consultarPontoRemoto(lat1, lon1, azm, dist) {
  const response = await fetch(`https://patagonia.local:8443/navegacao?lat1=${lat1}&lon1=${lon1}&azm=${azm}&dist=${dist}`, {
    method: "GET"
  });
	
  if (!response.ok) {
    throw new Error(`Erro HTTP ${response.status}`);
  }
    
  return response.json();
}
