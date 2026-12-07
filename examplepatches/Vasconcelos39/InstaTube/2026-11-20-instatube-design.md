# InstaTube — documento de design

Data: 2026-11-20 · Autor da ideia: Pedro · Status: **aprovado para handoff ao Claude Code**

## Intenção

Um YouTube para Android em que a aba **Shorts** pode ser trocada por **Instagram Reels** (e mensagens do Instagram), mantendo a casca do YouTube: barra inferior, barra superior, navegação.

Por quê (confirmado pelo Pedro): um YouTube em que dá pra **trocar o Shorts pelo Instagram Reels**; ao trocar, a aba **Inscrições** vira **conversas/amigos do Instagram**. O YouTube padrão de vídeos longos continua funcionando normalmente.

## Objetivos

1. App para Android, uso pessoal, instalado por APK.
2. Base: YouTube original (APKMirror) modificado por um **patch próprio do Morphe**, distribuído como fonte de patches via URL do GitHub.
3. Gesto: **3 toques no ícone Shorts** da barra inferior alternam entre modo Shorts e modo Instagram. O modo fica salvo entre aberturas do app.
4. Modo Instagram: no lugar do player de Shorts aparece o **Instagram Reels**, e a aba **Inscrições** vira **Conversas** (DMs do Instagram).
5. **Troca de ícones com animação** ao alternar o modo: o ícone do Shorts vira o ícone do Reels, e o ícone de Inscrições vira um ícone de mensagem (e voltam ao alternar de novo). Os rótulos também trocam (Shorts ↔ Reels, Inscrições ↔ Conversas).
6. No modo Shorts, o app se comporta exatamente como o YouTube normal.

## Não-objetivos (por enquanto)

- Play Store, iOS, distribuição pública.
- API privada/não oficial do Instagram.
- Botões nativos do YouTube (três pontinhos etc.) ligados a ações do Instagram. Fica para uma fase 2.
- Trocar o Shorts em outros pontos do app (prateleira da home, links externos). Só a aba.
- Remover anúncios ou aplicar os outros patches do Morphe (o usuário pode combiná-los por conta própria).

## Anti-objetivos (seria fracasso mesmo funcionando)

- Quebrar o YouTube normal (vídeos longos, busca, biblioteca) por causa do patch.
- Guardar ou manusear senha do Instagram no código. O login é feito pelo usuário dentro do WebView.
- Depender de uma versão do YouTube que o usuário não consiga baixar de novo.

## Restrições

- O Instagram não tem API pública para feed de Reels nem DMs de conta pessoal. O WebView de `instagram.com` é a única rota estável.
- O código do YouTube é ofuscado: os "fingerprints" do patch quebram a cada versão. **Fixar uma versão** específica do YouTube.
- Patches do Morphe têm licença GPLv3 com atribuição obrigatória e **restrição de nome** (não usar "Morphe" no nome do derivado). Ver o repositório do Morphe.
- Login do Google num YouTube patcheado normalmente exige o microG/GmsCore. A confirmar na documentação do Morphe.
- O ambiente de desenvolvimento do Claude Code não acessa APKMirror: **o usuário fornece o APK**. Testar exige celular real com `adb`.

## Abordagens consideradas

| | Abordagem | Resultado |
|---|---|---|
| A | Usar só o APK original | Descartada: não permite trocar o Shorts. |
| B | Usar um APK já patcheado do Morphe | Descartada: só oculta o Shorts, não insere código novo. |
| C | **Patch próprio do Morphe + extensão com WebView** | **Escolhida pelo Pedro.** |

## Design (abordagem C)

### Fase 0 — Spike descartável (recomendado antes do patch)
Mini-app Android com duas telas em WebView: `instagram.com/reels` e `instagram.com/direct/inbox`. Objetivo: ver se o Instagram web funciona bem nesse formato (login que persiste, scroll vertical, vídeo com som, rolagem fluida) e descobrir quais seletores CSS escondem a barra e o cabeçalho do próprio Instagram. Nada disso entra no produto final sem passar por revisão.

### Fase 1 — Patch
- **Patch Morphe** com fingerprint do clique da aba Shorts e do container onde o Shorts é exibido.
- **Extensão** (código Kotlin/Java injetado no app): contador de toques, estado do modo, view/fragment com o WebView.
- Toque simples no ícone: abre o Shorts normalmente, **sem atraso**. O terceiro toque dentro de ~600 ms alterna o modo. *(Decisão minha: evita atrasar o uso normal.)*
- Modo salvo em SharedPreferences.
- WebView com cookies persistentes e user-agent de celular. Injeção de CSS/JS para esconder a navegação do Instagram e encaixar o Reels sob a barra do YouTube.
- **Aba de conversas** (DMs): no modo Instagram, o slot da aba "Inscrições" vira "Conversas", com ícone de mensagem, e abre `instagram.com/direct/inbox`. Ao voltar ao modo Shorts, restaura ícone, rótulo e tela originais (confirmado pelo Pedro; o rótulo "Conversas" é escolha minha).
- **Ícones e animação** *(estilo da animação é decisão minha)*: os dois ícones fazem um giro/crossfade de ~300 ms ao alternar, com uma vibração curta (haptic) para confirmar o modo. Ícones como vector drawables simples (glifo do Reels e de mensagem); o logo do Instagram não precisa ser extraído de nenhum APK.

### Fase 2 (futuro, fora deste doc)
Visual 100% YouTube com ações do Instagram via API privada.

## Verificação

Critério de pronto da fase 1: no celular real, com o APK corrigido instalado, (1) YouTube normal funciona, (2) 3 toques alternam o modo nos dois sentidos, com troca de ícones e animação, (3) o modo persiste após fechar o app, (4) o login no Instagram persiste após reiniciar, (5) DMs abrem e dá pra enviar mensagem.

## Deixado para quem for construir

Escolha da versão exata do YouTube, fingerprints, estrutura do repositório do patch, seletores CSS, forma de hospedar a view do WebView.

## Riscos

- Atualização do YouTube ou mudança no site do Instagram pode quebrar o app a qualquer momento.
- O Instagram pode estranhar o WebView em conta usada ali e pedir verificação. Usar a conta pessoal é por conta e risco do usuário.
