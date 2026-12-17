package dev.vtsal.blinkitlit.extension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class LitIconChoicePolicyTest {
    private static void expect(int expected,String saved,List<String> options) {
        int actual=IconChoicePolicy.selectedIndex(saved,options);
        if(actual!=expected)throw new AssertionError(saved+": "+actual+" != "+expected);
    }
    public static void main(String[] args) {
        List<String> aliases=Arrays.asList("PATCH_MIDNIGHT","PATCH_GROCERY","PATCH_ROSE","PATCH_FESTIVE","DEFAULT","CHRISTMAS","HFS");
        expect(4,"DEFAULT",aliases);
        expect(4,"DIWALI",aliases);
        expect(4,"PATCH_DIWALI",aliases);
        expect(4,"PATCH_DEFAULT",aliases);
        expect(4,null,aliases);
        expect(5,"PATCH_CHRISTMAS",aliases);
        expect(6,"PATCH_HFS",aliases);
        expect(1,"PATCH_GROCERY",aliases);
        expect(-1,"DEFAULT",Collections.emptyList());
        expect(0,"DIWALI",Collections.singletonList("HFS"));
        System.out.println("Lit launcher alias upgrade and selection policy passed");
    }
}
