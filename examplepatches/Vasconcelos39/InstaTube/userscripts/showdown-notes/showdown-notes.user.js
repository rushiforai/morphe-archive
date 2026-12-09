// ==UserScript==
// @name         Showdown Notes (Time + Notas)
// @namespace    https://github.com/Vasconcelos39
// @version      1.2.2
// @author       Vasconcelos39
// @license      MIT
// @homepageURL  https://github.com/Vasconcelos39/InstaTube/tree/main/userscripts/showdown-notes
// @updateURL    https://raw.githubusercontent.com/Vasconcelos39/InstaTube/main/userscripts/showdown-notes/showdown-notes.user.js
// @downloadURL  https://raw.githubusercontent.com/Vasconcelos39/InstaTube/main/userscripts/showdown-notes/showdown-notes.user.js
// @description  Painel ao lado do teambuilder do Showdown: texto do time sincronizado nos dois sentidos + notas por time.
// @match        https://play.pokemonshowdown.com/*
// @match        https://mmoshowdown.cc/*
// @grant        GM_getValue
// @grant        GM_setValue
// @grant        GM_deleteValue
// @grant        GM_listValues
// @grant        unsafeWindow
// @noframes
// @run-at       document-idle
// ==/UserScript==

/* ---------- Core: lógica pura (testada em Node) ---------- */
const Core = (() => {
  const FIELD = /^(-|Ability:|Level:|EVs:|IVs:|Shiny:|Happiness:|Tera Type:|Gigantamax:|Dynamax Level:|Hidden Power:|Pokeball:|Nickname:|[A-Z][a-z]+ Nature\s*$)/;

  const esc = (s) => String(s).replace(/\\/g, '\\\\').replace(/\|/g, '\\|');

  function notesKey(site, format, teamName) {
    return 'notes|' + esc(site) + '|' + esc(format) + '|' + esc(teamName);
  }

  function normalizeTeamText(text) {
    return String(text).split('\n').map((l) => l.replace(/\s+$/, ''))
      .filter((l) => l !== '-').join('\n').trim();
  }

  function isValidTeamText(text) {
    const blocks = normalizeTeamText(text).split(/\n\s*\n/);
    return blocks.some((b) => {
      const first = b.split('\n')[0].trim();
      return first.length > 0 && !FIELD.test(first);
    });
  }

  function buildPokepasteExport(teamText, notes) {
    const team = normalizeTeamText(teamText);
    const n = String(notes || '').trim();
    return n ? team + '\n\n=== Notas ===\n' + n : team;
  }

  function migrateNotesKey(store, oldKey, newKey, keepOld) {
    if (oldKey === newKey) return;
    const val = store.get(oldKey);
    if (!val) return;
    const dest = store.get(newKey);
    if (!dest) store.set(newKey, val);
    else if (dest !== val) store.set(newKey, dest + '\n\n' + val);
    if (!keepOld) store.del(oldKey);
  }

  // O Showdown lê texto de uma linha como formato "packed"; forçar várias linhas evita isso.
  function prepareImportText(text) {
    return normalizeTeamText(text) + '\n\n';
  }

  // Retorna null se o time importado é aceitável, ou a mensagem de erro.
  function checkImportedSets(sets, speciesExists) {
    if (!sets || !sets.length) return 'nenhum Pokémon reconhecido';
    for (const set of sets) {
      const sp = set && set.species;
      if (!sp || !speciesExists(sp)) return 'Pokémon não reconhecido: "' + (sp || '(vazio)') + '"';
    }
    return null;
  }

  function shouldRefreshPanel(panelText, showdownText, focused, pending) {
    return !focused && !pending && normalizeTeamText(panelText) !== showdownText;
  }

  function saveNotes(store, key, text) {
    if (String(text).trim()) store.set(key, text);
    else store.del(key);
  }

  return { notesKey, normalizeTeamText, isValidTeamText, buildPokepasteExport, migrateNotesKey, shouldRefreshPanel, saveNotes, prepareImportText, checkImportedSets };
})();

if (typeof module !== 'undefined') module.exports = Core;

/* ---------- Navegador: adaptador + painel ---------- */
if (typeof window !== 'undefined' && typeof module === 'undefined') (function () {
  'use strict';
  const SITE = location.hostname;

  /* Armazenamento: GM_* no Tampermonkey; localStorage como reserva. */
  const hasGM = typeof GM_getValue === 'function';
  const store = {
    get: (k) => (hasGM ? GM_getValue(k, '') : localStorage.getItem('sdn:' + k) || ''),
    set: (k, v) => (hasGM ? GM_setValue(k, v) : localStorage.setItem('sdn:' + k, v)),
    del: (k) => (hasGM ? GM_deleteValue(k) : localStorage.removeItem('sdn:' + k)),
    keys: () => hasGM ? GM_listValues()
      : Object.keys(localStorage).filter((k) => k.startsWith('sdn:')).map((k) => k.slice(4)),
  };

  /* Dois clientes do Showdown: o clássico (window.app) e o novo/beta (window.PS). Ver docs/recon-showdown.md. */
  const PAGE = typeof unsafeWindow !== 'undefined' ? unsafeWindow : window;
  const speciesExists = (sp) => { const Dex = PAGE.Dex; return !Dex || !Dex.species || Dex.species.get(sp).exists; };

  const classicAdapter = {
    room() {
      const app = PAGE.app;
      const r = app && app.rooms && app.rooms.teambuilder;
      if (!r) return null;
      return (app.curRoom === r || app.curSideRoom === r) ? r : null;
    },
    getCurrentTeam() {
      const r = this.room();
      const Storage = PAGE.Storage;
      if (!r || !r.curTeam || !r.curSetList || !Storage || !Storage.exportTeam) return null;
      return {
        ref: r.curTeam,
        format: r.curTeam.format || '',
        name: r.curTeam.name || '',
        text: Core.normalizeTeamText(Storage.exportTeam(r.curSetList)),
      };
    },
    setCurrentTeamText(text, expectedRef) {
      const r = this.room();
      const Storage = PAGE.Storage;
      if (!r || !r.curTeam) throw new Error('teambuilder não está aberto');
      if (expectedRef && r.curTeam !== expectedRef) throw new Error('o time aberto mudou');
      const sets = Storage.importTeam(Core.prepareImportText(text));
      const err = Core.checkImportedSets(sets, speciesExists);
      if (err) throw new Error(err);
      r.curSetList = Storage.activeSetList = sets;
      r.curTeam.team = Storage.packTeam(r.curSetList);
      r.curSet = null;
      Storage.saveTeam(r.curTeam);
      if (!r.exportMode) r.update();
      return true;
    },
    allTeams: () => (PAGE.Storage && PAGE.Storage.teams) || [],
    hideRoomList() {
      const app = PAGE.app, list = app && app.rooms && app.rooms.rooms;
      if (list && app.curSideRoom === list && list.closeHide) list.closeHide();
    },
  };

  const newAdapter = {
    room() {
      const PS = PAGE.PS;
      if (!PS) return null;
      const isTeam = (r) => r && r.type === 'team' && r.team && r.editor;
      return [PS.panel, PS.leftPanel, PS.rightPanel].find(isTeam) || null;
    },
    getCurrentTeam() {
      const r = this.room();
      if (!r) return null;
      return {
        ref: r.team,
        format: r.team.format || '',
        name: r.team.name || '',
        text: Core.normalizeTeamText(r.editor.export()),
      };
    },
    setCurrentTeamText(text, expectedRef) {
      const r = this.room();
      const Teams = PAGE.Teams;
      if (!r) throw new Error('nenhum time aberto');
      if (expectedRef && r.team !== expectedRef) throw new Error('o time aberto mudou');
      const sets = Teams.import(Core.prepareImportText(text));
      const err = Core.checkImportedSets(sets, speciesExists);
      if (err) throw new Error(err);
      r.editor.sets = sets;
      r.editor.save();
      r.save();
      r.update(null);
      return true;
    },
    allTeams: () => (PAGE.PS && PAGE.PS.teams && PAGE.PS.teams.list) || [],
    hideRoomList() {
      const PS = PAGE.PS;
      if (PS && PS.rightPanel && PS.rightPanel.id === 'rooms' && PS.hideRightRoom) PS.hideRightRoom();
    },
  };

  const adapter = {
    pick: () => (PAGE.PS ? newAdapter : classicAdapter),
    room() { return this.pick().room(); },
    getCurrentTeam() { return this.pick().getCurrentTeam(); },
    setCurrentTeamText(text, ref) { return this.pick().setCurrentTeamText(text, ref); },
    allTeams() { return this.pick().allTeams(); },
    hideRoomList() { return this.pick().hideRoomList(); },
  };

  /* ---------- UI ---------- */
  const W_KEY = 'ui|width', C_KEY = 'ui|collapsed';
  let width = parseInt(store.get(W_KEY), 10) || 380;
  let collapsed = store.get(C_KEY) === '1';

  const css = document.createElement('style');
  css.textContent = `
    /* Janelinhas e tooltips do Showdown são posicionadas pela largura da janela inteira; ficam acima do painel. */
    body.sdn-on .ps-overlay, body.sdn-on .ps-popup, body.sdn-on #tooltipwrapper { z-index: 100000 !important; }
    body.sdn-on { position: fixed !important; top: 0; left: 0; bottom: 0; right: var(--sdn-w) !important; width: auto !important; overflow: hidden; }
    #sdn { --bg: rgba(246,246,246,.97); --fg: #222; --muted: #666; --line: #aaa; --field: #fff;
      --btn: linear-gradient(#f6f6f6, #d3d3d3); --btn-hover: linear-gradient(#fff, #e3e3e3);
      --on: linear-gradient(#cde, #9bc); --warn-bg: #fff3cd; --warn-fg: #7a5200; --ok: #2a7a2a;
      position: fixed; top: 0; right: 0; bottom: 0; width: var(--sdn-w); z-index: 99999; display: flex; flex-direction: column;
      background: var(--bg); color: var(--fg); font: 13px/1.4 Verdana, Helvetica, Arial, sans-serif;
      border-left: 1px solid var(--line); box-sizing: border-box; }
    #sdn.dark { --bg: rgba(34,34,34,.97); --fg: #ddd; --muted: #999; --line: #555; --field: #1a1a1a;
      --btn: linear-gradient(#4a4a4a, #383838); --btn-hover: linear-gradient(#555, #444);
      --on: linear-gradient(#3d5a80, #2c4363); --warn-bg: #5a3a12; --warn-fg: #ffd9a0; --ok: #8fd18f; }
    #sdn * { box-sizing: border-box; }
    #sdn .grip { position: absolute; left: -4px; top: 0; bottom: 0; width: 8px; cursor: ew-resize; }
    #sdn header { display: flex; gap: 4px; padding: 6px; align-items: center; border-bottom: 1px solid var(--line); }
    #sdn header .title { font-weight: bold; margin-right: auto; }
    #sdn button { background: var(--btn); color: var(--fg); border: 1px solid var(--line); border-radius: 5px;
      padding: 3px 8px; cursor: pointer; font: inherit; font-size: 12px; }
    #sdn button:hover { background: var(--btn-hover); }
    #sdn button.on { background: var(--on); font-weight: bold; }
    #sdn .team-name { padding: 4px 8px; color: var(--muted); font-size: 12px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
    #sdn textarea { flex: 1; margin: 0 6px; width: calc(100% - 12px); resize: none; border: 1px solid var(--line); border-radius: 3px;
      padding: 8px; background: var(--field); color: var(--fg); outline: none; }
    #sdn .ta-team { font: 12px/1.45 Consolas, "Courier New", monospace; }
    #sdn .ta-notes { font: 13px/1.5 Verdana, Helvetica, Arial, sans-serif; }
    #sdn .msg { padding: 4px 8px; font-size: 12px; min-height: 22px; }
    #sdn .msg.warn { background: var(--warn-bg); color: var(--warn-fg); }
    #sdn .msg.ok { color: var(--ok); }
    #sdn footer { display: flex; flex-wrap: wrap; gap: 4px; padding: 6px; border-top: 1px solid var(--line); }
    #sdn .empty { padding: 16px; color: var(--muted); }
    #sdn.collapsed { width: 28px; }
    #sdn.collapsed > :not(.toggle) { display: none !important; }
    #sdn .toggle { position: absolute; top: 6px; left: 4px; padding: 2px 5px; z-index: 1; }
    #sdn:not(.collapsed) header { padding-left: 34px; }
  `;
  document.head.appendChild(css);

  const el = document.createElement('div');
  el.id = 'sdn';
  el.innerHTML = `
    <div class="grip" title="Arraste para mudar a largura"></div>
    <button class="toggle" title="Recolher/expandir">⇥</button>
    <header>
      <span class="title">Time + Notas</span>
      <button data-tab="team" class="on">Time</button>
      <button data-tab="notes">Notas</button>
    </header>
    <div class="team-name"></div>
    <div class="empty">Abra um time no Teambuilder para ver o texto e as notas dele aqui.</div>
    <textarea class="ta-team" spellcheck="false" placeholder="Texto do time"></textarea>
    <textarea class="ta-notes" placeholder="Anotações deste time (salvas automaticamente)"></textarea>
    <div class="msg"></div>
    <footer>
      <button data-act="undo" title="Volta o time para antes da última edição feita aqui">Desfazer</button>
      <button data-act="copy" title="Copia time + notas">Copiar</button>
      <button data-act="publish" title="Cria um pokepaste novo com o time e as notas">Publicar no Pokepaste</button>
      <button data-act="backup" title="Baixa todas as notas num arquivo">Backup</button>
      <button data-act="restore" title="Carrega notas de um arquivo de backup">Restaurar</button>
    </footer>`;
  document.body.appendChild(el);

  const $ = (s) => el.querySelector(s);
  const taTeam = $('.ta-team'), taNotes = $('.ta-notes'), msg = $('.msg'), nameEl = $('.team-name'), emptyEl = $('.empty');
  let tab = 'team';

  let layoutActive = false;
  function applyLayout() {
    document.documentElement.style.setProperty('--sdn-w', (collapsed ? 28 : width) + 'px');
    document.body.classList.toggle('sdn-on', layoutActive);
    el.style.display = layoutActive ? '' : 'none';
    el.classList.toggle('collapsed', collapsed);
    window.dispatchEvent(new Event('resize'));
  }
  function say(text, kind) { msg.textContent = text || ''; msg.className = 'msg' + (kind ? ' ' + kind : ''); }

  /* ---------- Estado de sincronização ---------- */
  let cur = null;          // { ref, format, name, key }
  let shownText = '';      // texto do time que está no painel e bate com o Showdown
  let pendingTimer = null; // debounce painel -> Showdown
  let notesTimer = null;
  const undoStack = [];

  function render() {
    const has = !!cur;
    emptyEl.style.display = has ? 'none' : '';
    taTeam.style.display = has && tab === 'team' ? '' : 'none';
    taNotes.style.display = has && tab === 'notes' ? '' : 'none';
    nameEl.textContent = has ? (cur.name || '(sem nome)') + ' · ' + cur.format : '';
    el.querySelectorAll('[data-tab]').forEach((b) => b.classList.toggle('on', b.dataset.tab === tab));
  }

  function sameKeyCount(format, name, exceptRef) {
    const teams = adapter.allTeams();
    return teams.filter((tm) => tm !== exceptRef && tm.format === format && tm.name === name).length;
  }
  function warnDuplicate() {
    if (cur && sameKeyCount(cur.format, cur.name, cur.ref) > 0) {
      say('Outro time tem o mesmo nome e formato: as notas ficam compartilhadas. Renomeie um deles.', 'warn');
    }
  }

  function flushNotes() {
    if (notesTimer) { clearTimeout(notesTimer); notesTimer = null; }
    if (cur) Core.saveNotes(store, cur.key, taNotes.value);
  }

  function tick() {
    const dark = document.documentElement.classList.contains('dark') || document.body.classList.contains('dark');
    el.classList.toggle('dark', dark);
    const active = !!adapter.room();
    if (active !== layoutActive) {
      layoutActive = active;
      if (active) adapter.hideRoomList();
      applyLayout();
    }
    const t = adapter.getCurrentTeam();
    if (!t) {
      if (cur) { flushNotes(); cur = null; shownText = ''; say(''); render(); }
      return;
    }
    const key = Core.notesKey(SITE, t.format, t.name);
    if (!cur || cur.ref !== t.ref) {
      // Abriu outro time: carrega texto e notas dele.
      flushNotes();
      if (pendingTimer) { clearTimeout(pendingTimer); pendingTimer = null; }
      undoStack.length = 0;
      cur = { ref: t.ref, format: t.format, name: t.name, key };
      taNotes.value = store.get(key);
      taTeam.value = shownText = t.text;
      say(''); render(); warnDuplicate();
      return;
    }
    if (cur.key !== key) {
      // Mesmo time, renomeado ou com formato trocado: notas acompanham.
      flushNotes();
      const oldStillUsed = sameKeyCount(cur.format, cur.name) > 0;
      Core.migrateNotesKey(store, cur.key, key, oldStillUsed);
      cur.key = key; cur.name = t.name; cur.format = t.format;
      if (document.activeElement !== taNotes) taNotes.value = store.get(key);
      render(); warnDuplicate();
    }
    if (Core.shouldRefreshPanel(taTeam.value, t.text, document.activeElement === taTeam, !!pendingTimer)) {
      taTeam.value = shownText = t.text;
      if (msg.classList.contains('warn')) say('');
    }
  }

  function applyPanelText() {
    pendingTimer = null;
    if (!cur) return;
    const text = taTeam.value;
    if (Core.normalizeTeamText(text) === shownText) { say(''); return; }
    if (!Core.isValidTeamText(text)) {
      say('Texto inválido: o time no Showdown não foi alterado.', 'warn');
      return;
    }
    undoStack.push(shownText);
    if (undoStack.length > 20) undoStack.shift();
    try {
      adapter.setCurrentTeamText(text, cur.ref);
      const after = adapter.getCurrentTeam();
      shownText = after ? after.text : Core.normalizeTeamText(text);
      say('Time atualizado no Showdown.', 'ok');
    } catch (e) {
      undoStack.pop();
      say('Não apliquei (' + e.message + '): o time no Showdown não foi alterado.', 'warn');
    }
  }

  /* ---------- Eventos ---------- */
  taTeam.addEventListener('input', () => {
    if (pendingTimer) clearTimeout(pendingTimer);
    pendingTimer = setTimeout(applyPanelText, 1000);
  });
  taTeam.addEventListener('blur', () => { if (pendingTimer) { clearTimeout(pendingTimer); applyPanelText(); } });
  taNotes.addEventListener('input', () => {
    if (notesTimer) clearTimeout(notesTimer);
    notesTimer = setTimeout(flushNotes, 300);
  });
  window.addEventListener('beforeunload', flushNotes);

  el.addEventListener('click', (ev) => {
    const b = ev.target.closest('button');
    if (!b) return;
    if (b.classList.contains('toggle')) { collapsed = !collapsed; store.set(C_KEY, collapsed ? '1' : '0'); applyLayout(); return; }
    if (b.dataset.tab) { tab = b.dataset.tab; render(); return; }
    const act = b.dataset.act;
    if (act === 'undo') {
      if (!cur || !undoStack.length) { say('Nada para desfazer.'); return; }
      const prev = undoStack[undoStack.length - 1];
      try {
        adapter.setCurrentTeamText(prev, cur.ref);
        undoStack.pop();
        taTeam.value = shownText = prev;
        say('Edição desfeita.', 'ok');
      } catch (e) { say('Não consegui desfazer: ' + e.message, 'warn'); }
    } else if (act === 'copy') {
      if (!cur) return;
      navigator.clipboard.writeText(Core.buildPokepasteExport(shownText, taNotes.value))
        .then(() => say('Time + notas copiados.', 'ok'), () => say('Não consegui copiar.', 'warn'));
    } else if (act === 'publish') {
      if (!cur) return;
      flushNotes();
      const f = document.createElement('form');
      f.method = 'post'; f.action = 'https://pokepast.es/create'; f.target = '_blank';
      const fields = { paste: shownText, title: cur.name, author: '', notes: 'Format: ' + cur.format + '\n' + taNotes.value };
      for (const [k, v] of Object.entries(fields)) {
        const i = document.createElement('textarea'); i.name = k; i.value = v; f.appendChild(i);
      }
      f.style.display = 'none'; document.body.appendChild(f); f.submit(); f.remove();
      say('Pokepaste aberto em outra aba.', 'ok');
    } else if (act === 'backup') {
      flushNotes();
      const data = {};
      store.keys().filter((k) => k.startsWith('notes|')).forEach((k) => { data[k] = store.get(k); });
      const a = document.createElement('a');
      a.href = URL.createObjectURL(new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' }));
      a.download = 'showdown-notas-' + SITE + '.json';
      a.click(); setTimeout(() => URL.revokeObjectURL(a.href), 1000);
    } else if (act === 'restore') {
      const inp = document.createElement('input'); inp.type = 'file'; inp.accept = '.json,application/json';
      inp.onchange = () => {
        const file = inp.files[0]; if (!file) return;
        file.text().then((txt) => {
          const data = JSON.parse(txt); let n = 0;
          for (const [k, v] of Object.entries(data)) {
            if (k.startsWith('notes|') && typeof v === 'string' && !store.get(k)) { store.set(k, v); n++; }
          }
          if (cur && document.activeElement !== taNotes) taNotes.value = store.get(cur.key);
          say(n + ' nota(s) restaurada(s). Notas existentes não foram sobrescritas.', 'ok');
        }).catch(() => say('Arquivo de backup inválido.', 'warn'));
      };
      inp.click();
    }
  });

  /* Largura ajustável */
  $('.grip').addEventListener('mousedown', (ev) => {
    ev.preventDefault();
    const move = (e) => { width = Math.max(240, Math.min(window.innerWidth - 300, window.innerWidth - e.clientX)); applyLayout(); };
    const up = () => { document.removeEventListener('mousemove', move); document.removeEventListener('mouseup', up); store.set(W_KEY, String(width)); };
    document.addEventListener('mousemove', move); document.addEventListener('mouseup', up);
  });

  applyLayout(); render();
  setInterval(() => { try { tick(); } catch (e) { /* cliente ainda carregando */ } }, 500);
})();
