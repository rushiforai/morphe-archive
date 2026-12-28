// Morphe: whether the font patch's settings screen is installed.
import { Linking, Platform } from 'react-native';

export const morpheFontSettings = { available: false };

if (Platform.OS === 'android') {
	Linking.canOpenURL('joplin-font://settings').then(
		available => { morpheFontSettings.available = available; },
		() => { /* Keep the entry hidden. */ },
	);
}
