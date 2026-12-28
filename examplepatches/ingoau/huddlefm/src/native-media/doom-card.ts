import { createCanvas, type SKRSContext2D } from "@napi-rs/canvas";
import { doomButtons, type DoomButtonId } from "../doom.ts";
import { doomHeight, doomWidth } from "./doom-engine.ts";
import type { DoomFrames } from "./doom-frames.ts";
import { fonts } from "./fonts.ts";
import { cardSize } from "./video-format.ts";

// Doom's 320x200 is made for a 4:3 screen, so it is stretched to one. It is
// first blown up by whole pixels, which stay sharp when that is scaled down.
const pictureHeight = Math.round((cardSize * 3) / 4);
const pictureTop = Math.floor((cardSize - pictureHeight) / 2);
const blownUp = { width: doomWidth * 2, height: doomHeight * 3 };

/** The presses shown in the bar below the game, the newest last. */
const shownPresses = 3;
const pressAlpha = [1, 0.7, 0.45];
const barMiddle = (pictureTop + pictureHeight + cardSize) / 2;
const pressWidth = cardSize / shownPresses;

type Press = { name: string; button: DoomButtonId };

/** Cuts a name to fit, by whole characters. */
function fitted(context: SKRSContext2D, name: string, width: number) {
  if (context.measureText(name).width <= width) return name;
  const characters = [...name];
  while (
    characters.length &&
    context.measureText(`${characters.join("").trimEnd()}…`).width > width
  )
    characters.pop();
  return `${characters.join("").trimEnd()}…`;
}

/** The camera tile while Doom is on: the game, and who pressed what. */
export class DoomCard {
  private canvas = createCanvas(cardSize, cardSize);
  private game = createCanvas(doomWidth, doomHeight);
  private sharp = createCanvas(blownUp.width, blownUp.height);
  private picture = this.game
    .getContext("2d")
    .createImageData(doomWidth, doomHeight);
  private pixels = new Uint32Array(this.picture.data.buffer);
  private presses: Press[] = [];
  private pressesChanged = true;
  private shown = 0;
  private frame: Buffer | undefined;

  constructor(private frames: DoomFrames) {
    const context = this.canvas.getContext("2d");
    context.fillStyle = "#000";
    context.fillRect(0, 0, cardSize, cardSize);
    this.sharp.getContext("2d").imageSmoothingEnabled = false;
  }

  press(name: string, button: DoomButtonId) {
    this.presses = [...this.presses, { name, button }].slice(-shownPresses);
    this.pressesChanged = true;
  }

  /** The tile as raw RGBA: the same buffer again while nothing changes. */
  rgba() {
    const moved = this.frames.latest !== this.shown;
    if (this.frame && !moved && !this.pressesChanged) return this.frame;
    if (moved) this.drawGame();
    if (this.pressesChanged) this.drawPresses();
    this.frame = this.canvas.data();
    return this.frame;
  }

  private drawGame() {
    this.shown = this.frames.read(this.pixels);
    this.game.getContext("2d").putImageData(this.picture, 0, 0);
    this.sharp
      .getContext("2d")
      .drawImage(this.game, 0, 0, blownUp.width, blownUp.height);
    this.canvas
      .getContext("2d")
      .drawImage(this.sharp, 0, pictureTop, cardSize, pictureHeight);
  }

  private drawPresses() {
    this.pressesChanged = false;
    const context = this.canvas.getContext("2d");
    const top = pictureTop + pictureHeight;
    context.save();
    // Accents stacked on a name can be any height.
    context.beginPath();
    context.rect(0, top, cardSize, cardSize - top);
    context.clip();
    context.fillStyle = "#000";
    context.fillRect(0, top, cardSize, cardSize - top);
    this.drawPressText(context);
    context.restore();
  }

  private drawPressText(context: SKRSContext2D) {
    context.fillStyle = "#fff";
    context.textBaseline = "middle";
    context.font = `600 20px ${fonts()}`;
    if (!this.presses.length) {
      context.textAlign = "center";
      context.globalAlpha = pressAlpha[1]!;
      context.fillText(
        "Play with the buttons in Slack",
        cardSize / 2,
        barMiddle,
      );
      return;
    }
    context.textAlign = "left";
    const parts = this.presses.map(({ name, button }) => {
      const icon = ` ${doomButtons[button].icon}`;
      const iconWidth = context.measureText(icon).width;
      const text = fitted(context, name, pressWidth - iconWidth - 24) + icon;
      return { text, width: context.measureText(text).width };
    });
    const gap = 24;
    const width =
      parts.reduce((sum, part) => sum + part.width, 0) +
      gap * (parts.length - 1);
    let x = (cardSize - width) / 2;
    parts.forEach((part, index) => {
      context.globalAlpha = pressAlpha[parts.length - 1 - index]!;
      context.fillText(part.text, x, barMiddle);
      x += part.width + gap;
    });
  }
}
