INSERT INTO `chat_override` (`chat_id`, `name`, `on`)
SELECT `chat_id`, 'inline', 0 FROM (SELECT `chat_id` FROM `room` UNION SELECT `chat_id` FROM `opt_in`)
WHERE coalesce((SELECT `value` FROM `setting` WHERE `name` = 'inline'), '0') != '1'
ON CONFLICT DO NOTHING;
--> statement-breakpoint
UPDATE `setting` SET `value` = '0' WHERE `name` = 'learn.auto'
AND EXISTS (SELECT 1 FROM `setting` WHERE `name` = 'learn.credential' AND `value` != '')
AND coalesce((SELECT `value` FROM `setting` WHERE `name` = 'learn'), '0') != '1'
AND NOT EXISTS (SELECT 1 FROM `chat_override` WHERE `name` = 'learn' AND `on` = 1);
--> statement-breakpoint
DELETE FROM `chat_override` WHERE `name` != 'inline' OR `on` = 1;
--> statement-breakpoint
DELETE FROM `setting` WHERE `name` IN ('inline', 'learn', 'in_reply', 'recall_check', 'recall_order', 'reply_recall', 'learn.hold_back');
