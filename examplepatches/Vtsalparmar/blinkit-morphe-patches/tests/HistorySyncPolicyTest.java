import dev.vtsal.blinkit.extension.HistorySyncPolicy;
public final class HistorySyncPolicyTest{
    static void ok(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        ok(HistorySyncPolicy.route("grofers://widgetized/order_history?requires_login=true"));
        ok(HistorySyncPolicy.route("/v2/layout/order_history?cursor=abc"));
        ok(HistorySyncPolicy.route("v1/layout/order_history"));
        ok(!HistorySyncPolicy.route("https://example.com/v1/layout/order_history"));
        ok(!HistorySyncPolicy.route("grofers://widgetized/checkout"));
        ok(!HistorySyncPolicy.route("/v1/layout/order_history/../checkout"));
        ok(!HistorySyncPolicy.route("//other/v1/layout/order_history"));
        ok(!HistorySyncPolicy.route("/v1/layout/order_history#other"));
        ok(HistorySyncPolicy.method("GET")&&HistorySyncPolicy.method("POST"));
        ok(!HistorySyncPolicy.method("PUT")&&!HistorySyncPolicy.method("PATCH"));
        // Regression: original native ApiParams and nextUrl-only pagination
        // both have null requestMethod. Null is not an invalid endpoint.
        ok(HistorySyncPolicy.method(null));
        ok("Widgetized deeplink".equals(HistorySyncPolicy.routeKind("grofers://widgetized/order_history?requires_login=true")));
        ok("V1 history layout".equals(HistorySyncPolicy.routeKind("/v1/layout/order_history?cursor=abc")));
        ok("V2 history layout".equals(HistorySyncPolicy.routeKind("v2/layout/order_history")));
        ok("Unsupported".equals(HistorySyncPolicy.routeKind("/v1/layout/checkout")));
        ok(HistorySyncPolicy.rejection("/v2/layout/order_history",null)==null);
        ok(HistorySyncPolicy.rejection("/v1/layout/order_history?cursor=abc",null)==null);
        ok("History path unsupported".equals(HistorySyncPolicy.rejection("/v1/layout/checkout",null)));
        ok("History request method unsupported".equals(HistorySyncPolicy.rejection("/v2/layout/order_history","PATCH")));
        ok("History path unsupported".equals(HistorySyncPolicy.rejection("https://example.com/v2/layout/order_history",null)));
        ok("History request method unsupported".equals(HistorySyncPolicy.rejection("/v1/layout/order_history","")));
        ok(HistorySyncPolicy.reuseTail(false,2,0,100,101));
        ok(!HistorySyncPolicy.reuseTail(true,2,0,100,101));
        ok(!HistorySyncPolicy.reuseTail(false,2,0,100,86400100));
        ok(!HistorySyncPolicy.reuseTail(false,2,0,100,99));
        ok(!HistorySyncPolicy.reuseTail(false,2,1,100,101));
        HistorySyncPolicy p=new HistorySyncPolicy();
        ok(p.accept("page1"));ok(!p.accept("page1"));ok(!p.accept(null));
        for(int i=2;i<=HistorySyncPolicy.MAX_PAGES;i++)ok(p.accept("page"+i));
        ok(!p.accept("extra"));
        System.out.println("History route, request method, cursor loop and page-limit tests passed");
    }
}
