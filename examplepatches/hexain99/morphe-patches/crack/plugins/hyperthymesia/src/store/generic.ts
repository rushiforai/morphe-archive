// The Korean words too common to say what a text is about: "있는", "한다", "그냥", "무슨", "그것은".
// Two texts that share only such words speak of nothing in common, so the search index gives them
// no term (store/search.ts).
//
// A word is judged whole, before it is cut to a term, so that a noun starting like a common word
// stays: "확인하자" is generic and "확인서를" is not, "해도" is and "해도를" is not. Four lists, by
// how much of a word is needed to tell:
// - the first two syllables of adverbs, pronouns, question words, and conjugated common verbs, so
//   "찾아서" is generic and a name or noun that only starts with "찾" is not;
// - a noun that is generic only as a predicate, followed by a form of 하다 or 되다;
// - whole words that also start nouns;
// - words that also start names and nouns, with the endings they take, so "여기서" is generic and
//   "여기사는" is not.
// Verbs and adjectives that say what happened ("배신했다", "붉은") are not here, and nothing is
// guessed from a word's ending: "는" and "다" end names and nouns as well.

const START = new Set(
  [
    // 하다, 이다, 아니다
    '한다 하는 하고 하자 하지 하면 하게 하기 하니 하여 하며 하든 하던 하다 하려 하세 하죠 하네 해서 해야 해요 해라 해줘 해봐 합니 할게 할까 할래 할지',
    '했다 했어 했는 했고 했지 했던 했습 했을 했으 했더 했네 했잖 했나 했죠',
    '입니 이에 이야 아니 아닌 아냐 아닙',
    // 있다, 없다, 않다, 같다, 싶다, 되다
    '있는 있다 있어 있었 있고 있지 있을 있으 있게 있던 있습 있네 있죠 있잖 있나 있니',
    '없는 없다 없어 없었 없고 없지 없을 없으 없게 없던 없습 없이 없네 없죠 없잖 없나',
    '않는 않다 않아 않았 않고 않지 않을 않으 않게 않던 않습',
    '같은 같다 같아 같았 같고 같지 같을 같으 같이 같네 같습',
    '싶은 싶다 싶어 싶었 싶고 싶지 싶을 싶으 싶네 싶습',
    '되는 되다 되어 되었 되고 되지 되면 되게 되던 되니 되나 되겠 된다 될까 될지 됩니 됐다 됐어 됐는 됐고 됐지 됐습 됐네 돼서 돼요 돼야 돼도',
    // 찾다
    '찾아 찾았 찾는 찾고 찾지 찾을 찾으 찾게 찾던 찾습 찾자',
    // 말하다, 보다, 가다, 오다, 주다, 알다, 모르다
    '말하 말해 말했 말한 말할 말합 본다 보는 보니 보면 간다 가는 온다 오는 준다 주는 줘서 주세 안다 아는 알아 알지 몰라 몰랐',
    '봤다 봤어 봤는 봤고 봤지 봤던 봤습 봤을 갔다 갔어 갔는 갔고 갔지 갔던 갔습 갔을 왔다 왔어 왔는 왔고 왔지 왔던 왔습 왔을 줬다 줬어 줬는 줬고 줬지 줬던 줬습 줬네',
    // 것
    '것은 것이 것을 것도 것과 것만 것처 것으 것에 것의 것들 것인 것입',
    '거야 거지 거다 거예 거고 거라 거니 거냐 거죠 거든 건데 건가 건지 걸까',
    // Pronouns and demonstratives
    '나는 나를 나도 나의 나한 내가 내게 너는 너를 너도 너의 너한 네가 네게 저는 저를 저도 제가 저희 당신 자신 자기 그는 그가 그를 그의 그녀 그들',
    '이거 그거 저거 이게 그게 저게 이건 그건 저건 이걸 그걸 저걸 거기 저기 이쪽 그쪽 저쪽 이곳 그곳 저곳',
    '이런 그런 저런 이렇 그렇 저렇 이래 그래 그러 이러 그럼 이제 그때 그냥',
    // Question words
    '무슨 어떤 어떻 어떡 어디 언제 누구 누가 누군 무엇 뭔가 뭐가 뭐야 뭐지 뭐였 뭐라 뭐든 뭘까 어째 어찌 왜냐 얼마 어느 아무',
    // Adverbs
    '정말 진짜 너무 매우 무척 조금 많이 거의 별로 전혀 절대 계속 아직 벌써 먼저 혹시 아마 역시 일단 결국 당장 갑자 천천 빨리 잠깐 잠시 어서 드디',
    '모두 전부 함께 서로 그만 한번 마치 오히 차라 어쨌 물론 가끔 자주 항상 과연 대체 도대 만약 만일 비록 설마 제대 이대 또한',
    // Words that place a time relative to when they were said
    '오늘 내일 어제 어젯 모레 그제 지금 방금 금방 아까 이따 나중 이번 저번 지난 다음 요즘',
    // What links a noun to the rest of a sentence
    '때문 대해 위해 위한 통해 관해 관한 의해 동안',
    // Nouns that say nothing alone
    '생각 얘기 고마 고맙 괜찮',
  ].flatMap((line) => line.split(' ')),
);

const PREDICATE = new Set(
  '확인 시작 필요 가능 중요 궁금 미안 죄송 감사 부탁 대답 질문 설명 기억 걱정 결정 선택 사용 이용'.split(
    ' ',
  ),
);
const DOES = new Set('하해했한할합함되돼됐된될됩');

const WHOLE = new Set('다시 다시는 바로 해도 따라 따라서 그리고 하지만 아주 이미 대한'.split(' '));

/** What can follow a noun or a pronoun to the end of the word: its particles, then a form of 이다. */
const PARTICLES =
  '(?:[이가은는을를의도만에서와과랑로나야요다라면고들네뿐께]|에게|한테|하고|으로|까지|부터|보다|처럼|같이|마다|조차|마저|밖에|끼리)*(?:(?:였|이었|입니|인데|인가|인지|지|죠)[가-힣]*)?';

/** Common words whose first two syllables also start names and nouns, as in 모르가나, 우리엘, and 여기사. */
const INFLECTED = new RegExp(
  `^(?:(?:우리|여기|정도)${PARTICLES}|여기저기[가-힣]*|여전[히하했한해할][가-힣]*|대한다[가-힣]*|모르(?:[는다고지면게겠니네냐던기잖세신십셨듯므며더죠나]|도록|거든|거나|시)[가-힣]*)$`,
);

/** Whether a word of Hangul, of two syllables or more, is too common to say what a text is about. */
export function isGeneric(word: string): boolean {
  const start = word.slice(0, 2);
  return (
    START.has(start) ||
    (PREDICATE.has(start) && DOES.has(word[2])) ||
    WHOLE.has(word) ||
    INFLECTED.test(word)
  );
}
