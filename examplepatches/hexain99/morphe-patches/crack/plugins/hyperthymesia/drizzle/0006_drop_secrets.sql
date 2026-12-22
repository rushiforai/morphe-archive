DELETE FROM `role` WHERE `rev` IN (SELECT r.`id` FROM `revision` r JOIN `node` n ON n.`id` = r.`node_id` WHERE n.`kind` = 'knowledge');
--> statement-breakpoint
DELETE FROM `evidence` WHERE `rev` IN (SELECT r.`id` FROM `revision` r JOIN `node` n ON n.`id` = r.`node_id` WHERE n.`kind` = 'knowledge');
--> statement-breakpoint
DELETE FROM `cue` WHERE `rev` IN (SELECT r.`id` FROM `revision` r JOIN `node` n ON n.`id` = r.`node_id` WHERE n.`kind` = 'knowledge');
--> statement-breakpoint
DELETE FROM `vector_ref` WHERE `rev` IN (SELECT r.`id` FROM `revision` r JOIN `node` n ON n.`id` = r.`node_id` WHERE n.`kind` = 'knowledge');
--> statement-breakpoint
DELETE FROM `revision` WHERE `node_id` IN (SELECT `id` FROM `node` WHERE `kind` = 'knowledge');
--> statement-breakpoint
DELETE FROM `node` WHERE `kind` = 'knowledge';
--> statement-breakpoint
UPDATE `revision` SET `audience` = 'public' WHERE `audience` = 'restricted';
