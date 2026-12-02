package app.windowshopper.extension.amazon;

public final class Cart {
    private Cart() {}

    public static boolean enabled() { return false; }

    static String script() {
        return """
            (() => {
              if (location.protocol !== 'https:' || location.username || location.password ||
                  !['amazon.in', 'www.amazon.in', 'm.amazon.in'].includes(location.hostname) ||
                  location.pathname !== '/gp/cart/view.html' || document.getElementById('window-shopper-cart')) return;
              const style = document.createElement('style');
              style.id = 'window-shopper-cart';
              const recommendation = '[cel_widget_id^="p13n-mobile-cart-carousel_mobile-cart-carousels_"]';
              const sponsored = '[cel_widget_id^="sp-cart-mobile-carousel_mobile-cart-carousels_"]';
              const card = '.sc-card-style:has(> .a-cardui-body:only-child > .a-section:only-child > ';
              style.textContent = card + recommendation + ':only-child),' +
                card + sponsored + ':only-child),' +
                '.p13n-sc-lazy-loadable-mobile:has(#p13n-uf-anchor ' +
                '.p13n-flex-container-edit-recs-bottom-sheet){display:none!important}';
              (document.head || document.documentElement).appendChild(style);
            })();
            """;
    }
}
