import SwiftUI

struct VoiceTypingSettingsView: View {
    @EnvironmentObject private var store: GboardSettingsStore
    let palette: GboardPalette
    @State private var showRambler = false

    var body: some View {
        ZStack {
            palette.windowBackground.ignoresSafeArea()
            ScrollView {
                VStack(spacing: 16) {
                    SettingsCardGroup(palette: palette, title: "GEMINI RAMBLER VOICE TYPING") {
                        VStack(alignment: .leading, spacing: 10) {
                            Text("Conversational Voice Dictation")
                                .font(.system(size: 16, weight: .bold))
                                .foregroundColor(palette.textPrimary)
                            Text("Speak naturally — Gemini Rambler automatically strips 'ums' and pauses, applies smart punctuation, and lets you switch tones (Friendly, Professional, Proofread, Shorten).")
                                .font(.system(size: 13.5))
                                .foregroundColor(palette.textSecondary)

                            GboardPillButton(title: "Test Gemini Rambler Mic", palette: palette) {
                                showRambler = true
                            }
                            .padding(.top, 4)
                        }
                        .padding(16)
                    }

                    SettingsCardGroup(palette: palette, title: "IOS KEYBOARD SANDBOX") {
                        VStack(alignment: .leading, spacing: 8) {
                            Text("How Mic Dictation Works in System Keyboard")
                                .font(.system(size: 15, weight: .semibold))
                                .foregroundColor(palette.textPrimary)
                            Text("Apple's iOS sandbox blocks direct microphone capture inside third-party keyboard extensions. Tap the glowing Mic Orb on the Gboard Pro keyboard to use AI Writing Tools inline or launch Gemini Rambler Mic and paste back in 1 tap.")
                                .font(.system(size: 13))
                                .foregroundColor(palette.textSecondary)
                        }
                        .padding(16)
                    }
                }
                .frame(maxWidth: 680)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 14)
            }
        }
        .navigationTitle("Voice typing")
        .sheet(isPresented: $showRambler) {
            RamblerDictationSheet(palette: palette, autoStart: true)
                .environmentObject(store)
        }
    }
}
