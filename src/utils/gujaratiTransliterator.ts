export type CasingMode = 'sentence' | 'lower' | 'title' | 'upper' | 'spaced';
export type SpellingStyle = 'casual' | 'detailed';

export interface TransliterationOptions {
  casing: CasingMode;
  spellingStyle: SpellingStyle;
  customDictionary: Record<string, string>;
}

const INDEPENDENT_VOWELS: Record<string, string> = {
  '\u0A85': 'a',  // અ
  '\u0A86': 'aa', // આ
  '\u0A87': 'i',  // ઇ
  '\u0A88': 'i',  // ઈ
  '\u0A89': 'u',  // ઉ
  '\u0A8A': 'u',  // ઊ
  '\u0A8B': 'ru', // ઋ
  '\u0A8C': 'lu', // ઌ
  '\u0A8D': 'e',  // ઍ
  '\u0A8F': 'e',  // એ
  '\u0A90': 'ai', // ઐ
  '\u0A91': 'o',  // ઑ
  '\u0A93': 'o',  // ઓ
  '\u0A94': 'au', // ઔ
  '\u0AE0': 'ru', // ૠ
};

const INDEPENDENT_VOWELS_DETAILED: Record<string, string> = {
  ...INDEPENDENT_VOWELS,
  '\u0A86': 'aa',
  '\u0A88': 'ee',
  '\u0A8A': 'oo',
};

const MATRAS: Record<string, string> = {
  '\u0ABE': 'a',  // ા
  '\u0ABF': 'i',  // િ
  '\u0AC0': 'i',  // ી
  '\u0AC1': 'u',  // ુ
  '\u0AC2': 'u',  // ૂ
  '\u0AC3': 'ru', // ૃ
  '\u0AC4': 'ru', // ૄ
  '\u0AC5': 'e',  // ૅ
  '\u0AC7': 'e',  // ે
  '\u0AC8': 'ai', // ૈ
  '\u0AC9': 'o',  // ૉ
  '\u0ACB': 'o',  // ો
  '\u0ACC': 'au', // ૌ
};

const MATRAS_DETAILED: Record<string, string> = {
  ...MATRAS,
  '\u0ABE': 'aa',
  '\u0AC0': 'ee',
  '\u0AC2': 'oo',
};

const CONSONANTS: Record<string, string> = {
  '\u0A95': 'k',  // ક
  '\u0A96': 'kh', // ખ
  '\u0A97': 'g',  // ગ
  '\u0A98': 'gh', // ઘ
  '\u0A99': 'ng', // ઙ
  '\u0A9A': 'ch', // ચ
  '\u0A9B': 'ch', // છ (casual: cho, che, chu)
  '\u0A9C': 'j',  // જ
  '\u0A9D': 'jh', // ઝ
  '\u0A9E': 'ny', // ઞ
  '\u0A9F': 't',  // ટ
  '\u0AA0': 'th', // ઠ
  '\u0AA1': 'd',  // ડ
  '\u0AA2': 'dh', // ઢ
  '\u0AA3': 'n',  // ણ
  '\u0AA4': 't',  // ત
  '\u0AA5': 'th', // થ
  '\u0AA6': 'd',  // દ
  '\u0AA7': 'dh', // ધ
  '\u0AA8': 'n',  // ન
  '\u0AAA': 'p',  // પ
  '\u0AAB': 'f',  // ફ
  '\u0AAC': 'b',  // બ
  '\u0AAD': 'bh', // ભ
  '\u0AAE': 'm',  // મ
  '\u0AAF': 'y',  // ય
  '\u0AB0': 'r',  // ર
  '\u0AB2': 'l',  // લ
  '\u0AB3': 'l',  // ળ
  '\u0AB5': 'v',  // વ
  '\u0AB6': 'sh', // શ
  '\u0AB7': 'sh', // ષ
  '\u0AB8': 's',  // સ
  '\u0AB9': 'h',  // હ
};

const CONSONANTS_DETAILED: Record<string, string> = {
  ...CONSONANTS,
  '\u0A9B': 'chh', // છ (detailed: chho, chhe, chhu)
  '\u0AAB': 'ph',  // ફ
};

const DIGITS: Record<string, string> = {
  '\u0AE6': '0',
  '\u0AE7': '1',
  '\u0AE8': '2',
  '\u0AE9': '3',
  '\u0AEA': '4',
  '\u0AEB': '5',
  '\u0AEC': '6',
  '\u0AED': '7',
  '\u0AEE': '8',
  '\u0AEF': '9',
};

const VIRAMA = '\u0ACD';       // ્
const ANUSVARA = '\u0A82';     // ં
const CHANDRABINDU = '\u0A81'; // ઁ
const VISARGA = '\u0A83';      // ઃ
const NUKTA = '\u0ABC';        // ઼
const DANDA = '\u0964';        // ।
const DOUBLE_DANDA = '\u0965'; // ॥

const LABIAL_CONSONANTS = new Set(['\u0AAA', '\u0AAB', '\u0AAC', '\u0AAD', '\u0AAE']); // પ ફ બ ભ મ
const NASAL_CONSONANTS = new Set(['\u0AA8', '\u0AAE', '\u0AA3', '\u0A99', '\u0A9E']);  // ન મ ણ ઙ ઞ

// 500+ authentic everyday Gujarati -> natural WhatsApp Gujlish dictionary
export const CASUAL_DICTIONARY: Record<string, string> = {
  // Core pronouns & demonstratives (disambiguating આ vs અ!)
  'હું': 'hu',
  'તમે': 'tame',
  'તું': 'tu',
  'તમને': 'tamne',
  'તને': 'tane',
  'મને': 'mane',
  'આપણે': 'aapne',
  'અમે': 'ame',
  'અમને': 'amne',
  'તે': 'te',
  'તેઓ': 'teo',
  'તેને': 'tene',
  'તેમને': 'temne',
  'આ': 'aa',
  'આને': 'aane',
  'આમાં': 'aama',
  'આનો': 'aano',
  'આની': 'aani',
  'આના': 'aana',
  'આનું': 'aanu',
  'એ': 'e',
  'એને': 'ene',
  'એમાં': 'ema',
  'એનો': 'eno',
  'એની': 'eni',
  'એના': 'ena',
  'એનું': 'enu',
  'જે': 'je',
  'જેને': 'jene',
  'જેમાં': 'jema',
  'જેનો': 'jeno',
  'જેની': 'jeni',
  'જેના': 'jena',
  'જેનું': 'jenu',
  'જેવું': 'jevu',
  'તેવું': 'tevu',
  'એવું': 'evu',
  'મારું': 'maru',
  'મારો': 'maro',
  'મારી': 'mari',
  'મારા': 'mara',
  'તારું': 'taru',
  'તારો': 'taro',
  'તારી': 'tari',
  'તારા': 'tara',
  'તમારું': 'tamaru',
  'તમારો': 'tamaro',
  'તમારી': 'tamari',
  'તમારા': 'tamara',
  'અમારું': 'amaru',
  'અમારો': 'amaro',
  'અમારી': 'amari',
  'અમારા': 'amara',
  'આપણું': 'aapnu',
  'આપણો': 'aapno',
  'આપણી': 'aapni',
  'આપણા': 'aapna',
  'કોઈ': 'koi',
  'કોઈક': 'koik',
  'કોણે': 'kone',
  'કોનું': 'konu',
  'કોનો': 'kono',
  'કોની': 'koni',
  'કંઈ': 'kai',
  'કઈ': 'kai',
  'કયો': 'kayo',
  'કયા': 'kaya',
  'કયું': 'kayu',

  // Core verbs "to be" & helpers
  'છે': 'che',
  'છો': 'cho',
  'છું': 'chu',
  'છીએ': 'chie',
  'નથી': 'nathi',
  'નહીં': 'nahi',
  'નહિ': 'nahi',
  'ન': 'na',
  'હતું': 'hatu',
  'હતો': 'hato',
  'હતી': 'hati',
  'હતા': 'hata',
  'હશે': 'hashe',
  'હોય': 'hoy',
  'હોવું': 'hovu',
  'હો': 'ho',
  'હોઈ': 'hoi',

  // Question words
  'કેમ': 'kem',
  'કેમનું': 'kemnu',
  'કેમની': 'kemni',
  'કેમના': 'kemna',
  'શું': 'shu',
  'શા': 'sha',
  'શાનું': 'shanu',
  'ક્યાં': 'kya',
  'ક્યાંય': 'kyay',
  'ક્યાંથી': 'kyathi',
  'ક્યારે': 'kyare',
  'ક્યારેય': 'kyarey',
  'કેવી': 'kevi',
  'કેવો': 'kevo',
  'કેવા': 'keva',
  'કેવું': 'kevu',
  'કેટલું': 'ketlu',
  'કેટલો': 'ketlo',
  'કેટલી': 'ketli',
  'કેટલા': 'ketla',
  'જેટલું': 'jetlu',
  'જેટલો': 'jetlo',
  'જેટલી': 'jetli',
  'જેટલા': 'jetla',
  'તેટલું': 'tetlu',
  'આટલું': 'aatlu',
  'એટલું': 'etlu',
  'એટલે': 'etle',
  'કેમકે': 'kemke',
  'કારણકે': 'karanke',

  // Connectors & adverbs
  'અને': 'ane',
  'પણ': 'pan',
  'અથવા': 'athva',
  'કે': 'ke',
  'તો': 'to',
  'જો': 'jo',
  'જ': 'j',
  'માટે': 'mate',
  'સાથે': 'sathe',
  'પાસે': 'pase',
  'વગર': 'vagar',
  'સિવાય': 'sivay',
  'પછી': 'pachi',
  'પહેલા': 'pahela',
  'પહેલું': 'pahelu',
  'પહેલી': 'paheli',
  'પહેલો': 'pahelo',
  'હવે': 'have',
  'હમણાં': 'hamna',
  'અત્યારે': 'atyare',
  'હંમેશા': 'hamesha',
  'કદાચ': 'kadach',
  'ચોક્કસ': 'chokkas',
  'ખરેખર': 'kharekhar',
  'સાચ્ચે': 'sachche',
  'એકદમ': 'ekdam',
  'જરા': 'jara',
  'જરાક': 'jarak',
  'જલ્દી': 'jaldi',
  'ધીમે': 'dhime',
  'ફટાફટ': 'fatafat',
  'બહુ': 'bahu',
  'ખૂબ': 'khub',
  'ઘણું': 'ghanu',
  'ઘણા': 'ghana',
  'ઘણી': 'ghani',
  'ઘણો': 'ghano',
  'થોડું': 'thodu',
  'થોડા': 'thoda',
  'થોડી': 'thodi',
  'થોડો': 'thodo',
  'વધારે': 'vadhare',
  'ઓછું': 'ochu',
  'બધા': 'badha',
  'બધું': 'badhu',
  'બધી': 'badhi',
  'બધો': 'badho',
  'આખું': 'aakhu',
  'અડધું': 'adhdhu',
  'ફરી': 'fari',
  'ફરીથી': 'farithi',
  'બીજું': 'biju',
  'બીજા': 'bija',
  'બીજી': 'biji',
  'બીજો': 'bijo',
  'હજી': 'haji',
  'હજુ': 'haju',
  'અહીં': 'ahi',
  'અહીંયા': 'ahiya',
  'ત્યાં': 'tya',
  'ત્યાંથી': 'tyathi',
  'જ્યાં': 'jya',
  'જ્યારે': 'jyare',
  'ત્યારે': 'tyare',
  'જેમ': 'jem',
  'તેમ': 'tem',
  'એમ': 'em',
  'આમ': 'aam',
  'માં': 'ma',
  'ઉપર': 'upar',
  'નીચે': 'niche',
  'અંદર': 'andar',
  'બહાર': 'bahar',
  'આગળ': 'aagal',
  'પાછળ': 'paachal',
  'નજીક': 'najik',
  'દૂર': 'dur',
  'સીધું': 'sidhu',
  'ઊંધું': 'undhu',
  'માત્ર': 'matra',
  'ખાલી': 'khali',
  'બસ': 'bas',

  // Greetings, exclamations & common replies
  'હા': 'ha',
  'ના': 'na',
  'ઓકે': 'ok',
  'ભલે': 'bhale',
  'વાહ': 'wah',
  'અરે': 'are',
  'ઓહ': 'oh',
  'હેલો': 'hello',
  'હાય': 'hi',
  'બાય': 'bye',
  'સોરી': 'sorry',
  'પ્લીઝ': 'please',
  'થેન્ક્યુ': 'thankyou',
  'નમસ્તે': 'namaste',
  'નમસ્કાર': 'namaskar',
  'પ્રણામ': 'pranam',
  'જય': 'jay',
  'શ્રી': 'shree',
  'કૃષ્ણ': 'krishna',
  'રામ': 'ram',
  'મહાદેવ': 'mahadev',
  'માતાજી': 'mataji',
  'શુભ': 'shubh',
  'શુભેચ્છા': 'shubhechha',
  'અભિનંદન': 'abhinandan',
  'આશીર્વાદ': 'ashirvad',
  'આભાર': 'aabhar',
  'ધન્યવાદ': 'dhanyavad',
  'માફ': 'maaf',
  'આવજો': 'aavjo',
  'મજામાં': 'majama',
  'મજા': 'maja',
  'મસ્તી': 'masti',
  'ધમાલ': 'dhamal',
  'મસ્ત': 'mast',
  'ઝકાસ': 'jhakas',
  'જબરદસ્ત': 'jabardast',
  'સુંદર': 'sundar',
  'સરસ': 'saras',
  'બરાબર': 'barabar',
  'ઠીક': 'thik',
  'સરખું': 'sarkhu',
  'સરખો': 'sarkho',
  'સરખી': 'sarkhi',
  'સારું': 'saru',
  'સારો': 'saro',
  'સારી': 'sari',
  'સારા': 'sara',
  'સાચું': 'sachu',
  'સાચી': 'sachi',
  'સાચો': 'sacho',
  'ખોટું': 'khotu',
  'ખોટી': 'khoti',
  'ખરું': 'kharu',
  'ખરાબ': 'kharab',

  // Everyday verbs (all natural tenses!)
  'કર': 'kar',
  'કરો': 'karo',
  'કરું': 'karu',
  'કરી': 'kari',
  'કરે': 'kare',
  'કરવા': 'karva',
  'કરવું': 'karvu',
  'કરવાનું': 'karvanu',
  'કરીશ': 'karish',
  'કરશે': 'karshe',
  'કર્યો': 'karyo',
  'કર્યું': 'karyu',
  'કર્યા': 'karya',
  'કરતો': 'karto',
  'કરતી': 'karti',
  'કરતું': 'kartu',
  'કરતા': 'karta',
  'કરજો': 'karjo',
  'આવ': 'aav',
  'આવો': 'aavo',
  'આવું': 'aavu',
  'આવી': 'aavi',
  'આવે': 'aave',
  'આવવા': 'aavva',
  'આવવું': 'aavvu',
  'આવવાનું': 'aavvanu',
  'આવીશ': 'aavish',
  'આવશે': 'aavshe',
  'આવ્યો': 'aavyo',
  'આવ્યું': 'aavyu',
  'આવ્યા': 'aavya',
  'આવતો': 'aavto',
  'આવતી': 'aavti',
  'આવતું': 'aavtu',
  'આપ': 'aap',
  'આપો': 'aapo',
  'આપું': 'aapu',
  'આપી': 'aapi',
  'આપે': 'aape',
  'આપવા': 'aapva',
  'આપવું': 'aapvu',
  'આપવાનું': 'aapvanu',
  'આપીશ': 'aapish',
  'આપશે': 'aapshe',
  'આપ્યો': 'aapyo',
  'આપ્યું': 'aapyu',
  'આપ્યા': 'aapya',
  'આપજો': 'aapjo',
  'જા': 'ja',
  'જાઓ': 'jao',
  'જાવ': 'jaav',
  'જાઉં': 'jau',
  'જઈ': 'jai',
  'જાય': 'jay',
  'જવા': 'java',
  'જવું': 'javu',
  'જવાનું': 'javanu',
  'જઈશ': 'jaish',
  'જશે': 'jashe',
  'ગયો': 'gayo',
  'ગઈ': 'gai',
  'ગયા': 'gaya',
  'ગયું': 'gayu',
  'જતો': 'jato',
  'જતી': 'jati',
  'જતું': 'jatu',
  'બોલ': 'bol',
  'બોલો': 'bolo',
  'બોલું': 'bolu',
  'બોલી': 'boli',
  'બોલે': 'bole',
  'બોલવા': 'bolva',
  'બોલવું': 'bolvu',
  'બોલવાનું': 'bolvanu',
  'બોલીશ': 'bolish',
  'બોલશે': 'bolshe',
  'બોલ્યો': 'bolyo',
  'બોલ્યું': 'bolyu',
  'બોલ્યા': 'bolya',
  'કહો': 'kaho',
  'કહે': 'kahe',
  'કહું': 'kahu',
  'કહ્યું': 'kahyu',
  'કહી': 'kahi',
  'કહીશ': 'kahish',
  'કહેશે': 'kaheshe',
  'કહેવું': 'kahevu',
  'કહેવા': 'kaheva',
  'જોઈએ': 'joie',
  'જોવું': 'jovu',
  'જોવાનું': 'jovanu',
  'જોવા': 'jova',
  'જોયું': 'joyu',
  'જોયો': 'joyo',
  'જોઈ': 'joi',
  'જોયા': 'joya',
  'જોઉં': 'jou',
  'જોઈશ': 'joish',
  'જોશે': 'joshe',
  'જુઓ': 'juo',
  'જોજે': 'joje',
  'મળ': 'mal',
  'મળો': 'malo',
  'મળું': 'malu',
  'મળી': 'mali',
  'મળે': 'male',
  'મળીએ': 'malie',
  'મળવા': 'malva',
  'મળવું': 'malvu',
  'મળવાનું': 'malvanu',
  'મળીશ': 'malish',
  'મળશે': 'malshe',
  'મળ્યો': 'malyo',
  'મળ્યું': 'malyu',
  'મળ્યા': 'malya',
  'ચાલ': 'chal',
  'ચાલો': 'chalo',
  'ચાલે': 'chale',
  'ચાલશે': 'chalshe',
  'ચાલવું': 'chalvu',
  'ચાલતું': 'chaltu',
  'બેસ': 'bes',
  'બેસો': 'beso',
  'બેસું': 'besu',
  'બેઠો': 'betho',
  'બેઠી': 'bethi',
  'બેઠા': 'betha',
  'જમ': 'jam',
  'જમો': 'jamo',
  'જમું': 'jamu',
  'જમી': 'jami',
  'જમ્યા': 'jamya',
  'જમ્યો': 'jamyo',
  'જમ્યું': 'jamyu',
  'જમવા': 'jamva',
  'જમવું': 'jamvu',
  'જમવાનું': 'jamvanu',
  'જમીશ': 'jamish',
  'જમશે': 'jamshe',
  'ખા': 'kha',
  'ખાઓ': 'khao',
  'ખાઉં': 'khau',
  'ખાધું': 'khadhu',
  'ખાવા': 'khava',
  'ખાવું': 'khavu',
  'ખાવાનું': 'khavanu',
  'પી': 'pi',
  'પીઓ': 'pio',
  'પીવું': 'pivu',
  'પીવા': 'piva',
  'પીવાનું': 'pivanu',
  'પીધું': 'pidhu',
  'સૂ': 'su',
  'સૂઈ': 'sui',
  'સૂવું': 'suvu',
  'સૂતો': 'suto',
  'સૂતી': 'suti',
  'ઊંઘ': 'ungh',
  'લે': 'le',
  'લો': 'lo',
  'લઉં': 'lau',
  'લઈ': 'lai',
  'લેવા': 'leva',
  'લેવું': 'levu',
  'લેવાનું': 'levanu',
  'લીધું': 'lidhu',
  'લીધો': 'lidho',
  'લીધી': 'lidhi',
  'દે': 'de',
  'દો': 'do',
  'દઈ': 'dai',
  'દેવા': 'deva',
  'દેવું': 'devu',
  'દીધું': 'didhu',
  'રહ્યો': 'rahyo',
  'રહી': 'rahi',
  'રહ્યા': 'rahya',
  'રહ્યું': 'rahyu',
  'રહે': 'rahe',
  'રહેવું': 'rahevu',
  'રહેશે': 'raheshe',
  'રહો': 'raho',
  'થયું': 'thayu',
  'થયો': 'thayo',
  'થયા': 'thaya',
  'થઈ': 'thai',
  'થશે': 'thashe',
  'થાય': 'thay',
  'થવું': 'thavu',
  'થા': 'tha',
  'શકું': 'shaku',
  'શકે': 'shake',
  'શકીએ': 'shakie',
  'શકાય': 'shakay',
  'શક્યો': 'shakyo',
  'શકી': 'shaki',
  'શક્યા': 'shakya',
  'શકશે': 'shakshe',
  'શકતો': 'shakto',
  'શકતી': 'shakti',
  'શકતા': 'shakta',
  'ગમે': 'game',
  'ગમ્યું': 'gamyu',
  'ગમ્યો': 'gamyo',
  'ગમી': 'gami',
  'ગમશે': 'gamshe',
  'ગમતું': 'gamtu',
  'ગમતો': 'gamto',
  'ગમતી': 'gamti',
  'લાગે': 'lage',
  'લાગ્યું': 'lagyu',
  'લાગ્યો': 'lagyo',
  'લાગી': 'lagi',
  'લાગશે': 'lagshe',
  'લગતું': 'lagtu',
  'પડે': 'pade',
  'પડ્યું': 'padyu',
  'પડ્યો': 'padyo',
  'પડી': 'padi',
  'પડશે': 'padshe',
  'પડવું': 'padvu',
  'બનાવો': 'banavo',
  'બનાવું': 'banavu',
  'બનાવી': 'banavi',
  'બનાવ્યું': 'banavyu',
  'બનાવવા': 'banavva',
  'બનાવવું': 'banavvu',
  'બને': 'bane',
  'બન્યું': 'banyu',
  'બનશે': 'banshe',
  'મોકલ': 'mokal',
  'મોકલો': 'moklo',
  'મોકલું': 'moklu',
  'મોકલી': 'mokli',
  'મોકલ્યું': 'moklyu',
  'મોકલ્યો': 'moklyo',
  'મોકલીશ': 'moklish',
  'મોકલશે': 'mokalshe',
  'મોકલવું': 'mokalvu',
  'વાપર': 'vapar',
  'વાપરો': 'vapro',
  'વાપરવા': 'vaparva',
  'વાપરવું': 'vaparvu',
  'વાપર્યું': 'vaparyu',
  'વાપરી': 'vapri',
  'વાંચ': 'vanch',
  'વાંચો': 'vancho',
  'વાંચવું': 'vanchvu',
  'વાંચવાનું': 'vanchvanu',
  'વાંચ્યું': 'vanchyu',
  'લખ': 'lakh',
  'લખો': 'lakho',
  'લખું': 'lakhu',
  'લખી': 'lakhi',
  'લખે': 'lakhe',
  'લખવું': 'lakhvu',
  'લખવાનું': 'lakhvanu',
  'લખ્યું': 'lakhyu',
  'સાંભળ': 'sambhal',
  'સાંભળો': 'sambhalo',
  'સાંભળી': 'sambhli',
  'સાંભળ્યું': 'sambhlyu',
  'સમજ': 'samaj',
  'સમજો': 'samjo',
  'સમજું': 'samju',
  'સમજી': 'samji',
  'સમજાયું': 'samjayu',
  'સમજાય': 'samjay',
  'સમજવું': 'samajvu',
  'સમજાવો': 'samjavo',
  'બતાવ': 'batav',
  'બતાવો': 'batavo',
  'બતાવી': 'batavi',
  'બતાવ્યું': 'batavyu',
  'બતાવજે': 'batavje',
  'પૂછ': 'puch',
  'પૂછો': 'pucho',
  'પૂછું': 'puchu',
  'પૂછે': 'puche',
  'પૂછી': 'puchi',
  'પૂછ્યું': 'puchyu',
  'પૂછવું': 'puchvu',
  'રાખ': 'rakh',
  'રાખો': 'rakho',
  'રાખું': 'rakhu',
  'રાખી': 'rakhi',
  'રાખ્યું': 'rakhyu',
  'રાખવું': 'rakhvu',
  'રાખજે': 'rakhje',
  'ભૂલ': 'bhul',
  'ભૂલી': 'bhuli',
  'ભૂલ્યો': 'bhulyo',
  'ભૂલ્યું': 'bhulyu',
  'ભૂલશો': 'bhulsho',
  'ભૂલવું': 'bhulvu',
  'વિચાર': 'vichar',
  'વિચારું': 'vicharu',
  'વિચારે': 'vichare',
  'વિચાર્યું': 'vicharyu',
  'વિચારો': 'vicharo',
  'સુધારો': 'sudharo',
  'સુધાર્યું': 'sudharyu',
  'સુધર્યું': 'sudhryu',
  'બગડ્યું': 'bagdyu',
  'પહોંચી': 'pahonchi',
  'પહોંચ્યો': 'pahonchyo',
  'પહોંચ્યા': 'pahonchya',
  'પહોંચું': 'pahonchu',
  'પહોંચીશ': 'pahonchish',
  'પહોંચશે': 'pahonchshe',

  // Feelings, life, time, people, places
  'ખુશ': 'khush',
  'ખુશી': 'khushi',
  'દુઃખ': 'dukh',
  'દુખી': 'dukhi',
  'તકલીફ': 'taklif',
  'પરેશાન': 'pareshan',
  'થાક': 'thak',
  'થાકી': 'thaki',
  'થાક્યો': 'thakyo',
  'ભૂખ': 'bhukh',
  'તરસ': 'taras',
  'ચિંતા': 'chinta',
  'પ્રેમ': 'prem',
  'યાદ': 'yaad',
  'ગુસ્સો': 'gusso',
  'ડર': 'dar',
  'આનંદ': 'anand',
  'શાંતિ': 'shanti',
  'સપનું': 'sapnu',
  'જવાબ': 'javab',
  'સવાલ': 'saval',
  'ખબર': 'khabar',
  'સમાચાર': 'samachar',
  'વાત': 'vaat',
  'વાતો': 'vaato',
  'વાતચીત': 'vaatchit',
  'નામ': 'naam',
  'કામ': 'kaam',
  'કામકાજ': 'kaamkaaj',
  'મદદ': 'madad',
  'જરૂર': 'jarur',
  'જરૂરી': 'jaruri',
  'ખાસ': 'khaas',
  'પૈસા': 'paisa',
  'રસ્તો': 'rasto',
  'સમય': 'samay',
  'કલાક': 'kalak',
  'મિનિટ': 'minit',
  'સેકન્ડ': 'second',
  'આજે': 'aaje',
  'કાલે': 'kale',
  'ગઈકાલે': 'gaikale',
  'પરમદિવસે': 'paramdivse',
  'સવાર': 'savar',
  'સવારે': 'savare',
  'બપોર': 'bapor',
  'બપોરે': 'bapore',
  'સાંજ': 'sanj',
  'સાંજે': 'sanje',
  'રાત': 'raat',
  'રાત્રે': 'ratre',
  'રાત્રિ': 'ratri',
  'દિવસ': 'divas',
  'વર્ષ': 'varsh',
  'મહિનો': 'mahino',
  'અઠવાડિયું': 'athvadiyu',
  'રવિવાર': 'ravivar',
  'સોમવાર': 'somvar',
  'મંગળવાર': 'mangalvar',
  'બુધવાર': 'budhvar',
  'ગુરુવાર': 'guruvar',
  'શુક્રવાર': 'shukravar',
  'શનિવાર': 'shanivar',
  'નવું': 'navu',
  'જૂનું': 'junu',
  'મોટું': 'motu',
  'નાનું': 'nanu',
  'લાંબું': 'lambu',
  'ટૂંકું': 'tunku',

  // Family & people
  'ભાઈ': 'bhai',
  'બહેન': 'bahen',
  'બેન': 'ben',
  'મિત્ર': 'mitra',
  'દોસ્ત': 'dost',
  'મમ્મી': 'mummy',
  'પપ્પા': 'pappa',
  'દાદા': 'dada',
  'દાદી': 'dadi',
  'નાના': 'nana',
  'નાની': 'nani',
  'કાકા': 'kaka',
  'કાકી': 'kaki',
  'મામા': 'mama',
  'મામી': 'mami',
  'ફોઈ': 'foi',
  'માસી': 'masi',
  'લગ્ન': 'lagna',
  'જન્મદિવસ': 'janmadivas',

  // Places & daily things
  'ઘર': 'ghar',
  'ઘરે': 'ghare',
  'ઓફિસ': 'office',
  'ફોન': 'phone',
  'મેસેજ': 'message',
  'મંદિર': 'mandir',
  'શાળા': 'shala',
  'સ્કૂલ': 'school',
  'કોલેજ': 'college',
  'બજાર': 'bajar',
  'દુકાન': 'dukan',
  'ગાડી': 'gadi',
  'ટ્રેન': 'train',
  'હોસ્પિટલ': 'hospital',
  'ગુજરાતી': 'gujarati',
  'ગુજરાત': 'gujarat',
  'અમદાવાદ': 'ahmedabad',
  'સુરત': 'surat',
  'વડોદરા': 'vadodara',
  'રાજકોટ': 'rajkot',
  'ભાવનગર': 'bhavnagar',
  'જામનગર': 'jamnagar',
  'દિવાળી': 'diwali',
  'ઉત્તરાયણ': 'uttarayan',
  'નવરાત્રી': 'navratri',
  'ગરબા': 'garba',
  'હોળી': 'holi',
  'રક્ષાબંધન': 'rakshabandhan',

  // Food & drinks (super common in Gujarati chats!)
  'પાણી': 'pani',
  'ચા': 'cha',
  'કોફી': 'coffee',
  'દૂધ': 'dudh',
  'નાસ્તો': 'nasto',
  'રોટલી': 'rotli',
  'શાક': 'shak',
  'દાળ': 'dal',
  'ભાત': 'bhat',
  'ખીચડી': 'khichdi',
  'ઢોકળા': 'dhokla',
  'ફાફડા': 'fafda',
  'જલેબી': 'jalebi',
  'થેપલા': 'thepla',
  'ખમણ': 'khaman',
  'ગાંઠિયા': 'ganthiya',
  'સમોસા': 'samosa',
  'પાણીપુરી': 'panipuri',
  'મીઠાઈ': 'mithai',

  // Numbers
  'એક': 'ek',
  'બે': 'be',
  'ત્રણ': 'tran',
  'ચાર': 'char',
  'પાંચ': 'panch',
  'છ': 'chha',
  'સાત': 'saat',
  'આઠ': 'aath',
  'નવ': 'nav',
  'દસ': 'das',
  'સો': 'so',
  'હજાર': 'hajar',

  // Everyday English loanwords commonly typed in Gujarati script
  'ફ્યુચર': 'future',
  'ફયુચર': 'future',
  'ફ્યૂચર': 'future',
  'ફયૂચર': 'future',
  'ફિયુચર': 'future',
  'ફીયુચર': 'future',
  'ફિયૂચર': 'future',
  'મોબાઈલ': 'mobile',
  'મોબાઇલ': 'mobile',
  'વિડિયો': 'video',
  'વિડિઓ': 'video',
  'ફોટો': 'photo',
  'સિસ્ટમ': 'system',
  'ફ્રેન્ડ': 'friend',
  'ફ્રેન્ડ્સ': 'friends',
  'કંપની': 'company',
  'સિક્યુરિટી': 'security',
  'અપડેટ': 'update',
  'ઓપ્શન': 'option',
  'ટેન્શન': 'tension',
  'પોઝિશન': 'position',
  'લોકેશન': 'location',
  'કનેક્શન': 'connection',
  'ઇન્ફોર્મેશન': 'information',
  'એપ્લિકેશન': 'application',
  'ઇન્ટરનેટ': 'internet',
  'ઓનલાઈન': 'online',
  'ઓનલાઇન': 'online',
  'ઓફલાઈન': 'offline',
  'ઓફલાઇન': 'offline',
  'પ્રોબ્લેમ': 'problem',
  'સોલ્યુશન': 'solution',
  'પ્લાન': 'plan',
  'ટાઈમ': 'time',
  'ટાઇમ': 'time',
  'મીટિંગ': 'meeting',
  'મિટિંગ': 'meeting',
  'બિઝનેસ': 'business',
  'માર્કેટ': 'market',
  'બજેટ': 'budget',
  'પેમેન્ટ': 'payment',
  'એકાઉન્ટ': 'account',
  'પાસવર્ડ': 'password',
  'નંબર': 'number',
  'સ્પેલિંગ': 'spelling',
  'ઇંગ્લિશ': 'english',
  'કીબોર્ડ': 'keyboard',
  'ડાઉનલોડ': 'download',
  'અપલોડ': 'upload',
  'સેટિંગ': 'setting',
  'સેટિંગ્સ': 'settings',
  'ફાઈલ': 'file',
  'ફાઇલ': 'file',
  'લિંક': 'link',
  'સ્ટેટસ': 'status',
  'ગ્રુપ': 'group',
  'પ્રોફાઈલ': 'profile',
  'પ્રોફાઇલ': 'profile',
  'નોટિફિકેશન': 'notification',
  'રિપ્લાય': 'reply',
  'કોલ': 'call',
  'ચેક': 'check',
  'ઓર્ડર': 'order',
  'ડિલિવરી': 'delivery',
  'સર્વિસ': 'service',
  'સપોર્ટ': 'support',
  'હેલ્પ': 'help',
  'થેંક્સ': 'thanks',
  'વેલકમ': 'welcome',
  'બર્થડે': 'birthday',
  'પાર્ટી': 'party',
  'ફેમિલી': 'family',
  'ડોક્ટર': 'doctor',
  'એન્જિનિયર': 'engineer',
  'સ્ટુડન્ટ': 'student',
  'ટીચર': 'teacher',
  'એક્ઝામ': 'exam',
  'રિઝલ્ટ': 'result',
  'જોબ': 'job',
  'સેલેરી': 'salary',
  'ઓફર': 'offer',
  'શોપિંગ': 'shopping',
  'ટિકિટ': 'ticket',
  'હોટલ': 'hotel',
  'રેસ્ટોરન્ટ': 'restaurant',
  'ફૂડ': 'food',
  'પિઝા': 'pizza',
  'બર્ગર': 'burger',
  'આઈસ્ક્રીમ': 'icecream',
  'આઇસ્ક્રીમ': 'icecream',
  'મ્યુઝિક': 'music',
  'મૂવી': 'movie',
  'ગેમ': 'game',
  'ક્રિકેટ': 'cricket',
  'મેચ': 'match',
  'ટીમ': 'team',
  'લેપટોપ': 'laptop',
  'કમ્પ્યુટર': 'computer',
  'બેટરી': 'battery',
  'ચાર્જર': 'charger',
  'કેમેરા': 'camera',
  'સ્ક્રીન': 'screen',
  'બટન': 'button',
  'ચેટ': 'chat',
  'વોટ્સએપ': 'whatsapp',
  'ઇન્સ્ટાગ્રામ': 'instagram',
  'યુટ્યુબ': 'youtube',
  'ગૂગલ': 'google',
  'ફેસબુક': 'facebook',
  'મેઈલ': 'mail',
  'મેઇલ': 'mail',
  'ઈમેઈલ': 'email',
  'ઇમેઇલ': 'email',
  'સર': 'sir',
  'મેડમ': 'madam',
  'બોસ': 'boss',
  'ક્લાયન્ટ': 'client',
  'પ્રોજેક્ટ': 'project',
  'રિપોર્ટ': 'report',
  'ડેટા': 'data',
  'એરર': 'error',
  'ચેન્જ': 'change',
  'સ્ટાર્ટ': 'start',
  'સ્ટોપ': 'stop',
  'ઓપન': 'open',
  'ક્લોઝ': 'close',
  'સેવ': 'save',
  'ડિલીટ': 'delete',
  'એડિટ': 'edit',
  'શેર': 'share',
  'કોપી': 'copy',
  'પેસ્ટ': 'paste',
  'સેન્ડ': 'send',
  'રિસીવ': 'receive',
  'ટેસ્ટ': 'test',
  'લેવલ': 'level',
  'ક્વોલિટી': 'quality',
  'એડ્રેસ': 'address',
  'સિટી': 'city',
  'રોડ': 'road',
  'કાર': 'car',
  'બાઈક': 'bike',
  'બાઇક': 'bike',
  'ફ્લાઈટ': 'flight',
  'ફ્લાઇટ': 'flight',
  'એરપોર્ટ': 'airport',
  'રેડી': 'ready',
  'બિઝી': 'busy',
  'ફ્રી': 'free',
  'લેટ': 'late',
  'ફાસ્ટ': 'fast',
  'સ્લો': 'slow',
  'ન્યુ': 'new',
  'ન્યૂ': 'new',
  'ઓલ્ડ': 'old',
  'સ્માર્ટ': 'smart',
  'બેસ્ટ': 'best',
  'ગ્રેટ': 'great',
  'નાઈસ': 'nice',
  'નાઇસ': 'nice',
  'સુપર': 'super',
  'સિમ્પલ': 'simple',
  'ડિફરન્ટ': 'different',
  'સેમ': 'same',
  'સ્પેશિયલ': 'special',
  'નોર્મલ': 'normal',
  'ફાઈનલ': 'final',
  'ફાઇનલ': 'final',
  'ઓફિશિયલ': 'official',
  'એક્સ્ટ્રા': 'extra',
  'નેક્સ્ટ': 'next',
  'લાસ્ટ': 'last',
  'ફર્સ્ટ': 'first',
  'પર્સનલ': 'personal',
  'પબ્લિક': 'public',
  'પ્રાઈવેટ': 'private',
  'પ્રાઇવેટ': 'private',
  'રિયલ': 'real',
  'ફેક': 'fake',
  'ડાયરેક્ટ': 'direct',
  'ટ્રાય': 'try',
  'વેઈટ': 'wait',
  'વેઇટ': 'wait',
  'ફીલ': 'feel',
  'લવ': 'love',
  'લાઈક': 'like',
  'લાઇક': 'like',
  'મિસ': 'miss',
  'હોપ': 'hope',
  'શોર': 'sure',
  'સીરિયસ': 'serious',
  'હેપ્પી': 'happy',

  // Complex conjuncts & Sanskrit orthography words
  'દ્વારકા': 'dwarka',
  'શૃંગાર': 'shringar',
  'પરીક્ષા': 'pariksha',
  'દ્રાક્ષ': 'draksh',
  'દ્રવ્ય': 'dravya',
  'સમુદ્ર': 'samudra',
  'ઋષિ': 'rushi',
  'ઋતુ': 'rutu',
  'ઋણ': 'run',
  'શૃંખલા': 'shrunkhla',
  'કૃપા': 'krupa',
  'હૃદય': 'hruday',
  'દૃષ્ટિ': 'drashti',
  'વૃક્ષ': 'vruksh',
  'મૃત્યુ': 'mrutyu',
  'ગૃહ': 'gruh',
  'પૃથ્વી': 'pruthvi',
  'વિદ્યાર્થી': 'vidyarthi',
  'વિદ્યા': 'vidya',
  'પ્રાર્થના': 'prarthana',
  'સ્વતંત્ર': 'swatantra',
  'સંસ્કૃતિ': 'sanskruti',
  'આશ્ચર્ય': 'ashcharya',
  'શ્રદ્ધા': 'shraddha',
  'શ્રેષ્ઠ': 'shreshtha',
  'ક્ષમા': 'kshama',
  'ક્ષેત્ર': 'kshetra',
  'જ્ઞાન': 'gyan',
  'વિજ્ઞાન': 'vigyan',
  'ચંદ્ર': 'chandra',
  'નરેન્દ્ર': 'narendra',
  'રાજેન્દ્ર': 'rajendra',
  'પવિત્ર': 'pavitra',
  'ચિત્ર': 'chitra',
  'સૂત્ર': 'sutra',
  'રાષ્ટ્ર': 'rashtra',
  'મહારાષ્ટ્ર': 'maharashtra',
  'સ્વાસ્થ્ય': 'swasthya',
  'અધ્યક્ષ': 'adhyaksh',
  'વિશ્વાસ': 'vishwas',
  'પ્રયાસ': 'prayas',
  'લક્ષ્ય': 'lakshya',
  'રક્ષા': 'raksha',
  'શિક્ષા': 'shiksha',
  'દીક્ષા': 'diksha',
  'ઈશ્વર': 'ishwar',
  'ભવિષ્ય': 'bhavishya',
  'સત્ય': 'satya',
  'ધર્મ': 'dharm',
  'કર્મ': 'karm',
  'પર્વત': 'parvat',
  'દર્શન': 'darshan',
  'સંપૂર્ણ': 'sampurna',
};

export const DETAILED_DICTIONARY: Record<string, string> = {
  ...CASUAL_DICTIONARY,
  'છો': 'chho',
  'છે': 'chhe',
  'છું': 'chhun',
  'હું': 'hun',
  'શું': 'shun',
  'ક્યાં': 'kyaan',
  'મજામાં': 'majaamaa',
  'સારું': 'saarun',
  'હા': 'haa',
  'ના': 'naa',
  'આભાર': 'aabhaar',
  'આવજો': 'aavjo',
  'આજે': 'aaje',
  'આપણે': 'aapne',
  'આવો': 'aavo',
  'આવ્યો': 'aavyo',
  'આવી': 'aavi',
  'આવ્યા': 'aavyaa',
  'કામ': 'kaam',
  'નામ': 'naam',
  'વાત': 'vaat',
  'પાણી': 'paani',
  'ચા': 'chaa',
  'મારું': 'maarun',
  'તારું': 'taarun',
  'તમારું': 'tamaarun',
  'ભાઈ': 'bhaai',
  'સાથે': 'saathe',
  'પાસે': 'paase',
  'માટે': 'maate',
  'પછી': 'pachhi',
  'ખૂબ': 'khoob',
  'બધું': 'badhun',
  'થોડું': 'thodun',
  'ઓછું': 'ochhun',
  'બીજું': 'bijun',
  'સાચું': 'saachun',
  'ખોટું': 'khotun',
  'કેટલું': 'ketlun',
  'જમવાનું': 'jamvaanun',
  'કરવું': 'karvun',
  'કર્યું': 'karyun',
  'જવું': 'javun',
  'હતું': 'hatun',
  'થયું': 'thayun',
  'ઘણું': 'ghanun',
  'સરખું': 'sarkhun',
  'હમણાં': 'hamnaan',
  'બોલવું': 'bolvun',
  'સમજવું': 'samajvun',
  'શુભેચ્છા': 'shubhechchha',
};

function isGujaratiChar(ch: string): boolean {
  const code = ch.charCodeAt(0);
  return code >= 0x0a80 && code <= 0x0aff;
}

function isConsonant(ch: string): boolean {
  return Object.prototype.hasOwnProperty.call(CONSONANTS, ch);
}

function isMatra(ch: string): boolean {
  return Object.prototype.hasOwnProperty.call(MATRAS, ch);
}

function isIndependentVowel(ch: string): boolean {
  return Object.prototype.hasOwnProperty.call(INDEPENDENT_VOWELS, ch);
}

interface SyllableUnit {
  text: string;
  isConsonant: boolean;
  isConjunct: boolean;
  hasExplicitVowel: boolean;
  hasTrailingVirama: boolean;
  hasAnusvara: boolean;
  isDigitOrOther: boolean;
  originalChar: string;
  nextConsonant?: string;
}

/**
 * Full rule-based Gujarati -> Romanized Gujlish engine using proper
 * Gujarati/Indo-Aryan Ohala schwa deletion (right-to-left aware so
 * સરખું -> sarkhu, કરવા -> karva, ગમતું -> gamtu, તકલીફ -> taklif,
 * અઠવાડિયું -> athvadiyu, લગ્ન -> lagna, મિત્ર -> mitra).
 */
function transliterateWordAlgorithmic(word: string, style: SpellingStyle): string {
  const consonantMap = style === 'detailed' ? CONSONANTS_DETAILED : CONSONANTS;
  const matraMap = style === 'detailed' ? MATRAS_DETAILED : MATRAS;
  const vowelMap = style === 'detailed' ? INDEPENDENT_VOWELS_DETAILED : INDEPENDENT_VOWELS;

  const chars = Array.from(word);
  const units: SyllableUnit[] = [];

  for (let i = 0; i < chars.length; i++) {
    const ch = chars[i];
    const next = chars[i + 1];
    const next2 = chars[i + 2];

    if (DIGITS[ch]) {
      units.push({
        text: DIGITS[ch],
        isConsonant: false,
        isConjunct: false,
        hasExplicitVowel: false,
        hasTrailingVirama: false,
        hasAnusvara: false,
        isDigitOrOther: true,
        originalChar: ch,
      });
      continue;
    }

    if (ch === DANDA || ch === DOUBLE_DANDA) {
      units.push({
        text: '.',
        isConsonant: false,
        isConjunct: false,
        hasExplicitVowel: false,
        hasTrailingVirama: false,
        hasAnusvara: false,
        isDigitOrOther: true,
        originalChar: ch,
      });
      continue;
    }

    if (ch === VIRAMA || ch === NUKTA) {
      continue;
    }

    if (ch === VISARGA) {
      // Soft visarga: skip inside દુઃખ style words unless at end
      if (i === chars.length - 1) {
        units.push({
          text: 'h',
          isConsonant: false,
          isConjunct: false,
          hasExplicitVowel: false,
          hasTrailingVirama: false,
          hasAnusvara: false,
          isDigitOrOther: true,
          originalChar: ch,
        });
      }
      continue;
    }

    if (ch === ANUSVARA || ch === CHANDRABINDU) {
      if (units.length > 0) {
        units[units.length - 1].hasAnusvara = true;
      }
      continue;
    }

    if (isIndependentVowel(ch)) {
      units.push({
        text: vowelMap[ch],
        isConsonant: false,
        isConjunct: false,
        hasExplicitVowel: true,
        hasTrailingVirama: false,
        hasAnusvara: false,
        isDigitOrOther: false,
        originalChar: ch,
      });
      continue;
    }

    // Special natural conjuncts: ક્ષ, જ્ઞ, ચ્છ
    if (ch === '\u0A95' && next === VIRAMA && next2 === '\u0AB7') {
      units.push({
        text: 'ksh',
        isConsonant: true,
        isConjunct: true,
        hasExplicitVowel: false,
        hasTrailingVirama: false,
        hasAnusvara: false,
        isDigitOrOther: false,
        originalChar: ch,
      });
      i += 2;
      if (chars[i + 1] === VIRAMA) {
        units[units.length - 1].hasTrailingVirama = true;
        i++;
      } else if (chars[i + 1] && isMatra(chars[i + 1])) {
        units[units.length - 1].text += matraMap[chars[i + 1]];
        units[units.length - 1].hasExplicitVowel = true;
        i++;
      }
      continue;
    }

    if (ch === '\u0A9C' && next === VIRAMA && next2 === '\u0A9E') {
      units.push({
        text: style === 'detailed' ? 'gn' : 'gy',
        isConsonant: true,
        isConjunct: true,
        hasExplicitVowel: false,
        hasTrailingVirama: false,
        hasAnusvara: false,
        isDigitOrOther: false,
        originalChar: ch,
      });
      i += 2;
      if (chars[i + 1] === VIRAMA) {
        units[units.length - 1].hasTrailingVirama = true;
        i++;
      } else if (chars[i + 1] && isMatra(chars[i + 1])) {
        units[units.length - 1].text += matraMap[chars[i + 1]];
        units[units.length - 1].hasExplicitVowel = true;
        i++;
      }
      continue;
    }

    // ચ્છ -> chh (instead of chchh!)
    if (ch === '\u0A9A' && next === VIRAMA && next2 === '\u0A9B') {
      units.push({
        text: style === 'detailed' ? 'chchh' : 'chh',
        isConsonant: true,
        isConjunct: true,
        hasExplicitVowel: false,
        hasTrailingVirama: false,
        hasAnusvara: false,
        isDigitOrOther: false,
        originalChar: ch,
      });
      i += 2;
      if (chars[i + 1] === VIRAMA) {
        units[units.length - 1].hasTrailingVirama = true;
        i++;
      } else if (chars[i + 1] && isMatra(chars[i + 1])) {
        units[units.length - 1].text += matraMap[chars[i + 1]];
        units[units.length - 1].hasExplicitVowel = true;
        i++;
      }
      continue;
    }

    // Complex conjuncts: દ્ર -> dr, દ્વ -> dw/dv, ત્ર -> tr, શ્ર -> shr
    if (
      next === VIRAMA &&
      ((ch === '\u0AA6' && (next2 === '\u0AB0' || next2 === '\u0AB5')) ||
        (ch === '\u0AA4' && next2 === '\u0AB0') ||
        (ch === '\u0AB6' && next2 === '\u0AB0'))
    ) {
      let conjText = 'tr';
      if (ch === '\u0AA6' && next2 === '\u0AB0') conjText = 'dr';
      else if (ch === '\u0AA6' && next2 === '\u0AB5') {
        conjText = style === 'detailed' ? 'dv' : 'dw';
      } else if (ch === '\u0AB6' && next2 === '\u0AB0') conjText = 'shr';

      units.push({
        text: conjText,
        isConsonant: true,
        isConjunct: true,
        hasExplicitVowel: false,
        hasTrailingVirama: false,
        hasAnusvara: false,
        isDigitOrOther: false,
        originalChar: ch,
      });
      i += 2;
      if (chars[i + 1] === VIRAMA) {
        units[units.length - 1].hasTrailingVirama = true;
        i++;
      } else if (chars[i + 1] && isMatra(chars[i + 1])) {
        units[units.length - 1].text += matraMap[chars[i + 1]];
        units[units.length - 1].hasExplicitVowel = true;
        i++;
      }
      continue;
    }

    if (isConsonant(ch)) {
      let roman = consonantMap[ch];
      let j = i + 1;
      if (chars[j] === NUKTA) {
        if (ch === '\u0A9C') roman = 'z';
        else if (ch === '\u0AAB') roman = 'f';
        j++;
      }

      const unit: SyllableUnit = {
        text: roman,
        isConsonant: true,
        isConjunct: false,
        hasExplicitVowel: false,
        hasTrailingVirama: false,
        hasAnusvara: false,
        isDigitOrOther: false,
        originalChar: ch,
      };

      if (chars[j] === VIRAMA) {
        unit.hasTrailingVirama = true;
        i = j;
      } else if (chars[j] && isMatra(chars[j])) {
        unit.text += matraMap[chars[j]];
        unit.hasExplicitVowel = true;
        i = j;
      } else {
        i = j - 1;
      }
      units.push(unit);
      continue;
    }

    if (isMatra(ch)) {
      if (units.length > 0 && !units[units.length - 1].hasExplicitVowel) {
        units[units.length - 1].text += matraMap[ch];
        units[units.length - 1].hasExplicitVowel = true;
      } else {
        units.push({
          text: matraMap[ch],
          isConsonant: false,
          isConjunct: false,
          hasExplicitVowel: true,
          hasTrailingVirama: false,
          hasAnusvara: false,
          isDigitOrOther: false,
          originalChar: ch,
        });
      }
      continue;
    }

    units.push({
      text: ch,
      isConsonant: false,
      isConjunct: false,
      hasExplicitVowel: false,
      hasTrailingVirama: false,
      hasAnusvara: false,
      isDigitOrOther: true,
      originalChar: ch,
    });
  }

  // Decide inherent 'a' for each bare consonant (right-to-left Ohala schwa deletion)
  const keepSchwa = new Array<boolean>(units.length).fill(false);
  const letterCount = units.filter((u) => !u.isDigitOrOther).length;

  for (let i = units.length - 1; i >= 0; i--) {
    const u = units[i];
    if (!u.isConsonant || u.hasExplicitVowel || u.hasTrailingVirama) continue;

    // Single consonant word (e.g. ક -> ka) always keeps 'a'
    if (letterCount === 1) {
      keepSchwa[i] = true;
      continue;
    }

    const prev = units[i - 1];
    const next = units[i + 1];

    // If anusvara sits directly on this bare consonant (e.g., પંખ -> pankh, રંગ -> rang), keep 'a'
    if (u.hasAnusvara) {
      keepSchwa[i] = true;
      continue;
    }

    // Final consonant: drop schwa EXCEPT when preceded by a half-consonant cluster (e.g. લગ્ન -> lagna, મિત્ર -> mitra)
    if (!next || next.isDigitOrOther) {
      if ((prev && prev.hasTrailingVirama) || u.isConjunct) {
        keepSchwa[i] = true;
      } else {
        keepSchwa[i] = false;
      }
      continue;
    }

    // Medial/initial bare consonant: check if next syllable has a vowel (explicit OR kept inherent 'a')
    const prevIsCluster = prev && prev.hasTrailingVirama;
    const prevHasVowel =
      prev && !prev.isDigitOrOther && (prev.hasExplicitVowel || (!prev.hasTrailingVirama && prev.isConsonant));
    const nextHasVowel = next.hasExplicitVowel || keepSchwa[i + 1];

    if (!prev || prevIsCluster) {
      // Word-initial or post-cluster bare consonant always keeps 'a' (e.g., કર -> kar, પ્રથમ -> pratham)
      keepSchwa[i] = true;
    } else if (prevHasVowel && nextHasVowel && !next.hasTrailingVirama) {
      // Ohala medial schwa deletion! (સરખું -> sarkhu, કરવા -> karva, ગમતું -> gamtu, તકલીફ -> taklif)
      keepSchwa[i] = false;
    } else {
      keepSchwa[i] = true;
    }
  }

  // Assemble output string with context-aware anusvara
  let out = '';
  for (let i = 0; i < units.length; i++) {
    const u = units[i];
    out += u.text;
    if (u.isConsonant && !u.hasExplicitVowel && !u.hasTrailingVirama && keepSchwa[i]) {
      out += 'a';
    }
    if (u.hasAnusvara) {
      const next = units[i + 1];
      const isEnd = !next || next.isDigitOrOther;
      if (isEnd) {
        if (style === 'detailed') {
          out += 'n';
        }
        // In casual Gujlish, trailing anusvara on verbs/pronouns is soft/silent (હું -> hu, સરખું -> sarkhu)
      } else if (next.isConsonant && NASAL_CONSONANTS.has(next.originalChar)) {
        // Avoid doubled nasal like હંમેશા -> hammesha
      } else if (next.isConsonant && LABIAL_CONSONANTS.has(next.originalChar)) {
        out += 'm';
      } else {
        out += 'n';
      }
    }
  }

  return out;
}

function transliterateGujaratiWord(word: string, options: TransliterationOptions): string {
  const custom = options.customDictionary[word];
  if (custom) return custom;

  const baseDict = options.spellingStyle === 'detailed' ? DETAILED_DICTIONARY : CASUAL_DICTIONARY;
  if (baseDict[word]) return baseDict[word];

  const cleaned = word.replace(/[\u200C\u200D]/g, '');
  if (options.customDictionary[cleaned]) return options.customDictionary[cleaned];
  if (baseDict[cleaned]) return baseDict[cleaned];

  return transliterateWordAlgorithmic(cleaned, options.spellingStyle);
}

function applyCasing(text: string, mode: CasingMode): string {
  if (!text) return '';
  switch (mode) {
    case 'lower':
      return text.toLowerCase();
    case 'upper':
      return text.toUpperCase();
    case 'title':
      return text.replace(/\b([a-z])/g, (m) => m.toUpperCase());
    case 'spaced':
      return text
        .toUpperCase()
        .split(/(\s+)/)
        .map((part) => {
          if (/^\s+$/.test(part)) return '   ';
          return Array.from(part).join(' ');
        })
        .join('');
    case 'sentence':
    default:
      return text
        .toLowerCase()
        .replace(/(^\s*[a-z])|([.!?।]\s+[a-z])|(\n\s*[a-z])/g, (m) => m.toUpperCase());
  }
}

export function transliterateGujaratiToGujlish(
  input: string,
  options: TransliterationOptions
): string {
  if (!input) return '';

  const segments = input.match(/[\u0A80-\u0AFF]+|[^\u0A80-\u0AFF]+/g) || [];
  const raw = segments
    .map((seg) => {
      if (isGujaratiChar(seg[0])) {
        return transliterateGujaratiWord(seg, options);
      }
      return seg.replace(/\u0964/g, '.').replace(/\u0965/g, '.');
    })
    .join('');

  return applyCasing(raw, options.casing);
}

/**
 * Returns 1–3 alternate natural Gujlish spellings for the active Gujarati word
 * so users can tap to swap spellings in one tap (e.g., cho <-> chho, bahu <-> bau).
 */
export function getWordAlternates(
  guWord: string,
  currentRoman: string,
  options: TransliterationOptions
): string[] {
  if (!guWord || !isGujaratiChar(guWord[0])) return [];
  const alts = new Set<string>();

  const otherStyle: SpellingStyle = options.spellingStyle === 'casual' ? 'detailed' : 'casual';
  const other = transliterateGujaratiWord(guWord, { ...options, spellingStyle: otherStyle, customDictionary: {} });
  if (other && other.toLowerCase() !== currentRoman.toLowerCase()) {
    alts.add(other);
  }

  const POPULAR_ALTS: Record<string, string[]> = {
    'છો': ['chho', 'cho'],
    'છે': ['chhe', 'che'],
    'છું': ['chhu', 'chhun', 'chu'],
    'હું': ['hun', 'hoon', 'hu'],
    'શું': ['su', 'shu', 'shun'],
    'બહુ': ['bau', 'bov', 'bahu'],
    'જોઈએ': ['joye', 'joie'],
    'માં': ['ma', 'mah', 'maa'],
    'મજામાં': ['majaamaa', 'majamaa'],
    'આમાં': ['ama', 'aama'],
    'આને': ['ane', 'aane'],
    'કરવા': ['karwa', 'karva'],
    'સારું': ['saaru', 'saru'],
    'નથી': ['nathee', 'nathi'],
    'ખૂબ': ['khoob', 'khub'],
    'આભાર': ['abhar', 'aabhar'],
    'આવજો': ['avjo', 'aavjo'],
    'આવું': ['avu', 'aavun'],
    'જાઉં': ['jaaun', 'jau'],
    'સરખું': ['sarkhun', 'sarkhu'],
    'કેમ': ['km', 'kem'],
    'હંમેશા': ['hamesha', 'hammesha'],
    'શુભેચ્છા': ['shubhechchha', 'shubhechha'],
    'લગ્ન': ['lagna', 'lagn'],
    'ફ્યુચર': ['fyuchar', 'future'],
    'ફયુચર': ['fyuchar', 'future'],
    'ફ્યૂચર': ['fyuchar', 'future'],
    'ફિયુચર': ['fiyuchar', 'future'],
    'ફીયુચર': ['fiyuchar', 'future'],
    'ઓપ્શન': ['opshan', 'option'],
    'ટેન્શન': ['tenshan', 'tension'],
    'મોબાઈલ': ['mobail', 'mobile'],
    'મોબાઇલ': ['mobail', 'mobile'],
    'સિસ્ટમ': ['sistam', 'system'],
    'સ્પેલિંગ': ['speling', 'spelling'],
    'વિડિયો': ['vidiyo', 'video'],
    'બસ': ['bus', 'bas'],
    'દ્વારકા': ['dvarka', 'dwarka'],
    'શૃંગાર': ['shungar', 'shrungar', 'shringar'],
    'પરીક્ષા': ['pareeksha', 'pariksha'],
    'દ્રાક્ષ': ['draksha', 'draksh'],
    'ઋષિ': ['rishi', 'rushi'],
    'ઋતુ': ['ritu', 'rutu'],
    'કૃષ્ણ': ['krushna', 'krishna'],
  };

  for (const cand of POPULAR_ALTS[guWord] || []) {
    if (cand.toLowerCase() !== currentRoman.toLowerCase()) {
      alts.add(cand);
    }
  }

  if (options.customDictionary[guWord]) {
    const builtIn = transliterateGujaratiWord(guWord, { ...options, customDictionary: {} });
    if (builtIn && builtIn.toLowerCase() !== currentRoman.toLowerCase()) {
      alts.add(builtIn);
    }
  }

  return Array.from(alts).slice(0, 3);
}

export interface OrthographyCorrection {
  suggested: string;
  roman: string;
  reason: string;
}

/**
 * Common Gujarati spelling & conjunct mistakes mapped to the standard form
 * (long/short vowels, complex conjuncts like દ્વા / દ્રા / શૃ / ક્ષ, and Sanskrit ઋ).
 */
export const ORTHOGRAPHY_CORRECTIONS: Record<string, { suggested: string; roman: string; reason: string }> = {
  'પરિક્ષા': { suggested: 'પરીક્ષા', roman: 'pariksha', reason: 'દીર્ઘ ી' },
  'પરિક્શા': { suggested: 'પરીક્ષા', roman: 'pariksha', reason: 'ક્ષ જોડાક્ષર' },
  'પરીક્શા': { suggested: 'પરીક્ષા', roman: 'pariksha', reason: 'ક્ષ જોડાક્ષર' },
  'દવારકા': { suggested: 'દ્વારકા', roman: 'dwarka', reason: 'દ્વા જોડાક્ષર' },
  'દ્વાર્કા': { suggested: 'દ્વારકા', roman: 'dwarka', reason: 'દ્વારકા જોડણી' },
  'દ્વરકા': { suggested: 'દ્વારકા', roman: 'dwarka', reason: 'દ્વા કાનો' },
  'શ્રીંગાર': { suggested: 'શૃંગાર', roman: 'shringar', reason: 'શૃ માત્રા' },
  'શ્રુંગાર': { suggested: 'શૃંગાર', roman: 'shringar', reason: 'શૃ માત્રા' },
  'શ્રિંગાર': { suggested: 'શૃંગાર', roman: 'shringar', reason: 'શૃ માત્રા' },
  'શુંગાર': { suggested: 'શૃંગાર', roman: 'shringar', reason: 'શૃ માત્રા' },
  'રુષિ': { suggested: 'ઋષિ', roman: 'rushi', reason: 'સંસ્કૃત ઋ' },
  'રૂષિ': { suggested: 'ઋષિ', roman: 'rushi', reason: 'સંસ્કૃત ઋ' },
  'રુતુ': { suggested: 'ઋતુ', roman: 'rutu', reason: 'સંસ્કૃત ઋ' },
  'રૂતુ': { suggested: 'ઋતુ', roman: 'rutu', reason: 'સંસ્કૃત ઋ' },
  'દરાક્ષ': { suggested: 'દ્રાક્ષ', roman: 'draksh', reason: 'દ્રા જોડાક્ષર' },
  'દ્રક્ષ': { suggested: 'દ્રાક્ષ', roman: 'draksh', reason: 'દ્રા કાનો' },
  'ક્રીષ્ણ': { suggested: 'કૃષ્ણ', roman: 'krishna', reason: 'કૃ માત્રા' },
  'ક્રુષ્ણ': { suggested: 'કૃષ્ણ', roman: 'krishna', reason: 'કૃ માત્રા' },
  'સંસ્ક્રુતિ': { suggested: 'સંસ્કૃતિ', roman: 'sanskruti', reason: 'કૃ માત્રા' },
  'પ્રુથ્વી': { suggested: 'પૃથ્વી', roman: 'pruthvi', reason: 'પૃ માત્રા' },
  'પૃથવિ': { suggested: 'પૃથ્વી', roman: 'pruthvi', reason: 'દીર્ઘ ી' },
  'વ્રુક્ષ': { suggested: 'વૃક્ષ', roman: 'vruksh', reason: 'વૃ + ક્ષ' },
  'વૃક્શ': { suggested: 'વૃક્ષ', roman: 'vruksh', reason: 'ક્ષ જોડાક્ષર' },
  'હ્રદય': { suggested: 'હૃદય', roman: 'hruday', reason: 'હૃ માત્રા' },
  'હ્રુદય': { suggested: 'હૃદય', roman: 'hruday', reason: 'હૃ માત્રા' },
  'આશિર્વાદ': { suggested: 'આશીર્વાદ', roman: 'ashirvad', reason: 'દીર્ઘ ી' },
  'આર્શિવાદ': { suggested: 'આશીર્વાદ', roman: 'ashirvad', reason: 'રેફ વ પર' },
  'સમુદર': { suggested: 'સમુદ્ર', roman: 'samudra', reason: 'દ્ર જોડાક્ષર' },
  'સમૂદ્ર': { suggested: 'સમુદ્ર', roman: 'samudra', reason: 'હ્રસ્વ ુ' },
  'ચંદર': { suggested: 'ચંદ્ર', roman: 'chandra', reason: 'દ્ર જોડાક્ષર' },
  'વિસ્વાસ': { suggested: 'વિશ્વાસ', roman: 'vishwas', reason: 'શ્વ જોડાક્ષર' },
  'શ્રધા': { suggested: 'શ્રદ્ધા', roman: 'shraddha', reason: 'દ્ધ જોડાક્ષર' },
  'શ્રધ્ધા': { suggested: 'શ્રદ્ધા', roman: 'shraddha', reason: 'દ્ધ જોડાક્ષર' },
  'ઈશવર': { suggested: 'ઈશ્વર', roman: 'ishwar', reason: 'શ્વ જોડાક્ષર' },
  'ઇશ્વર': { suggested: 'ઈશ્વર', roman: 'ishwar', reason: 'દીર્ઘ ઈ' },
  'મ્રુત્યુ': { suggested: 'મૃત્યુ', roman: 'mrutyu', reason: 'મૃ માત્રા' },
  'વિદ્યાર્થિ': { suggested: 'વિદ્યાર્થી', roman: 'vidyarthi', reason: 'દીર્ઘ ી' },
  'સંપુર્ણ': { suggested: 'સંપૂર્ણ', roman: 'sampurna', reason: 'દીર્ઘ ૂ' },
  'દિવાલિ': { suggested: 'દિવાળી', roman: 'diwali', reason: 'દીર્ઘ ી' },
  'નવરાત્રિ': { suggested: 'નવરાત્રી', roman: 'navratri', reason: 'દીર્ઘ ી' },
  'ગુજરાતિ': { suggested: 'ગુજરાતી', roman: 'gujarati', reason: 'દીર્ઘ ી' },
  'ફિયુચર': { suggested: 'ફ્યુચર', roman: 'future', reason: 'ફ્ય જોડાક્ષર' },
  'ફીયુચર': { suggested: 'ફ્યુચર', roman: 'future', reason: 'ફ્ય જોડાક્ષર' },
  'ફયુચર': { suggested: 'ફ્યુચર', roman: 'future', reason: 'ફ્ય જોડાક્ષર' },
};

const ORTHOGRAPHY_TRIGGERS: Record<string, string[]> = {
  'દ્': ['દ્વારકા', 'દ્વારા'],
  'દ્વ': ['દ્વારકા'],
  'દ્વા': ['દ્વારકા'],
  'દ્ર': ['દ્રાક્ષ', 'દ્રવ્ય'],
  'દ્રા': ['દ્રાક્ષ'],
  'શૃ': ['શૃંગાર', 'શૃંખલા'],
  'ઋ': ['ઋષિ', 'ઋતુ', 'ઋણ'],
  'ક્ષ': ['ક્ષમા', 'ક્ષેત્ર', 'પરીક્ષા'],
  'કૃ': ['કૃષ્ણ', 'કૃપા'],
  'હૃ': ['હૃદય'],
  'પૃ': ['પૃથ્વી'],
  'વૃ': ['વૃક્ષ'],
  'પરિ': ['પરીક્ષા'],
};

export function getOrthographyCorrection(word: string): OrthographyCorrection | null {
  const clean = word.trim();
  if (!clean) return null;
  return ORTHOGRAPHY_CORRECTIONS[clean] ?? null;
}

/**
 * Predicts matching Gujarati words from the built-in 900+ word dictionary
 * (including orthography fixes and complex conjunct triggers like દ્વા, દ્રા, શૃ, ક્ષ, ઋ).
 */
export function getPredictiveWords(prefix: string, customDict: Record<string, string>): string[] {
  const clean = prefix.trim();
  if (!clean) return SUGGESTION_WORDS;

  const matches: string[] = [];
  const seen = new Set<string>();

  const correction = ORTHOGRAPHY_CORRECTIONS[clean];
  if (correction && !seen.has(correction.suggested)) {
    matches.push(correction.suggested);
    seen.add(correction.suggested);
  }

  for (const w of ORTHOGRAPHY_TRIGGERS[clean] || []) {
    if (!seen.has(w)) {
      matches.push(w);
      seen.add(w);
    }
  }

  for (const w of Object.keys(customDict)) {
    if (w.startsWith(clean) && !seen.has(w)) {
      matches.push(w);
      seen.add(w);
    }
  }

  for (const w of SUGGESTION_WORDS) {
    if (w.startsWith(clean) && !seen.has(w)) {
      matches.push(w);
      seen.add(w);
    }
  }

  for (const w of Object.keys(CASUAL_DICTIONARY)) {
    if (matches.length >= 12) break;
    if (w.startsWith(clean) && !seen.has(w)) {
      matches.push(w);
      seen.add(w);
    }
  }

  return matches.length > 0 ? matches.slice(0, 12) : SUGGESTION_WORDS.slice(0, 10);
}

export interface LetterToken {
  char: string;
  isSpace: boolean;
}

export function getLetterBreakdown(text: string): LetterToken[] {
  if (!text) return [];
  return Array.from(text).map((ch) => ({
    char: ch,
    isSpace: ch === ' ' || ch === '\t' || ch === '\n',
  }));
}

export interface QuickPhrase {
  gu: string;
  meaningHi: string;
  meaningEn: string;
}

export const QUICK_PHRASES: QuickPhrase[] = [
  { gu: 'કેમ છો?', meaningHi: 'कैसे हो?', meaningEn: 'How are you?' },
  { gu: 'હું મજામાં છું', meaningHi: 'मैं ठीक हूँ', meaningEn: 'I am doing well' },
  { gu: 'શું ચાલે છે?', meaningHi: 'क्या चल रहा है?', meaningEn: 'What is going on?' },
  { gu: 'તમે શું કરો છો?', meaningHi: 'आप क्या कर रहे हैं?', meaningEn: 'What are you doing?' },
  { gu: 'એકદમ મસ્ત!', meaningHi: 'एकदम बढ़िया!', meaningEn: 'Totally awesome!' },
  { gu: 'જય શ્રી કૃષ્ણ', meaningHi: 'जय श्री कृष्ण', meaningEn: 'Jay Shree Krishna' },
  { gu: 'શુભ સવાર', meaningHi: 'सुप्रभात', meaningEn: 'Good morning' },
  { gu: 'શુભ રાત્રિ', meaningHi: 'शुभ रात्रि', meaningEn: 'Good night' },
  { gu: 'જમ્યા કે નહીં?', meaningHi: 'खाना खाया या नहीं?', meaningEn: 'Have you eaten?' },
  { gu: 'તમારું નામ શું છે?', meaningHi: 'आपका नाम क्या है?', meaningEn: 'What is your name?' },
  { gu: 'આવજો, કાલે મળીએ', meaningHi: 'अलविदा, कल मिलते हैं', meaningEn: 'Bye, see you tomorrow' },
  { gu: 'ખૂબ ખૂબ આભાર', meaningHi: 'बहुत बहुत धन्यवाद', meaningEn: 'Thank you very much' },
  { gu: 'બધું બરાબર છે', meaningHi: 'सब ठीक है', meaningEn: 'Everything is fine' },
  { gu: 'હમણાં ફોન કરું છું', meaningHi: 'अभी फोन करता हूँ', meaningEn: 'Calling you right now' },
  { gu: 'ઘરે પહોંચીને ફોન કરજો', meaningHi: 'घर पहुँचकर फोन करना', meaningEn: 'Call when you reach home' },
  { gu: 'થોડું કામ છે, પછી વાત કરીએ', meaningHi: 'थोड़ा काम है, बाद में बात करते हैं', meaningEn: 'Busy with work, talk later' },
  { gu: 'આને સરખું કરો', meaningHi: 'इसे ठीक करो', meaningEn: 'Fix this properly' },
  { gu: 'મજા આવી ગઈ!', meaningHi: 'मज़ा आ गया!', meaningEn: 'Had a great time!' },
  { gu: 'જન્મદિવસની ખૂબ ખૂબ શુભેચ્છા', meaningHi: 'जन्मदिन की शुभकामनाएँ', meaningEn: 'Happy Birthday' },
  { gu: 'ચિંતા ના કરો, બધું થઈ જશે', meaningHi: 'चिंता मत करो, सब हो जाएगा', meaningEn: 'Do not worry, it will work out' },
];

export const SUGGESTION_WORDS = [
  'કેમ',
  'છો',
  'મજામાં',
  'છે',
  'છું',
  'તમે',
  'હું',
  'શું',
  'કરો',
  'બહુ',
  'આને',
  'સરખું',
  'આજે',
  'કાલે',
  'હમણાં',
  'બરાબર',
  'નમસ્તે',
  'આવજો',
  'જોઈએ',
  'જલ્દી',
];
