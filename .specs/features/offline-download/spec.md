# Offline Download Specification

**Approved**: 2026-12-15 - user: "aprovado, pode seguir"

## Problem Statement

No carro a internet cai (túnel, estrada, plano de dados no fim) e o YT Auto para de tocar: ele só mostra o
m.youtube.com, que não baixa vídeos nem para assinantes Premium. O motorista quer baixar vídeos antes, pelo
celular ou pelo carro, e assisti-los no carro sem internet, achando-os com facilidade no Android Auto.

## Goals

- [ ] Um vídeo baixado toca no carro com o celular em modo avião, do início ao fim.
- [ ] Do painel do Android Auto até um vídeo baixado tocando: no máximo 3 toques pela tela "Sem conexão" e pela lista de mídia, e no máximo 4 pelo menu "Ir para".

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Baixar uma playlist ou um canal inteiro de uma vez | Pedido é por vídeo; a fila aceita vários vídeos, um a um |
| Transmissões ao vivo e estreias que ainda não aconteceram | Não há arquivo para baixar |
| Qualidade acima de 720p ou escolha de qualidade por download | Decisão do usuário: até 720p |
| Legendas e faixas de áudio alternativas nos baixados | O arquivo leva só o áudio padrão do vídeo |
| Baixar só no Wi-Fi, apagar sozinho os assistidos, limite de espaço | Decisão do usuário: qualquer rede, apagar à mão |
| Pular patrocínio (SponsorBlock) e anúncios nos baixados | Arquivo local não tem anúncios; SponsorBlock fica para depois |
| Sincronizar baixados entre aparelhos ou exportar para a galeria | Os arquivos ficam na pasta privada do app |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| De onde baixar | Celular: Compartilhar > "Baixar no YT Auto" em um link do YouTube. Carro: linha "Baixar este vídeo" nas Configurações do carro enquanto um vídeo está aberto | Resposta do usuário | y - user: "Celular e carro (Recommended)" |
| Onde os baixados aparecem no carro | Item "Baixados" no menu "Ir para"; pasta "Baixados" na lista de mídia; botão "Ver baixados" na tela "Sem conexão" (spec `offline-screen`) | Resposta do usuário | y - user: "Menu Início do carro (Recommended), Lista de mídia (Recommended), Tela 'Sem conexão'" |
| Qualidade | A maior resolução até 720p que o vídeo oferecer, com o melhor áudio, num único `.mp4` | Resposta do usuário | y - user: "Até 720p (Recommended)" |
| Rede e espaço | Baixa em qualquer rede; nada é apagado sozinho; o motorista apaga pelo celular ou pelo carro | Resposta do usuário | y - user: "Qualquer rede, apagar à mão (Recommended)" |
| Como achar os links do vídeo | Biblioteca NewPipeExtractor; vídeo e áudio juntados pelo `MediaMuxer` do Android | Única forma mantida contra as mudanças do YouTube; sem dependência extra para juntar | y - user: "sim, pode especificar com tlc" |
| Licença | O projeto passa de MIT para GPL-3.0, exigida pela NewPipeExtractor | Condição da biblioteca, aceita pelo usuário | y - user: "sim, pode especificar com tlc" |
| Posição de "Baixados" no "Ir para" | Primeiro item, antes de "Início" (era depois de "Playlists", um rolar abaixo a 800x480) | Achado 3 do Verifier: o caminho pelo "Ir para" passava da meta de toques | y - user: "sim, põe Baixados primeiro no Ir para" |
| Meta de toques | 3 pela tela "Sem conexão" e pela lista de mídia; 4 pelo "Ir para" (YT Auto, Ir para, Baixados, vídeo) | A barra do carro já está cheia; um botão "Baixados" nela tiraria o "Ir para" e afastaria as outras páginas | y - user: "sim, ajusta a meta" |
| Como o baixado toca no carro | Uma página local no mesmo WebView do carro, com `<video>`; botões do carro, card de mídia, teclas do volante e gestos continuam valendo | Reaproveita tudo que o carro já faz com o vídeo do YouTube | n |
| Fim do vídeo baixado | Para no fim; não emenda o próximo baixado | Mais simples; o motorista escolhe o próximo na lista | n |
| Progresso no celular | Notificação com o vídeo atual, a porcentagem e quantos faltam na fila | Download longo precisa de serviço em primeiro plano, que exige notificação | n |
| Lista no celular | Tela "Baixados" no app do celular (entrada no menu da tela principal) com miniatura, título, tamanho, estado e "Apagar" | Precisa de um lugar no celular para apagar e ver falhas | n |
| Apagar no carro | Na lista "Baixados" do carro, cada linha tem a ação "Apagar", com confirmação | Decisão do usuário inclui apagar pelo carro | n |
| Ordem das listas | Mais recente primeiro | O último baixado é o mais provável de ser assistido | n |
| Onde ficam os arquivos | Pasta privada do app (`getExternalFilesDir`), sem pedir permissão de armazenamento | Sem permissão extra; some se o app for desinstalado | n |
| Queda de rede no meio | O download pausa e continua sozinho quando a rede volta, do ponto onde parou | Estrada tem quedas curtas; recomeçar do zero desperdiça dados | n |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## User Stories

### P1: Baixar um vídeo pelo celular ⭐ MVP

**User Story**: Como motorista, quero mandar um vídeo do YouTube para baixar no YT Auto pelo celular, para assistir no carro sem internet.

**Why P1**: É o caminho principal: escolher vídeos com calma antes de sair.

**Acceptance Criteria**:

1. WHEN o motorista compartilha um link de vídeo do YouTube com "Baixar no YT Auto" THEN the app SHALL pôr o vídeo na fila de downloads e mostrar o aviso "Baixando no YT Auto"
2. WHILE há vídeos na fila the app SHALL baixar um por vez, na ordem em que entraram
3. WHILE um vídeo está baixando the app SHALL mostrar uma notificação com o título do vídeo, a porcentagem baixada e quantos vídeos faltam na fila
4. The app SHALL gravar o vídeo como um único `.mp4` com vídeo na maior resolução até 720p que o vídeo oferecer e o áudio de maior qualidade
5. WHEN o download termina THEN the app SHALL listar o vídeo em "Baixados" com título, canal, duração e miniatura, guardados no aparelho
6. IF o link compartilhado não é de um vídeo do YouTube THEN the app SHALL mostrar o aviso "Link não é de um vídeo do YouTube" e não pôr nada na fila
7. IF o vídeo já está baixado ou na fila THEN the app SHALL mostrar o aviso "Esse vídeo já está nos Baixados" e não baixar de novo
8. IF a rede cai durante um download THEN the app SHALL pausar e continuar do ponto onde parou quando uma rede com internet voltar
9. IF o vídeo não pode ser baixado (ao vivo, privado, removido ou recusado pelo YouTube) THEN the app SHALL marcar o vídeo como "Falhou" com o motivo e seguir para o próximo da fila
10. IF falta espaço no aparelho THEN the app SHALL marcar o vídeo como "Falhou: sem espaço", apagar o arquivo parcial e seguir para o próximo da fila
11. The app SHALL nunca mostrar em "Baixados" como pronto um vídeo cujo arquivo não terminou de ser gravado

**Independent Test**: Compartilhar um link no emulador, esperar a notificação sumir e ver o `.mp4` na pasta do app, com até 720p e áudio.

---

### P1: Assistir os baixados no carro sem internet ⭐ MVP

**User Story**: Como motorista, quero abrir os vídeos baixados no Android Auto com poucos toques, para assistir quando não tem sinal.

**Why P1**: Baixar sem um jeito fácil de assistir no carro não resolve nada.

**Acceptance Criteria**:

12. The car menu "Ir para" SHALL ter o item "Baixados" como primeiro item, antes de "Início"
13. WHEN o motorista escolhe "Baixados" no menu "Ir para" THEN the car SHALL mostrar a lista dos vídeos baixados, mais recente primeiro, cada linha com miniatura, título e duração
14. WHEN o motorista escolhe um vídeo da lista "Baixados" do carro THEN the car SHALL tocar o arquivo baixado na tela do carro, sem usar a internet
15. The lista de mídia do Android Auto SHALL ter a pasta "Baixados" com os mesmos vídeos, na mesma ordem
16. WHEN o motorista escolhe um vídeo da pasta "Baixados" da lista de mídia THEN the app SHALL tocar o arquivo baixado na tela do carro
17. WHILE a tela "Sem conexão" está visível the car SHALL mostrar o botão "Ver baixados", que abre a lista "Baixados" do carro
18. IF não há nenhum vídeo baixado THEN the lista "Baixados" do carro e a pasta da lista de mídia SHALL mostrar "Nenhum vídeo baixado" com a dica "No celular: Compartilhar > Baixar no YT Auto"
19. WHILE um vídeo baixado toca the car SHALL aceitar os mesmos controles do vídeo do YouTube: pausar e continuar, voltar e avançar 10 s, arrastar na barra, card de mídia e teclas do volante
20. WHILE um vídeo baixado toca the card de mídia SHALL mostrar o título, o canal e a miniatura guardados
21. WHEN um vídeo baixado chega ao fim THEN the car SHALL parar no último quadro sem abrir outro vídeo
22. WHILE um vídeo baixado toca the app SHALL não fazer nenhum acesso à rede para esse vídeo
23. The lista "Baixados" do carro e da lista de mídia SHALL mostrar só vídeos prontos, nunca os da fila ou os que falharam

**Independent Test**: Baixar um vídeo, pôr o emulador em modo avião, abrir "Ir para > Baixados" no DHU e ver o vídeo tocar até o fim.

---

### P2: Baixar pelo carro

**User Story**: Como motorista, quero baixar o vídeo que estou vendo no carro, para assistir de novo mais tarde sem sinal.

**Why P2**: Útil, mas o celular já cobre o caso principal.

**Acceptance Criteria**:

24. WHILE um vídeo do YouTube está aberto na tela do carro the car settings SHALL mostrar a linha "Baixar este vídeo" no topo
25. WHEN o motorista escolhe "Baixar este vídeo" THEN the app SHALL pôr o vídeo aberto na fila e mostrar o aviso do carro "Baixando no YT Auto"
26. IF o vídeo aberto já está baixado ou na fila THEN the car SHALL mostrar o aviso "Esse vídeo já está nos Baixados" e não baixar de novo
27. WHILE a página aberta no carro não é um vídeo (início, busca, canal) the car settings SHALL não mostrar a linha "Baixar este vídeo"

**Independent Test**: Abrir um vídeo no DHU, Configurações > "Baixar este vídeo", e ver o vídeo aparecer em "Baixados" no fim.

---

### P2: Ver e apagar os baixados

**User Story**: Como motorista, quero ver o que está baixando, o que falhou e apagar o que já assisti, para controlar o espaço do celular.

**Why P2**: Sem apagar, o espaço acaba; mas dá para assistir sem isso.

**Acceptance Criteria**:

28. The app do celular SHALL ter a tela "Baixados", aberta pelo menu da tela principal
29. The tela "Baixados" do celular SHALL listar todos os vídeos, mais recente primeiro, com miniatura, título, tamanho em MB e estado ("Na fila", "Baixando 42%", "Pronto" ou "Falhou: <motivo>")
30. WHEN o motorista toca "Apagar" num vídeo no celular THEN the app SHALL apagar o arquivo e a entrada, e o vídeo SHALL sumir das listas do celular, do carro e da lista de mídia
31. WHEN o motorista apaga um vídeo que está baixando THEN the app SHALL parar o download, apagar o arquivo parcial e seguir para o próximo da fila
32. WHEN o motorista toca "Tentar de novo" num vídeo que falhou THEN the app SHALL pô-lo no fim da fila
33. WHEN o motorista escolhe "Apagar" num vídeo da lista "Baixados" do carro THEN the car SHALL pedir confirmação com "Apagar <título>?" e os botões "Apagar" e "Cancelar"
34. WHEN o motorista confirma "Apagar" no carro THEN the app SHALL apagar o arquivo e a entrada e voltar à lista "Baixados" sem o vídeo
35. The tela "Baixados" do celular SHALL mostrar no topo o espaço total usado pelos baixados em MB
36. IF o vídeo que está tocando no carro é apagado THEN the car SHALL parar o vídeo e voltar à página inicial

**Independent Test**: Baixar dois vídeos, apagar um pelo celular e outro pelo carro, e ver as duas listas vazias e a pasta do app sem os arquivos.

---

### P1: Licença

**User Story**: Como mantenedor, quero que o projeto cumpra a licença da biblioteca que baixa os vídeos.

**Why P1**: Distribuir o APK com a NewPipeExtractor sem GPL-3 viola a licença dela.

**Acceptance Criteria**:

37. The repositório SHALL ter o arquivo `LICENSE` com o texto da GPL-3.0 no lugar da MIT
38. The README SHALL dizer que o projeto é GPL-3.0 e citar a NewPipeExtractor

**Independent Test**: Ler `LICENSE` e o README.

---

## Edge Cases

- IF o app é fechado à força ou o celular reinicia durante um download THEN the app SHALL retomar a fila na próxima vez que o app abrir ou um vídeo entrar na fila (coberto por AC 8 e 11 para o arquivo parcial)
- IF o arquivo de um vídeo "Pronto" sumiu da pasta THEN the app SHALL tirar o vídeo das listas (AC 23)
- WHEN o motorista compartilha um link de Shorts (`/shorts/<id>`) ou `youtu.be/<id>` THEN the app SHALL tratar como o vídeo `<id>` (AC 1)

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| DL-01 | P1 celular (AC 1) | - | Pending |
| DL-02 | P1 celular (AC 2) | - | Pending |
| DL-03 | P1 celular (AC 3) | - | Pending |
| DL-04 | P1 celular (AC 4) | - | Pending |
| DL-05 | P1 celular (AC 5) | - | Pending |
| DL-06 | P1 celular (AC 6) | - | Pending |
| DL-07 | P1 celular (AC 7) | - | Pending |
| DL-08 | P1 celular (AC 8) | - | Pending |
| DL-09 | P1 celular (AC 9) | - | Pending |
| DL-10 | P1 celular (AC 10) | - | Pending |
| DL-11 | P1 celular (AC 11) | - | Pending |
| DL-12 | P1 carro (AC 12) | - | Pending |
| DL-13 | P1 carro (AC 13) | - | Pending |
| DL-14 | P1 carro (AC 14) | - | Pending |
| DL-15 | P1 carro (AC 15) | - | Pending |
| DL-16 | P1 carro (AC 16) | - | Pending |
| DL-17 | P1 carro (AC 17) | - | Pending |
| DL-18 | P1 carro (AC 18) | - | Pending |
| DL-19 | P1 carro (AC 19) | - | Pending |
| DL-20 | P1 carro (AC 20) | - | Pending |
| DL-21 | P1 carro (AC 21) | - | Pending |
| DL-22 | P1 carro (AC 22) | - | Pending |
| DL-23 | P1 carro (AC 23) | - | Pending |
| DL-24 | P2 carro (AC 24) | - | Pending |
| DL-25 | P2 carro (AC 25) | - | Pending |
| DL-26 | P2 carro (AC 26) | - | Pending |
| DL-27 | P2 carro (AC 27) | - | Pending |
| DL-28 | P2 apagar (AC 28) | - | Pending |
| DL-29 | P2 apagar (AC 29) | - | Pending |
| DL-30 | P2 apagar (AC 30) | - | Pending |
| DL-31 | P2 apagar (AC 31) | - | Pending |
| DL-32 | P2 apagar (AC 32) | - | Pending |
| DL-33 | P2 apagar (AC 33) | - | Pending |
| DL-34 | P2 apagar (AC 34) | - | Pending |
| DL-35 | P2 apagar (AC 35) | - | Pending |
| DL-36 | P2 apagar (AC 36) | - | Pending |
| DL-37 | P1 licença (AC 37) | - | Pending |
| DL-38 | P1 licença (AC 38) | - | Pending |

**Coverage:** 38 total, 0 mapped to tasks, 38 unmapped ⚠️ (tasks vêm depois da aprovação)

---

## Sources

- Pedido do usuário: "veja uma forma da gente implementar pra baixar videos pra assistir offline" e "adiciona uma forma de ver videos baixados no android auto, uma forma facil de acessar eles"
- Spec `offline-screen` - a tela "Sem conexão" que ganha o botão "Ver baixados"
- NewPipeExtractor (GPL-3.0) - extração dos links do YouTube

---

## Success Criteria

- [ ] Com o celular em modo avião, um vídeo baixado toca no DHU do início ao fim.
- [ ] Do painel do Android Auto, 3 toques ou menos até um baixado tocando, pelos três caminhos.
- [ ] Os testes atuais continuam passando depois da troca de licença e da nova dependência.
