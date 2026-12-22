CREATE TABLE `chat_override` (
	`chat_id` text NOT NULL,
	`name` text NOT NULL,
	`on` integer NOT NULL,
	PRIMARY KEY(`chat_id`, `name`)
);
--> statement-breakpoint
ALTER TABLE `opt_in` ADD `on` integer DEFAULT true NOT NULL;--> statement-breakpoint
INSERT INTO `setting` (`name`, `value`) VALUES ('opt_in.default', '0');
--> statement-breakpoint
WITH `chats` AS (SELECT `chat_id` FROM `room` UNION SELECT `chat_id` FROM `opt_in`)
INSERT INTO `setting` (`name`, `value`)
SELECT 'inline', CASE WHEN 2 * sum(`chat_id` IN (SELECT `chat_id` FROM `inline_consent`)) > count(*) THEN '1' ELSE '0' END FROM `chats`
UNION ALL SELECT 'recall_check', CASE WHEN 2 * sum(`chat_id` IN (SELECT `chat_id` FROM `recall_check`)) > count(*) THEN '1' ELSE '0' END FROM `chats`
UNION ALL SELECT 'reply_recall', CASE WHEN 2 * sum(`chat_id` IN (SELECT `chat_id` FROM `reply_recall`)) > count(*) THEN '1' ELSE '0' END FROM `chats`
UNION ALL SELECT 'reply_check', CASE WHEN 2 * sum(`chat_id` IN (SELECT `chat_id` FROM `reply_check`)) > count(*) THEN '1' ELSE '0' END FROM `chats`
UNION ALL SELECT 'learn', CASE WHEN 2 * sum(`chat_id` IN (SELECT `chat_id` FROM `learn_consent`)) > count(*) THEN '1' ELSE '0' END FROM `chats`
UNION ALL SELECT 'rerolls', CASE WHEN 2 * sum(`chat_id` IN (SELECT `chat_id` FROM `reroll_opt_out`)) > count(*) THEN '0' ELSE '1' END FROM `inline_consent`
UNION ALL SELECT 'learn.auto', coalesce((SELECT `auto` FROM `learn_consent` GROUP BY `auto` ORDER BY count(*) DESC, `auto` DESC LIMIT 1), 1)
UNION ALL SELECT 'learn.turns', coalesce((SELECT `turns` FROM `learn_consent` GROUP BY `turns` ORDER BY count(*) DESC, `turns` = 4 DESC, `turns` LIMIT 1), 4)
UNION ALL SELECT 'learn.hold_back', coalesce((SELECT `hold_back` FROM `learn_consent` GROUP BY `hold_back` ORDER BY count(*) DESC, `hold_back` LIMIT 1), 0)
UNION ALL SELECT 'encoder', coalesce((SELECT `pack` FROM `encoder_choice` GROUP BY `pack` ORDER BY count(*) DESC, `pack` LIMIT 1), '');
--> statement-breakpoint
WITH `chats` AS (SELECT `chat_id` FROM `room` UNION SELECT `chat_id` FROM `opt_in` UNION SELECT `chat_id` FROM `inline_consent`)
INSERT INTO `chat_override` (`chat_id`, `name`, `on`)
SELECT `chat_id`, 'inline', `on` FROM (SELECT `chat_id`, `chat_id` IN (SELECT `chat_id` FROM `inline_consent`) AS `on` FROM `chats`)
WHERE `on` != (SELECT `value` = '1' FROM `setting` WHERE `name` = 'inline');
--> statement-breakpoint
WITH `chats` AS (SELECT `chat_id` FROM `room` UNION SELECT `chat_id` FROM `opt_in` UNION SELECT `chat_id` FROM `learn_consent`)
INSERT INTO `chat_override` (`chat_id`, `name`, `on`)
SELECT `chat_id`, 'learn', `on` FROM (SELECT `chat_id`, `chat_id` IN (SELECT `chat_id` FROM `learn_consent`) AS `on` FROM `chats`)
WHERE `on` != (SELECT `value` = '1' FROM `setting` WHERE `name` = 'learn');
