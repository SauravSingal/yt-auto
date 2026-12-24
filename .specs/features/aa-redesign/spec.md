# AA Redesign Specification

**Approved**: 2026-12-14 - user: "aprovado, pode seguir"

## Problem Statement

O Android Auto 18.3 (beta) traz um redesign ("Cielo") que o Google libera aos poucos. Nele a barra de apps flutua por
cima da tela do app, e o YT Auto desenhava a página por baixo dela (issue #19: "some UI gets to be behind the floating
bar"). Além disso, depois que os botões do app (voltar, início, busca, configurações, anterior/próximo) somem sozinhos,
um toque não os traz mais de volta, e o app fica sem como navegar (issue #20: "a app abre e fica inoperável"). A
primeira correção deixava os botões sempre na tela; o usuário recusou: "as barras de controle nao estao sumindo
automaticamente, juntamente com o título e barra de progresso do youtube".

Em telas HD (DHU 1280x720) o redesign põe a barra na vertical, à esquerda, e a página também fica atrás dela. Com
o YT Auto em tela cheia, o host deixa os botões do app fixos numa coluna ao lado da barra (área visível
[180,8,1272,712], também no build sem mudanças). Com vídeo tocando, o host divide a tela e põe o cartão de mídia à
direita (área [96,8,860,712]), e a página fica atrás do cartão: o recuo de 420 de 1280 não passa do limite de 1/3 que
o app usa para reconhecer um cartão. O usuário pediu: "tem que ver também como fica o layout em telas com resolução
HD, pois a barra vai pra vertical, tem que testar".

## Goals

- [ ] No redesign, nada da página do YouTube fica atrás da barra flutuante.
- [ ] No redesign, os botões do app, o título e a barra de progresso somem sozinhos e voltam com um toque, como no
      Android Auto antigo.
- [ ] Em telas HD do redesign, nada da página fica atrás da barra vertical nem do cartão de mídia.
- [ ] No Android Auto antigo, nada muda.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Barra do redesign à direita (carros com volante à direita) | Não reproduzida no DHU |
| Toque que não chega ao app na central VW Play, e ícones/fontes do Maps maiores depois de sair do app (#20) | Não reproduzidos no emulador; dependem do carro ou do próprio Android Auto |
| Faixa de áudio (#18) | Feature separada, já feita fora deste spec |
| Vista dividida com o painel de mídia do redesign em 800x480 | O host já resolve: um toque no app volta à tela cheia com os botões |
| Botões fixos na coluna ao lado da barra vertical (720p, tela cheia) | Decisão do host; acontece também no build sem mudanças |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Como o app sabe que está no redesign | A maior área visível da superfície termina antes do fim da superfície por mais de 1/10 da altura e até 1/3 (barra embaixo), ou começa depois de 1/20 da largura (barra vertical) | Medido no DHU 800x480: área [8,8,788,384], 96 px de barra; o host antigo deixa só a margem (12 de 400); mais de 1/3 é o card de mídia | n - default do agente, medido |
| Como os botões voltam no redesign | Num toque com os botões escondidos, o app pede ao host um novo template (`invalidate`); o host então mostra os botões e os esconde de novo após o tempo dele | Testado no DHU com o redesign: sem o novo template o toque não mostra nada; com ele os botões, o título e a barra de progresso aparecem e somem ~10 s depois | n - default do agente, medido |
| Barra vertical do redesign (telas HD) | A página começa na borda esquerda da área visível quando ela recua mais de 1/20 da largura | Medido no DHU 1280x720: recuo de 96 (dividida) ou 180 (tela cheia, com a coluna de botões); o host antigo e o redesign 800x480 recuam só a margem (12 e 8) | n - default do agente, medido |
| Cartão de mídia ao lado do app | Um recuo à direita de mais de 1/4 da largura é um cartão, e a página para nele (antes: 1/3) | Medido: cartão em 720p recua 420 de 1280 (33%), em 800x480 recua 332 de 800; os botões do app recuam no máximo 92 | n - default do agente, medido |
| Como o app sabe que os botões estão escondidos no redesign | Só depois de ver o host escondê-los: a área visível era a área estável (botões na tela) e passou a ser maior | Em 720p tela cheia a área nunca é a estável, mas os botões estão na tela; a regra antiga da maior área tomaria todo toque ali como "botões escondidos" e o app pararia de responder | n - default do agente, medido |
| Título e barra de progresso com os botões fixos pelo host (720p, tela cheia) | Seguem os botões: ficam na tela enquanto os botões estiverem | Escolha do usuário | y - user: "Seguem os botões (Recommended)" |
| Pedido de novo template só no redesign | No Android Auto antigo o toque segue como hoje, sem novo template | Lá o host já mostra os botões no toque; evita refresh à toa | n - default do agente |
| O toque que traz os botões também age na página | Não: com os botões escondidos no redesign, o toque só traz os botões; o toque seguinte age na página | Escolha do usuário | y - user: "Só traz os botões" |
| Arrastar e toque duplo com os botões escondidos no redesign | Agem como hoje (rolar a página, avançar/voltar o vídeo); só o toque simples é trocado por "trazer os botões" | A pergunta foi sobre o toque; arrastar e tocar duas vezes são gestos deliberados | n - default do agente |
| Botões fixos com o vídeo pausado | Continuam fixos, como hoje (spec video-title) | Não mudou | n - default do agente |
| Ícones das listas do carro (configurações, Ir para, gestos, busca) | Usam a cor padrão do host (`CarColor.DEFAULT`) | No tema claro do redesign os ícones brancos sumiam no fundo branco | n - default do agente |

| Vista dividida com o painel de mídia do redesign (o host não desenha os botões do app nela) | Nada a fazer no app: um toque no app faz o próprio host fechar o painel e mostrar o app em tela cheia com os botões; esse toque nem chega ao app | Investigado a pedido do usuário ("Investigar agora"): no DHU com o redesign, área [8,20,476,372] sem botões; um toque e a tela fica cheia com os botões, sem `onClick` no app | y - user: "Investigar agora" |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## User Stories

### P1: Página acima da barra flutuante ⭐ MVP

**User Story**: Como motorista com o redesign, quero ver a página inteira do YouTube, para que nada (vídeo, barra de progresso, último item da lista) fique atrás da barra de apps.

**Why P1**: É a issue #19 e esconde controles.

**Acceptance Criteria**:

1. WHILE the redesign's floating bar is on screen the system SHALL end the page at the top of the visible area's bottom edge (on the DHU 800x480: page 800x384).
2. WHILE the old host is on screen the system SHALL keep the page over the whole surface (on the DHU 800x400: page 800x400).
3. WHEN a media card sits beside the app on the redesign THEN the system SHALL end the page at the card and at the bar.

**Independent Test**: no DHU com o redesign, abrir um vídeo e ver a barra de progresso inteira acima da barra de apps.

---

### P1: Botões que somem e voltam ⭐ MVP

**User Story**: Como motorista com o redesign, quero que os botões do app, o título e a barra de progresso sumam sozinhos e voltem com um toque, para assistir sem nada por cima e ainda conseguir navegar.

**Why P1**: É a issue #20 (app inoperável) sem a regressão da primeira correção.

**Acceptance Criteria**:

4. WHILE a video plays on the redesign the system SHALL leave the app's buttons unpinned, so the host hides them.
5. WHEN the user taps the page on the redesign while the app's buttons are hidden THEN the system SHALL ask the host for a new template.
6. WHEN the user taps the page on the redesign while the app's buttons are hidden THEN the system SHALL NOT act on the page (no video opened, no seek, no tap passed to YouTube). Since 2026-12-24 only on a video, and once per 10 s (spec tap-hidden-strips, issue #31).
7. WHEN the user taps the page on the redesign while the app's buttons are shown THEN the system SHALL act on the page as it does today.
8. WHEN the user taps the page on the old look while the strips are hidden THEN the system SHALL only ask for a new template, which brings them back (Android Auto 18.3 stopped doing it on a tap; user: "to tocando na tela no dhu e eu nao to vendo os botoes"); with the strips shown the tap SHALL act on the page. Off a video the tap also acts (spec tap-hidden-strips).
9. WHILE a video is stopped on the redesign the system SHALL keep the app's buttons pinned, as on the old host.
15. WHILE the redesign's bar is at the bottom the system SHALL show the title and progress bar only within 10 s of a new template, a tap or an area that brings the strips back, or while the strips are pinned, and never while the areas say the strips are hidden (issue #21, Fiat Fastback: the host hides the strips but resends no area; user chose the timer, 2026-12-16).

**Independent Test**: no DHU com o redesign, com vídeo tocando: os botões somem em ~10 s; um toque traz botões, título e barra de progresso sem mexer no vídeo; somem de novo.

---

### P2: Ícones visíveis no tema claro

**User Story**: Como motorista com o redesign em tema claro, quero ver os ícones das listas do app.

**Why P2**: Só estética; as linhas têm texto.

**Acceptance Criteria**:

10. The system SHALL draw every row icon of the car's lists in the host's default color.

**Independent Test**: no DHU com o redesign, abrir as configurações e ver cada ícone.

---

### P1: Telas HD com a barra vertical ⭐ MVP

**User Story**: Como motorista com o redesign numa tela HD, quero a página inteira fora da barra vertical e do cartão de mídia, e os botões funcionando como no 800x480.

**Why P1**: Telas HD são comuns, e lá a barra vai para a lateral.

**Acceptance Criteria**:

11. WHILE the redesign's bar is vertical on the left the system SHALL start the page at the visible area's left edge (on the DHU 1280x720: x=96 split, x=180 full screen).
12. WHEN the redesign's media card sits at the right of the app on an HD screen THEN the system SHALL end the page at the card (on the DHU 1280x720: page [96,0,860,720]).
13. WHILE the host keeps the app's buttons on screen in the wide layout (DHU 1280x720 full screen) the system SHALL act on every tap as it does today and SHALL show the video's title and progress bar.
14. WHEN the user taps the page on an HD screen of the redesign while the app's buttons are hidden THEN the system SHALL bring them back without acting on the page, as in criteria 5 and 6 (off a video the tap also acts, spec tap-hidden-strips).

16. WHILE a video plays untouched for 8 s on a host whose visible area never moved on this surface, and whose bar is not at the bottom, the system SHALL hand the host a single pause button and hide the title and progress bar; a tap, a pause or leaving the video SHALL bring the whole set back (issue #21, Caoa Changan UNI-T 1785x1050: the host keeps the strips beside its vertical bar for good; based on the patch by dgois100, tested by them in the car).

**Independent Test**: no DHU 1280x720 com o redesign: em tela cheia, a página começa depois da coluna de botões e um toque abre o vídeo; com vídeo tocando e o cartão à direita, o vídeo fica entre a barra e o cartão, os botões somem e um toque os traz de volta.

---

## Edge Cases

- IF the first visible area of a surface is the split with the media card THEN the system SHALL still detect the redesign from the bar under it.
- WHEN the surface is rebuilt (another size) THEN the system SHALL detect the redesign again from the new areas.
- WHEN the app opens with the buttons already on screen and the area never equals the stable area (720p full screen) THEN the system SHALL treat the buttons as shown.

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| REDESIGN-01 | P1: Página acima da barra (AC 1) | T3 | Done |
| REDESIGN-02 | P1: Página acima da barra (AC 2) | T3 | Done |
| REDESIGN-03 | P1: Página acima da barra (AC 3) | T3 | Done |
| REDESIGN-04 | P1: Botões que somem e voltam (AC 4) | T2 | Done |
| REDESIGN-05 | P1: Botões que somem e voltam (AC 5) | T5 | Done |
| REDESIGN-06 | P1: Botões que somem e voltam (AC 6) | T5 | Done |
| REDESIGN-07 | P1: Botões que somem e voltam (AC 7) | T4 | Done |
| REDESIGN-08 | P1: Botões que somem e voltam (AC 8) | T4 | Done |
| REDESIGN-09 | P1: Botões que somem e voltam (AC 9) | T2 | Done |
| REDESIGN-10 | P2: Ícones visíveis (AC 10) | T1 | Done |
| REDESIGN-11 | P1: Telas HD (AC 11) | T3 | Done |
| REDESIGN-12 | P1: Telas HD (AC 12) | T4 | Done |
| REDESIGN-13 | P1: Telas HD (AC 13) | T5 | Done |
| REDESIGN-14 | P1: Telas HD (AC 14) | T5 | Done |
| REDESIGN-15 | P1: Botões que somem e voltam (AC 15) | T6 | Done |
| REDESIGN-16 | P1: Telas HD (AC 16) | T7 | Done |

**Coverage:** 16 total, 16 mapped to tasks, 0 unmapped

---

## Sources

- GitHub issue #19 "In Anticipation for Android Auto Redesign" - barra flutuante cobre a UI
- GitHub issue #20 "Problema após atualização do AAuto Beta" - app inoperável no redesign
- Memória aa-redesign-cielo - como forçar o redesign no AVD yt_android15 e o que ele muda

---

## Success Criteria

- [ ] No DHU com o redesign: página 800x384, botões somem e voltam com toque, ícones visíveis.
- [ ] No DHU 1280x720 e 1920x1080 com o redesign: página fora da barra vertical e do cartão; botões somem e voltam com toque.
- [ ] No DHU antigo: página 800x400 e botões como antes.
