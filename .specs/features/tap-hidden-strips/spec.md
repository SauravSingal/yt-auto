# Toque com os botões ocultos (issue #31)

**Approved**: 2026-12-24 - user: "aprovado, pode implementar"

## Problem Statement

Quando um vídeo acaba e o app volta sozinho ao Início, o Android Auto 18.3 esconde os botões do app na mesma hora. O primeiro toque num vídeo da lista só traz os botões de volta (aa-redesign, critério 6), e no Civic da issue #31 os toques seguintes também não abrem nada, com os botões já na tela. O app decide só pela área visível: se o carro não a reenvia quando os botões voltam, todo toque é engolido.

## Goals

- [ ] Um toque num vídeo de uma lista abre o vídeo, com os botões ocultos ou não.
- [ ] Num vídeo, no máximo um toque a cada 10 s serve só para trazer os botões, em qualquer carro.

## Out of Scope

| Feature | Reason |
| --- | --- |
| Manter os botões na tela depois do retorno automático | É o host que os esconde; com o toque abrindo o vídeo, não faz falta |
| Título e barra de progresso num carro que não reenvia a área | A issue #31 é sobre os toques; as regras de aa-redesign e strips-stuck continuam |
| Arrastar e toque duplo | Não passam pela regra que engole o toque |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --- | --- | --- | --- |
| Primeiro toque numa página de lista com os botões ocultos | Abre o que foi tocado e traz os botões | Pergunta de 2026-12-24, opção escolhida: "Abrir e trazer botões"; substitui os critérios 6, 8 e 14 de aa-redesign fora de um vídeo | y |
| Primeiro toque num vídeo com os botões ocultos | Só traz os botões, como hoje | Mesma opção: "Em vídeo tocando, o primeiro toque continua só trazendo os botões, e o segundo passa sempre" | y |
| Visual antigo do Android Auto | Mesma regra do redesign | O código do toque é um só para os dois visuais, e o critério 8 de aa-redesign já os igualou | n |
| Por quanto tempo o toque seguinte passa num vídeo | 10 s (`STRIPS_MS`) | É o tempo que o host deixa os botões na tela; a constante já existe | n |
| O Civic não reenvia a área | Causa provável, não medida | O vídeo da issue mostra os botões de volta e os toques sem efeito; no DHU a área é reenviada e o segundo toque abre | n |

**Open questions:** none.

---

## User Stories

### P1: O toque funciona depois do retorno automático ⭐ MVP

**User Story**: Como motorista, quero tocar num vídeo do Início depois que o app volta sozinho, para assistir a outro vídeo.

**Why P1**: Sem isso o app fica inutilizável depois de cada vídeo no carro da issue.

**Acceptance Criteria**:

1. WHEN the user taps a page that is not a video while the areas say the strips are hidden THEN the system SHALL pass the tap to the page.
2. WHEN the user taps a page that is not a video while the areas say the strips are hidden THEN the system SHALL ask the host for a new template, which brings the strips back.
3. WHEN the user taps a video while the areas say the strips are hidden, with no tap spent on bringing them back in the last 10 s, THEN the system SHALL only ask the host for a new template.
4. WHEN the user taps a video less than 10 s after a tap that was spent on bringing the strips back THEN the system SHALL act on the video, even if the areas still say the strips are hidden.
5. WHEN the user taps any page while the areas say the strips are shown THEN the system SHALL act on the page and SHALL NOT ask for a new template.
6. WHEN the user taps a video whose buttons are collapsed (aa-redesign, criterion 16) THEN the system SHALL bring the whole set back, and SHALL also act on the video if a tap was spent in the last 10 s (added by the verification).

**Independent Test**: no DHU com o redesign, autoplay desligado: um vídeo curto acaba, o app volta ao Início, os botões somem e um único toque num vídeo o abre.

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| --- | --- | --- | --- |
| TAP-01 | P1 (AC 1) | Execute | Implemented |
| TAP-02 | P1 (AC 2) | Execute | Implemented |
| TAP-03 | P1 (AC 3) | Execute | Implemented |
| TAP-04 | P1 (AC 4) | Execute | Implemented |
| TAP-05 | P1 (AC 5) | Execute | Implemented |
| TAP-06 | P1 (AC 6) | Execute | Implemented |

**Coverage:** 6 total, 6 mapped, 0 unmapped

## Sources

- https://github.com/begati/yt-auto/issues/31 - o defeito, com vídeo do carro (Civic, Android Auto 18.3.665024)

## Success Criteria

- [ ] No DHU com o redesign, um toque abre um vídeo logo após o retorno automático.
- [ ] A pessoa que abriu a issue confirma no Civic.

---

## Checks

**Build**: `./gradlew assembleDebug`
**Run unit**: `./gradlew testDebugUnitTest --rerun`

**C1** - Off a video a tap with the strips hidden reaches the page (TAP-01, AC 1)
Proof: run unit | TAP-01 a tap on a list page with the strips hidden reaches the page PASSED

**C2** - After the automatic return home, one tap on a card opens the video and the strips come back (TAP-02, AC 2)
Proof: walk - DHU 800x480 with the redesign, autoplay off: a 19 s video ends, the app goes home, the strips hide; one tap on a card opens its /watch page and the strips show

**C3** - On a video the first tap with the strips hidden is spent on bringing them back (TAP-03, AC 3)
Proof: run unit | TAP-03 a first tap on a video with the strips hidden only brings them back PASSED

**C4** - On a video a tap within 10 s of that one acts, with the areas still saying hidden (TAP-04, AC 4)
Proof: run unit | TAP-04 the next tap on a video acts even if the car resends no area PASSED

**C5** - With the strips shown every tap acts (TAP-05, AC 5)
Proof: run unit | TAP-05 a tap with the strips shown acts on any page PASSED

**C6** - Collapsed buttons and hidden strips together spend at most one tap in 10 s (TAP-06, AC 6)
Proof: run unit | TAP-06 collapsed buttons spend at most one tap in 10 s PASSED

## Handoff

**Walked:** P1 - DHU 800x480 with the redesign (AVD yt_android15, AA 18.3.665004), autoplay off, app full screen (a tap in the split with the media card goes to the host, which only expands the app: `onClick` is not called). A 19 s video ended, the app went home, the strips hid (`walk/c2-home-strips-hidden.png`); one tap on a card opened its /watch page with the strips up (`walk/c2-one-tap-opens.png`). A throwaway build that drops every area shrinking after the first (a car that never resends it) did the same on Home; on a playing video its first tap only brought the strips back and the second reached the player. After the verification's fix, a build with logs on the same DHU: a tap on Home with the strips hidden got its own template 14 ms later and the strips' area 32 ms later, 0.4 s before the page changed (AC 2); a tap with the strips shown was followed by no template (AC 5). The collapsed case (AC 6) was not walked: the DHU's host moves the area, so the buttons never collapse there.
