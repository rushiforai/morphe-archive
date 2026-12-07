# InstaTube — resultado da Fase 0, Fase 0.5 e mapa de ganchos

Data: 2026-11-20 · Testado no emulador do Android Studio (Android 17, x86_64), sem login no Instagram.

## Resumo

| Etapa | Status | Observação |
|---|---|---|
| Fase 0 — app de teste com WebView (`spike/`) | ✅ compila e roda | Falta o teste com login, que só você pode fazer (ver "O que falta"). |
| APK do YouTube | ✅ baixado e verificado | 21.30.216, APK universal (não bundle), hash e assinatura do Google conferidos. |
| Fase 0.5 — patches oficiais do Morphe | ✅ 117 aplicados, 0 falhas | O YouTube patcheado abre no emulador. Login do Google não testado. |
| Mapa dos ganchos (Shorts / Inscrições) | ✅ | O Morphe já tem os ganchos; a barra inferior não é ofuscada. |

## Fase 0 — o app de teste (`spike/`)

Um app pequeno que imita a barra do YouTube (Início, Shorts, Inscrições) com o comportamento planejado para o patch:

- **3 toques em "Shorts"** alternam o modo. Os ícones giram e trocam (Shorts → Reels, Inscrições → Conversas), com vibração curta.
- No modo Instagram: **Reels** abre `instagram.com/reels/` e **Conversas** abre `instagram.com/direct/inbox/`, cada um no seu WebView.
- O modo **fica salvo**: fechei o app à força, abri de novo e ele voltou direto em Reels/Conversas.
- **Segurar "Início"** liga/desliga o esconder da interface do Instagram e escreve no logcat (tag `InstaTube`) todos os elementos fixos da página. Isso serve para acharmos os seletores depois do login.

O código foi escrito em **Java puro, sem AndroidX**, para ir quase igual para a extensão do patch:
- `web/InstagramPane.java` — WebView configurado (cookies persistentes, user-agent sem `; wv`, links externos vão para o navegador, links "abrir no app" bloqueados, pausa os vídeos ao sair da tela).
- `bar/TripleTapDetector.java` — contador dos 3 toques (janela de 600 ms; o 1º toque age na hora, sem atraso).
- `bar/TabSwapAnimator.java` — animação de troca de ícone/rótulo (~300 ms) e vibração.
- `assets/instagram-chrome.js` — esconde a barra e o cabeçalho do Instagram **sem usar nomes de classe** (que mudam toda hora). Ele procura por estrutura: elemento fixo no rodapé com links de navegação, e elemento fixo no topo com o logo.

### O que já deu para ver (sem login)

| Captura | O que mostra |
|---|---|
| `fase0/1-barra-modo-shorts.png` | Barra no modo Shorts. |
| `fase0/2-depois-dos-3-toques.png` | Depois dos 3 toques: ícones e rótulos trocados. |
| `fase0/3-reels-deslogado-aviso.png` | Reels carrega; deslogado, o Instagram mostra um aviso "Watch this reel in the app". |
| `fase0/4-reels-sem-aviso.png` | Depois de fechar o aviso: vídeo em tela cheia, cabeçalho e barra do Instagram escondidos pelo script. |
| `fase0/5-conversas-login.png` | Conversas sem login → tela de login do Instagram. |
| `fase0/6-youtube-morphe-base-emulador.png` | YouTube com os patches oficiais do Morphe, abrindo normal. |

Problemas encontrados:
1. **Faixa vazia embaixo do Reels** (~100 px): é o espaço que o Instagram reserva para a barra dele, que escondemos. Precisa de ajuste no CSS, e isso só dá para fazer logado (o layout muda).
2. **Deslogado, rolar não passa para o próximo Reel.** Esperado: sem conta, o Instagram mostra só um. Precisa testar logado.
3. **Áudio:** o emulador não reproduz som, então "pausar ao trocar de aba" está no código mas **não foi verificado**. Fica para o celular.
4. **Enviar foto nas Conversas** não funciona no spike: o seletor de arquivos precisa de um retorno da Activity que, dentro do YouTube, não controlamos. Mensagem de texto deve funcionar. Fica como limitação conhecida.

### O que falta na Fase 0 (precisa de você, ~10 min no celular)

Login é com a sua senha, então eu não faço. No celular, com depuração USB:

```
adb install -r spike\app\build\outputs\apk\debug\app-debug.apk
```

Depois:
1. Toque 3× em Shorts, abra Reels, faça login no Instagram.
2. Role alguns Reels: está fluido? Tem som?
3. Vá para Início: o som para?
4. Abra Conversas, mande uma mensagem de texto para alguém.
5. Feche o app pela tela de recentes e abra de novo: continua logado?
6. Segure "Início" com o celular no cabo e me avise. Eu leio o logcat para ajustar o CSS.

## Fase 0.5 — YouTube com os patches oficiais do Morphe

- **Versão escolhida: YouTube 21.30.216.** É a mais nova que o Morphe marca como estável (as 21.43+ são "experimental"). Lista em `patches/.../youtube/shared/Constants.kt` do morphe-patches v2.3.0.
- APK: `apk/youtube-21.30.216-universal.apk` (APKMirror, variante APK universal nodpi).
  - SHA-256 do arquivo = `3775a151…6c74d02`, igual ao publicado.
  - Certificados = os dois que o Morphe exige (`5aad2bee…` e `3d7a1223…`).
- Ferramentas em `tools/`: `morphe-desktop-2.2.0-all.jar` (CLI) + `patches-2.3.0.mpp`.
- Resultado: `apk/youtube-21.30.216-morphe-base.apk`, com **117 patches aplicados e 0 falhas**, inclusive "Navigation bar". O pacote vira `app.morphe.android.youtube`.
- Login do Google precisa do **MicroG-RE** (`apk/microg-re-7.3.1.apk`, do GitHub oficial do Morphe).
- ⚠️ A **chave de assinatura** ficou em `tools/morphe-data/morphe.keystore`. Guarde-a: toda versão futura do app precisa ser assinada com ela, senão o Android não deixa atualizar por cima.

Comando usado:
```
java -jar morphe-desktop-2.2.0-all.jar patch -p patches-2.3.0.mpp -o ../apk/youtube-21.30.216-morphe-base.apk ../apk/youtube-21.30.216-universal.apk
```

## Mapa dos ganchos (o "decompile")

Decompilei a barra inferior do APK original com o jadx (`tools/decompiled/PivotBar.java`) e cruzei com o código do Morphe.

**A barra inferior é a classe `com.google.android.libraries.youtube.rendering.ui.pivotbar.PivotBar` e o nome dela não é ofuscado.** Isso é ótimo: os ganchos baseados nela são bem mais estáveis entre versões.

| O que precisamos | Onde está | Já existe no Morphe? |
|---|---|---|
| Saber qual view é a aba Shorts e qual é a Inscrições | Criação das abas em `PivotBar.d(...)` (layout `image_with_text_tab`), identificadas pelo enum de ícones (`TAB_SHORTS`, `PIVOT_SUBSCRIPTIONS`) | ✅ `navigationBarHookPatch` → `navigationTabCreated(NavigationButton, View)` |
| Ver cada toque na barra | `PivotBar.dispatchTouchEvent(MotionEvent)`. Os toques viram `performClick()` na aba em `PivotBar.h(...)` | ✅ `navigationBarTouched(MotionEvent)` (só observa) |
| **Engolir** o toque no modo Instagram (o YouTube não abre o Shorts) | O mesmo `dispatchTouchEvent`: basta retornar `true` antes do código original | ❌ precisamos de 3 linhas de smali nossas, no mesmo método |
| Container da barra (altura, para o overlay ficar acima dela) | `bottom_bar_container` | ✅ `addBottomBarContainerHook` |
| Trocar ícone e rótulo | A view da aba (`image_with_text_tab`) tem um `ImageView` e um `TextView`; achamos por varredura dos filhos | não precisa de gancho |

**Como fica a Fase 1 (abordagem "por cima"):**
- No modo Instagram, um toque em Shorts ou Inscrições é engolido no `dispatchTouchEvent`.
- Nossa extensão então mostra o WebView (Reels ou Conversas) por cima do conteúdo, ocupando tudo menos a barra inferior.
- O player do Shorts nunca carrega, então não toca nada por trás.
- Tocar em qualquer outra aba esconde o overlay e deixa o YouTube seguir normal.
- No modo Shorts nada é engolido. Só contamos os toques para detectar os 3.

Dessa forma o modo Shorts fica intocado, que é o anti-objetivo nº 1 do design.

## Decisão para você antes da Fase 1

O gancho da barra mora no pacote **inteiro** de patches do Morphe. Dá para construir o nosso de duas formas:

- **A (recomendada) — repositório próprio a partir do `morphe-patches-template`**, copiando só os 3–4 fingerprints da barra (GPLv3, com atribuição).
  - É pequeno e independente.
  - Dá para usar junto com o pacote oficial no Morphe Manager (dois pacotes).
- **B — fork do `morphe-patches` inteiro** com o nosso patch dentro.
  - Reaproveita tudo direto.
  - Mas são ~3 mil arquivos para manter sincronizados com o original.

Nas duas formas, o build do template baixa o patcher do **GitHub Packages**, e isso exige um **token do GitHub (PAT) com `read:packages`**. Quem cria o token é você: eu não crio credenciais.

## Arquivos

- `spike/` — app da Fase 0 (Gradle; `gradlew assembleDebug` com JDK 17).
- `apk/` e `tools/` — fora do git (ver `.gitignore`).
- `docs/fase0/` — capturas.
