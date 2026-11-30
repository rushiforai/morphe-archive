import Foundation
import AVFoundation
import Speech

@MainActor
final class RamblerSpeechRecognizer: ObservableObject {
    @Published var isListening = false
    @Published var rawTranscript = ""
    @Published var cleanedTranscript = ""
    @Published var statusMessage = "Tap the mic and just speak naturally..."
    @Published var audioLevel: Double = 0.0
    @Published var authorizationGranted = false

    private let audioEngine = AVAudioEngine()
    private var recognitionRequest: SFSpeechAudioBufferRecognitionRequest?
    private var recognitionTask: SFSpeechRecognitionTask?
    private let speechRecognizer = SFSpeechRecognizer(locale: Locale(identifier: "en-US"))

    func requestPermissionsAndStart() {
        SFSpeechRecognizer.requestAuthorization { [weak self] authStatus in
            Task { @MainActor [weak self] in
                guard let self else { return }
                switch authStatus {
                case .authorized:
                    AVAudioSession.sharedInstance().requestRecordPermission { granted in
                        Task { @MainActor [weak self] in
                            guard let self else { return }
                            self.authorizationGranted = granted
                            if granted {
                                self.startSession()
                            } else {
                                self.statusMessage = "Microphone permission is required. Enable it in Settings > Gboard Pro."
                            }
                        }
                    }
                case .denied, .restricted:
                    self.statusMessage = "Speech Recognition permission denied. Enable it in iOS Settings > Privacy & Security."
                case .notDetermined:
                    self.statusMessage = "Waiting for Speech Recognition permission..."
                @unknown default:
                    self.statusMessage = "Speech Recognition unavailable on this device."
                }
            }
        }
    }

    func toggle() {
        if isListening {
            stop()
        } else {
            requestPermissionsAndStart()
        }
    }

    func startSession() {
        stop()

        guard let recognizer = speechRecognizer, recognizer.isAvailable else {
            statusMessage = "Speech recognizer is temporarily unavailable."
            return
        }

        do {
            let session = AVAudioSession.sharedInstance()
            try session.setCategory(.record, mode: .measurement, options: .duckOthers)
            try session.setActive(true, options: .notifyOthersOnDeactivation)

            let request = SFSpeechAudioBufferRecognitionRequest()
            request.shouldReportPartialResults = true
            self.recognitionRequest = request

            let inputNode = audioEngine.inputNode
            let recordingFormat = inputNode.outputFormat(forBus: 0)
            inputNode.removeTap(onBus: 0)
            inputNode.installTap(onBus: 0, bufferSize: 1024, format: recordingFormat) { [weak self] buffer, _ in
                request.append(buffer)
                guard let channelData = buffer.floatChannelData?[0] else { return }
                let count = Int(buffer.frameLength)
                guard count > 0 else { return }
                var sum: Float = 0
                for i in 0..<count {
                    sum += abs(channelData[i])
                }
                let avg = Double(sum / Float(count))
                Task { @MainActor [weak self] in
                    self?.audioLevel = min(1.0, avg * 14.0)
                }
            }

            audioEngine.prepare()
            try audioEngine.start()
            isListening = true
            statusMessage = "Listening (Gemini Rambler)..."

            recognitionTask = recognizer.recognitionTask(with: request) { [weak self] result, error in
                Task { @MainActor [weak self] in
                    guard let self else { return }
                    if let result {
                        let spoken = result.bestTranscription.formattedString
                        self.rawTranscript = spoken
                        self.cleanedTranscript = GeminiRamblerEngine.processVoiceTranscript(spoken)
                    }
                    if error != nil || (result?.isFinal ?? false) {
                        self.stop()
                    }
                }
            }
        } catch {
            statusMessage = "Could not start audio engine: \(error.localizedDescription)"
            stop()
        }
    }

    func applyStyle(_ style: WritingToolStyle) {
        let source = cleanedTranscript.isEmpty ? rawTranscript : cleanedTranscript
        guard !source.isEmpty else { return }
        cleanedTranscript = GeminiRamblerEngine.transform(source, style: style)
    }

    func stop() {
        if audioEngine.isRunning {
            audioEngine.stop()
            audioEngine.inputNode.removeTap(onBus: 0)
        }
        recognitionRequest?.endAudio()
        recognitionRequest = nil
        recognitionTask?.cancel()
        recognitionTask = nil
        isListening = false
        audioLevel = 0
        if !cleanedTranscript.isEmpty {
            statusMessage = "Tap ✓ to save and paste directly from Gboard Pro."
        }
    }
}
