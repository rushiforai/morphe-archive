// Sells Crackers through the checkout of Crack's web shop, at its prices, in place of Google Play.
//
// In Crack:
//   - The shop screen, the purchase sheet of chats, and Eternity buy a product with what
//     useRequestPurchase (module 6865) returns, and a limited pack with what useLimitedPackPurchase
//     (module 6893) returns.
//   - The Christmas santa pack's screen (module 6864) first posts to /limited-packs/<id>/checkout, which
//     reserves a pack for a store purchase and answers with what to buy, or refuses with an errorCode
//     that the screen shows. It then waits for the store to list that product, and buys it with
//     useRequestPurchase and a `source` of its own. It shows the draw once the IAP controller tells of
//     a verified purchase from that source, and is ready again once it tells of a cancelled one.
//     The web shop reserves nothing: its order refuses with the same errorCodes.
//   - GET /cash/products and GET /limited-packs/<id> answer with the prices and promotions of the
//     platform the request names. A product has the prices of both, of which the app draws `price.app`.
//   - The web shop posts to /v1/payments/web/one-time/toss-pay and opens the Toss Pay page it answers
//     with. That page goes back through Crack's server, which completes the payment and then
//     redirects to `redirectUrl` with a `result`: success, fail, or cancel. The web's own result page
//     reports a failure when no page opened it, so it never gets to load here.
//   - WebviewScreen (module 9629) draws the route's `url` in a CoreWebView (module 6532) under a
//     header, and goes back when the page reaches one of `exitOnUrls`.
//   - The IAP controller tells its listeners of a verified purchase through notifyFlow. They show
//     that the purchase is complete and read the balance again.
import type { StoreApi } from 'zustand';
import { showToast } from '../../lib/crack.ts';
import { crackExport, defines } from '../../lib/modules.ts';
import {
  createContext,
  h,
  native,
  useContext,
  useEffect,
  useMemo,
  useRef,
} from '../../lib/react.ts';
import type { Component } from '../../lib/react.ts';
import { defineScreen } from '../../lib/screen.tsx';
import type { ScreenProps } from '../../lib/screen.tsx';
import { errorMessage, isFunction, isRecord } from '../../lib/util.ts';
import { refreshShop } from './daily-attendance.ts';

const PRODUCTS_PATH = '/cash/products';
const LIMITED_PACK_PATH = /^\/limited-packs\/[^/]+$/;
const LIMITED_PACK_CHECKOUT_PATH = /^(\/limited-packs\/[^/]+)\/checkout$/;
const RESULT_URL = 'https://crack.wrtn.ai/payment/tosspay/result';

interface Products {
  products?: Array<{ price: { web: number; app: number } }>;
  promotions?: Array<{ productId: string; promotionId: string }>;
}

interface RequestConfig {
  params?: object;
  /** Runs after Crack set its own headers, which replace any given here. */
  transformRequest?: (
    data: unknown,
    headers: { set(name: string, value: string): void },
  ) => unknown;
}

/** What a limited pack sells now, from its details and from the reservation of one. */
interface LimitedPackOffer {
  productId: string;
  price: number;
  discountRate: number;
}

interface CrackCash {
  /** Each path answers with its own fields of these. */
  get(
    path: string,
    config?: RequestConfig,
  ): Promise<Products & LimitedPackOffer & { isPurchasable?: boolean }>;
  post(path: string, body: object): Promise<Partial<LimitedPackOffer> & { checkoutPage?: string }>;
}

type Outcome = 'started' | 'aborted';
type RequestPurchase = (productId: string, options?: { source?: string }) => Promise<Outcome>;
type PurchaseLimitedPack = (pack: { productId: string }) => Promise<Outcome>;

interface IapController {
  notifyFlow(
    event: 'onVerifySuccess',
    purchase: {
      context: { source: string };
      isRestored: boolean;
      purchase: { productId: string };
    },
  ): void;
  notifyFlow(event: 'onPurchaseCancelled', productId: string): void;
}

type IapStore = StoreApi<{
  isProcessing: boolean;
  setProcessing(processing: boolean): void;
  setIapSheetVisible(visible: boolean): void;
}>;

interface CheckoutParams {
  /** WebviewScreen reads these three from the route. */
  title: string;
  url: string;
  exitOnUrls: Array<string>;
  WebviewScreen: Component<object>;
  /** Called once the screen is gone, with the payment's result, or null when the user left before it. */
  onClose(result: string | null): void;
}

interface WebViewProps {
  originWhitelist?: Array<string>;
  onShouldStartLoadWithRequest?(request: { url: string }): boolean;
  onNavigationStateChange?(state: { url: string }): void;
}

/** Opens a link of the checkout page to another app, such as Toss, or that app's page in the store. */
async function openApp(link: string) {
  const { Linking } = native();
  const intent = /^intent:\/\/(.*)#Intent;(.*)$/.exec(link);
  const field = (name: string) => new RegExp(`(?:^|;)${name}=([^;]+)`).exec(intent?.[2] ?? '')?.[1];
  const appPackage = field('package');
  try {
    // Android's own reading of intent: links is not within React Native's reach.
    await Linking.openURL(intent ? `${field('scheme')}://${intent[1]}` : link);
  } catch (error) {
    if (!appPackage) {
      throw error;
    }
    await Linking.openURL(`market://details?id=${appPackage}`);
  }
}

export function installCrackerShop({ onCleanup, logger }: PalacePluginApi) {
  const { getModules, withProps } = palace.modules;
  const { after, instead } = palace.patcher;
  let cash: CrackCash | undefined;
  /** Hooks of Crack's, whose modules the hooks patched below load. */
  let useIapController: (() => IapController) | undefined;
  let useAgeDialog: (() => () => void) | undefined;
  /** The promotion that sells a product, by product ID, from the last list of products. */
  let promotionIds: ReadonlyMap<string, string> = new Map();
  /** The order placed when the santa pack's screen asked to reserve a pack, until it buys that pack. */
  let reserved: { productId: string; checkoutPage: string | null } | undefined;
  /** Tells the open checkout screen where its page went. Null in Crack's other web views. */
  const Checkout = createContext<((url: string) => void) | null>(null);

  const checkout = defineScreen(
    'qol/checkout',
    ({ route: { params } }: ScreenProps<CheckoutParams>) => {
      const result = useRef<string | null>(null);
      useEffect(() => () => params.onClose(result.current), []);
      const onVisit = (url: string) => {
        if (url.startsWith(RESULT_URL)) {
          result.current = /[?&]result=(\w+)/.exec(url)?.[1] ?? null;
        }
      };
      return h(Checkout.Provider, { value: onVisit }, h(params.WebviewScreen, null));
    },
  );
  onCleanup(checkout.register());

  onCleanup(
    palace.react.wrapComponent<Component<WebViewProps>>('CoreWebView', (Original) => {
      return function CheckoutWebView(props: WebViewProps) {
        const onVisit = useContext(Checkout);
        if (!onVisit) {
          return h(Original, props);
        }
        return h(Original, {
          ...props,
          // Otherwise the web view drops links to apps that Crack's manifest does not name.
          originWhitelist: ['*'],
          onShouldStartLoadWithRequest(request) {
            if (!/^(https?|about):/.test(request.url)) {
              openApp(request.url).catch((error: unknown) => {
                logger.warn(`Cannot open the payment app: ${errorMessage(error)}`);
                showToast('결제 앱을 열지 못했어요', 'error');
              });
              return false;
            }
            onVisit(request.url);
            return props.onShouldStartLoadWithRequest?.(request) ?? true;
          },
          onNavigationStateChange(state) {
            onVisit(state.url);
            props.onNavigationStateChange?.(state);
          },
        });
      };
    }),
  );

  /** Orders a product on the web. Returns its checkout page, or null when the user must verify their age. */
  async function order(api: CrackCash, productId: string): Promise<string | null> {
    const { isPurchasable } = await api.get('/v1/payments/purchasable', { params: { productId } });
    if (!isPurchasable) {
      return null;
    }
    const { checkoutPage } = await api.post('/v1/payments/web/one-time/toss-pay', {
      productId,
      redirectUrl: RESULT_URL,
      productPromotionId: promotionIds.get(productId),
    });
    if (!checkoutPage) {
      throw new Error('The order has no checkout page');
    }
    return checkoutPage;
  }

  async function buy(
    productId: string,
    source: string,
    controller: IapController | undefined,
    askToVerifyAge: (() => void) | undefined,
  ): Promise<Outcome> {
    const iap = palace.crack.store<IapStore>('useIapStore').getState();
    if (iap.isProcessing) {
      return 'aborted';
    }
    iap.setProcessing(true);
    try {
      const WebviewScreen = crackExport<Component<object>>('WebviewScreen');
      if (!cash || !WebviewScreen || !controller || !askToVerifyAge) {
        throw new Error("Crack's API, web view, or purchase hooks were not found");
      }
      const checkoutPage =
        reserved?.productId === productId ? reserved.checkoutPage : await order(cash, productId);
      reserved = undefined;
      if (checkoutPage === null) {
        askToVerifyAge();
        return 'aborted';
      }
      // The sheet would cover the checkout.
      iap.setIapSheetVisible(false);
      checkout.open({
        title: '결제',
        url: checkoutPage,
        exitOnUrls: [RESULT_URL],
        WebviewScreen,
        onClose(result) {
          if (result === 'success') {
            controller.notifyFlow('onVerifySuccess', {
              context: { source },
              isRestored: false,
              purchase: { productId },
            });
            return;
          }
          if (result === 'fail') {
            showToast('결제에 실패했어요', 'error');
          }
          controller.notifyFlow('onPurchaseCancelled', productId);
          void refreshShop();
        },
      });
      return 'started';
    } catch (error) {
      logger.warn(`Cannot open the checkout: ${errorMessage(error)}`);
      const reason = isRecord(error) ? error.userMessage : undefined;
      showToast(typeof reason === 'string' ? reason : '결제창을 열지 못했어요', 'error');
      return 'aborted';
    } finally {
      iap.setProcessing(false);
    }
  }

  /** A hook: buys a product by its ID on the web. */
  function useWebPurchase(): (productId: string, source?: string) => Promise<Outcome> {
    useIapController ??= crackExport('useIapController');
    useAgeDialog ??= crackExport('useAdultVerificationRequiredDialog');
    const controller = useIapController?.();
    const askToVerifyAge = useAgeDialog?.();
    return useMemo(
      () =>
        (productId, source = 'user') =>
          buy(productId, source, controller, askToVerifyAge),
      [controller, askToVerifyAge],
    );
  }

  onCleanup(
    getModules(
      defines<{ useRequestPurchase(): RequestPurchase }>({ useRequestPurchase: isFunction }),
      (exports) => {
        onCleanup(
          after(exports, 'useRequestPurchase', () => {
            const buyOnWeb = useWebPurchase();
            return useMemo<RequestPurchase>(
              () => (productId, options) => buyOnWeb(productId, options?.source),
              [buyOnWeb],
            );
          }),
        );
      },
      { max: 1 },
    ),
  );
  onCleanup(
    getModules(
      defines<{ useLimitedPackPurchase(): PurchaseLimitedPack }>({
        useLimitedPackPurchase: isFunction,
      }),
      (exports) => {
        onCleanup(
          after(exports, 'useLimitedPackPurchase', () => {
            const buyOnWeb = useWebPurchase();
            return ({ productId }) => buyOnWeb(productId);
          }),
        );
      },
      { max: 1 },
    ),
  );

  onCleanup(
    getModules(
      withProps<{ ApiInstance: { CrackCash: CrackCash } }>('ApiInstance'),
      ({ ApiInstance: { CrackCash } }) => {
        cash = CrackCash;
        onCleanup(
          instead(CrackCash, 'get', async ([path, config], original) => {
            const isPack = LIMITED_PACK_PATH.test(path);
            if (!isPack && path !== PRODUCTS_PATH) {
              return original(path, config);
            }
            const list = await original(path, {
              ...config,
              transformRequest(data, headers) {
                headers.set('Platform', 'web');
                return data;
              },
            });
            if (isPack) {
              return list;
            }
            promotionIds = new Map(
              list.promotions?.map(({ productId, promotionId }) => [productId, promotionId]),
            );
            return {
              ...list,
              products: list.products?.map((product) => ({
                ...product,
                price: { ...product.price, app: product.price.web },
              })),
            };
          }),
        );
        onCleanup(
          instead(CrackCash, 'post', async (args, original) => {
            const packPath = LIMITED_PACK_CHECKOUT_PATH.exec(args[0])?.[1];
            if (!packPath) {
              return original(...args);
            }
            const { productId, price, discountRate } = await CrackCash.get(packPath);
            reserved = { productId, checkoutPage: await order(CrackCash, productId) };
            return { productId, price, discountRate };
          }),
        );
      },
      { max: 1 },
    ),
  );
  onCleanup(
    getModules(
      defines<{ waitForStoreProduct(): Promise<boolean> }>({
        waitForStoreProduct: isFunction,
      }),
      (exports) => {
        onCleanup(instead(exports, 'waitForStoreProduct', async () => true));
      },
      { max: 1 },
    ),
  );
}
