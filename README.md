# Portaria multiempresa (MVP mockado)

Protótipo navegável do novo sistema de portaria e rastreamento de viagens, com o perfil Admin da plataforma.
Tudo roda numa única página (`index.html`), sem banco de dados e sem dados reais: empresas, usuários, placas e viagens são fictícios.

## O que tem
- Criação do administrador da plataforma no primeiro acesso, sem senha padrão (a senha não é salva).
- Visão geral da frota: na rua e no pátio.
- Escoltas e viagens: mapa em canvas próprio, sem biblioteca, com veículos simulados nas rodovias de SP, mais as tabelas de viagens ativas e encerradas.
- Nova entrega, escolta ou coleta: o botão acima do mapa abre o formulário, calcula o trajeto e coloca a viagem no mapa e nas tabelas.
- Frotas: veículos próprios por categoria, na rua, no pátio ou fora de uso, com cadastro e edição.
- Agregados: processo de liberação por etapa, situação e última entrada, com os campos da planilha original.
- Funcionários e gestores num cadastro só, com a planilha de origem de cada pessoa. O traço indica um dado que a planilha de origem não tem.
  - Colunas em comum: Empresa, Filial e Nome. Setor e Situação têm o mesmo nome nas duas planilhas, mas conteúdo diferente: em Gestores viram Cargo e Sinal de situação.
  - A junção é por empresa e nome, porque a planilha Gestores não tem documento. Quando as duas têm o mesmo dado, vale o que já estava no cadastro.
- Visitantes: os campos da planilha original.
- Estacionamento: cartões e veículos, com vínculo a funcionário ou agregado, cadastro, edição e exclusão.
- Terceiros: consulta de risco válida por 93 dias, contagem por filial e situação, cadastro, edição, exclusão, nova consulta e entrada (bloqueada com consulta vencida ou não liberado).
- Filtros por qualquer dado em Agregados, Estacionamento, Funcionários, Terceiros e Visitantes.
- Empresas, matriz de perfis e permissões, e auditoria.

## Planilhas do sistema original
| Planilha | Onde está | Situação |
| --- | --- | --- |
| Visitantes | Visitantes | Usada |
| Estacionamento | Estacionamento | Usada |
| Agregados | Agregados | Usada |
| Entrega | Escoltas e viagens | Usada |
| Gestores | Funcionários | Usada |
| Terceiros | Terceiros | Usada em parte: falta a foto |
| Funcionários | Funcionários | Usada em parte: faltam documento, telefone, observação e foto |
| Carreta | | Ainda não usada |
| Autorização prévia | | Ainda não usada |
| Registros | | Ainda não usada (a Auditoria registra as ações, mas sem as colunas da planilha) |

## Lista de tarefas
Feito
- [x] Cadastro da frota própria, com veículos na rua, no pátio ou fora de uso
- [x] Criar viagens, escoltas e coletas
- [x] Encerrar uma viagem
- [x] Aba Funcionários no lugar de Usuários
- [x] Gestores junto com Funcionários, com a origem de cada pessoa
- [x] Agregados, com o processo e a situação de cada um
- [x] Terceiros, por filial e situação da consulta
- [x] Estacionamento, com vínculo a funcionário ou agregado
- [x] Visitantes
- [x] Busca e filtros por qualquer dado

Falta
- [ ] Carreta: entrada e saída de carretas, com cavalo, motorista e quem liberou
- [ ] Autorização prévia
- [ ] Registros, com as colunas da planilha original
- [ ] Documento, telefone, observação e foto em Funcionários
- [ ] Foto em Terceiros
- [ ] Processo de admissão de cada funcionário, etapa por etapa
- [ ] Telas dos outros perfis: Gestor, Supervisor, Porteiro, Ajudante, Agregado e Auditoria
- [ ] Login mockado com troca de perfil, para ver cada permissão funcionando
- [ ] Importar planilhas no formato exato do arquivo atual, juntando Gestores e Funcionários
- [ ] Exportar em Excel, com um botão para a planilha Gestores e outro para Funcionários

## Como abrir
Abra `index.html` no navegador. Não precisa de servidor.

## Dados do mapa
O mapa usa dados de domínio público da [Natural Earth](https://www.naturalearthdata.com/), como rodovias, limites estaduais e áreas urbanas, recortados para SP e embutidos na página (cerca de 63 KB).
`tools/build_geo.py` gera esse recorte e calcula os trajetos pelas rodovias. Ele usa os arquivos GeoJSON da Natural Earth, mais shapely e networkx.
