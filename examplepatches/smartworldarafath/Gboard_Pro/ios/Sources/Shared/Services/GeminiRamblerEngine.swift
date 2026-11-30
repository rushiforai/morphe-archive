import Foundation

public enum WritingToolStyle: String, CaseIterable, Identifiable {
    case tidyUp = "tidy_up"
    case proofread = "proofread"
    case friendly = "friendly"
    case professional = "professional"
    case concise = "concise"

    public var id: String { rawValue }

    public var title: String {
        switch self {
        case .tidyUp: return "Tidy Up"
        case .proofread: return "Proofread"
        case .friendly: return "Friendly"
        case .professional: return "Professional"
        case .concise: return "Shorten"
        }
    }

    public var shortBadge: String {
        switch self {
        case .tidyUp: return "✨ Tidy"
        case .proofread: return "✓ Fix"
        case .friendly: return "😊 Warm"
        case .professional: return "💼 Pro"
        case .concise: return "✂️ Short"
        }
    }
}

/// Conversational voice clean-up ("Gemini Rambler") & on-device AI Writing Tools engine.
public enum GeminiRamblerEngine {
    private static let fillerPatterns: [String] = [
        #"\b(?:um+|uh+|ah+|er+|erm+|hmm+)\b[,\.]*"#,
        #"\byou know\b[,\.]*"#,
        #"\bi mean\b[,\.]*"#,
        #"\bsort of\b"#,
        #"\bkind of\b"#
    ]

    private static let quickFixes: [(String, String)] = [
        (#"\bi\b"#, "I"),
        (#"\bim\b"#, "I'm"),
        (#"\bi'm\b"#, "I'm"),
        (#"\bive\b"#, "I've"),
        (#"\bid\b"#, "I'd"),
        (#"\bdont\b"#, "don't"),
        (#"\bcant\b"#, "can't"),
        (#"\bwont\b"#, "won't"),
        (#"\bdidnt\b"#, "didn't"),
        (#"\byoure\b"#, "you're"),
        (#"\bthats\b"#, "that's"),
        (#"\btheres\b"#, "there's")
    ]

    /// Processes spoken transcripts like Gemini Rambler: removes speech fillers, repairs punctuation,
    /// and executes trailing spoken editing instructions ("make it sound friendly", "add some happy emoji").
    public static func processVoiceTranscript(_ raw: String) -> String {
        var text = raw.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !text.isEmpty else { return "" }

        var applyFriendly = false
        var applyProfessional = false
        var applyEmoji = false
        var applyConcise = false

        let lower = text.lowercased()
        let commandPhrases: [(String, () -> Void)] = [
            ("make it sound friendly", { applyFriendly = true }),
            ("make it friendly", { applyFriendly = true }),
            ("make it sound professional", { applyProfessional = true }),
            ("make it professional", { applyProfessional = true }),
            ("add some happy emoji", { applyEmoji = true }),
            ("add happy emoji", { applyEmoji = true }),
            ("add a happy emoji", { applyEmoji = true }),
            ("make it shorter", { applyConcise = true }),
            ("make it short", { applyConcise = true })
        ]
        for (phrase, action) in commandPhrases {
            if let range = lower.range(of: phrase) {
                action()
                let nsRange = NSRange(range, in: lower)
                if let swiftRange = Range(nsRange, in: text) {
                    text.removeSubrange(swiftRange)
                }
            }
        }

        text = transform(text, style: .tidyUp)
        if applyConcise {
            text = transform(text, style: .concise)
        }
        if applyProfessional {
            text = transform(text, style: .professional)
        } else if applyFriendly {
            text = transform(text, style: .friendly)
        }
        if applyEmoji && !text.contains("😊") {
            text += " 😊"
        }
        return text
    }

    public static func transform(_ input: String, style: WritingToolStyle) -> String {
        var text = input.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !text.isEmpty else { return "" }

        switch style {
        case .tidyUp:
            for pattern in fillerPatterns {
                text = regexReplace(text, pattern: pattern, replacement: "")
            }
            text = collapseDuplicateWords(text)
            text = normalizeSpacingAndCapitalization(text)
            return ensureTerminalPunctuation(text)

        case .proofread:
            text = collapseDuplicateWords(text)
            for (pattern, replacement) in quickFixes {
                text = regexReplace(text, pattern: pattern, replacement: replacement, caseInsensitive: true)
            }
            text = normalizeSpacingAndCapitalization(text)
            return ensureTerminalPunctuation(text)

        case .friendly:
            var base = transform(text, style: .proofread)
            if base.hasSuffix(".") {
                base.removeLast()
                base += "!"
            }
            if !base.contains("😊") && !base.contains("✨") {
                base += " 😊"
            }
            return base

        case .professional:
            var base = transform(text, style: .proofread)
            let formalPairs: [(String, String)] = [
                (#"\bhey\b"#, "Hello"),
                (#"\bhi\b"#, "Hello"),
                (#"\bthanks\b"#, "Thank you"),
                (#"\bgonna\b"#, "going to"),
                (#"\bwanna\b"#, "want to"),
                (#"\bgotta\b"#, "have to"),
                (#"\bbro\b"#, "there")
            ]
            for (pattern, rep) in formalPairs {
                base = regexReplace(base, pattern: pattern, replacement: rep, caseInsensitive: true)
            }
            base = base.replacingOccurrences(of: "😊", with: "").replacingOccurrences(of: "!", with: ".")
            return ensureTerminalPunctuation(normalizeSpacingAndCapitalization(base))

        case .concise:
            var base = transform(text, style: .tidyUp)
            let fluff = [
                #"\bi just wanted to say that\b"#,
                #"\bi just wanted to\b"#,
                #"\bbasically\b[,\s]*"#,
                #"\bactually\b[,\s]*"#,
                #"\breally\b\s+"#,
                #"\bin order to\b"#
            ]
            for pattern in fluff {
                let rep = pattern.contains("order") ? "to" : ""
                base = regexReplace(base, pattern: pattern, replacement: rep, caseInsensitive: true)
            }
            return ensureTerminalPunctuation(normalizeSpacingAndCapitalization(base))
        }
    }

    private static func regexReplace(_ text: String, pattern: String, replacement: String, caseInsensitive: Bool = true) -> String {
        let options: NSRegularExpression.Options = caseInsensitive ? [.caseInsensitive] : []
        guard let regex = try? NSRegularExpression(pattern: pattern, options: options) else { return text }
        let range = NSRange(text.startIndex..., in: text)
        return regex.stringByReplacingMatches(in: text, options: [], range: range, withTemplate: replacement)
    }

    private static func collapseDuplicateWords(_ text: String) -> String {
        regexReplace(text, pattern: #"\b([A-Za-z]+)\s+\1\b"#, replacement: "$1", caseInsensitive: true)
    }

    private static func normalizeSpacingAndCapitalization(_ text: String) -> String {
        var cleaned = regexReplace(text, pattern: #"\s+"#, replacement: " ")
        cleaned = cleaned.replacingOccurrences(of: " ,", with: ",")
        cleaned = cleaned.replacingOccurrences(of: " .", with: ".")
        cleaned = cleaned.replacingOccurrences(of: " !", with: "!")
        cleaned = cleaned.replacingOccurrences(of: " ?", with: "?")
        cleaned = cleaned.trimmingCharacters(in: CharacterSet(charactersIn: " ,"))
        guard let first = cleaned.first else { return "" }
        return first.uppercased() + cleaned.dropFirst()
    }

    private static func ensureTerminalPunctuation(_ text: String) -> String {
        let trimmed = text.trimmingCharacters(in: .whitespacesAndNewlines)
        guard let last = trimmed.last else { return "" }
        if [".", "!", "?", "😊", "✨"].contains(last) {
            return trimmed
        }
        return trimmed + "."
    }
}
