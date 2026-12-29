export type CasingMode = 'sentence' | 'lower' | 'title' | 'upper' | 'spaced';
export type SpellingStyle = 'casual' | 'detailed';

export interface TransliterationOptions {
  casing: CasingMode;
  spellingStyle: SpellingStyle;
  customDictionary: Record<string, string>;
}

const INDEPENDENT_VOWELS: Record<string, string> = {
  '\u0A85': 'a',  // અ
  '\u0A86': 'a',  // આ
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
  '\u0A9B': 'chh', // છ (detailed: chho, chhe, chhun)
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

const VIRAMA = '\u0ACD'; // ્
const ANUSVARA = '\u0A82'; // ં
const CHANDRABINDU = '\u0A81'; // ઁ
const VISARGA = '\u0A83'; // ઃ
const NUKTA = '\u0ABC'; // ઼
const DANDA = '\u0964'; // ।
const DOUBLE_DANDA = '\u0965'; // ॥

const LABIAL_CONSONANTS = new Set(['\u0AAA', '\u0AAB', '\u0AAC', '\u0AAD', '\u0AAE']); // પ ફ બ ભ મ

// Everyday WhatsApp-natural Gujarati -> Gujlish dictionary
export const CASUAL_DICTIONARY: Record<string, string> = {
  'કેમ': 'kem',
  'છો': 'cho',
  'છે': 'che',
  'છું': 'chu',
  'હું': 'hu',
  'તમે': 'tame',
  'તું': 'tu',
  'તમને': 'tamne',
  'તને': 'tane',
  'મને': 'mane',
  'આપણે': 'apne',
  'અમે': 'ame',
  'તે': 'te',
  'તેઓ': 'teo',
  'શું': 'shu',
  'ક્યાં': 'kya',
  'ક્યારે': 'kyare',
  'કેવી': 'kevi',
  'કેવો': 'kevo',
  'કેવા': 'keva',
  'કેવું': 'kevu',
  'કેટલું': 'ketlu',
  'કેટલા': 'ketla',
  'કેટલી': 'ketli',
  'મજામાં': 'majama',
  'મજા': 'maja',
  'બરાબર': 'barabar',
  'સારું': 'saru',
  'સારો': 'saro',
  'સારી': 'sari',
  'સારા': 'sara',
  'નથી': 'nathi',
  'નહીં': 'nahi',
  'નહિ': 'nahi',
  'હા': 'ha',
  'ના': 'na',
  'હો': 'ho',
  'પણ': 'pan',
  'અને': 'ane',
  'અથવા': 'athva',
  'તો': 'to',
  'જો': 'jo',
  'માટે': 'mate',
  'સાથે': 'sathe',
  'પાસે': 'pase',
  'પછી': 'pachi',
  'પહેલા': 'pahela',
  'હવે': 'have',
  'આજે': 'aje',
  'કાલે': 'kale',
  'ગઈકાલે': 'gaikale',
  'અત્યારે': 'atyare',
  'સવારે': 'savare',
  'બપોરે': 'bapore',
  'સાંજે': 'sanje',
  'રાત્રે': 'ratre',
  'શુભ': 'shubh',
  'સવાર': 'savar',
  'રાત્રિ': 'ratri',
  'રાત': 'rat',
  'દિવસ': 'divas',
  'નમસ્તે': 'namaste',
  'નમસ્કાર': 'namaskar',
  'જય': 'jay',
  'શ્રી': 'shree',
  'કૃષ્ણ': 'krishna',
  'આવજો': 'avjo',
  'આભાર': 'abhar',
  'ધન્યવાદ': 'dhanyavad',
  'માફ': 'maf',
  'કરો': 'karo',
  'કરું': 'karu',
  'કરીશ': 'karish',
  'કરવું': 'karvu',
  'કર્યું': 'karyu',
  'કર્યા': 'karya',
  'કરી': 'kari',
  'કરે': 'kare',
  'કર': 'kar',
  'જાઉં': 'jau',
  'જવું': 'javu',
  'જાઓ': 'jao',
  'જાવ': 'jav',
  'જઈશ': 'jaish',
  'જશે': 'jashe',
  'ગયો': 'gayo',
  'ગઈ': 'gai',
  'ગયા': 'gaya',
  'ગયું': 'gayu',
  'આવ્યો': 'avyo',
  'આવી': 'avi',
  'આવ્યા': 'avya',
  'આવ્યું': 'avyu',
  'આવો': 'avo',
  'આવ': 'av',
  'આવું': 'avu',
  'આવીશ': 'avish',
  'આવશે': 'avshe',
  'બોલો': 'bolo',
  'બોલ': 'bol',
  'કહો': 'kaho',
  'કહે': 'kahe',
  'કહ્યું': 'kahyu',
  'જોઈએ': 'joie',
  'મળીએ': 'malie',
  'મળ્યો': 'malyo',
  'મળ્યા': 'malya',
  'મળી': 'mali',
  'મળશે': 'malshe',
  'ચાલો': 'chalo',
  'ચાલ': 'chal',
  'બેસો': 'beso',
  'જમ્યા': 'jamya',
  'જમી': 'jami',
  'જમ્યો': 'jamyo',
  'જમવાનું': 'jamvanu',
  'જમો': 'jamo',
  'ખાવાનું': 'khavanu',
  'પાણી': 'pani',
  'ચા': 'cha',
  'કોફી': 'coffee',
  'ઘર': 'ghar',
  'ઘરે': 'ghare',
  'કામ': 'kam',
  'ઓફિસ': 'office',
  'ફોન': 'phone',
  'મેસેજ': 'message',
  'વાત': 'vat',
  'વાતો': 'vato',
  'વાતચીત': 'vatchit',
  'ખબર': 'khabar',
  'સમાચાર': 'samachar',
  'સમજાયું': 'samjayu',
  'સમજ': 'samaj',
  'બહુ': 'bahu',
  'ખૂબ': 'khub',
  'થોડું': 'thodu',
  'વધારે': 'vadhare',
  'ઓછું': 'ochu',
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
  'આપણું': 'apnu',
  'નામ': 'nam',
  'ભાઈ': 'bhai',
  'બહેન': 'bahen',
  'બેન': 'ben',
  'મિત્ર': 'mitra',
  'દોસ્ત': 'dost',
  'મમ્મી': 'mummy',
  'પપ્પા': 'pappa',
  'દાદા': 'dada',
  'દાદી': 'dadi',
  'કાકા': 'kaka',
  'મામા': 'mama',
  'પ્રેમ': 'prem',
  'યાદ': 'yad',
  'ચિંતા': 'chinta',
  'એકદમ': 'ekdam',
  'જલ્દી': 'jaldi',
  'ધીમે': 'dhime',
  'બધા': 'badha',
  'બધું': 'badhu',
  'બધી': 'badhi',
  'કોઈ': 'koi',
  'કંઈ': 'kai',
  'કઈ': 'kai',
  'ઓકે': 'ok',
  'ભલે': 'bhale',
  'વાહ': 'wah',
  'અરે': 'are',
  'લે': 'le',
  'દે': 'de',
  'લઈ': 'lai',
  'દઈ': 'dai',
  'રહ્યો': 'rahyo',
  'રહી': 'rahi',
  'રહ્યા': 'rahya',
  'રહ્યું': 'rahyu',
  'થયું': 'thayu',
  'થશે': 'thashe',
  'થઈ': 'thai',
  'થયો': 'thayo',
  'થયા': 'thaya',
  'હતું': 'hatu',
  'હતો': 'hato',
  'હતી': 'hati',
  'હતા': 'hata',
  'માત્ર': 'matra',
  'એક': 'ek',
  'બે': 'be',
  'ત્રણ': 'tran',
  'ચાર': 'char',
  'પાંચ': 'panch',
  'હોય': 'hoy',
  'હોવું': 'hovu',
  'શકું': 'shaku',
  'શકે': 'shake',
  'શકીએ': 'shakie',
  'શક્યા': 'shakya',
  'મસ્ત': 'mast',
  'સુંદર': 'sundar',
  'ઝકાસ': 'jhakas',
  'રામ': 'ram',
  'હેલો': 'hello',
  'હાય': 'hi',
  'બાય': 'bye',
  'સોરી': 'sorry',
  'પ્લીઝ': 'please',
  'સમય': 'samay',
  'રસ્તો': 'rasto',
  'પૈસા': 'paisa',
  'મદદ': 'madad',
  'જરૂર': 'jarur',
  'જરૂરી': 'jaruri',
  'ખાસ': 'khas',
  'સાચું': 'sachu',
  'સાચી': 'sachi',
  'ખોટું': 'khotu',
  'ઉપર': 'upar',
  'નીચે': 'niche',
  'અંદર': 'andar',
  'બહાર': 'bahar',
  'આગળ': 'agal',
  'પાછળ': 'pachal',
  'અહીં': 'ahi',
  'ત્યાં': 'tya',
  'ક્યાંય': 'kyay',
  'હજી': 'haji',
  'હજુ': 'haju',
  'ફરી': 'fari',
  'બીજું': 'biju',
  'બીજા': 'bija',
  'નવું': 'navu',
  'જૂનું': 'junu',
  'મોટું': 'motu',
  'નાનું': 'nanu',
  'ઠીક': 'thik',
  'ખુશ': 'khush',
  'થાકી': 'thaki',
  'ઊંઘ': 'ungh',
  'સૂઈ': 'sui',
  'મળો': 'malo',
  'વાંચો': 'vancho',
  'લખો': 'lakho',
  'સાંભળો': 'sambhalo',
  'સાંભળ': 'sambhal',
  'બતાવો': 'batavo',
  'બતાવ': 'batav',
  'મોકલો': 'moklo',
  'મોકલ': 'mokl',
  'મોકલ્યો': 'moklyo',
  'આપો': 'apo',
  'આપ': 'ap',
  'લો': 'lo',
  'લ્યો': 'lyo',
  'પહોંચી': 'pahonchi',
  'પહોંચ્યો': 'pahonchyo',
  'પહોંચ્યા': 'pahonchya',
  'ગુજરાતી': 'gujarati',
  'ગુજરાત': 'gujarat',
  'અમદાવાદ': 'ahmedabad',
  'સુરત': 'surat',
  'વડોદરા': 'vadodara',
  'રાજકોટ': 'rajkot',
  'દિવાળી': 'diwali',
  'ઉત્તરાયણ': 'uttarayan',
  'નવરાત્રી': 'navratri',
  'ગરબા': 'garba',
};

export const DETAILED_DICTIONARY: Record<string, string> = {
  ...CASUAL_DICTIONARY,
  'છો': 'chho',
  'છે': 'chhe',
  'છું': 'chhun',
  'હું': 'hun',
  'શું': 'shun',
  'ક્યાં': 'kyaan',
  'મજામાં': 'majaamaan',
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
  'પહોંચી': 'pahonchi',
  'ઘણું': 'ghanun',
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

function isGujaratiLetter(ch: string): boolean {
  return isConsonant(ch) || isIndependentVowel(ch);
}

function transliterateWordAlgorithmic(word: string, style: SpellingStyle): string {
  const consonantMap = style === 'detailed' ? CONSONANTS_DETAILED : CONSONANTS;
  const matraMap = style === 'detailed' ? MATRAS_DETAILED : MATRAS;
  const vowelMap = style === 'detailed' ? INDEPENDENT_VOWELS_DETAILED : INDEPENDENT_VOWELS;

  // Tokenize into units with inherent vowel tracking
  const chars = Array.from(word);
  let out = '';

  // Count letter clusters to apply smart schwa deletion
  const totalLetters = chars.filter((c) => isGujaratiLetter(c)).length;

  for (let i = 0; i < chars.length; i++) {
    const ch = chars[i];
    const next = chars[i + 1];
    const next2 = chars[i + 2];

    if (DIGITS[ch]) {
      out += DIGITS[ch];
      continue;
    }

    if (ch === DANDA || ch === DOUBLE_DANDA) {
      out += '.';
      continue;
    }

    if (ch === NUKTA || ch === VIRAMA) {
      continue;
    }

    if (ch === VISARGA) {
      out += 'h';
      continue;
    }

    if (ch === ANUSVARA || ch === CHANDRABINDU) {
      const isWordEnd = i === chars.length - 1;
      if (isWordEnd) {
        if (style === 'detailed') {
          out += 'n';
        }
        // In casual Gujlish, trailing anusvara on verbs/pronouns is usually silent (e.g., શું -> shu, હું -> hu)
      } else if (next && LABIAL_CONSONANTS.has(next)) {
        out += 'm';
      } else {
        out += 'n';
      }
      continue;
    }

    if (isIndependentVowel(ch)) {
      out += vowelMap[ch];
      continue;
    }

    // Special natural conjuncts
    if (ch === '\u0A95' && next === VIRAMA && next2 === '\u0AB7') {
      // ક્ષ
      out += 'ksh';
      i += 2;
      const after = chars[i + 1];
      if (after && isMatra(after)) {
        out += matraMap[after];
        i += 1;
      } else if (after === VIRAMA) {
        i += 1;
      } else if (after && isGujaratiLetter(after)) {
        out += 'a';
      }
      continue;
    }

    if (ch === '\u0A9C' && next === VIRAMA && next2 === '\u0A9E') {
      // જ્ઞ
      out += style === 'detailed' ? 'gn' : 'gy';
      i += 2;
      const after = chars[i + 1];
      if (after && isMatra(after)) {
        out += matraMap[after];
        i += 1;
      } else if (after === VIRAMA) {
        i += 1;
      } else if (after && isGujaratiLetter(after)) {
        out += 'a';
      }
      continue;
    }

    if (isConsonant(ch)) {
      // Check nukta combo
      let j = i + 1;
      if (chars[j] === NUKTA) {
        if (ch === '\u0A9C') out += 'z'; // ઝ/જ઼
        else if (ch === '\u0AAB') out += 'f'; // ફ઼
        else out += consonantMap[ch];
        j++;
      } else {
        out += consonantMap[ch];
      }

      const afterCons = chars[j];

      if (afterCons === VIRAMA) {
        // Halant suppresses inherent vowel
        i = j;
        continue;
      }

      if (afterCons && isMatra(afterCons)) {
        out += matraMap[afterCons];
        i = j;
        continue;
      }

      // Inherent 'a' logic (smart Gujarati schwa deletion)
      const remainingLetters = chars.slice(j).filter((c) => isGujaratiLetter(c)).length;

      if (remainingLetters === 0) {
        // Final consonant: drop schwa in modern Gujarati (કેમ -> kem, ઘર -> ghar)
        // Exception: single consonant word like ક -> ka
        if (totalLetters === 1) {
          out += 'a';
        }
      } else {
        // Check if next consonant is final without matra and prev already had a vowel
        const nextIsSingleFinal =
          afterCons &&
          isConsonant(afterCons) &&
          remainingLetters === 1 &&
          !isMatra(chars[j + 1] || '') &&
          chars[j + 1] !== VIRAMA;

        // If 3+ letters and current is an internal bare consonant before a matra-bearing syllable (e.g., ગુજરાત -> gujrat, ખબર -> khabar)
        const nextHasMatra =
          afterCons &&
          isConsonant(afterCons) &&
          (isMatra(chars[j + 1] || '') || chars[j + 1] === ANUSVARA);

        if (totalLetters >= 3 && !nextIsSingleFinal && nextHasMatra && i >= 1) {
          // Check if previous char was a bare consonant (already produced 'a')
          const prevChar = chars[i - 1];
          const prevHadVowel =
            prevChar && (isMatra(prevChar) || isIndependentVowel(prevChar) || isConsonant(prevChar));
          if (prevHadVowel && ch !== '\u0AAF' && ch !== '\u0AB0' && ch !== '\u0AB5' && ch !== '\u0AB9') {
            // Skip medial schwa in words like પગાર -> pagar? Actually પગાર keeps 'a' after પ, drops in સમજ -> samaj, બદલો -> badlo
            const prevWasConsWithMatra = i >= 2 && isMatra(chars[i - 1]);
            if (prevWasConsWithMatra) {
              // e.g. મોકલો -> moklo, દીકરી -> dikri
              i = j - 1;
              continue;
            }
          }
        }

        out += 'a';
      }

      i = j - 1;
      continue;
    }

    if (isMatra(ch)) {
      out += matraMap[ch];
      continue;
    }

    out += ch;
  }

  return out;
}

function transliterateGujaratiWord(word: string, options: TransliterationOptions): string {
  const custom = options.customDictionary[word];
  if (custom) return custom;

  const baseDict = options.spellingStyle === 'detailed' ? DETAILED_DICTIONARY : CASUAL_DICTIONARY;
  if (baseDict[word]) return baseDict[word];

  // Try stripping zero-width joiners or trailing nukta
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
    default: {
      // Capitalize first letter of text and after sentence terminators
      return text
        .toLowerCase()
        .replace(/(^\s*[a-z])|([.!?।]\s+[a-z])|(\n\s*[a-z])/g, (m) => m.toUpperCase());
    }
  }
}

export function transliterateGujaratiToGujlish(
  input: string,
  options: TransliterationOptions
): string {
  if (!input) return '';

  // Split into contiguous Gujarati word chunks vs non-Gujarati runs
  const segments = input.match(/[\u0A80-\u0AFF]+|[^\u0A80-\u0AFF]+/g) || [];
  const raw = segments
    .map((seg) => {
      if (isGujaratiChar(seg[0])) {
        return transliterateGujaratiWord(seg, options);
      }
      // Replace Gujarati danda inside punctuation runs
      return seg.replace(/\u0964/g, '.').replace(/\u0965/g, '.');
    })
    .join('');

  return applyCasing(raw, options.casing);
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
  { gu: 'તમે શું કરો છો?', meaningHi: 'आप क्या कर रहे हैं?', meaningEn: 'What are you doing?' },
  { gu: 'શુભ સવાર', meaningHi: 'सुप्रभात', meaningEn: 'Good morning' },
  { gu: 'શુભ રાત્રિ', meaningHi: 'शुभ रात्रि', meaningEn: 'Good night' },
  { gu: 'જય શ્રી કૃષ્ણ', meaningHi: 'जय श्री कृष्ण', meaningEn: 'Jay Shree Krishna' },
  { gu: 'તમારું નામ શું છે?', meaningHi: 'आपका नाम क्या है?', meaningEn: 'What is your name?' },
  { gu: 'આવજો, ફરી મળીએ', meaningHi: 'अलविदा, फिर मिलते हैं', meaningEn: 'Bye, see you again' },
  { gu: 'ખૂબ ખૂબ આભાર', meaningHi: 'बहुत बहुत धन्यवाद', meaningEn: 'Thank you very much' },
  { gu: 'જમ્યા કે નહીં?', meaningHi: 'खाना खाया या नहीं?', meaningEn: 'Have you eaten?' },
  { gu: 'ઘરે પહોંચીને ફોન કરજો', meaningHi: 'घर पहुँचकर फोन करना', meaningEn: 'Call when you reach home' },
  { gu: 'બધું બરાબર છે', meaningHi: 'सब ठीक है', meaningEn: 'Everything is fine' },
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
  'આજે',
  'કાલે',
  'બરાબર',
  'નમસ્તે',
  'આવજો',
  'ખબર',
  'જલ્દી',
];
