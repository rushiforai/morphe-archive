// Keeps Crack from posting a comment several times.
//
// In Crack:
//   - The API client (modules 1709 and 1844) gives up on a request after 5 seconds and sends it again,
//     once after a timeout and up to three times after other connection errors, also a POST that the
//     server may have carried out. It counts the retries in the request's metadata. Crack leaves votes
//     in a feed's poll and entries in its raffle out of this (module 1845), but not comments.
//   - The comment inputs (CommentInput, module 4927, on most screens) keep the text and the 등록 button
//     until the server answers, so every further press posts the comment again.
//   - Every comment screen, of feeds, stories, characters, and visual novels, posts through the
//     `register` of what useCommentAdapter (module 3650) returns.
import { hookFunction } from '../../lib/modules.ts';

const COMMENTS_PATH = /^\/[^/]+\/[^/]+\/comments$/;
/** As long as Crack waits for a payment, its longest wait for a request that must not be repeated. */
const TIMEOUT_MS = 30_000;

interface RequestConfig {
  timeout?: number;
  metadata?: Record<string, unknown>;
}

interface Client {
  post(path: string, body?: unknown, config?: RequestConfig): Promise<unknown>;
}

interface CommentAdapter {
  register(comment: object): Promise<unknown>;
}

interface CommentTarget {
  targetId: string;
  targetType: string;
}

export function installSingleComment(api: PalacePluginApi) {
  const { onCleanup } = api;
  const { after, instead } = palace.patcher;
  /** The comments the server has yet to answer. */
  const sending = new Set<string>();

  onCleanup(
    palace.modules.getModules(
      palace.modules.withProps<{ ApiInstance: { Crack: Client } }>('ApiInstance'),
      ({ ApiInstance: { Crack } }) => {
        onCleanup(
          instead(Crack, 'post', ([path, body, config], original) =>
            COMMENTS_PATH.test(path)
              ? original(path, body, {
                  ...config,
                  timeout: TIMEOUT_MS,
                  metadata: { ...config?.metadata, __wrtn_network_retry_count__: Infinity },
                })
              : original(path, body, config),
          ),
        );
      },
      { max: 1 },
    ),
  );

  hookFunction<{ useCommentAdapter(target: CommentTarget): CommentAdapter }>(
    api,
    'useCommentAdapter',
    (exports) =>
      after(exports, 'useCommentAdapter', (adapter, [{ targetId, targetType }]) => ({
        ...adapter,
        register(comment) {
          const key = JSON.stringify([targetType, targetId, comment]);
          if (sending.has(key)) {
            // Never settles, so the input does not report the one comment as posted twice.
            return new Promise(() => {});
          }
          sending.add(key);
          return adapter.register(comment).finally(() => sending.delete(key));
        },
      })),
  );
}
