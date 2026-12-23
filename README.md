# Portaria multiempresa (MVP mockado)

Protótipo navegável do novo sistema de portaria e rastreamento de viagens, com os perfis Administrador e Porteiro.
Tudo roda numa única página (`index.html`), sem banco de dados e sem dados reais: empresas, usuários, placas e viagens são fictícios.

## O que tem
- Login de demonstração sem senha: escolhe-se o Administrador ou o Porteiro de uma de duas empresas, e o menu troca de perfil em um clique. O porteiro só vê a filial dele.
- Portaria: busca por placa, nome ou documento, entrada e saída de visitantes, terceiros, agregados, funcionários e frota, quem está dentro agora e os últimos movimentos.
  - A entrada é bloqueada para terceiro com consulta vencida ou não liberado, agregado em processo e funcionário afastado, inativo ou em admissão. Veículo fora de uso não sai.
  - A chegada de um veículo em viagem encerra a viagem.
- Carretas: entrada e saída com cavalo, motorista, carga e quem liberou. Uma carreta própria muda de situação também em Frotas.
- Visão geral da frota: na rua e no pátio.
- Escoltas e viagens: mapa em canvas próprio, sem biblioteca, com veículos simulados nas rodovias de SP, mais as tabelas de viagens ativas e encerradas.
- Nova entrega, escolta ou coleta: o botão acima do mapa abre o formulário, calcula o trajeto e coloca a viagem no mapa e nas tabelas.
- Frotas: veículos próprios por categoria, na rua, no pátio ou fora de uso, com cadastro e edição.
- Agregados: processo de liberação por etapa, situação e última entrada, com os campos da planilha original.
  - Foto opcional no cadastro, que aparece na lista e na busca da Portaria. É reduzida para até 480 px e, sem banco de dados, some ao recarregar a página.
- Funcionários e gestores num cadastro só, com a planilha de origem de cada pessoa. O traço indica um dado que a planilha de origem não tem.
  - Colunas em comum: Empresa, Filial e Nome. Setor e Situação têm o mesmo nome nas duas planilhas, mas conteúdo diferente: em Gestores viram Cargo e Sinal de situação.
  - A junção é por empresa e nome, porque a planilha Gestores não tem documento. Se a filial for diferente nas duas, vale a de Funcionários.
- Visitantes: os campos da planilha original.
- Estacionamento: cartões e veículos, com vínculo a funcionário ou agregado, cadastro, edição e exclusão.
- Terceiros: consulta de risco válida por 93 dias, contagem por filial e situação, cadastro, edição, exclusão, nova consulta e entrada (bloqueada com consulta vencida ou não liberado).
- Filtros por qualquer dado em Agregados, Estacionamento, Funcionários, Terceiros e Visitantes.
- Empresas. As abas Planilhas, Perfis e permissões e Auditoria estão escondidas do menu para a apresentação, mas continuam no código: no arquivo local, depois de entrar como Administrador, abrem com `#planilhas`, `#perfis` ou `#auditoria` no fim do endereço, e voltam ao menu tirando `data-oculta` do link em `index.html`.
- Menu lateral em grupos que abrem e fecham (Movimento, Pessoas, Veículos e Administração), com um botão para recolher o menu inteiro. Recolhido, ele aparece ao passar o mouse na lateral.
- Importar e exportar em Excel (.xlsx) em cada aba que vem de uma planilha.

## Planilhas do sistema original
| Grupo do menu | Aba | Planilha | Importar e exportar |
| --- | --- | --- | --- |
| Movimento | Escoltas e viagens | ENTREGA - ESCOLTA - COLETA | Sim |
| Movimento | Visitantes | VISITANTES | Sim |
| Movimento | Carretas | CAVALOS E CARRETAS | Ainda não |
| Movimento | Autorização prévia (em breve) | AUTORIZAÇÃO PRÉVIA | Ainda não |
| Pessoas | Funcionários | FUNCIONÁRIOS e GESTORES | Sim, um botão de exportar para cada |
| Pessoas | Agregados | AGREGADOS | Sim |
| Pessoas | Terceiros | TERCEIROS | Sim |
| Veículos | Estacionamento | ESTACIONAMENTO | Sim |
| Administração | Auditoria (escondida) | REGISTROS | Ainda não |

Frotas, Empresas e Perfis não vêm de planilha.

### Como a importação funciona
- Lê o arquivo de uma planilha só ou o arquivo com todas juntas, no formato do sistema original (mesmas abas e colunas).
- Antes de gravar, mostra quantas linhas são novas, atualizadas, iguais ou não importadas, com os avisos por linha.
- Quem já existe é atualizado, sem duplicar. Célula em branco não apaga o que já está no sistema.
- Um campo fora do formato gera aviso, sem recusar o arquivo inteiro. A coluna É RASTREADO vazia é aceita.
- Empresa desconhecida pode ser criada ou associada a uma que já existe.
- Documento repetido em Terceiros: fica a consulta mais recente.
- A senha de gestor nunca é guardada nem exportada: a coluna SENHA sai vazia.
- A foto não vem no Excel: a coluna FOTO sai vazia.
- Entradas importadas de ENTREGA não têm trajeto, por isso aparecem numa tabela própria, fora do mapa.
- Sem banco de dados, o que foi importado some ao recarregar a página.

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
- [x] Menu lateral em grupos expansíveis e retrátil, e aba Planilhas
- [x] Importar e exportar cada planilha na própria aba, juntando Gestores e Funcionários
- [x] Documento, telefone e observação em Funcionários
- [x] Login pronto, com troca de perfil em um clique
- [x] Tela do Porteiro: buscar placa, nome ou documento, registrar entrada e saída e bloquear quem não pode entrar
- [x] Carretas: entrada e saída, com cavalo, motorista e quem liberou
- [x] Foto no cadastro de agregado, mostrada na lista e na Portaria
- [x] Planilhas, Auditoria e a matriz de permissões escondidas do menu

Esta versão é uma demonstração da ideia para o cliente, por isso não precisa estar completa. O essencial está pronto. O que falta está separado pelo peso na apresentação.

### Para impressionar o cliente
- [ ] Painel de abertura com atrasos e alertas do dia. Já existe em parte: a Visão geral mostra a frota na rua e no pátio e quantas viagens pedem atenção.
- [ ] Tela do Agregado no celular, com a situação do cadastro dele
- [ ] Relatório pronto dos últimos 30 dias. Precisa de mais viagens fictícias: as encerradas de hoje cobrem só 3 dias.

### Pode ficar para depois
- [ ] Autorização prévia
- [ ] Importar e exportar a planilha CAVALOS E CARRETAS
- [ ] Registros, com as colunas da planilha original. Já existe em parte: a Auditoria guarda o que o administrador faz.
- [ ] Foto em Funcionários e Terceiros
- [ ] Processo de admissão de cada funcionário, etapa por etapa
- [ ] Telas de Supervisor, Gestor, Auditoria e Ajudante
- [ ] Banco de dados e login de verdade

## Como abrir
Abra `index.html` no navegador. Não precisa de servidor.
A mesma página fica no artefato online do Claude. Lá, exportar uma planilha pode pedir confirmação antes de baixar.

## Dados do mapa
O mapa usa dados de domínio público da [Natural Earth](https://www.naturalearthdata.com/), como rodovias, limites estaduais e áreas urbanas, recortados para SP e embutidos na página (cerca de 63 KB).
`tools/build_geo.py` gera esse recorte e calcula os trajetos pelas rodovias. Ele usa os arquivos GeoJSON da Natural Earth, mais shapely e networkx.
