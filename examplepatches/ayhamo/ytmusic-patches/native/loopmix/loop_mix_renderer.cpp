// The Automix loop mix's renderer. See loop_mix_renderer.h.
//
// GPL-3.0-or-later; see LICENSE.
#include "loopmix/loop_mix_renderer.h"

#include <algorithm>
#include <cmath>

namespace automix::loopmix {

namespace {

/** The incoming deck's last fade, to its own player: identical audio crossed this fast is heard as one. */
constexpr double kFadeSeconds = 0.025;

}  // namespace

int64_t Deck::sampleAt(int64_t unwrapped) const {
  int64_t index = unwrapped;
  const int64_t length = loopEnd - loopStart;
  if (length > 0 && unwrapped >= loopEnd) {
    if (unwrapped < int64_t(releaseAt)) {
      index = loopStart + (unwrapped - loopStart) % length;
    } else {
      // Let go: the song carries on from the loop's end.
      index = loopEnd + (unwrapped - int64_t(releaseAt));
    }
  }
  return (index >= 0 && index < int64_t(left.size())) ? index : -1;
}

double Deck::releasedPositionOf(double seconds, double sampleRate) const {
  return releaseAt + ((seconds - regionStart) * sampleRate - double(loopEnd));
}

double Deck::knotHeard(double t) const {
  if (knotTimes.empty()) return 0;
  if (t <= knotTimes.front()) {
    return knotPositions.front() + (t - knotTimes.front()) * knotRate(knotTimes.front());
  }
  if (t >= knotTimes.back()) return knotPositions.back();
  size_t i = std::upper_bound(knotTimes.begin(), knotTimes.end(), t) - knotTimes.begin();
  const double f = (t - knotTimes[i - 1]) / (knotTimes[i] - knotTimes[i - 1]);
  return knotPositions[i - 1] + (knotPositions[i] - knotPositions[i - 1]) * f;
}

double Deck::knotRate(double t) const {
  if (knotTimes.size() < 2) return 1;
  size_t i = std::upper_bound(knotTimes.begin(), knotTimes.end(), t) - knotTimes.begin();
  i = std::clamp<size_t>(i, 1, knotTimes.size() - 1);
  return (knotPositions[i] - knotPositions[i - 1]) / (knotTimes[i] - knotTimes[i - 1]);
}

Renderer::Renderer(int sampleRate) : sampleRate_(sampleRate) {}

void Renderer::prepare() {
  for (Deck& deck : decks_) {
    // The cheaper preset with its computation spread evenly: the mix is
    // written well ahead of the speaker, so latency costs nothing, and an even
    // load keeps the playback thread's blocks short.
    // An empty deck never plays, so it gets no stretcher. One with knots does:
    // firstFrame() asks for its latency.
    if (!(deck.left.empty() && deck.knotTimes.empty())) {
      deck.stretch.presetCheaper(2, float(sampleRate_), true);
    }
    deck.started = false;
    deck.finished = deck.left.empty() || deck.knotTimes.size() < 2;
  }
}

int64_t Renderer::firstFrame() const {
  double first = 0;
  for (const Deck& deck : decks_) {
    if (deck.knotTimes.empty()) continue;
    const double latency = deck.stretch.outputLatency() / double(sampleRate_);
    first = std::min(first, deck.knotTimes.front() / sampleRate_ - deck.preroll - latency);
  }
  return int64_t(std::floor(first * sampleRate_));
}

void Renderer::render(int64_t frame, float* interleaved, int frames) {
  if (int(mixLeft_.size()) < frames) {
    mixLeft_.resize(frames);
    mixRight_.resize(frames);
  }
  std::fill(mixLeft_.begin(), mixLeft_.begin() + frames, 0.f);
  std::fill(mixRight_.begin(), mixRight_.begin() + frames, 0.f);
  for (Deck& deck : decks_) renderDeck(deck, frame, frames);
  for (int i = 0; i < frames; ++i) {
    interleaved[2 * i] = mixLeft_[i];
    interleaved[2 * i + 1] = mixRight_[i];
  }
}

void Renderer::renderDeck(Deck& deck, int64_t frame, int frames) {
  if (deck.finished) return;
  const double sr = sampleRate_;
  const double blockStart = frame / sr;
  const double blockEnd = (frame + frames) / sr;
  if (blockStart >= deck.stopAt) {
    deck.finished = true;
    return;
  }
  const double inLatency = deck.stretch.inputLatency();
  const double outLatency = deck.stretch.outputLatency();
  const double startTime = deck.knotTimes.front() / sr - deck.preroll - outLatency / sr;
  const double frameStart = double(frame);
  const double frameEnd = double(frame + frames);
  if (!deck.started) {
    if (blockEnd <= startTime) return;
    // Seeded at this block's start, its read pointer the stretch's own latency
    // ahead of what will be heard: the first outLatency samples are pre-roll,
    // over by the time the deck's gain opens.
    const double rate = deck.knotRate(frameStart);
    deck.heardPos = deck.knotHeard(frameStart);
    deck.readPos = deck.heardPos + inLatency + rate * outLatency;
    const int seekLength = deck.stretch.seekLength();
    if (int(inLeft_.size()) < seekLength) {
      inLeft_.resize(seekLength);
      inRight_.resize(seekLength);
    }
    const int64_t first = int64_t(std::llround(deck.readPos)) - seekLength;
    for (int i = 0; i < seekLength; ++i) {
      const int64_t index = deck.sampleAt(first + i);
      inLeft_[i] = index >= 0 ? deck.left[index] : 0.f;
      inRight_[i] = index >= 0 ? deck.right[index] : 0.f;
    }
    float* seekInput[2] = {inLeft_.data(), inRight_.data()};
    deck.stretch.reset();
    deck.stretch.seek(seekInput, seekLength, rate);
    deck.readPos = double(first + seekLength);
    deck.started = true;
  }

  // Where the block must end, heard: on the knots, or (past the last one, the
  // incoming song running on) at rate 1.
  double heardEnd;
  double rateEnd;
  const double lastKnot = deck.knotTimes.back();
  if (frameEnd <= lastKnot) {
    heardEnd = deck.knotHeard(frameEnd);
    rateEnd = deck.knotRate(frameEnd - 1);
  } else if (deck.runOn) {
    const double from = std::max(frameStart, lastKnot);
    const double base = frameStart < lastKnot ? deck.knotPositions.back() : deck.heardPos;
    heardEnd = base + (frameEnd - from);
    rateEnd = 1;
  } else {
    heardEnd = deck.knotPositions.back();
    rateEnd = deck.knotRate(lastKnot - 1);
  }
  const double readEnd = heardEnd + inLatency + rateEnd * outLatency;
  int inputSamples = int(std::floor(readEnd - deck.readPos));
  inputSamples = std::clamp(inputSamples, 0, frames * 8);
  if (int(inLeft_.size()) < inputSamples) {
    inLeft_.resize(inputSamples);
    inRight_.resize(inputSamples);
  }
  const int64_t readFrom = int64_t(deck.readPos);
  for (int i = 0; i < inputSamples; ++i) {
    const int64_t index = deck.sampleAt(readFrom + i);
    inLeft_[i] = index >= 0 ? deck.left[index] : 0.f;
    inRight_[i] = index >= 0 ? deck.right[index] : 0.f;
  }
  deck.readPos += inputSamples;

  if (int(outLeft_.size()) < frames) {
    outLeft_.resize(frames);
    outRight_.resize(frames);
  }
  float* input[2] = {inLeft_.data(), inRight_.data()};
  float* output[2] = {outLeft_.data(), outRight_.data()};
  deck.stretch.process(input, inputSamples, output, frames);

  const double heardStart = deck.heardPos;
  deck.heardPos = heardEnd;

  const double fadeAt = deck.fadeOutAt.load(std::memory_order_relaxed);
  const double fadeSamples = kFadeSeconds * sr;
  for (int n = 0; n < frames; ++n) {
    float g = deck.level;
    if (fadeAt >= 0) {
      const double heard = heardStart + (heardEnd - heardStart) * (double(n) / frames);
      const double fade = std::clamp((fadeAt + fadeSamples - heard) / fadeSamples, 0.0, 1.0);
      g *= float(fade);
    }
    mixLeft_[n] += outLeft_[n] * g;
    mixRight_[n] += outRight_[n] * g;
  }
  if (fadeAt >= 0 && heardStart > fadeAt + fadeSamples) deck.finished = true;
}

}  // namespace automix::loopmix
