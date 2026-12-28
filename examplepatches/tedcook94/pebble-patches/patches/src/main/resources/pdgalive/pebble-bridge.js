/*
 * Added by the "Pebble support" patch. Connects PDGA Live's scoring screen to a Pebble watchapp through the
 * PebblePatches Capacitor plugin.
 *
 * Scores are entered through the methods of PDGA Live's own components, so its checks, offline storage and
 * uploads apply to them. Vue keeps the names of component methods and Vuex getters in the minified app.
 */
(function () {
  'use strict'

  // Watch limits, see round.h in the watchapp.
  const MAX_PLAYERS = 10
  const MAX_HOLES = 36
  const MAX_LAYOUTS = 6
  const MAX_NAME_LENGTH = 20
  const MAX_MESSAGES = 8
  const MAX_CONFLICTS = 8
  const MAX_CONFLICT_NAME_LENGTH = 14

  const MSG_SET_SCORE = 10
  const MSG_CHANGE_HOLE = 11
  const MSG_FINISH_ON_PHONE = 13

  const FLAG_DISTANCES_IN_FEET = 1
  const FLAG_HIDE_OVERALL_SCORE = 1 << 1
  const FLAG_ORDER_BY_TEE_ORDER = 1 << 2
  const FLAG_PLAYOFF = 1 << 3
  const PLAYER_FLAG_LOCKED = 1
  const MESSAGE_FLAG_ALERT = 1
  const MESSAGE_FLAG_EMERGENCY = 1 << 1
  const MESSAGE_FLAG_UNREAD = 1 << 2

  const FEET_PER_METER = 3.280839895
  const PLAYOFF_ROUND = 13
  const POLL_MS = 5000
  const RETRY_MS = 5000

  let store
  let router
  let plugin

  // Round index of the scorecard that was last open. PDGA Live can hold one scorecard per round.
  let lastRound = null
  let lastHole = null
  let lastStateJson = null
  let lastScorecardKey = null
  let messages = {tournamentId: null, list: []}

  // Watch changes that PDGA Live hasn't taken yet.
  const changes = []
  let working = false

  const watched = new WeakSet()

  const log = (...args) => console.log('[Pebble]', ...args)
  const sleep = ms => new Promise(resolve => setTimeout(resolve, ms))

  // region Vue component lookup

  function findIn(vnode, test) {
    if (!vnode || typeof vnode !== 'object') return null
    const component = vnode.component
    if (component) return test(component) ? component.proxy : findIn(component.subTree, test)
    if (!Array.isArray(vnode.children)) return null
    for (const child of vnode.children) {
      const found = findIn(child, test)
      if (found) return found
    }
    return null
  }

  function findComponent(...methods) {
    const root = document.getElementById('app')
    return findIn(root && root._vnode, ({type}) => type.methods && methods.every(name => type.methods[name]))
  }

  const scoringScreen = () => findComponent('updateScore', 'selectHole', 'saveChangedScores', 'moveToHole')
  const mainMenu = () => findComponent('markMessagesAsRead', 'retrieveMessages')

  // endregion

  // region State

  const getter = name => store.getters[name]
  const text = value => (value === null || value === undefined ? '' : String(value).trim())

  function activeScorecard() {
    const scorecards = getter('deviceScorecards/getScorecards').filter(scorecard => !scorecard.Submitted)
    const route = router.currentRoute.value
    if (route.name === 'scorecard-score' || route.name === 'scorecard-card') {
      lastRound = +route.query.round
    }
    return scorecards.find(scorecard => scorecard.Round === lastRound) || null
  }

  // Positive 31-bit hash of the scorecard's own unique key.
  function roundId(scorecard) {
    let hash = 17
    for (const char of `${scorecard.IdempotencyKey || scorecard.ScorecardID}#${scorecard.Round}`) {
      hash = (Math.imul(hash, 31) + char.charCodeAt(0)) & 0x7fffffff
    }
    return hash || 1
  }

  function layoutById(tournament, rounds, index) {
    const round = rounds && rounds.all.find(r => r.index === index)
    return round && tournament.layouts.find(layout => layout.id === round.layout.id)
  }

  const sortedHoles = layout => [...layout.holes].sort((l, r) => l.ordinal - r.ordinal)

  function teamsOf(scorecard, tournament) {
    const players = scorecard.Scores.map(score => score.LiveResult)
    if (tournament.scoring_format !== 'D' && tournament.scoring_format !== 'T') return players.map(p => [p])
    const teams = new Map()
    for (const player of players) {
      if (!teams.has(player.Team)) teams.set(player.Team, [])
      teams.get(player.Team).push(player)
    }
    return [...teams.values()]
  }

  // A team is identified by its lowest player ID, whatever order its players are in.
  const teamId = team => Math.min(...team.map(player => Number(player.ResultID)))

  const scoresOf = (scorecard, team) => scorecard.Scores
    .filter(score => team.some(player => player.ResultID === score.LiveResult.ResultID))

  // A team's hole score is the lowest one of its players, like in PDGA Live.
  function holeScore(scores, ordinal) {
    const strokes = scores.map(score => score[`H${ordinal}`]).filter(Boolean)
    return strokes.length ? Math.min(...strokes) : 0
  }

  // First names fit the watch best. An initial is only added to tell two players apart.
  function teamNames(teams) {
    const first = player => text(player.FirstName) || text(player.LastName) || '?'
    const all = teams.flat().map(first)
    const short = player => {
      const name = first(player)
      const initial = text(player.LastName).charAt(0)
      return all.filter(other => other === name).length > 1 && initial ? `${name} ${initial}` : name
    }
    return teams
      .map(team => {
        if (team.length === 1) return short(team[0])
        // Short enough to show every partner on the watch, such as "Theo/Ann".
        return text(team[0].TeamName) || team.map(player => [...first(player)].slice(0, 4).join('')).join('/')
      })
      .map(name => [...name.replace(/\s+/g, ' ')].slice(0, MAX_NAME_LENGTH).join(''))
  }

  function usesFullStats(team) {
    const ids = team.map(player => String(player.ResultID)).sort().join()
    for (const [key, value] of getter('scoringPrefs/getAllScoringPrefs')) {
      if (value === 'fullStats' && String(key).split(',').sort().join() === ids) return true
    }
    return false
  }

  function distance(hole, feet) {
    const length = Number(hole.length)
    if (!length) return 0
    const inFeet = hole.units !== 'Meters'
    const converted = inFeet === feet ? length : feet ? length * FEET_PER_METER : length / FEET_PER_METER
    return Math.min(Math.round(converted), 0xffff)
  }

  function holeNotes(layouts, divisions, ordinal) {
    const sections = layouts.map((layout, i) => {
      const hole = layout.holes.find(h => h.ordinal === ordinal) || {}
      const positions = [
        text(hole.tee) && `Tee: ${text(hole.tee)}`,
        text(hole.target) && `Target: ${text(hole.target)}`,
      ].filter(Boolean).join('\n')
      const general = text(layout.notes) && `General notes:\n${text(layout.notes)}`
      return {
        divisions: [...divisions[i]].join(', '),
        body: [text(hole.notes), positions, general].filter(Boolean).join('\n\n'),
      }
    })
    if (sections.every(section => section.body === sections[0].body)) return sections[0].body
    return sections.map(({divisions, body}) => `[${divisions}]\n${body || 'No notes'}`).join('\n\n')
  }

  function currentHole(scorecard, holes, startingHole) {
    const screen = scoringScreen()
    if (screen && screen.hole && screen.roundIndex === scorecard.Round) lastHole = screen.hole.ordinal
    const known = holes.findIndex(hole => hole.ordinal === lastHole)
    if (known >= 0) return known
    for (let i = 0; i < holes.length; i++) {
      const position = (startingHole + i) % holes.length
      if (scorecard.Scores.some(score => !score[`H${holes[position].ordinal}`])) return position
    }
    return startingHole
  }

  function readRound(scorecard) {
    const tournament = getter('tournament/getTournament')
    const user = getter('user/getUser')
    if (!tournament || !user) return null
    const primary = layoutById(tournament, user.rounds, scorecard.Round)
    if (!primary) return null

    const setting = getter('settings/getSetting')
    const feet = setting('measurementPref') !== 'Meters'
    const holes = sortedHoles(primary).slice(0, MAX_HOLES)
    const teams = teamsOf(scorecard, tournament).slice(0, MAX_PLAYERS)

    const layouts = []
    const divisions = []
    const playerLayouts = teams.map(team => {
      const player = tournament.players[team[0].ResultID]
      const layout = layoutById(tournament, player && player.rounds, scorecard.Round) || primary
      let index = layouts.findIndex(other => other.id === layout.id)
      if (index < 0 && layouts.length < MAX_LAYOUTS) {
        index = layouts.push(layout) - 1
        divisions.push(new Set())
      }
      if (index < 0) return 0
      for (const {ResultID} of team) {
        const code = tournament.players[ResultID]?.division?.code
        if (code) divisions[index].add(code)
      }
      return index
    })

    const holeOf = (layout, {ordinal}) => layout.holes.find(hole => hole.ordinal === ordinal) || {}
    const startingHole = Math.max(holes.findIndex(hole => hole.title === scorecard.TeeStart), 0)
    const current = currentHole(scorecard, holes, startingHole)

    const scores = teams.flatMap(team => holes.map(({ordinal}, h) => {
      const change = changes.findLast(c => c.type === MSG_SET_SCORE && c.playerId === teamId(team) && c.hole === h)
      return change ? change.score : Math.min(holeScore(scoresOf(scorecard, team), ordinal), 0xff)
    }))

    return {
      id: roundId(scorecard),
      holeCount: holes.length,
      currentHole: current,
      startingHole,
      flags: (feet ? FLAG_DISTANCES_IN_FEET : 0)
        | (setting('showTotalScore') === false ? FLAG_HIDE_OVERALL_SCORE : 0)
        | (setting('teeOrder') === 'list' ? 0 : FLAG_ORDER_BY_TEE_ORDER)
        | (scorecard.Round === PLAYOFF_ROUND ? FLAG_PLAYOFF : 0),
      layoutCount: layouts.length,
      pars: layouts.flatMap(layout => holes.map(hole => holeOf(layout, hole).par || 3)),
      distances: layouts.flatMap(layout => holes.map(hole => distance(holeOf(layout, hole), feet))),
      labels: holes.map(hole => text(hole.title).replace(/\n/g, ' ')).join('\n'),
      holeHasNotes: holes.map(hole => (layouts.some(layout => text(holeOf(layout, hole).notes)) ? 1 : 0)),
      notes: holeNotes(layouts, divisions, holes[current].ordinal),
      playerCount: teams.length,
      playerIds: teams.map(teamId),
      names: teamNames(teams).join('\n'),
      playerLayouts,
      playerFlags: teams.map(team =>
        (usesFullStats(team) || scoresOf(scorecard, team).some(score => score.Confirmed) ? PLAYER_FLAG_LOCKED : 0)),
      scores,
    }
  }

  function scorekeeperName(conflict) {
    if (!conflict.Scorekeeper) return 'TD'
    if (conflict.Volunteer) return 'Volunteer'
    const name = text(conflict.Scorekeeper.FirstName) || text(conflict.Scorekeeper.LastName) || 'Other card'
    return [...name.replace(/\s+/g, ' ')].slice(0, MAX_CONFLICT_NAME_LENGTH).join('')
  }

  // Scores that differ from another scorekeeper's card, one entry per player or team and hole. PDGA Live
  // refreshes its list when it uploads scores and when another card changes. Comparing with the current
  // score clears a conflict as soon as it's corrected here, even offline.
  function readConflicts(scorecard) {
    const tournament = getter('tournament/getTournament')
    const user = getter('user/getUser')
    const layout = layoutById(tournament, user.rounds, scorecard.Round)
    const all = getter('scorecardConflicts/getConflicts')(scorecard.ScorecardID) || []
    if (!all.length) return []
    const teams = teamsOf(scorecard, tournament).slice(0, MAX_PLAYERS)
    const names = teamNames(teams).map(name => [...name].slice(0, MAX_CONFLICT_NAME_LENGTH).join(''))

    return sortedHoles(layout).slice(0, MAX_HOLES).flatMap(({ordinal, title}, hole) => teams.flatMap((team, t) => {
      const own = holeScore(scoresOf(scorecard, team), ordinal)
      // A hole that isn't scored yet is no disagreement.
      if (!own) return []
      const others = new Map()
      for (const conflict of all) {
        if (!team.some(player => player.ResultID === conflict.ResultID)) continue
        for (const {HoleOrdinal, ConflictingScore: score} of conflict.HoleConflicts) {
          if (HoleOrdinal !== ordinal || !score || score === own) continue
          if (!others.has(score)) others.set(score, new Set())
          others.get(score).add(scorekeeperName(conflict))
        }
      }
      if (!others.size) return []
      const cards = [...others].map(([score, keepers]) =>
        `${keepers.size > 1 ? `${keepers.size} others` : [...keepers][0]} ${score}`)
      return [{
        hole,
        playerId: teamId(team),
        // The watch splits this at the colon and the line break.
        text: `Hole ${text(title).replace(/\n/g, ' ')}: ${names[t]}\nYou ${own}, ${cards.join(', ')}`,
      }]
    })).slice(0, MAX_CONFLICTS)
  }

  function messageTime(date) {
    // PDGA Live sends UTC times without a time zone.
    const iso = text(date).replace(' ', 'T')
    const time = new Date(/(Z|[+-]\d\d:?\d\d)$/.test(iso) ? iso : `${iso}Z`)
    if (isNaN(time)) return ''
    return time.toLocaleString(undefined, {weekday: 'short', hour: 'numeric', minute: '2-digit'})
  }

  function readMessages() {
    const tournament = getter('tournament/getTournament')
    const menu = mainMenu()
    // The menu only exists on the scorecard tab. Keep what it had while another tab is open.
    if (menu && tournament) {
      const unread = new Set(menu.unreadMessages.all.map(message => message.id))
      const list = [...menu.messages]
        .sort((l, r) => r.id - l.id)
        .slice(0, MAX_MESSAGES)
        .map(message => ({
          id: message.id,
          flags: (message.type.id === 'A' ? MESSAGE_FLAG_ALERT : 0)
            | (message.type.id === 'E' ? MESSAGE_FLAG_EMERGENCY : 0)
            | (unread.has(message.id) ? MESSAGE_FLAG_UNREAD : 0),
          time: messageTime(message.created_at),
          text: text(message.message),
        }))
      messages = {tournamentId: tournament.id, list}
    } else if (!tournament || tournament.id !== messages.tournamentId) {
      messages = {tournamentId: null, list: []}
    }
    return messages.list
  }

  function sendState(force) {
    try {
      watchComponents()
      const scorecard = activeScorecard()
      const key = scorecard && String(roundId(scorecard))
      if (key !== lastScorecardKey) lastHole = null
      const round = scorecard && readRound(scorecard)
      // Gone from the device means that it was submitted or deleted.
      const state = {
        round,
        conflicts: round ? readConflicts(scorecard) : [],
        messages: readMessages(),
        finished: !scorecard && lastRound !== null,
      }
      lastScorecardKey = key
      const json = JSON.stringify(state)
      if (!force && json === lastStateJson) return
      lastStateJson = json
      plugin.setState(state)
    } catch (e) {
      log('Could not read the scorecard', e && e.stack || e)
    }
  }

  // A promise instead of a timer, because Android slows down timers while the app is in the background.
  let scheduled = false
  function scheduleState() {
    if (scheduled) return
    scheduled = true
    Promise.resolve().then(() => {
      scheduled = false
      sendState(false)
    })
  }

  function watchComponents() {
    const screen = scoringScreen()
    if (screen && !watched.has(screen.$)) {
      watched.add(screen.$)
      screen.$watch(() => screen.hole && screen.hole.ordinal, scheduleState)
    }
    const menu = mainMenu()
    if (menu && !watched.has(menu.$)) {
      watched.add(menu.$)
      menu.$watch(() => [menu.messages.map(m => m.id).join(), menu.unreadMessages.all.length], scheduleState)
    }
  }

  // endregion

  // region Changes from the watch

  async function openScoringScreen(scorecard, ordinal) {
    const ready = () => {
      const screen = scoringScreen()
      return screen && screen.hole && screen.layout && screen.roundIndex === scorecard.Round ? screen : null
    }
    if (ready()) return ready()
    await router.push({
      name: 'scorecard-score',
      query: {
        hole: ordinal,
        round: scorecard.Round,
        resultID: scorecard.Scorekeeper.ResultID,
        idempotencyKey: scorecard.IdempotencyKey,
      },
    })
    for (let i = 0; i < 16 && !ready(); i++) await sleep(250)
    return ready()
  }

  // Returns false if PDGA Live can't take the change yet.
  async function apply(change) {
    const scorecard = activeScorecard()
    if (!scorecard || roundId(scorecard) !== change.roundId) {
      log('Ignoring a change for another scorecard')
      return true
    }
    const tournament = getter('tournament/getTournament')
    const user = getter('user/getUser')
    const layout = layoutById(tournament, user.rounds, scorecard.Round)
    const ordinal = sortedHoles(layout)[change.hole]?.ordinal
    if (ordinal === undefined) return true

    const screen = await openScoringScreen(scorecard, ordinal)
    if (!screen) return false
    const hole = screen.layout.holes.find(h => h.ordinal === ordinal)

    if (change.type === MSG_SET_SCORE) {
      const team = screen.teams.find(t => teamId(t) === change.playerId)
      if (!team || screen.scoreIsConfirmed(team) || screen.scoringPref(team) === 'fullStats') {
        log('This score can only be changed on the phone')
        return true
      }
      const previousHole = screen.hole
      const move = to => {
        if (screen.changedScores.size) screen.saveChangedScores()
        screen.moveToHole(to)
      }
      // The scoring screen only changes the hole it shows. A late score for another hole must not leave
      // the screen there, because the watch follows it.
      const elsewhere = previousHole.ordinal !== ordinal
      if (elsewhere) move(hole)
      screen.updateScore(team, change.score || null)
      if (elsewhere) move(previousHole)
    } else if (change.type === MSG_CHANGE_HOLE) {
      if (screen.hole.ordinal !== ordinal) screen.selectHole(hole)
      // The watch already warns about missing scores, so don't leave PDGA Live's warning open.
      screen.showMissingScoresConfirmation = false
    } else if (change.type === MSG_FINISH_ON_PHONE) {
      if (screen.changedScores.size) await screen.saveChangedScores(true)
      screen.goToCardView()
    }
    return true
  }

  async function applyChanges() {
    if (working) return
    working = true
    while (changes.length) {
      const change = changes[0]
      let done = true
      try {
        done = await apply(change)
      } catch (e) {
        log('Could not apply a change from the watch', e && e.stack || e)
      }
      if (!done) {
        await sleep(RETRY_MS)
        continue
      }
      changes.shift()
      sendState(true)
    }
    working = false
  }

  // endregion

  function start(app) {
    const globals = app.config.globalProperties
    store = globals.$store
    router = globals.$router
    plugin = window.Capacitor.registerPlugin('PebblePatches')
    plugin.addListener('watchMessage', change => {
      changes.push(change)
      applyChanges()
    })
    store.subscribe(scheduleState)
    router.afterEach(scheduleState)
    // Catches screens that were still loading after a route change.
    setInterval(scheduleState, POLL_MS)
    scheduleState()
    log('Bridge started')
  }

  const timer = setInterval(() => {
    const root = document.getElementById('app')
    if (!root || !root.__vue_app__ || !window.Capacitor || !window.Capacitor.registerPlugin) return
    clearInterval(timer)
    start(root.__vue_app__)
  }, 200)
})()
