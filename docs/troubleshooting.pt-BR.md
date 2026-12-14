# YT Auto: solução de problemas

[English](troubleshooting.md) · **Português (Brasil)** · [Español](troubleshooting.es.md)

Voltar ao [README](../README.pt-BR.md).

- [O YT Auto não aparece no carro, ou o carro mostra só o player](#o-yt-auto-não-aparece-no-carro-ou-o-carro-mostra-só-o-player)
  - [Por que acontece](#por-que-acontece)
  - [Comece aqui](#comece-aqui)
  - [Passo 1. Confira a lista de apps do carro](#passo-1-confira-a-lista-de-apps-do-carro)
  - [Passo 2. Veja o aviso no app do celular](#passo-2-veja-o-aviso-no-app-do-celular)
  - [Passo 3. Reinstale pelo KingInstaller](#passo-3-reinstale-pelo-kinginstaller)
  - [Passo 4. Reinstale pelo método Shizuku do KingInstaller](#passo-4-reinstale-pelo-método-shizuku-do-kinginstaller)
  - [Passo 5. Ative Fontes desconhecidas no Android Auto](#passo-5-ative-fontes-desconhecidas-no-android-auto)
- [Outros problemas](#outros-problemas)
- [Opções avançadas: root ou computador](#opções-avançadas-root-ou-computador)
- [Ainda não resolveu? Relate o problema](#ainda-não-resolveu-relate-o-problema)

## O YT Auto não aparece no carro, ou o carro mostra só o player

Sintomas:

- O YT Auto não está na lista de apps do carro.
- Ou o carro mostra só um player de mídia: uma tela de áudio com abas como Histórico e Inscrições, sem vídeo. E o
  celular diz **"Abra o YT Auto pela lista de apps do carro"**.

### Por que acontece

O Android Auto só mostra o app completo (a tela de vídeo) para apps que ele acha que vieram da Play Store. O YT Auto
não está na Play Store: ele é instalado por um arquivo `.apk` (o instalador do app). Por isso precisa ser instalado
pelo **KingInstaller**, um app que faz o celular registrar a Play Store como a origem do YT Auto.

Se você abriu o `.apk` direto, pelo navegador ou pelo gerenciador de arquivos, o celular registra outra origem, e o
carro mostra só o player. **Isso vale também para toda atualização:** cada versão nova tem que ser instalada pelo
KingInstaller.

### Comece aqui

Todo mundo: faça os passos 1 e 2. São rápidos e não precisam reinstalar nada.

Depois, conforme o seu celular:

| Celular | Vá para |
|---|---|
| Xiaomi, Redmi, POCO | [Passo 4 (Shizuku)](#passo-4-reinstale-pelo-método-shizuku-do-kinginstaller) |
| Oppo, realme, OnePlus | [Passo 3](#passo-3-reinstale-pelo-kinginstaller), com o método Oppo/Realme/OnePlus |
| Celular com root | [Opções avançadas](#opções-avançadas-root-ou-computador) |
| Outras marcas (Samsung, Motorola, Pixel...) | [Passo 3](#passo-3-reinstale-pelo-kinginstaller); se não der certo, o 4 e depois o 5 |

Pare assim que funcionar. Depois de cada passo, reinicie o celular e conecte de novo ao carro.

### Passo 1. Confira a lista de apps do carro

1. No carro, abra o YT Auto pela **lista de apps** (o ícone de grade), não pelo card de mídia nem pelo botão de mídia.
2. Não está na lista? No celular, abra as configurações do Android Auto (Configurações > Dispositivos conectados >
   Android Auto, ou busque "Android Auto") e toque em **Personalizar inicializador** (em algumas versões,
   **Personalizar acesso rápido**). Role a lista inteira, inclusive **Apps ocultos**, e confira se o **YT Auto** está
   marcado.

### Passo 2. Veja o aviso no app do celular

<img src="help/app-banner.pt-BR.jpg" alt="Aviso do YT Auto: O YT Auto não ficou registrado como da Play Store" width="360">

Abra o **YT Auto** no celular. Se aparecer no topo um aviso como o acima, o celular não registrou a Play Store como
origem:

- **"Reinstale pelo KingInstaller"**: você instalou o YT Auto de outro jeito. Vá para o passo 3.
- **"O YT Auto não ficou registrado como da Play Store ... escolha outro método (Shizuku ou Root)"**: você usou o
  KingInstaller, mas o método padrão dele não funcionou neste celular. Vá para o passo 4.

Sem aviso? A instalação está certa. Se o carro ainda mostra só o player, vá para o passo 5.

### Passo 3. Reinstale pelo KingInstaller

**Oppo, realme e OnePlus:** no item 4 abaixo, ligue o método **Oppo/Realme/OnePlus** em vez de deixar tudo desligado.

1. Baixe o arquivo `.apk` mais recente do YT Auto na [página de downloads do YT Auto](https://github.com/begati/yt-auto/releases)
   e o do KingInstaller na [página de downloads do KingInstaller](https://github.com/fcaronte/KingInstaller/releases).
2. Instale o KingInstaller abrindo o arquivo dele normalmente. Se o celular pedir, permita "instalar apps
   desconhecidos" para o navegador ou o gerenciador de arquivos.
3. Abra o KingInstaller, toque em **Selecione o APK para instalar** e escolha o arquivo do YT Auto.
4. Deixe os métodos (Oppo/Realme/OnePlus, Root, Shizuku) **desligados**, toque em **Instalar como king** e confirme.
5. Veja a linha vermelha no topo do KingInstaller. Deu certo se ela mostra **"Installed by: com.android.vending"**
   (`com.android.vending` é a Play Store). Se mostrar **"Installed by: com.google.android.packageinstaller"** ou "pode
   NÃO ser compatível com AA", esse método não funciona no seu celular: vá para o passo 4.

### Passo 4. Reinstale pelo método Shizuku do KingInstaller

O [Shizuku](https://shizuku.rikka.app/) é um app que dá ao KingInstaller as permissões que faltam, sem root e sem
computador. É o passo mais longo, com quatro partes (4.1 a 4.4), mas a maior parte é feita uma vez só. Ele precisa de
uma rede Wi-Fi (qualquer uma, não precisa de internet).

**Xiaomi, Redmi e POCO:** é este o passo que funciona. Um usuário confirmou num Xiaomi
([#15](https://github.com/begati/yt-auto/issues/15)), e o autor do KingInstaller num POCO F6 com Android 16. Não pule
as opções extras do Xiaomi no 4.2.

#### 4.1 Instale o Shizuku

Baixe pela [Play Store](https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api) e abra. Permita as
notificações dele: o pareamento é feito por uma notificação.

Se o KingInstaller disse **"Shizuku não está em execução"**, é isso que faltava: o app Shizuku precisa estar instalado
e iniciado (4.1 a 4.3) antes de você usar o método Shizuku.

<img src="help/shizuku-off.pt-BR.jpg" alt="Shizuku não está em execução, com os botões Pareamento e Começar" width="300">

#### 4.2 Ative as Opções do desenvolvedor

As Opções do desenvolvedor são um menu escondido das configurações do celular. Para mostrá-lo, toque 7 vezes no número
da versão. O caminho muda conforme a marca:

| Celular | Toque 7 vezes em | Depois abra |
|---|---|---|
| Xiaomi, Redmi, POCO | Configurações > Sobre o telefone > **Versão do SO** (ou Versão da MIUI) | Configurações > Configurações adicionais > Opções do desenvolvedor |
| Samsung | Configurações > Sobre o telefone > Informações do software > **Número de compilação** | Configurações > Opções do desenvolvedor (no fim da lista) |
| Pixel, Motorola, Nokia | Configurações > Sobre o telefone > **Número da versão** | Configurações > Sistema > Opções do desenvolvedor |
| OnePlus, OPPO, realme | Configurações > Sobre o dispositivo > Versão > **Número da versão** | Configurações > Configurações adicionais (ou Configurações do sistema) > Opções do desenvolvedor |

Os nomes mudam um pouco entre versões; a busca das Configurações encontra "Número da versão" e "Opções do
desenvolvedor".

Nas Opções do desenvolvedor, ligue a **Depuração USB**.

**Só Xiaomi, Redmi e POCO:**

- Ligue também **Instalar via USB** e **Depuração USB (configurações de segurança)**, se existirem. Podem pedir login
  na conta Mi e um chip no celular. Sem elas, o celular recusa a instalação pelo Shizuku.
- Em Configurações > Apps > Shizuku > Economia de bateria, escolha **Sem restrições**, para o celular não fechar o
  Shizuku sozinho.

#### 4.3 Pareie e inicie o Shizuku

<img src="help/shizuku-pairing.pt-BR.jpg" alt="Passos de pareamento do Shizuku, com a notificação procurando o serviço de pareamento" width="300" align="right">

1. Conecte o celular a uma rede Wi-Fi.
2. No Shizuku, em **Começar pela Depuração via Wireless**, toque em **Pareamento**. O Shizuku mostra os passos e uma
   notificação "Procurando serviço de pareamento".
3. Nessa tela de passos do Shizuku, toque no botão **Opções do Desenvolvedor**. Nas opções, toque no **texto**
   "Depuração sem fio" (não só no botão ao lado) para abrir a página dela, e ligue.
4. Toque em **Parear o dispositivo com código de pareamento**. Aparece um código de seis dígitos.
5. Sem fechar essa janela, puxe a barra de notificações, abra a notificação do Shizuku, toque em **Inserir código de
   pareamento** e digite o código. O Shizuku avisa que o pareamento deu certo.
6. Volte ao Shizuku e toque em **Começar**. Em alguns segundos aparece **"Shizuku em execução"**.

O pareamento é feito uma vez só. Mas, quando o celular reinicia, o Shizuku para. Para iniciar de novo: ligue o Wi-Fi,
ligue a Depuração sem fio e toque em **Começar** no Shizuku. Ele só precisa estar rodando quando você instala ou
atualiza o YT Auto.

<br clear="right">

<img src="help/shizuku-on.pt-BR.jpg" alt="Shizuku em execução" width="300">

#### 4.4 Instale o YT Auto pelo Shizuku

<img src="help/king-ready.pt-BR.jpg" alt="KingInstaller com o APK do YT Auto selecionado e o método Shizuku ligado" width="300" align="right">

1. **Desinstale o YT Auto** (toque e segure o ícone > Informações do app > Desinstalar). Isso apaga o registro da
   instalação antiga. Depois você vai precisar entrar na conta e refazer as configurações.
2. Abra o KingInstaller e ligue o **Shizuku** em Método de instalação. O Shizuku pergunta se pode dar acesso ao
   KingInstaller: toque em **Permitir sempre**.
3. Toque em **Selecione o APK para instalar** e escolha o arquivo do YT Auto.
4. Toque em **Instalar como king** e confirme a instalação.
5. Veja a linha vermelha no topo do KingInstaller: deve dizer **"Installed by: com.android.vending"** (a Play Store).
   Abra o YT Auto: o aviso do passo 2 não deve mais aparecer.

Não funcionou? Por exemplo: **Instalar como king** não faz nada com o Shizuku ligado (nenhuma tela de instalação, ou a
linha vermelha não muda), ou o celular não deixa o Shizuku iniciar. Então esse método não funciona no seu celular. Isso
acontece em alguns aparelhos, como Pixel e Samsung. Se o celular tem root, veja as
[Opções avançadas](#opções-avançadas-root-ou-computador); senão, vá para o passo 5.

<br clear="right">

### Passo 5. Ative Fontes desconhecidas no Android Auto

Se nenhum método de instalação funcionar no seu celular, dá para mandar o próprio Android Auto aceitar apps que não
vieram da Play Store:

<img src="help/aa-menu.pt-BR.jpg" alt="Configurações do Android Auto, menu com Configurações do desenvolvedor" width="300" align="right">

1. Abra as configurações do Android Auto no celular (Configurações > Dispositivos conectados > Android Auto, ou busque
   "Android Auto"; no GrapheneOS: Configurações > Apps > Android Auto).
2. Role até o fim e toque umas 10 vezes em **Versão**, até ele perguntar se quer permitir as configurações de
   desenvolvimento. Toque em **OK**.
3. Toque em **⋮** (os três pontinhos, no canto superior direito) > **Configurações do desenvolvedor**.
4. Role para baixo e ligue **Fontes desconhecidas**. Só liberar as configurações do desenvolvedor não basta.
5. Reinicie o celular e conecte de novo ao carro.

<br clear="right">

<img src="help/aa-unknown.pt-BR.jpg" alt="Configurações do desenvolvedor do Android Auto com Fontes desconhecidas" width="300">

## Outros problemas

**O celular diz "Os vídeos tocam só no carro".** É normal: o celular é o controle remoto. O vídeo toca na tela do
carro.

<img src="help/open-car.pt-BR.jpg" alt="Mensagem no celular: Abra o YT Auto pela lista de apps do carro" width="360">

**Ao tocar num vídeo no celular, aparece embaixo "Abra o YT Auto pela lista de apps do carro. Não está lá? ...".** O
vídeo está esperando a tela do carro, e o carro não está mostrando o YT Auto. Com o celular conectado ao carro, abra o
YT Auto pela **lista de apps** do carro (o ícone de grade); o vídeo começa lá. Se o YT Auto não está na lista, ou o
carro mostra só o player, siga [Comece aqui](#comece-aqui). As Fontes desconhecidas, que a mensagem cita, são o
passo 5.

**"App não instalado" ou "o pacote entra em conflito com um pacote existente".** O YT Auto que está no celular veio de
outro lugar (outra versão, ou uma cópia modificada por outra pessoa). Desinstale e instale de novo pelo KingInstaller.

**O YT Auto aparecia no carro e sumiu depois de uma atualização.** A atualização foi instalada sem o KingInstaller.
Reinstale pelo KingInstaller (passo 3 ou 4). Toda atualização tem que ir pelo mesmo caminho.

**A instrução de curva não aparece sobre o vídeo.** O YT Auto precisa de acesso às notificações: nas configurações do
app no celular, ligue **Navegação na tela** e permita. O Google Maps só mostra a curva quando a rota começa no celular;
uma rota iniciada na tela do carro não mostra curva. O Waze funciona dos dois jeitos.

**Não consigo entrar na conta pelo carro.** O login só funciona no celular (aviso no topo do app do celular); o carro
usa a mesma conta.

**Uma função do YouTube parou de funcionar.** O YT Auto usa o site do YouTube para celular, então uma mudança do lado
do YouTube pode quebrar algo. Atualize para a [versão mais recente](https://github.com/begati/yt-auto/releases/latest)
(pelo KingInstaller). Se continuar quebrado, [relate o problema](#ainda-não-resolveu-relate-o-problema).

## Opções avançadas: root ou computador

Esta parte é só para quem tem **root** (acesso total ao sistema do celular, liberado de propósito pelo dono) ou usa o
computador. Se você não sabe o que é root, pule: o passo 5 é a sua opção.

- **Celular com root:** no KingInstaller, ligue **Root** e toque em Instalar como king. É o método mais simples. Em
  ROMs HyperOS e MIUI que não trazem o instalador de pacotes do Google, o módulo root
  [AA-Installer](https://github.com/Forsigh/AA-Installer) (Magisk, KernelSU ou APatch) adiciona esse instalador, e as
  instalações passam a ter o registro que o Android Auto confere. Com LSPosed, o menu do KingInstaller também indica
  o **XLauncher**, um módulo que libera todos os apps no Android Auto, seja qual for o instalador.
- **Computador:** não use `adb install -i com.android.vending`. A Play Store aparece em "Installed by", mas o shell
  (`com.android.shell`) aparece em "Requested by", e o Android Auto 14 ou mais novo recusa isso.

## Ainda não resolveu? Relate o problema

Os problemas são relatados no GitHub, o site onde o YT Auto é publicado. Você precisa de uma conta grátis no GitHub.
[Abra uma "issue"](https://github.com/begati/yt-auto/issues/new/choose) (um relato de problema) com:

- a versão do YT Auto, e a versão do Android Auto (configurações do Android Auto > Versão, um número como 15.6.x);
- o modelo do celular e a versão do Android;
- como você instalou o YT Auto, e quais passos acima você tentou, com o que cada um mostrou;
- a linha "Installed by" do KingInstaller, e se o aviso do passo 2 ainda aparece;
- prints do celular e uma foto da tela do carro.
