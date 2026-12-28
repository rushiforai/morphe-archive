// Morphe: the row of highlight colours above the editor toolbar.
import * as React from 'react';
import { useMemo } from 'react';
import { Pressable, ScrollView, StyleSheet, useWindowDimensions, View } from 'react-native';
import CommandService from '@joplin/lib/services/CommandService';
import highlightColors from '@joplin/lib/morpheHighlightColors';
import { EditorCommandType } from '@joplin/editor/types';
import { themeStyle } from '../global-style';
import IconButton from '../IconButton';
import useButtonSize from './utils/useButtonSize';

export const highlightCommandName = `editor.${EditorCommandType.ToggleHighlight}`;

interface Props {
	themeId: number;
	onDone: ()=> void;
}

const useStyles = (themeId: number) => {
	const { buttonSize, iconSize } = useButtonSize();
	const { width } = useWindowDimensions();
	// Fit every colour and the remove button on narrow screens, down to a usable touch size.
	const buttonWidth = Math.max(36, Math.min(buttonSize, width / (highlightColors.length + 1)));
	return useMemo(() => {
		const theme = themeStyle(themeId);
		return StyleSheet.create({
			row: {
				flexGrow: 0,
				backgroundColor: theme.backgroundColor3,
				borderBottomWidth: StyleSheet.hairlineWidth,
				borderBottomColor: theme.dividerColor,
			},
			content: { flexGrow: 1, justifyContent: 'space-around' },
			button: { width: buttonWidth, height: buttonSize, justifyContent: 'center', alignItems: 'center' },
			swatch: {
				width: iconSize * 1.2,
				height: iconSize * 1.2,
				borderRadius: iconSize * 0.6,
				borderWidth: 1,
				borderColor: theme.colorFaded,
			},
			icon: { color: theme.color, fontSize: iconSize },
		});
	}, [themeId, buttonSize, buttonWidth, iconSize]);
};

const MorpheHighlightPalette: React.FC<Props> = ({ themeId, onDone }) => {
	const styles = useStyles(themeId);
	const apply = (color: string) => {
		onDone();
		void CommandService.instance().execute(highlightCommandName, color);
	};
	return <ScrollView
		horizontal={true}
		style={styles.row}
		contentContainerStyle={styles.content}
		keyboardShouldPersistTaps='always'
	>
		{highlightColors.map(({ name, text, background }) => <Pressable
			key={text}
			style={styles.button}
			onPress={() => apply(text)}
			accessibilityRole='button'
			accessibilityLabel={`${name} highlight`}
		>
			<View style={[styles.swatch, { backgroundColor: background }]}/>
		</Pressable>)}
		<IconButton
			iconName='material format-color-marker-cancel'
			description='Remove highlight'
			onPress={() => apply('')}
			iconStyle={styles.icon}
			containerStyle={styles.button}
			preventKeyboardDismiss={true}
			themeId={themeId}
		/>
	</ScrollView>;
};

export default MorpheHighlightPalette;
