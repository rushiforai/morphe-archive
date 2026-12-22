CREATE TABLE `checkpoint` (
	`id` integer PRIMARY KEY NOT NULL,
	`parent_id` integer,
	`collection_id` text,
	`through_pos` integer NOT NULL,
	`input_hash` text NOT NULL,
	`created_at` integer,
	`cause` text,
	`rewound_from` integer,
	FOREIGN KEY (`parent_id`) REFERENCES `checkpoint`(`id`) ON UPDATE no action ON DELETE no action,
	FOREIGN KEY (`rewound_from`) REFERENCES `checkpoint`(`id`) ON UPDATE no action ON DELETE no action,
	CONSTRAINT "checkpoint_through_pos" CHECK("checkpoint"."through_pos" >= 0),
	CONSTRAINT "checkpoint_parent_older" CHECK("checkpoint"."parent_id" IS NULL OR "checkpoint"."parent_id" < "checkpoint"."id")
);
--> statement-breakpoint
CREATE INDEX `checkpoint_parent` ON `checkpoint` (`parent_id`);--> statement-breakpoint
CREATE UNIQUE INDEX `checkpoint_release` ON `checkpoint` (`collection_id`,`id`);--> statement-breakpoint
CREATE TABLE `collection` (
	`id` text PRIMARY KEY NOT NULL,
	`title` text NOT NULL,
	`head` integer NOT NULL,
	FOREIGN KEY (`id`,`head`) REFERENCES `checkpoint`(`collection_id`,`id`) ON UPDATE no action ON DELETE no action
);
--> statement-breakpoint
CREATE TABLE `cue` (
	`rev` integer NOT NULL,
	`kind` text NOT NULL,
	`term` text NOT NULL,
	PRIMARY KEY(`rev`, `kind`, `term`),
	FOREIGN KEY (`rev`) REFERENCES `revision`(`id`) ON UPDATE no action ON DELETE no action,
	CONSTRAINT "cue_kind" CHECK("cue"."kind" IN ('alias','phrase','question','action','condition'))
);
--> statement-breakpoint
CREATE TABLE `delivery` (
	`chat_id` text NOT NULL,
	`message_id` text NOT NULL,
	`addition` text NOT NULL,
	`state` text NOT NULL,
	`reminders` text DEFAULT '[]' NOT NULL,
	PRIMARY KEY(`chat_id`, `message_id`),
	CONSTRAINT "delivery_state" CHECK("delivery"."state" IN ('sent','cleaned'))
);
--> statement-breakpoint
CREATE TABLE `encoder_choice` (
	`chat_id` text PRIMARY KEY NOT NULL,
	`pack` text NOT NULL
);
--> statement-breakpoint
CREATE TABLE `evidence` (
	`rev` integer NOT NULL,
	`span_id` integer NOT NULL,
	PRIMARY KEY(`rev`, `span_id`),
	FOREIGN KEY (`rev`) REFERENCES `revision`(`id`) ON UPDATE no action ON DELETE no action,
	FOREIGN KEY (`span_id`) REFERENCES `span`(`id`) ON UPDATE no action ON DELETE no action
);
--> statement-breakpoint
CREATE TABLE `extraction_work` (
	`chat_id` text PRIMARY KEY NOT NULL,
	`target` integer NOT NULL,
	`ticket` text,
	`batch_key` text,
	FOREIGN KEY (`chat_id`) REFERENCES `room`(`chat_id`) ON UPDATE no action ON DELETE cascade
);
--> statement-breakpoint
CREATE TABLE `inline_consent` (
	`chat_id` text PRIMARY KEY NOT NULL
);
--> statement-breakpoint
CREATE TABLE `learn_consent` (
	`chat_id` text PRIMARY KEY NOT NULL,
	`auto` integer DEFAULT true NOT NULL,
	`hold_back` integer DEFAULT 0 NOT NULL,
	`turns` integer DEFAULT 4 NOT NULL
);
--> statement-breakpoint
CREATE TABLE `node` (
	`id` text PRIMARY KEY NOT NULL,
	`kind` text NOT NULL,
	`predicate` text NOT NULL,
	CONSTRAINT "node_kind" CHECK("node"."kind" IN ('entity','scene','rule','state','promise','report','knowledge'))
);
--> statement-breakpoint
CREATE TABLE `opt_in` (
	`chat_id` text PRIMARY KEY NOT NULL
);
--> statement-breakpoint
CREATE TABLE `pin` (
	`checkpoint_id` integer NOT NULL,
	`collection_id` text NOT NULL,
	`release` integer,
	PRIMARY KEY(`checkpoint_id`, `collection_id`),
	FOREIGN KEY (`checkpoint_id`) REFERENCES `checkpoint`(`id`) ON UPDATE no action ON DELETE no action,
	FOREIGN KEY (`collection_id`,`release`) REFERENCES `checkpoint`(`collection_id`,`id`) ON UPDATE no action ON DELETE no action
);
--> statement-breakpoint
CREATE TABLE `recall_check` (
	`chat_id` text PRIMARY KEY NOT NULL
);
--> statement-breakpoint
CREATE TABLE `reply_check` (
	`chat_id` text PRIMARY KEY NOT NULL
);
--> statement-breakpoint
CREATE TABLE `reroll_opt_out` (
	`chat_id` text PRIMARY KEY NOT NULL
);
--> statement-breakpoint
CREATE TABLE `revision` (
	`id` integer PRIMARY KEY NOT NULL,
	`checkpoint_id` integer NOT NULL,
	`seq` integer NOT NULL,
	`pos` integer NOT NULL,
	`node_id` text NOT NULL,
	`op` text NOT NULL,
	`origin` text NOT NULL,
	`audience` text NOT NULL,
	`title` text,
	`body` text,
	`value` text,
	FOREIGN KEY (`checkpoint_id`) REFERENCES `checkpoint`(`id`) ON UPDATE no action ON DELETE no action,
	FOREIGN KEY (`node_id`) REFERENCES `node`(`id`) ON UPDATE no action ON DELETE no action,
	CONSTRAINT "revision_seq" CHECK("revision"."seq" >= 0),
	CONSTRAINT "revision_pos" CHECK("revision"."pos" >= 0),
	CONSTRAINT "revision_op" CHECK("revision"."op" IN ('put','remove')),
	CONSTRAINT "revision_origin" CHECK("revision"."origin" IN ('authored','player','scene','inferred')),
	CONSTRAINT "revision_audience" CHECK("revision"."audience" IN ('public','restricted')),
	CONSTRAINT "revision_content" CHECK(("revision"."op" = 'put' AND "revision"."title" IS NOT NULL AND "revision"."body" IS NOT NULL) OR ("revision"."op" = 'remove' AND "revision"."title" IS NULL AND "revision"."body" IS NULL AND "revision"."value" IS NULL))
);
--> statement-breakpoint
CREATE UNIQUE INDEX `revision_order` ON `revision` (`checkpoint_id`,`seq`);--> statement-breakpoint
CREATE UNIQUE INDEX `revision_of_node` ON `revision` (`node_id`,`id`);--> statement-breakpoint
CREATE TABLE `role` (
	`rev` integer NOT NULL,
	`name` text NOT NULL,
	`target` text NOT NULL,
	`exact_rev` integer,
	PRIMARY KEY(`rev`, `name`, `target`),
	FOREIGN KEY (`rev`) REFERENCES `revision`(`id`) ON UPDATE no action ON DELETE no action,
	FOREIGN KEY (`target`) REFERENCES `node`(`id`) ON UPDATE no action ON DELETE no action,
	FOREIGN KEY (`target`,`exact_rev`) REFERENCES `revision`(`node_id`,`id`) ON UPDATE no action ON DELETE no action
);
--> statement-breakpoint
CREATE INDEX `incoming` ON `role` (`target`,`name`,`rev`);--> statement-breakpoint
CREATE TABLE `room` (
	`chat_id` text PRIMARY KEY NOT NULL,
	`head` integer NOT NULL,
	`history_rev` text NOT NULL,
	FOREIGN KEY (`head`) REFERENCES `checkpoint`(`id`) ON UPDATE no action ON DELETE no action
);
--> statement-breakpoint
CREATE TABLE `setting` (
	`name` text PRIMARY KEY NOT NULL,
	`value` text NOT NULL
);
--> statement-breakpoint
CREATE TABLE `shared_vector` (
	`space` text NOT NULL,
	`digest` text NOT NULL,
	`data` text NOT NULL,
	PRIMARY KEY(`space`, `digest`)
);
--> statement-breakpoint
CREATE TABLE `span` (
	`id` integer PRIMARY KEY NOT NULL,
	`checkpoint_id` integer NOT NULL,
	`pos` integer NOT NULL,
	`message_hash` text NOT NULL,
	`lo` integer NOT NULL,
	`hi` integer NOT NULL,
	`quote` text NOT NULL,
	FOREIGN KEY (`checkpoint_id`) REFERENCES `checkpoint`(`id`) ON UPDATE no action ON DELETE no action,
	CONSTRAINT "span_pos" CHECK("span"."pos" >= 0),
	CONSTRAINT "span_lo" CHECK("span"."lo" >= 0),
	CONSTRAINT "span_hi" CHECK("span"."hi" > "span"."lo")
);
--> statement-breakpoint
CREATE UNIQUE INDEX `span_place` ON `span` (`checkpoint_id`,`pos`,`lo`,`hi`);--> statement-breakpoint
CREATE TABLE `vector_ref` (
	`space` text NOT NULL,
	`rev` integer NOT NULL,
	`digest` text NOT NULL,
	PRIMARY KEY(`space`, `rev`),
	FOREIGN KEY (`rev`) REFERENCES `revision`(`id`) ON UPDATE no action ON DELETE cascade,
	FOREIGN KEY (`space`,`digest`) REFERENCES `shared_vector`(`space`,`digest`) ON UPDATE no action ON DELETE cascade
);
--> statement-breakpoint
CREATE INDEX `vector_ref_vector` ON `vector_ref` (`space`,`digest`);