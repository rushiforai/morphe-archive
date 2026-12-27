// Records which workspace is each bot's home and how its picture is drawn, beside the kept uploads,
// so the native notification builder can show the bot's picture on a push from that workspace.
// Pushes carry the workspace, never the bot. A face is recorded as the layers MobileBotAvatar draws
// (tile color, rim, mascot, outfit cell), so every mascot, color and outfit combination matches the
// app without a picture per combination. The file system is loaded on first use, like bot-avatar-files.ts.
import type { ImageSourcePropType } from 'react-native'
import type { Bot } from '../../../src/shared/bot-types'

type ExpoFileSystem = typeof import('expo-file-system')

declare const require: (id: string) => unknown

const FOLDER = 'morphe-bot-avatars'
const FILE = 'homes.json'
// Homes from every paired host share one file; this caps what stale hosts can leave behind.
const MAX_HOMES = 200

/** What the native side draws; `res` values are the bundled pictures' Android resource names. */
type Face =
  | { kind: 'upload'; text: string }
  | { kind: 'text'; text: string }
  | {
      kind: 'mascot'
      color: string
      rim?: string
      mascot?: string
      outfit?: { sheet: string; left: number; top: number; cols: number; rows: number }
    }

type Listed = Pick<Bot, 'name' | 'avatar' | 'avatarColor' | 'avatarOutfit'> & {
  id: string
  folderWorkspaceId?: string | null
}

let fileSystem: ExpoFileSystem | null | undefined
let state: { homes: Record<string, string>; faces: Record<string, Face> } | null = null
let written = ''

function files(): ExpoFileSystem | null {
  if (fileSystem !== undefined) {
    return fileSystem
  }
  try {
    // eslint-disable-next-line @typescript-eslint/no-require-imports
    fileSystem = require('expo-file-system') as ExpoFileSystem
  } catch {
    fileSystem = null
  }
  return fileSystem
}

function load(file: InstanceType<ExpoFileSystem['File']>): NonNullable<typeof state> {
  try {
    if (file.exists) {
      const parsed = JSON.parse(file.textSync()) as { v?: number; homes?: unknown; faces?: unknown }
      // Version 1 kept homes only; its faces are rebuilt from this listing.
      if (parsed.v === 2 && parsed.homes && parsed.faces) {
        written = JSON.stringify(parsed)
        return {
          homes: { ...(parsed.homes as Record<string, string>) },
          faces: { ...(parsed.faces as Record<string, Face>) }
        }
      }
    }
  } catch {
    // A broken file is rebuilt from the next listing.
  }
  return { homes: {}, faces: {} }
}

type Drawing = {
  Image: typeof import('react-native').Image
  rowFacts: typeof import('./host-bot-row-facts')
  mascots: typeof import('./mobile-bot-mascot-assets')
  outfits: typeof import('./mobile-bot-outfit-assets')
  colors: typeof import('../../../src/shared/bots/avatars/bot-avatar-color')
}

let drawing: Drawing | null = null

// Loaded on first use: the listing path is imported by tests that cannot load React Native.
function drawingModules(): Drawing {
  if (!drawing) {
    /* eslint-disable @typescript-eslint/no-require-imports */
    drawing = {
      Image: (require('react-native') as typeof import('react-native')).Image,
      rowFacts: require('./host-bot-row-facts') as Drawing['rowFacts'],
      mascots: require('./mobile-bot-mascot-assets') as Drawing['mascots'],
      outfits: require('./mobile-bot-outfit-assets') as Drawing['outfits'],
      colors: require('../../../src/shared/bots/avatars/bot-avatar-color') as Drawing['colors']
    }
    /* eslint-enable @typescript-eslint/no-require-imports */
  }
  return drawing
}

function resource(Image: Drawing['Image'], source: ImageSourcePropType): string | undefined {
  try {
    return Image.resolveAssetSource(source)?.uri || undefined
  } catch {
    return undefined
  }
}

function faceOf(bot: Listed): Face {
  const { Image, rowFacts, mascots, outfits, colors } = drawingModules()
  const { mobileBotMascotAsset, mobileBotMascotRimAsset } = mascots
  const { mobileBotOutfitAsset, mobileBotOutfitReplacesPicture, OUTFIT_SHEET_COLUMNS, OUTFIT_SHEET_ROWS } = outfits
  const { DEFAULT_BOT_AVATAR_COLOR, isDarkBotAvatarColor } = colors
  const avatar = rowFacts.mobileBotAvatarSource(bot)
  if (avatar.kind === 'upload') {
    return { kind: 'upload', text: avatar.text }
  }
  if (avatar.kind !== 'mascot') {
    return { kind: 'text', text: avatar.kind === 'text' ? avatar.text : '' }
  }
  // The same layers, in the same order, as MobileBotAvatar.
  const color = avatar.color ?? DEFAULT_BOT_AVATAR_COLOR
  const face: Face = { kind: 'mascot', color }
  if (isDarkBotAvatarColor(color)) {
    face.rim = resource(Image, mobileBotMascotRimAsset(avatar.id))
  }
  if (!avatar.outfit || !mobileBotOutfitReplacesPicture(avatar.outfit)) {
    face.mascot = resource(Image, mobileBotMascotAsset(avatar.id))
  }
  if (avatar.outfit) {
    const { sheet, left, top } = mobileBotOutfitAsset(avatar.outfit, avatar.id)
    const name = resource(Image, sheet)
    if (name) {
      face.outfit = { sheet: name, left, top, cols: OUTFIT_SHEET_COLUMNS, rows: OUTFIT_SHEET_ROWS }
    }
  }
  return face
}

function safe(value: string): string {
  return value.replace(/[^A-Za-z0-9._-]/g, '_').slice(0, 120)
}

/** A bot that no longer shows an upload drops the kept file, so no stale picture outlives the change. */
function dropKeptUploads(fs: ExpoFileSystem, directory: InstanceType<ExpoFileSystem['Directory']>, botId: string): void {
  const prefix = `${safe(botId)}-`
  for (const entry of directory.list()) {
    if (entry instanceof fs.File && entry.name.startsWith(prefix) && entry.name.endsWith('.png')) {
      entry.delete()
    }
  }
}

/** Notes each listed bot's home (under both keys a push may name it by) and its current face. */
export function noteBotHomes(bots: readonly Listed[]): void {
  const fs = files()
  if (!fs) {
    return
  }
  try {
    const directory = new fs.Directory(fs.Paths.cache, FOLDER)
    directory.create({ idempotent: true, intermediates: true })
    const file = new fs.File(directory, FILE)
    state ??= load(file)
    const { homes, faces } = state
    for (const bot of bots) {
      if (!bot.id) {
        continue
      }
      try {
        const face = faceOf(bot)
        faces[bot.id] = face
        if (face.kind !== 'upload') {
          dropKeptUploads(fs, directory, bot.id)
        }
      } catch {
        // A face that cannot be resolved keeps the last one recorded; the home still counts.
      }
      if (!bot.folderWorkspaceId) {
        continue
      }
      // Re-inserted so the newest listing is last and survives the cap.
      for (const key of [`folder:${bot.folderWorkspaceId}`, bot.folderWorkspaceId]) {
        delete homes[key]
        homes[key] = bot.id
      }
    }
    const keys = Object.keys(homes)
    for (const key of keys.slice(0, Math.max(0, keys.length - MAX_HOMES))) {
      delete homes[key]
    }
    const named = new Set(Object.values(homes))
    for (const id of Object.keys(faces)) {
      if (!named.has(id)) {
        delete faces[id]
      }
    }
    const text = JSON.stringify({ v: 2, homes, faces })
    if (text !== written) {
      written = text
      // A failed write is retried by the next listing that changes something.
      void file.write(text).catch(() => {
        written = ''
      })
    }
  } catch {
    // Best effort: a push without a known home keeps the app icon.
  }
}
