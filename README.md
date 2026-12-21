# Portaria multiempresa (MVP mockado)

Protótipo navegável do novo sistema de portaria e rastreamento de viagens, com o perfil Admin da plataforma.
Tudo roda numa única página (`index.html`), sem banco de dados e sem dados reais: empresas, usuários, placas e viagens são fictícios.

## O que tem
- Criação do administrador da plataforma no primeiro acesso, sem senha padrão (a senha não é salva).
- Visão geral da frota: na rua e no pátio.
- Escoltas e viagens: mapa em canvas próprio, sem biblioteca, com veículos simulados nas rodovias de SP, mais as tabelas de viagens ativas e encerradas.
- Empresas, usuários por convite, matriz de perfis e permissões, e auditoria.

## Como abrir
Abra `index.html` no navegador. Não precisa de servidor.

## Dados do mapa
O mapa usa dados de domínio público da [Natural Earth](https://www.naturalearthdata.com/), como rodovias, limites estaduais e áreas urbanas, recortados para SP e embutidos na página (cerca de 63 KB).
`tools/build_geo.py` gera esse recorte e calcula os trajetos pelas rodovias. Ele usa os arquivos GeoJSON da Natural Earth, mais shapely e networkx.
