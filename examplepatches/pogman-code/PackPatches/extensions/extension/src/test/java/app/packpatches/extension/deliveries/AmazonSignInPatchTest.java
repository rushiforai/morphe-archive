package app.packpatches.extension.deliveries;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.After;
import org.junit.Test;

public class AmazonSignInPatchTest {

    private static final String PREVIOUS_BODY =
            "appAction=SIGNIN_CLAIM_COLLECT&email=user%40example.com&password=p%26ss&rememberMe=true";

    // Shortened copy of the page Amazon answered with in December 2026.
    private static final String CLASSIC_SIGN_IN_PAGE = "<html><body>"
            + "<form name='ue_backdetect' action=\"get\"><input type=\"hidden\" name='ue_back' value='1' /></form>"
            + "<form name=\"signIn\" method=\"post\" novalidate action=\"https://www.amazon.fr/ap/signin\">\n"
            + "  <input type=\"hidden\" name=\"appActionToken\" value=\"tok/en+1=\" />"
            + "<input type=\"hidden\" name=\"appAction\" value=\"SIGNIN_PWD_COLLECT\" />\n"
            + "  <input type=\"hidden\" name=\"workflowState\" value=\"a&amp;b\" />\n"
            + "  <input type='hidden' name='anti-csrftoken-a2z' value='csrf' />\n"
            + "  <input type=\"email\" maxlength=\"128\" value=\"user@example.com\" id=\"ap_email\" name=\"email\"/>\n"
            + "  <input type=\"password\" maxlength=\"1024\" id=\"ap-credential-autofill-hint\" name=\"password\" class=\"a-input-text hide\"/>\n"
            + "  <input type=\"hidden\" name=\"create\" value=\"0\"/>\n"
            + "  <input id=\"continue\" class=\"a-button-input\" type=\"submit\"/>\n"
            + "</form></body></html>";

    // The unified claim page, which the app already handles.
    private static final String UNIFIED_CLAIM_PAGE =
            "<form id=\"ap_login_form\" name=\"signIn\" method=\"post\" action=\"/ax/claim?arb=x\">"
                    + "<input type=\"hidden\" name=\"appAction\" value=\"SIGNIN_CLAIM_COLLECT\"/>"
                    + "<input type=\"text\" name=\"email\"/></form>";

    @After
    public void tearDown() {
        AmazonSignInPatch.reset();
    }

    @Test
    public void classicFormIsPostedWithHiddenInputsAndPreviousCredentials() {
        assertEquals(
                "appActionToken=tok%2Fen%2B1%3D&appAction=SIGNIN_PWD_COLLECT&workflowState=a%26b"
                        + "&anti-csrftoken-a2z=csrf&create=0"
                        + "&email=user%40example.com&password=p%26ss&rememberMe=true",
                AmazonSignInPatch.classicSignInBody(CLASSIC_SIGN_IN_PAGE, PREVIOUS_BODY));
    }

    @Test
    public void unifiedClaimPageIsNotResubmitted() {
        assertNull(AmazonSignInPatch.classicSignInBody(UNIFIED_CLAIM_PAGE, PREVIOUS_BODY));
    }

    @Test
    public void pageWithoutSignInFormIsNotResubmitted() {
        assertNull(AmazonSignInPatch.classicSignInBody("<html>\"last30\"</html>", PREVIOUS_BODY));
        assertNull(AmazonSignInPatch.classicSignInBody(null, PREVIOUS_BODY));
    }

    @Test
    public void missingCredentialsAreNotResubmitted() {
        assertNull(AmazonSignInPatch.classicSignInBody(CLASSIC_SIGN_IN_PAGE, "appAction=x"));
        assertNull(AmazonSignInPatch.classicSignInBody(CLASSIC_SIGN_IN_PAGE, null));
    }

    @Test
    public void formIsResubmittedOnlyOncePerSignIn() {
        AmazonSignInPatch.reset();
        AmazonSignInPatch.rememberSignInBody(PREVIOUS_BODY);
        assertNotNull(AmazonSignInPatch.nextSignInBody(CLASSIC_SIGN_IN_PAGE));
        // Amazon answers the classic form again, for example after a wrong password.
        assertNull(AmazonSignInPatch.nextSignInBody(CLASSIC_SIGN_IN_PAGE));

        AmazonSignInPatch.reset();
        AmazonSignInPatch.rememberSignInBody(PREVIOUS_BODY);
        assertNotNull(AmazonSignInPatch.nextSignInBody(CLASSIC_SIGN_IN_PAGE));
    }
}
