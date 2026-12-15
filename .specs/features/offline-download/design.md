# Offline Download Design

**Spec**: `.specs/features/offline-download/spec.md`
**Status**: Approved (abordagem escolhida pelo usuário: "Página local no WebView (Recommended)")

---

## Architecture Overview

Dois lados que só se falam pelo armazenamento:

- **Baixar** (celular, sem tela do carro): Compartilhar ou "Baixar este vídeo" põem o id na `DownloadStore`. Um
  serviço em primeiro plano tira um por vez da fila, acha os links com a NewPipeExtractor, baixa vídeo e áudio
  em pedaços com `Range` (retomável), junta com `MediaMuxer` e marca "Pronto".
- **Assistir** (carro): "Ir para > Baixados", a pasta "Baixados" da lista de mídia e o botão "Ver baixados" da
  tela "Sem conexão" leem a mesma `DownloadStore`. Tocar um vídeo abre
  `https://m.youtube.com/watch?v=<id>&yta_offline=1` no WebView do carro; o `shouldInterceptRequest` responde
  essa URL com uma página local, sem rede. A página tem `#movie_player` com um `<video>` e as funções do player
  do YouTube que `PAGE_JS` chama, então todo o resto (botões, gestos, barra, card, volante, fim do vídeo) segue
  igual. O arquivo vem pela URL `https://m.youtube.com/yta_file/<id>`, também interceptada, com respostas `206`
  para os pedidos `Range` do `<video>` (pular trechos).

```mermaid
flowchart LR
    Share[Compartilhar: Baixar no YT Auto] --> Store[(DownloadStore: downloads.json + arquivos)]
    CarSet[Carro: Baixar este vídeo] --> Store
    Store --> Svc[DownloadService primeiro plano]
    Svc --> NP[NewPipeExtractor: links até 720p + áudio]
    Svc --> Fetch[Fetch em pedaços Range, retoma]
    Fetch --> Mux[MediaMuxer: um .mp4]
    Mux --> Store
    Store --> Menu[Ir para > Baixados]
    Store --> Media[Lista de mídia: Baixados]
    Store --> Off[Sem conexão: Ver baixados]
    Menu --> Page[WebView: watch?v=id&yta_offline=1 interceptada]
    Media --> Page
    Off --> Menu
    Page --> Shim[#movie_player imitado + video]
    Shim --> File[yta_file/id: 206 Range do arquivo local]
```

---

## Code Reuse Analysis

### Existing Components to Leverage

| Component | Location | How to Use |
| --------- | -------- | ---------- |
| `sharedVideoId`, `videoIdFromUrl`, `isVideoId` | `Feed.kt:170-183` | Id do link compartilhado e do vídeo aberto no carro |
| `ShareActivity` | `PhoneActivities.kt:30` | Modelo da nova `DownloadShareActivity` (sem UI, toast, finish) |
| `HOME_MENU` + `HomeMenuScreen` | `Settings.kt:118`, `CarScreens.kt:118` | Item "Baixados" que abre `DownloadsScreen` em vez de uma URL |
| `SettingsScreen` | `CarScreens.kt:21` | Linha "Baixar este vídeo" no topo, só com vídeo aberto |
| `MediaService.onLoadChildren` | `MediaService.kt:71` | Pasta "Baixados" com itens tocáveis |
| `ThumbProvider` | `MediaService.kt:26` | Serve a miniatura guardada antes de tentar a rede |
| `OfflineRetry` | `Offline.kt:28` | Ganha `shouldInterceptRequest` para a página e o arquivo locais |
| `offlineView` | `Offline.kt:98` | Ganha o botão "Ver baixados" (só no carro) |
| `PAGE_JS` e `JS_*` | `PageScripts.kt` | Rodam sem mudança na página local; o shim imita o que eles chamam |
| `setMeta` | `YoutubeScreen.kt:411` | Card de mídia com título/canal guardados e miniatura via `content://` |
| Padrão de testes | `app/src/test/.../*Test.kt` | JUnit 4, funções puras `internal` |

### Integration Points

| System | Integration Method |
| ------ | ------------------ |
| NewPipeExtractor (JitPack) | `NewPipe.init(downloader)`; `StreamInfo.getInfo(url)`; `videoOnlyStreams` + `audioStreams` |
| Android `MediaMuxer`/`MediaExtractor` | Junta a faixa de vídeo e a de áudio num `.mp4` |
| Serviço em primeiro plano | `foregroundServiceType="dataSync"`, permissão `FOREGROUND_SERVICE_DATA_SYNC` |
| `ConnectivityManager` | Retoma a fila quando volta uma rede com internet |

---

## Components

### DownloadStore (`Downloads.kt`)

- **Purpose**: A lista de downloads e as regras puras sobre ela.
- **Interfaces**:
  - `data class Download(id, title, author, durationSec, bytes, state, error, addedAt, progress)`; `state` ∈ `QUEUED, RUNNING, DONE, FAILED`
  - `enqueue(list, id, now): Pair<List<Download>, Boolean>` - recusa duplicado (AC 7, 26)
  - `ready(list, exists: (id) -> Boolean): List<Download>` - só `DONE` com arquivo, mais recente primeiro (AC 13, 15, 23)
  - `next(list): Download?` - o `QUEUED` mais antigo (AC 2)
  - `statusLabel(d): String` - "Na fila", "Baixando 42%", "Pronto", "Falhou: <motivo>" (AC 29)
  - `totalMb(list)` (AC 35); `toJson`/`fromJson`
  - `load(ctx)`/`save(ctx)` - `filesDir/downloads.json`, gravado por arquivo temporário + rename
- **Reuses**: padrão de funções puras + teste JVM (`org.json` já em `testImplementation`).

### Extract (`Extract.kt`)

- **Purpose**: Do id aos dois links e aos dados do vídeo.
- **Interfaces**:
  - `pickVideo(streams): VideoStream?` - mp4/avc, maior altura ≤ 720 (AC 4)
  - `pickAudio(streams): AudioStream?` - m4a, maior bitrate (AC 4)
  - `failureReason(e): String` - ao vivo, privado, removido, recusado (AC 9)
  - `HttpDownloader : org.schabi.newpipe.extractor.downloader.Downloader` com `HttpURLConnection`
- **Dependencies**: NewPipeExtractor + `coreLibraryDesugaring` (`desugar_jdk_libs_nio`, minSdk 29 < 33).

### Fetch (`Fetch.kt`)

- **Purpose**: Baixar uma URL para um arquivo parcial, em pedaços, retomando do tamanho que já existe.
- **Interfaces**: `nextRange(have, total, chunk): LongRange?` (pura, AC 8); `fetch(url, file, onProgress)`.
- Pedaços de 10 MB com `Range` (o YouTube corta GETs longos sem `Range`).

### Mux (`Mux.kt`)

- **Purpose**: `mux(video: File, audio: File, out: File)` com `MediaExtractor` + `MediaMuxer`.
- Escreve em `<id>.mp4.part` e renomeia para `<id>.mp4` no fim (AC 11).

### DownloadService (`DownloadService.kt`)

- **Purpose**: Serviço em primeiro plano que esvazia a fila: notificação (AC 3), um por vez (AC 2), pausa e
  retoma com a rede (AC 8), falha por vídeo sem parar a fila (AC 9, 10), cancela o que está baixando ao apagar (AC 31).
- Arquivos em `getExternalFilesDir("downloads")`: `<id>.video.part`, `<id>.audio.part`, `<id>.mp4`, `<id>.jpg`.

### Página offline (`OfflinePage.kt` + `assets/offline_player.html`)

- **Purpose**: `offlineResponse(url, range, store)` decide a resposta de `shouldInterceptRequest`:
  - `watch?v=<id>&yta_offline=1` com o vídeo pronto: o HTML local com título/canal embutidos.
  - `yta_file/<id>` com `Range: bytes=a-b`: `206`, `Content-Range`, `Accept-Ranges`; sem `Range`: `200`.
  - Fora disso: `null` (segue a rede).
- `parseRange(header, size)` é pura e testada (AC 14, 19).
- O HTML: `#movie_player` com `<video>` e as funções que `PAGE_JS` usa (lista fechada na T4 lendo
  `PageScripts.kt`): `getPlayerState`, `getCurrentTime`, `getDuration`, `getVideoData`, `getPlaybackRate`,
  `setPlaybackRate`, `isMuted`, `unMute`, `getAvailableAudioTracks` (vazia), `getOption`,
  `setPlaybackQualityRange`, `unloadModule`, `addEventListener`, `previousVideo`/`nextVideo` (nada); sem autoplay
  para o próximo (AC 21).
- Nenhum `<img>`, fonte ou script de fora: nada vai à rede (AC 22).

### Carro

- `DownloadsScreen` (`CarScreens.kt`): `ListTemplate` com miniatura, título e duração; toque toca (AC 13, 14);
  ação "Apagar" na linha (`Row.addAction`, Car API 6) que abre `MessageTemplate` "Apagar <título>?" (AC 33, 34);
  lista vazia com `setNoItemsMessage` (AC 18).
- `HOME_MENU` ganha "Baixados" (AC 12); `SettingsScreen` ganha "Baixar este vídeo" (AC 24-27).
- Tela "Sem conexão" no carro: o texto ganha o botão "Ver baixados"; um toque nela abre `DownloadsScreen` (AC 17).
  Os painéis não recebem toques (`EndPanel.kt:9`); o `onClick` da tela decide, como no painel de fim.
- Vídeo apagado enquanto toca: volta à página inicial (AC 36).

### Celular

- `DownloadShareActivity` com rótulo "Baixar no YT Auto" e o mesmo `intent-filter` `SEND text/plain` (AC 1, 6, 7).
- `DownloadsActivity`: lista com miniatura, título, MB, estado, "Apagar", "Tentar de novo", total no topo
  (AC 28-32, 35); entrada no menu da `LoginActivity`.

---

## Data Models

```kotlin
data class Download(
    val id: String,          // video id, 11 caracteres
    val title: String,
    val author: String,
    val durationSec: Int,
    val bytes: Long,         // tamanho do .mp4 pronto
    val state: State,        // QUEUED, RUNNING, DONE, FAILED
    val error: String?,      // motivo do "Falhou"
    val addedAt: Long,       // ordem: mais recente primeiro nas listas, mais antigo primeiro na fila
    val progress: Int,       // 0-100 enquanto RUNNING
)
```

---

## Error Handling Strategy

| Error Scenario | Handling | User Impact |
| -------------- | -------- | ----------- |
| Rede cai no meio | Para o pedaço atual, espera `onAvailable`, continua do tamanho do `.part` | Notificação "Aguardando internet" |
| NewPipe: ao vivo, privado, removido, bloqueado | `FAILED` com o motivo, segue a fila | "Falhou: <motivo>" no celular |
| `HTTP 403` no meio (link expirou) | Pede links novos uma vez e retoma do mesmo ponto | Nenhum |
| Sem espaço (`IOException` ENOSPC ou espaço livre menor que o tamanho) | `FAILED` "sem espaço", apaga `.part` | "Falhou: sem espaço" |
| App morto no meio | Na próxima abertura do serviço, `RUNNING` volta a `QUEUED` e retoma do `.part` | Nenhum |
| `.mp4` sumiu | `ready()` filtra pela existência do arquivo | Some das listas |

---

## Risks & Concerns

| Concern | Location (file:line) | Impact | Mitigation |
| ------- | -------------------- | ------ | ---------- |
| A página local precisa imitar cada chamada de `PAGE_JS` ao player | `PageScripts.kt` (`p.get*`, 15 funções) | Um controle do carro para de funcionar no baixado | T4 lista as chamadas lendo o código; a caminhada da T10 passa por cada controle |
| `<video>` com resposta interceptada e `206` pode não pular trechos no WebView | `Offline.kt:28` | Arrastar na barra não funciona | T4 é a prova: tocar, pular para 80% no DHU; plano B: servidor local em `127.0.0.1` |
| YouTube muda e a NewPipe quebra (403, PoToken) | `Extract.kt` | Downloads falham até atualizar | Falha vira "Falhou: <motivo>" com "Tentar de novo"; versão da biblioteca num só lugar |
| `page_start.js` roda em toda página de `m.youtube.com` | `YoutubeScreen.kt:637` | Pode mexer na página local | Ele só filtra respostas do player; a T4 confere que a página local abre com ele |
| `ThumbProvider` só lê do cache que o Android limpa | `MediaService.kt:26` | Card sem miniatura offline | Miniatura do baixado fica em `downloads/<id>.jpg`, lida primeiro |
| `YoutubeScreen.kt` tem 44 KB e muito estado | `YoutubeScreen.kt` | Mudança ali quebra outro caminho | Só três ganchos (abrir URL offline, voltar ao início se apagado, toque na tela "Sem conexão"); regras em arquivos novos testados |
| Licença | `LICENSE` | Distribuir GPL sob MIT | T1 troca a licença antes de pôr a dependência |

---

## Tech Decisions

| Decision | Choice | Rationale |
| -------- | ------ | --------- |
| Como tocar | Página local no WebView com o player imitado | Escolha do usuário; reaproveita todos os controles |
| URL da página | `https://m.youtube.com/watch?v=<id>&yta_offline=1` | `PAGE_JS` e `YoutubeScreen` reconhecem `/watch` e o id sem mudança |
| Servir o arquivo | `shouldInterceptRequest` com `206` | Sem servidor, sem conteúdo misto; plano B documentado |
| Guardar a lista | `downloads.json` (lista pequena) | Sem banco; `org.json` já existe |
| Pasta | `getExternalFilesDir("downloads")` | Sem permissão de armazenamento |
| HTTP da NewPipe | `HttpURLConnection` | Sem OkHttp |
