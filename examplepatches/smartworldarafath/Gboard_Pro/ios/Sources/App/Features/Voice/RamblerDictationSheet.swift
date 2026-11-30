import SwiftUI

struct RamblerDictationSheet: View {
    @Environment(\.dismiss) private var dismiss
    @EnvironmentObject private var store: GboardSettingsStore
    @StateObject private var recognizer = RamblerSpeechRecognizer()
    let palette: GboardPalette
    var autoStart: Bool = true
    var onInsert: ((String) -> Void)? = nil

    var body: some View {
        NavigationStack {
            ZStack {
                palette.windowBackground.ignoresSafeArea()
                ScrollView {
                    VStack(spacing: 18) {
                        // Hero Rambler Orb (matches Gboard Pro Android showcase)
                        VStack(spacing: 12) {
                            ZStack {
                                Circle()
                                    .fill(palette.accent.opacity(recognizer.isListening ? (0.18 + recognizer.audioLevel * 0.25) : 0.12))
                                    .frame(width: 96 + CGFloat(recognizer.audioLevel * 28), height: 96 + CGFloat(recognizer.audioLevel * 28))
                                    .animation(.easeOut(duration: 0.12), value: recognizer.audioLevel)

                                Button {
                                    recognizer.toggle()
                                } label: {
                                    ZStack {
                                        Circle()
                                            .fill(palette.accent)
                                            .frame(width: 72, height: 72)
                                            .shadow(color: palette.accent.opacity(0.45), radius: 14, y: 6)
                                        Image(systemName: recognizer.isListening ? "stop.fill" : "mic.fill")
                                            .font(.system(size: 28, weight: .semibold))
                                            .foregroundColor(palette.ctaForeground)
                                    }
                                }
                                .buttonStyle(.plain)
                            }

                            Text("Just speak naturally")
                                .font(.system(size: 22, weight: .bold))
                                .foregroundColor(palette.textPrimary)

                            Text(recognizer.statusMessage)
                                .font(.system(size: 13.5))
                                .foregroundColor(palette.textSecondary)
                                .multilineTextAlignment(.center)
                        }
                        .padding(.top, 8)

                        // Live transcript preview + AI writing polish
                        SettingsCardGroup(palette: palette, title: "GEMINI RAMBLER OUTPUT") {
                            VStack(alignment: .leading, spacing: 12) {
                                TextField("Spoken text appears here (or type to test AI tidy-up)...", text: $recognizer.cleanedTranscript, axis: .vertical)
                                    .lineLimit(3...7)
                                    .font(.system(size: 16))
                                    .foregroundColor(palette.textPrimary)
                                    .padding(12)
                                    .background(RoundedRectangle(cornerRadius: 12).fill(palette.surfaceAlt))

                                ScrollView(.horizontal, showsIndicators: false) {
                                    HStack(spacing: 8) {
                                        ForEach(WritingToolStyle.allCases) { style in
                                            Button {
                                                recognizer.applyStyle(style)
                                            } label: {
                                                Text(style.shortBadge)
                                                    .font(.system(size: 13, weight: .semibold))
                                                    .foregroundColor(palette.accent)
                                                    .padding(.horizontal, 12)
                                                    .padding(.vertical, 7)
                                                    .background(Capsule().fill(palette.surfaceAlt))
                                                    .overlay(Capsule().stroke(palette.surfaceStroke, lineWidth: 1))
                                            }
                                            .buttonStyle(.plain)
                                        }
                                    }
                                }
                            }
                            .padding(14)
                        }

                        // Feature highlights matching Android showcase
                        SettingsCardGroup(palette: palette, title: "RAMBLER CAPABILITIES") {
                            VStack(alignment: .leading, spacing: 12) {
                                featureRow(icon: "sparkles", title: "Tidy up automatically", subtitle: "Removes pauses, 'ums', 'ahs', and stutters")
                                Divider().opacity(0.25)
                                featureRow(icon: "pencil.and.outline", title: "Edit in your own words", subtitle: "Say 'make it sound friendly' or 'add happy emoji'")
                                Divider().opacity(0.25)
                                featureRow(icon: "globe", title: "Mix and match languages", subtitle: "Supports multilingual punctuation & smart tone")
                            }
                            .padding(14)
                        }

                        GboardPillButton(
                            title: onInsert != nil ? "Insert Text ✓" : "Save for Keyboard & Copy ✓",
                            palette: palette
                        ) {
                            recognizer.stop()
                            let finalText = recognizer.cleanedTranscript.trimmingCharacters(in: .whitespacesAndNewlines)
                            if !finalText.isEmpty {
                                if let onInsert {
                                    onInsert(finalText)
                                } else {
                                    store.savePendingRamblerText(finalText)
                                }
                            }
                            dismiss()
                        }
                        .padding(.horizontal, 16)
                    }
                    .padding(.bottom, 24)
                }
            }
            .navigationTitle("Gemini Rambler")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Close") {
                        recognizer.stop()
                        dismiss()
                    }
                }
            }
            .onAppear {
                if autoStart && !recognizer.isListening {
                    recognizer.requestPermissionsAndStart()
                }
            }
            .onDisappear {
                recognizer.stop()
            }
        }
    }

    private func featureRow(icon: String, title: String, subtitle: String) -> some View {
        HStack(spacing: 12) {
            WaterDropOrbIcon(systemName: icon, palette: palette, size: 36)
            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.system(size: 14.5, weight: .semibold))
                    .foregroundColor(palette.textPrimary)
                Text(subtitle)
                    .font(.system(size: 12.5))
                    .foregroundColor(palette.textSecondary)
            }
        }
    }
}
