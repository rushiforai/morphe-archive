package app.tikkamasalla.stremio.subs;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Ordinary English words: one of these before a colon ("Fine:") is speech, not a speaker's name. Made from the
 * words written small at least 4 times in seven real subtitle files without SDH text, plus a few openers.
 */
final class SdhWords {
    private SdhWords() {
    }

    static final Set<String> ORDINARY = new HashSet<String>(Arrays.asList((
            "able about across actually admit advice afraid after again against ago ahead alive almost alone along "
            + "already also always am amazing an another any anybody anymore anyone anything anywhere approve architect are "
            + "army around art as ask asked ass at attention avoid award awards away awesome awful baby back bacon bad bag "
            + "banker bar based bastard bathroom be beautiful beauty because bed been before behind being believe belong "
            + "best better big birthday bit bitch bite blind blood blue body book books bottle boys brain break brilliant "
            + "bring broke brother brought bucks build building bullets bullshit business busy but by call called came can "
            + "car cards care careful case catch cell cells certainly chance change changed check chemistry choice clean "
            + "clear close closed clothes code coffee cokehead cold college combination come comes coming common company "
            + "complete control cook cost could count country couple course crazy create crime crook cut damn date day days "
            + "dead deal dealer death decided desert deserter destroy detail details did die died dies different do does "
            + "dog dogs doing done door doubt down dream dreams drink drive drop drunk dude each early easier easy eat "
            + "eight either else emotion empire empty end engaged enough entire even evening ever every everything exactly "
            + "excellent exist expect explain eye eyes face fact fair fake fall family far fat fault favor favorite feel "
            + "feeling feelings feet fellas fellow few fight finally find finds fine finished fired first fish five fix "
            + "flask floor fly follow food for forever forget forms forward found free friend friends front fuck fucked "
            + "fucking full fun funds funny future game gave get gets getting gift girls give go god goddamn gods goes "
            + "going gone gonna good got gotta great greatest grow growing guards guess guests guilty gun guys had half "
            + "hammer hand hands happen happened happening happens happy hard has hate hates have having he head hear heard "
            + "heart heavy hell help her here hey hidden hide high him himself his hit hold holding hole home honest honey "
            + "hope horse hot hotel hour hours house how huh human hurry hurt idea if imagine important inches infirmary "
            + "information innocent inside inspiration instead into is it its job joke jump just keep keeping kept kick "
            + "kill killed killer kind king kiss kissed knew knife know knowing known knows lab ladies laid laser last late "
            + "later laundry learn learned least leave left less let letter letters level levels library life light like "
            + "liked likes listen little live living long longest look looking looks lord lose lost lot love loved lovely "
            + "lover luck lying made mail make makes making mal many married marry matter may maybe me mean means meant "
            + "meet memories met meth middle might million mind mine minute minutes miss moment money month months more "
            + "morning most motherfucker mouth much murdered murders music must my myself name near need needed needs never "
            + "new news next nice night no normal north nose not nothing novel now number numbers oath off offer office "
            + "often okay old olive olives once one ones only open or order other our out outside own paid pain paint pants "
            + "paper part party passes pay people per perfect person pick picture piece pieces piss place plan planning "
            + "play playing please point possible power prepare pretty price prick prison probably problem project "
            + "projection projections promise promised protect psycho pull pulled put queen question quick quite read ready "
            + "real reality really reason refrigerated rehabilitated relationship remember report rest return rich rid "
            + "right river rock rocks roof room rules run running safe safety said same saw say saying says scared scene "
            + "school seat second security see seem seen sell send sense sent sentence serious serve served set sex shame "
            + "she shit shoes shoot short shot should show shut sick signal simple since single sir sister sit sitting six "
            + "sleep small smells so solved some somebody someday someone something sometimes somewhere son soon sorry "
            + "sound south spatter special speech spent stand start started state stay steal still stop stops story "
            + "straight stretch study stuff subconscious such suit suppose supposed sure surprise swear sweet tag take "
            + "taken talk talked talking taught tax teach tell telling ten terrible than thank thanks that their them then "
            + "theory there these they thing things think thinking thinks third this those though thought three threw "
            + "throat throne through till time times to toast today together told tomorrow tonight too took top touch town "
            + "train training tried trigger trouble truck trucks true trust truth try trying turn turned twenty two uh um "
            + "under understand until up upset us use used usual very victim wait waiting wake wakes walk walkers wall "
            + "walls wanna want wanted wants warden was waste watching water way ways we wearing wedding week weeks weird "
            + "welcome well went were what whatever when where which while white who whoa whole whose why will wind wish "
            + "with within without witness wonder wonderful word words work working world worry worse would write wrong "
            + "wrote yeah year years yes yet you young your yours yourself").split(" ")));
}
