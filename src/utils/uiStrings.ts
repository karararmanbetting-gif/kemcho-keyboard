export type UiLanguage = 'hi' | 'en' | 'gu';

export interface UiCopy {
  navKeyboard: string;
  navDictionary: string;
  navPhrases: string;
  navChat: string;
  copyMessage: string;
  copied: string;
  inputLabel: string;
  inputHint: string;
  inputPlaceholder: string;
  outputLabel: string;
  outputHint: string;
  outputEmpty: string;
  letterBreakdownLabel: string;
  sendBtn: string;
  clearBtn: string;
  pasteBtn: string;
  shareBtn: string;
  sharedToast: string;
  copyBothBtn: string;
  styleCasual: string;
  styleDetailed: string;
  caseSentence: string;
  caseLower: string;
  caseTitle: string;
  caseUpper: string;
  caseSpaced: string;
  tabChat: string;
  tabDictionary: string;
  tabPhrases: string;
  chatHeader: string;
  chatSub: string;
  recipientOnly: string;
  showOriginal: string;
  emptyChat: string;
  clearChat: string;
  sentLabel: string;
  dictTitle: string;
  dictDesc: string;
  dictGuPlaceholder: string;
  dictEnPlaceholder: string;
  dictAddBtn: string;
  dictEmpty: string;
  phrasesTitle: string;
  phrasesDesc: string;
  usePhrase: string;
  kbConsonants: string;
  kbVowels: string;
  kbSymbols: string;
  kbHints: string;
  kbSound: string;
  kbSpace: string;
  kbSend: string;
  kbMatraRow: string;
  kbQuickWords: string;
  kbHide: string;
  kbShow: string;
  examplePrefix: string;
}

export const UI_COPY: Record<UiLanguage, UiCopy> = {
  hi: {
    navKeyboard: 'कीबोर्ड',
    navDictionary: 'डिक्शनरी',
    navPhrases: 'वाक्य',
    navChat: 'मैसेज व्यू',
    copyMessage: 'मैसेज कॉपी करें',
    copied: 'कॉपी हो गया',
    inputLabel: 'आप लिखें (Pure Gujarati)',
    inputHint: 'नीचे कीबोर्ड दबाएं या सीधे गुजराती टाइप करें',
    inputPlaceholder: 'यहाँ गुजराती लिखें... जैसे: કેમ છો',
    outputLabel: 'सामने वाले को यह जाएगा (Gujlish)',
    outputHint: 'ऑटो-कनवर्टेड इंग्लिश गुजराती',
    outputEmpty: 'ऊपर या कीबोर्ड से गुजराती लिखने पर यहाँ इंग्लिश में दिखेगा',
    letterBreakdownLabel: 'अक्षर-दर-अक्षर',
    sendBtn: 'भेजें',
    clearBtn: 'साफ़ करें',
    pasteBtn: 'पेस्ट',
    shareBtn: 'शेयर',
    sharedToast: 'शेयर तैयार है',
    copyBothBtn: 'दोनों कॉपी करें',
    styleCasual: 'सामान्य (cho)',
    styleDetailed: 'स्पष्ट (chho)',
    caseSentence: 'Kem cho',
    caseLower: 'kem cho',
    caseTitle: 'Kem Cho',
    caseUpper: 'KEM CHO',
    caseSpaced: 'K E M',
    tabChat: 'मैसेज व्यू',
    tabDictionary: 'कस्टम शब्द',
    tabPhrases: 'तैयार वाक्य',
    chatHeader: 'सामने वाले को ऐसा दिखेगा',
    chatSub: 'असली गुजराती नहीं, सिर्फ इंग्लिश-गुजराती जाता है',
    recipientOnly: 'सिर्फ सामने वाले का व्यू',
    showOriginal: 'मूल गुजराती दिखाएं',
    emptyChat: 'कोई मैसेज नहीं। कीबोर्ड से "કેમ છો" लिखकर भेजें दबाएं।',
    clearChat: 'चैट साफ़ करें',
    sentLabel: 'भेजा गया',
    dictTitle: 'अपनी शब्द डिक्शनरी',
    dictDesc: 'किसी भी गुजराती शब्द की अपनी पसंद की इंग्लिश स्पेलिंग सेव करें।',
    dictGuPlaceholder: 'गुजराती शब्द (जैसे: છો)',
    dictEnPlaceholder: 'इंग्लिश रूप (जैसे: chho)',
    dictAddBtn: 'जोड़ें',
    dictEmpty: 'अभी कोई कस्टम शब्द नहीं जोड़ा गया है।',
    phrasesTitle: 'एक-टैप तैयार वाक्य',
    phrasesDesc: 'किसी भी वाक्य पर क्लिक करें और तुरंत इंग्लिश-गुजराती में भेजें।',
    usePhrase: 'इस्तेमाल करें',
    kbConsonants: 'કખગ',
    kbVowels: 'અઆઇ',
    kbSymbols: '૧૨૩',
    kbHints: 'English हिंट',
    kbSound: 'साउंड',
    kbSpace: 'स्पेस',
    kbSend: 'भेजें',
    kbMatraRow: 'मात्रा',
    kbQuickWords: 'जल्दी शब्द',
    kbHide: 'कीबोर्ड छुपाएं',
    kbShow: 'कीबोर्ड खोलें',
    examplePrefix: 'उदाहरण',
  },
  en: {
    navKeyboard: 'Keyboard',
    navDictionary: 'Dictionary',
    navPhrases: 'Phrases',
    navChat: 'Chat View',
    copyMessage: 'Copy Message',
    copied: 'Copied',
    inputLabel: 'You Type (Pure Gujarati)',
    inputHint: 'Tap the keyboard below or type Gujarati directly',
    inputPlaceholder: 'Type Gujarati here... e.g. કેમ છો',
    outputLabel: 'Recipient Receives (Gujlish)',
    outputHint: 'Auto-converted English-script Gujarati',
    outputEmpty: 'Type Gujarati above or tap keys below to see Kem cho output',
    letterBreakdownLabel: 'Letter by letter',
    sendBtn: 'Send',
    clearBtn: 'Clear',
    pasteBtn: 'Paste',
    shareBtn: 'Share',
    sharedToast: 'Ready to share',
    copyBothBtn: 'Copy Both',
    styleCasual: 'Casual (cho)',
    styleDetailed: 'Detailed (chho)',
    caseSentence: 'Kem cho',
    caseLower: 'kem cho',
    caseTitle: 'Kem Cho',
    caseUpper: 'KEM CHO',
    caseSpaced: 'K E M',
    tabChat: 'Chat View',
    tabDictionary: 'Dictionary',
    tabPhrases: 'Phrases',
    chatHeader: 'Recipient Message View',
    chatSub: 'The other person only sees English-script Gujarati',
    recipientOnly: 'Recipient only',
    showOriginal: 'Show Gujarati',
    emptyChat: 'No messages yet. Type કેમ છો and press Send.',
    clearChat: 'Clear Chat',
    sentLabel: 'Sent',
    dictTitle: 'Custom Word Dictionary',
    dictDesc: 'Override the exact English spelling for any Gujarati word.',
    dictGuPlaceholder: 'Gujarati word (e.g. છો)',
    dictEnPlaceholder: 'English output (e.g. chho)',
    dictAddBtn: 'Add',
    dictEmpty: 'No custom words saved yet.',
    phrasesTitle: 'One-Tap Phrases',
    phrasesDesc: 'Tap any everyday Gujarati phrase to load and convert it instantly.',
    usePhrase: 'Use',
    kbConsonants: 'કખગ',
    kbVowels: 'અઆઇ',
    kbSymbols: '૧૨૩',
    kbHints: 'Key hints',
    kbSound: 'Sound',
    kbSpace: 'Space',
    kbSend: 'Send',
    kbMatraRow: 'Matras',
    kbQuickWords: 'Quick words',
    kbHide: 'Hide Keyboard',
    kbShow: 'Show Keyboard',
    examplePrefix: 'Example',
  },
  gu: {
    navKeyboard: 'કીબોર્ડ',
    navDictionary: 'શબ્દકોશ',
    navPhrases: 'વાક્યો',
    navChat: 'મેસેજ વ્યૂ',
    copyMessage: 'મેસેજ કોપી કરો',
    copied: 'કોપી થયું',
    inputLabel: 'તમે લખો (શુદ્ધ ગુજરાતી)',
    inputHint: 'નીચે કીબોર્ડ દબાવો અથવા સીધું ગુજરાતી ટાઈપ કરો',
    inputPlaceholder: 'અહીં ગુજરાતી લખો... જેમ કે: કેમ છો',
    outputLabel: 'સામેવાળાને આ જશે (Gujlish)',
    outputHint: 'ઓટો-કન્વર્ટ થયેલું ઇંગ્લિશ ગુજરાતી',
    outputEmpty: 'ઉપર અથવા કીબોર્ડથી ગુજરાતી લખો એટલે અહીં ઇંગ્લિશમાં દેખાશે',
    letterBreakdownLabel: 'અક્ષર પ્રમાણે',
    sendBtn: 'મોકલો',
    clearBtn: 'સાફ કરો',
    pasteBtn: 'પેસ્ટ',
    shareBtn: 'શેર',
    sharedToast: 'શેર માટે તૈયાર',
    copyBothBtn: 'બંને કોપી કરો',
    styleCasual: 'સામાન્ય (cho)',
    styleDetailed: 'સ્પષ્ટ (chho)',
    caseSentence: 'Kem cho',
    caseLower: 'kem cho',
    caseTitle: 'Kem Cho',
    caseUpper: 'KEM CHO',
    caseSpaced: 'K E M',
    tabChat: 'મેસેજ વ્યૂ',
    tabDictionary: 'કસ્ટમ શબ્દો',
    tabPhrases: 'તૈયાર વાક્યો',
    chatHeader: 'સામેવાળાને આવું દેખાશે',
    chatSub: 'શુદ્ધ ગુજરાતી નહીં, માત્ર ઇંગ્લિશ-ગુજરાતી જશે',
    recipientOnly: 'માત્ર સામેવાળાનો વ્યૂ',
    showOriginal: 'મૂળ ગુજરાતી બતાવો',
    emptyChat: 'કોઈ મેસેજ નથી. કેમ છો લખીને મોકલો દબાવો.',
    clearChat: 'ચેટ સાફ કરો',
    sentLabel: 'મોકલેલ',
    dictTitle: 'કસ્ટમ શબ્દકોશ',
    dictDesc: 'કોઈપણ ગુજરાતી શબ્દની તમારી પસંદગીની ઇંગ્લિશ સ્પેલિંગ સેવ કરો.',
    dictGuPlaceholder: 'ગુજરાતી શબ્દ (દા.ત. છો)',
    dictEnPlaceholder: 'ઇંગ્લિશ રૂપ (દા.ત. chho)',
    dictAddBtn: 'ઉમેરો',
    dictEmpty: 'હજી કોઈ કસ્ટમ શબ્દ ઉમેર્યો નથી.',
    phrasesTitle: 'એક-ટેપ તૈયાર વાક્યો',
    phrasesDesc: 'કોઈપણ વાક્ય પર ક્લિક કરી તરત ઇંગ્લિશ-ગુજરાતીમાં મોકલો.',
    usePhrase: 'વાપરો',
    kbConsonants: 'કખગ',
    kbVowels: 'અઆઇ',
    kbSymbols: '૧૨૩',
    kbHints: 'English હિન્ટ',
    kbSound: 'અવાજ',
    kbSpace: 'સ્પેસ',
    kbSend: 'મોકલો',
    kbMatraRow: 'માત્રા',
    kbQuickWords: 'ઝડપી શબ્દો',
    kbHide: 'કીબોર્ડ છુપાવો',
    kbShow: 'કીબોર્ડ ખોલો',
    examplePrefix: 'ઉદાહરણ',
  },
};
