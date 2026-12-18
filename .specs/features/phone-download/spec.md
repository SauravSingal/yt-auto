# Phone Download Specification

**Approved**: 2026-12-18 - user: "aprovado, pode seguir"

## Problem Statement

Dentro do YT Auto, só o carro tem "Baixar este vídeo". No celular, a única forma de baixar é sair para o app do
YouTube e usar Compartilhar > "Baixar no YT Auto". O usuário quer escolher e baixar vídeos pelo próprio app do
celular, em casa, antes de sair, porque no carro muitas vezes não há sinal. E quer decidir se os downloads podem usar
a rede móvel ou só o Wi-Fi, numa configuração do app do celular.

## Goals

- [ ] Na tela Baixados do celular, o usuário acha um vídeo (por busca ou link) e põe na fila em no máximo 3 toques depois de digitar.
- [ ] Com "Baixar só no Wi-Fi" ligado, nenhum byte de download passa pela rede móvel.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Busca e download no carro | Já existe "Baixar este vídeo" no carro (spec offline-download) |
| Configuração de rede no carro | Pedido do usuário: "essa config, só no app android do celular" |
| Baixar playlist ou canal inteiro, escolher qualidade | Fora do pedido; seguem as regras da spec offline-download (até 720p, um vídeo por vez) |
| Navegar no m.youtube.com dentro do celular | User escolheu "Busca + colar link (Recommended)" |
| Limite de dados móveis por mês, agendar horário | Não pedido |
| Mais páginas de resultados | Uma página de busca basta para achar um vídeo |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Como escolher o vídeo no celular | Campo na tela Baixados que aceita termo de busca ou link; resultados com miniatura, título, canal e duração, cada um com botão Baixar | Escolha do usuário | y - user: "Busca + colar link (Recommended)" |
| Pedido com "Só Wi-Fi" ligado e sem Wi-Fi | Entra na fila como "Aguardando Wi-Fi" e começa sozinho quando o Wi-Fi conectar | Escolha do usuário | y - user: "Espera o Wi-Fi (Recommended)" |
| Wi-Fi cai para rede móvel no meio de um download | Para e continua do mesmo byte quando o Wi-Fi voltar | Escolha do usuário | y - user: "Pausa e retoma (Recommended)" |
| Padrão da configuração | Desligada: baixa em qualquer rede | Pedido do usuário: "padrão liberado para ambos" | y - user: "padrão liberado para ambos" |
| Onde fica a configuração | Configurações do celular, num grupo novo "Downloads"; nunca nas configurações do carro | Pedido do usuário | y - user: "essa config, só no app android do celular" |
| O que conta como Wi-Fi | Rede padrão com transporte Wi-Fi ou Ethernet e internet validada; o hotspot de outro celular também conta, por ser Wi-Fi para o Android | O pedido fala em Wi-Fi, não em rede medida; o Android só sabe o transporte do aparelho | n - default do agente |
| Quando a parada acontece | No fim do pedaço em curso (até 10 MB, `CHUNK` de Fetch.kt), antes de pedir o seguinte | Os downloads já são feitos em pedaços retomáveis; cortar no meio de um pedaço perde os bytes dele | n - default do agente |
| Busca | NewPipeExtractor (já no app), filtro só de vídeos, primeira página (cerca de 20); ao vivo e estreias ficam de fora | Mesma biblioteca do download; ao vivo não baixa (spec offline-download) | n - default do agente |
| Link no campo | Todo texto em que o app já acha um vídeo (`sharedVideoId`, a mesma regra do Compartilhar) vai direto para a fila, sem busca | Mesmo comportamento do Compartilhar | n - default do agente |
| Vídeo já na lista de Baixados | O resultado mostra o estado dele ("Na fila", "Baixando", "Pronto") no lugar do botão Baixar | Evita pedido duplicado; o Compartilhar já recusa duplicado (`dl_already`) | n - default do agente |
| Onde fica a busca | Campo fixo no topo da tela Baixados; resultados tomam o lugar da lista enquanto há texto | Escolha do usuário (impeccable shape) | y - user: "Campo fixo no topo (Recommended)" |
| Botão de cada resultado | Texto "Baixar", como o "Apagar" das linhas, trocado pelo estado no mesmo lugar | Escolha do usuário | y - user: "Texto \"Baixar\" (Recommended)" |
| Posição do grupo Downloads | Depois de "No carro", antes de "Me pague um café" | Escolha do usuário | y - user: "Depois de No carro (Recommended)" |
| Status na linha durante a espera | A linha do vídeo mostra "Aguardando Wi-Fi", além da notificação | A linha diz por que não anda (design.md) | n - default do agente |
| Downloads que chegam do carro ou do Compartilhar | Seguem a mesma configuração de rede | A configuração é sobre a rede do celular, não sobre a origem | n - default do agente |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## User Stories

### P1: Buscar e baixar pelo celular ⭐ MVP

**User Story**: Como motorista em casa, quero achar um vídeo no app do celular e baixá-lo, para assistir no carro sem sinal.

**Why P1**: É o pedido principal.

**Acceptance Criteria**:

1. WHEN the user opens Downloads on the phone THEN the app SHALL show a text field "Buscar ou colar link" above the list of downloads.
2. WHEN the user submits text that holds a YouTube video link THEN the app SHALL queue that video, show it in the list as "Na fila", and run no search.
3. IF the submitted link's video is already in Downloads THEN the app SHALL queue nothing and show "Esse vídeo já está nos Baixados" (the Share message, `dl_already`).
4. WHEN the user submits text that holds no video link THEN the app SHALL search YouTube and show the first page of videos, each with its thumbnail, title, channel, duration and a "Baixar" button.
5. The app SHALL leave live streams and premieres out of the results.
6. WHEN the user taps "Baixar" on a result THEN the app SHALL queue that video and replace the button with the video's state ("Na fila", "Baixando", "Pronto").
7. WHILE a result's video is already in Downloads the app SHALL show its state instead of "Baixar".
8. IF the search fails (no network, YouTube refuses) THEN the app SHALL show "Não foi possível buscar. Tente de novo." and keep the typed text.
9. IF the search returns no videos THEN the app SHALL show "Nenhum vídeo encontrado".
10. WHEN the user clears the field THEN the app SHALL show the list of downloads again.

**Independent Test**: no emulador, Baixados > digitar "despacito" > Baixar no primeiro resultado: o botão vira "Na fila"/"Baixando"; apagar o campo: o vídeo está na lista; colar `https://youtu.be/kJQP7kiw5Fk`: entra direto.

---

### P1: Baixar só no Wi-Fi ⭐ MVP

**User Story**: Como usuário com plano de dados curto, quero que os downloads usem só o Wi-Fi quando eu quiser.

**Why P1**: É a segunda metade do pedido.

**Acceptance Criteria**:

11. The phone's settings SHALL show the switch "Baixar só no Wi-Fi", off by default, in a group "Downloads".
12. The car's settings SHALL NOT show "Baixar só no Wi-Fi".
13. WHILE "Baixar só no Wi-Fi" is off the app SHALL download on any network with internet, as today.
14. WHILE "Baixar só no Wi-Fi" is on and the default network is not Wi-Fi, WHEN a download is queued (from the phone, the car or Share) THEN the app SHALL keep it queued and show the notification "Aguardando Wi-Fi".
15. WHILE "Baixar só no Wi-Fi" is on and downloads wait, WHEN a Wi-Fi network with internet becomes the default THEN the app SHALL start them with no user action.
16. WHILE "Baixar só no Wi-Fi" is on, WHEN the default network stops being Wi-Fi during a download THEN the app SHALL request no further chunk until Wi-Fi is back and SHALL resume from the bytes already saved.
17. WHEN the user turns "Baixar só no Wi-Fi" off while downloads wait for Wi-Fi THEN the app SHALL start them on the current network.
18. The app SHALL have the new labels in every language it ships.
19. WHILE a download waits for Wi-Fi the app SHALL show "Aguardando Wi-Fi" as that row's state in Downloads.

**Independent Test**: no emulador, ligar "Baixar só no Wi-Fi", desligar o Wi-Fi com os dados móveis ligados, pedir um download: fica "Aguardando Wi-Fi"; ligar o Wi-Fi: começa sozinho.

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| PD-01 | P1 busca (AC 1) | Tasks | Pending |
| PD-02 | P1 busca (AC 2) | Tasks | Pending |
| PD-03 | P1 busca (AC 3) | Tasks | Pending |
| PD-04 | P1 busca (AC 4) | Tasks | Pending |
| PD-05 | P1 busca (AC 5) | Tasks | Pending |
| PD-06 | P1 busca (AC 6) | Tasks | Pending |
| PD-07 | P1 busca (AC 7) | Tasks | Pending |
| PD-08 | P1 busca (AC 8) | Tasks | Pending |
| PD-09 | P1 busca (AC 9) | Tasks | Pending |
| PD-10 | P1 busca (AC 10) | Tasks | Pending |
| PD-11 | P1 Wi-Fi (AC 11) | Tasks | Pending |
| PD-12 | P1 Wi-Fi (AC 12) | Tasks | Pending |
| PD-13 | P1 Wi-Fi (AC 13) | Tasks | Pending |
| PD-14 | P1 Wi-Fi (AC 14) | Tasks | Pending |
| PD-15 | P1 Wi-Fi (AC 15) | Tasks | Pending |
| PD-16 | P1 Wi-Fi (AC 16) | Tasks | Pending |
| PD-17 | P1 Wi-Fi (AC 17) | Tasks | Pending |
| PD-18 | P1 Wi-Fi (AC 18) | Tasks | Pending |
| PD-19 | P1 Wi-Fi (AC 19) | Tasks | Pending |

**Coverage:** 19 total, 0 mapped to tasks, 19 unmapped ⚠️ (tasks come after approval)

---

## Sources

- User, 2026-12-18 - "criar uma feature no app android, pra conseguir baixar vídeo por lá também, só no carro, muitas vezes o usuário não tem sinal pra baixar em rede móvel, seria interessante uma configuração também sobre quando tá autorizado, somente wifi ou com redes móveis também (padrão liberado para ambos), essa config, só no app android do celular"
- Spec offline-download - fila, pedaços retomáveis, até 720p, Compartilhar > "Baixar no YT Auto"; "Rede e espaço: qualquer rede", que esta spec torna configurável.

---

## Success Criteria

- [ ] Do campo preenchido até o vídeo na fila: 1 toque (Baixar) numa busca, 0 num link.
- [ ] Com "Baixar só no Wi-Fi" ligado e só dados móveis, o download não avança um byte.
