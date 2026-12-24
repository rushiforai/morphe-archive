// The part of the learning request (request.hbs) the player may replace: what to report. The rest
// says how the input reads and how to answer, and always stays, because contract.ts and agent.ts
// read the answer by it.

/** What to report, in the parts the request places between the ones that stay. */
export const STANDARD = {
  task: `You read part of a role-play story chat and report what it establishes, for a memory that later reminds the story's writer of these facts. Local code checks every observation against the text and decides what is stored, so report only what the lines themselves say.`,
  sparse: 'Most lines establish nothing.',
  restated: `Leave KNOWN facts as they are. Report one again only when these lines change it or establish it again. A line establishes a KNOWN entity, scene, promise, or report again when its own words, read without KNOWN and without any other line, state that whole fact: who, what, and its terms. Report such a line as an observation of that type with "match": {"id":"<KNOWN ID>","relation":"restatement"} and a quote that by itself states the whole fact. It is kept as one more source of that fact, never as a new fact, and its "ref" stands for that fact. A line that only mentions, alludes to, or takes a KNOWN fact for granted, or that repeats part of it, establishes nothing: leave it out. Something that happens again, even between the same people with the same thing, is a new event: report it without "match". So is a line that adds a detail KNOWN lacks, such as where it happened. When you cannot tell whether it is the same fact, report it without "match". When a line changes a KNOWN state, copy that state's title, body, and roles from KNOWN and change only the words the lines change, such as the new holder or value.`,
  unreal: `A wish, a question, a plan, a memory of the past, or a hypothetical changes no state and makes no promise due.`,
};

/** The same as the one text the player starts from. */
export const LEARN_TEXT = `${STANDARD.task} ${STANDARD.sparse}\n\n${STANDARD.restated}\n\n${STANDARD.unreal}`;
