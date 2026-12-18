# Phone Download Button Specification

**Approved**: 2026-12-18 - user: "sim"

## Problem Statement

A feature phone-download pôs a busca e o "colar link" dentro da tela Baixados, que só se abre pelo menu ⋮ do app do
celular. O usuário diz que ninguém adivinha que é por ali que se baixa um vídeo. Ele quer o download à vista: um ícone
de Baixados na barra do app, ao lado da engrenagem, e um botão de download em cada vídeo do YouTube que o app mostra,
ao lado do título.

## Goals

- [ ] Do vídeo na tela inicial do app até ele estar na fila: 1 toque.
- [ ] A tela Baixados abre com 1 toque num ícone visível, sem abrir menu.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Botão de download no carro | O carro já tem "Baixar este vídeo" (spec offline-download) |
| Botão em Shorts | Shorts não têm card de vídeo com título e menu; o usuário pediu "do lado do título de cada vídeo" |
| Botão na página do vídeo aberto (/watch) | No celular, abrir um vídeo manda ele para o carro e volta (PHONE_JS); não há página de vídeo para pôr o botão |
| Tirar a busca da tela Baixados | Escolha do usuário: "Mantém (Recommended)" |
| Escolher qualidade, baixar playlist inteira | Seguem as regras da spec offline-download |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Acesso a Baixados na barra do app | Ícone de download sempre visível, à esquerda da engrenagem; o item "Baixados" sai do menu ⋮ | Escolha do usuário | y - user: "Ícone ⬇ antes da engrenagem (Recommended)" |
| Onde aparece o botão nos vídeos | Em todo card de vídeo do m.youtube.com no app do celular (Início, busca, inscrições, canal, playlists), ao lado do título, à esquerda do ⋮ do card | Escolha do usuário | y - user: "Todo card de vídeo (Recommended)" |
| O que o toque faz | Põe o vídeo na fila sem abrir tela, mostra "Adicionado aos Baixados" e o ícone do card vira ✓ | Escolha do usuário | y - user: "Entra na fila + ícone vira ✓ (Recommended)" |
| Vídeo que já está nos Baixados | O card já aparece com ✓; tocar no ✓ mostra "Esse vídeo já está nos Baixados" e não põe nada na fila | Escolha do usuário (✓ para os que já estão); a mensagem é a do Compartilhar (`dl_already`) | y - user: "Entra na fila + ícone vira ✓ (Recommended)" |
| Busca e "colar link" na tela Baixados | Ficam como estão | Escolha do usuário | y - user: "Mantém (Recommended)" |
| Download que falhou | Conta como fora dos Baixados: o card mostra o botão de download e o toque tenta de novo | Mesma regra do Compartilhar e da busca (`enqueue`, `resultState`) | n - default do agente |
| Lives e estreias | Card sem botão quando o próprio card marca o vídeo como ao vivo ou estreia | Ao vivo não baixa (spec offline-download) | n - default do agente |
| Toque no botão e o envio ao carro | Tocar no botão de download não abre o vídeo nem manda ele para o carro | O toque é só no botão; o resto do card segue mandando o vídeo para o carro | n - default do agente |
| "Baixar só no Wi-Fi" | O botão só põe na fila; a regra de rede da spec phone-download vale como para qualquer download | A configuração é sobre a rede, não sobre a origem | n - default do agente |
| Cor e tamanho do botão | O ícone de download do app, na cor e no tamanho do ⋮ do card, com área de toque de 48dp | Parece parte do card, não um enfeite | n - default do agente |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## User Stories

### P1: Baixar direto do vídeo ⭐ MVP

**User Story**: Como motorista em casa, quero baixar um vídeo com um toque no próprio card dele, para não ter que procurar onde se baixa.

**Why P1**: É o pedido.

**Acceptance Criteria**:

1. WHEN the phone app shows a video card on m.youtube.com (Home, search results, subscriptions, a channel, a playlist) THEN the app SHALL show a download button beside the card's title, at the start side of the card's ⋮ button.
2. WHEN the user taps a card's download button THEN the app SHALL queue that video, show "Adicionado aos Baixados", and turn the button into a ✓.
3. WHILE a card's video is in Downloads (queued, downloading or done) the app SHALL show the ✓ instead of the download button.
4. WHEN the user taps a card's ✓ THEN the app SHALL queue nothing and show "Esse vídeo já está nos Baixados".
5. WHEN the user taps a card's download button or ✓ THEN the app SHALL neither open the video nor send it to the car.
6. The app SHALL show no download button on Shorts and on cards the page marks as live or upcoming.
7. WHILE a card's video failed to download the app SHALL show the download button, and a tap SHALL queue it again.
8. WHEN the user deletes a video in Downloads THEN its cards SHALL show the download button again once the phone app is back on screen.
9. The new label "Adicionado aos Baixados" SHALL exist in every language the app ships.

**Independent Test**: no emulador, app do celular, Início: cada card tem o ícone de download ao lado do ⋮; tocar num: aviso "Adicionado aos Baixados", o ícone vira ✓, o vídeo não vai para o carro, e Baixados mostra o vídeo na fila.

---

### P1: Baixados na barra do app ⭐ MVP

**User Story**: Como usuário do app do celular, quero ver na barra onde ficam meus downloads, para achar a tela sem abrir menus.

**Why P1**: É o pedido.

**Acceptance Criteria**:

10. The phone app's action bar SHALL show a download icon labelled "Baixados" (its description for TalkBack), always visible, at the start side of the settings gear.
11. WHEN the user taps that icon THEN the app SHALL open Downloads.
12. The overflow menu ⋮ of the action bar SHALL no longer hold "Baixados".

**Independent Test**: abrir o app do celular: a barra mostra o ícone de download e a engrenagem; tocar no ícone abre Baixados.

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| PDB-01 | P1 botão (AC 1) | Tasks | Pending |
| PDB-02 | P1 botão (AC 2) | Tasks | Pending |
| PDB-03 | P1 botão (AC 3) | Tasks | Pending |
| PDB-04 | P1 botão (AC 4) | Tasks | Pending |
| PDB-05 | P1 botão (AC 5) | Tasks | Pending |
| PDB-06 | P1 botão (AC 6) | Tasks | Pending |
| PDB-07 | P1 botão (AC 7) | Tasks | Pending |
| PDB-08 | P1 botão (AC 8) | Tasks | Pending |
| PDB-09 | P1 botão (AC 9) | Tasks | Pending |
| PDB-10 | P1 barra (AC 10) | Tasks | Pending |
| PDB-11 | P1 barra (AC 11) | Tasks | Pending |
| PDB-12 | P1 barra (AC 12) | Tasks | Pending |

**Coverage:** 12 total, 0 mapped to tasks, 12 unmapped ⚠️ (tasks come after approval)

---

## Sources

- User, 2026-12-18 - "usabilidade ficou bem ruim assim, nunca ia adivinhar que é por ali que baixa um video. talvez nessa barra aí ter o ícone de configurações, um ícone pra ver baixados (com ícone de download)... na tela do app, algo mto visual, um botao direto pra baixar o video, do lado do título de cada video um botao de download, algo assim" (com duas capturas do emulador: a barra do app e a tela Início; usadas como referência do lugar, não como design a seguir)
- Spec phone-download - busca e colar link em Baixados, "Baixar só no Wi-Fi"; sua linha de fora do escopo "Navegar no m.youtube.com dentro do celular" não vale mais para o download: esta spec põe o botão nos cards.
- Spec offline-download - fila, Compartilhar, `dl_already`, ao vivo não baixa.
- m.youtube.com no app (CDP, 2026-12-18): os cards são `yt-lockup-view-model` (Início, playlist; ⋮ em `.ytLockupMetadataViewModelMenuButton`), `ytm-media-item` (busca; ⋮ em `.media-item-menu`) e `ytm-compact-video-renderer` (canal; ⋮ em `.YtmCompactMediaItemMenu`).

---

## Success Criteria

- [ ] Do card na tela até o vídeo na fila: 1 toque.
- [ ] Baixados abre com 1 toque na barra.
