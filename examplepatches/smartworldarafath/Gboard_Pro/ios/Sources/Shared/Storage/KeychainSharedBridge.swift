import Foundation
import Security

public struct SharedSettingsPayload: Codable, Equatable {
    public var updatedAt: TimeInterval
    public var uiStyleModeRaw: String
    public var selectedThemeRaw: String
    public var amoledBlackEnabled: Bool
    public var enabledLanguageCodes: [String]
    public var activeLanguageCode: String
    public var numberRowEnabled: Bool
    public var keyPressPopupEnabled: Bool
    public var hapticFeedbackEnabled: Bool
    public var hapticStrength: Double
    public var keySoundEnabled: Bool
    public var oneHandedMode: Bool
    public var keyboardHeightScale: Double
    public var showSuggestionStrip: Bool
    public var autoCorrectionEnabled: Bool
    public var autoCapitalizationEnabled: Bool
    public var doubleSpacePeriodEnabled: Bool
    public var glideTypingEnabled: Bool
    public var showGestureTrail: Bool
    public var clipboardHistoryEnabled: Bool
    public var clipboardItems: [String]
    public var pendingRamblerText: String
    public var pendingRamblerTimestamp: TimeInterval
}

/// Cross-process state bridge backed by the app & keyboard extension's shared Keychain access group (`<TeamID>.*`).
/// Works reliably both with paid App Group provisioning profiles and Free Apple ID sideloads (where App Groups are stripped).
public enum KeychainSharedBridge {
    private static let service = "com.smartworldarafath.gboardpro.shared_state.v1"
    private static let account = "preferences"

    public static func save(_ payload: SharedSettingsPayload) {
        guard let data = try? JSONEncoder().encode(payload) else { return }

        let baseQuery: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service,
            kSecAttrAccount as String: account
        ]

        let updateAttrs: [String: Any] = [
            kSecValueData as String: data
        ]

        let status = SecItemUpdate(baseQuery as CFDictionary, updateAttrs as CFDictionary)
        if status == errSecItemNotFound {
            var addQuery = baseQuery
            addQuery[kSecValueData as String] = data
            addQuery[kSecAttrAccessible as String] = kSecAttrAccessibleAfterFirstUnlock
            _ = SecItemAdd(addQuery as CFDictionary, nil)
        }
    }

    public static func load() -> SharedSettingsPayload? {
        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service,
            kSecAttrAccount as String: account,
            kSecReturnData as String: true,
            kSecMatchLimit as String: kSecMatchLimitOne
        ]
        var result: AnyObject?
        let status = SecItemCopyMatching(query as CFDictionary, &result)
        guard status == errSecSuccess, let data = result as? Data else {
            return nil
        }
        return try? JSONDecoder().decode(SharedSettingsPayload.self, from: data)
    }

    public static func postSettingsChangedNotification() {
        let name = CFNotificationName(AppGroupConfig.darwinNotifyName as CFString)
        CFNotificationCenterPostNotification(CFNotificationCenterGetDarwinNotifyCenter(), name, nil, nil, true)
    }
}
