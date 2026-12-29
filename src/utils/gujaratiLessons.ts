export interface ReadingWord {
  gu: string;
  sound: string;
  meaningEn: string;
  meaningGu: string;
}

export interface ReadingSnippet {
  id: string;
  category: string;
  headlineGu: string;
  bodyGu: string;
  summaryEn: string;
  summaryHi: string;
  words: ReadingWord[];
}

export interface ConjunctCard {
  glyph: string;
  parts: string;
  sound: string;
  exampleGu: string;
  exampleRoman: string;
  tip: string;
}

export interface SpellingQuizItem {
  id: string;
  prompt: string;
  options: string[];
  correctIndex: number;
  roman: string;
  tip: string;
}

export const NEWSPAPER_SNIPPETS: ReadingSnippet[] = [
  {
    id: 'weather-1',
    category: 'હવામાન',
    headlineGu: 'ગુજરાતમાં આગામી બે દિવસ વરસાદની શક્યતા',
    bodyGu: 'હવામાન વિભાગ મુજબ અમદાવાદ અને સુરતમાં હળવો વરસાદ પડશે.',
    summaryEn: 'According to the weather department, light rain is expected in Ahmedabad and Surat over the next two days.',
    summaryHi: 'मौसम विभाग के अनुसार अहमदाबाद और सूरत में अगले दो दिन हल्की बारिश की संभावना है।',
    words: [
      { gu: 'આગામી', sound: 'aagaami', meaningEn: 'upcoming', meaningGu: 'આવનાર' },
      { gu: 'વરસાદની', sound: 'varsaadni', meaningEn: 'of rain', meaningGu: 'મેઘની' },
      { gu: 'શક્યતા', sound: 'shakyata', meaningEn: 'possibility', meaningGu: 'સંભાવના' },
      { gu: 'વિભાગ', sound: 'vibhaag', meaningEn: 'department', meaningGu: 'ખાતું' },
      { gu: 'હળવો', sound: 'halvo', meaningEn: 'light / mild', meaningGu: 'ધીમો' },
    ],
  },
  {
    id: 'edu-1',
    category: 'શિક્ષણ',
    headlineGu: 'વિદ્યાર્થીઓ માટે પરીક્ષાનું નવું ટાઈમટેબલ જાહેર',
    bodyGu: 'બોર્ડની પરીક્ષા પહેલાં વિદ્યાર્થીઓને શાંત મનથી તૈયારી કરવા સૂચન.',
    summaryEn: 'New exam timetable announced for students. Students are advised to prepare calmly before board exams.',
    summaryHi: 'विद्यार्थियों के लिए परीक्षा का नया टाइमटेबल घोषित, शांत मन से तैयारी की सलाह।',
    words: [
      { gu: 'વિદ્યાર્થીઓ', sound: 'vidyaarthio', meaningEn: 'students', meaningGu: 'ભણનારા' },
      { gu: 'પરીક્ષાનું', sound: 'pareekshaanu', meaningEn: 'of the exam', meaningGu: 'ઈમ્તિહાનનું' },
      { gu: 'જાહેર', sound: 'jaaher', meaningEn: 'announced / public', meaningGu: 'પ્રગટ' },
      { gu: 'તૈયારી', sound: 'taiyaari', meaningEn: 'preparation', meaningGu: 'પૂર્વતૈયારી' },
      { gu: 'સૂચન', sound: 'soochan', meaningEn: 'suggestion / advice', meaningGu: 'સલાહ' },
    ],
  },
  {
    id: 'culture-1',
    category: 'સંસ્કૃતિ',
    headlineGu: 'દ્વારકામાં ઉત્સવ નિમિત્તે ભવ્ય શૃંગાર અને દર્શન',
    bodyGu: 'હજારો શ્રદ્ધાળુઓએ મંદિરમાં શાંતિપૂર્વક પ્રાર્થના અને દર્શન કર્યા.',
    summaryEn: 'Grand decoration and darshan in Dwarka on the festival occasion. Thousands of devotees offered prayers peacefully.',
    summaryHi: 'द्वारका में उत्सव पर भव्य शृंगार और दर्शन। हजारों श्रद्धालुओं ने प्रार्थना की।',
    words: [
      { gu: 'દ્વારકામાં', sound: 'dwaarkaama', meaningEn: 'in Dwarka', meaningGu: 'દ્વારકા નગરમાં' },
      { gu: 'ઉત્સવ', sound: 'utsav', meaningEn: 'festival', meaningGu: 'તહેવાર' },
      { gu: 'શૃંગાર', sound: 'shringaar', meaningEn: 'decoration', meaningGu: 'સજાવટ' },
      { gu: 'શ્રદ્ધાળુઓએ', sound: 'shraddhaaluoe', meaningEn: 'devotees', meaningGu: 'ભક્તોએ' },
      { gu: 'પ્રાર્થના', sound: 'praarthna', meaningEn: 'prayer', meaningGu: 'અર્ચના' },
    ],
  },
  {
    id: 'health-1',
    category: 'આરોગ્ય',
    headlineGu: 'સારી ઊંઘ અને પાણી હૃદય અને સ્વાસ્થ્ય માટે જરૂરી',
    bodyGu: 'દરરોજ સવારે ચાલવાથી શરીરમાં શક્તિ અને ઉત્સાહ જળવાઈ રહે છે.',
    summaryEn: 'Good sleep and water are essential for heart and health. Daily morning walks keep energy and enthusiasm high.',
    summaryHi: 'अच्छी नींद और पानी हृदय व स्वास्थ्य के लिए जरूरी हैं। सुबह टहलने से ऊर्जा बनी रहती है।',
    words: [
      { gu: 'હૃદય', sound: 'hruday', meaningEn: 'heart', meaningGu: 'દિલ' },
      { gu: 'સ્વાસ્થ્ય', sound: 'swaasthya', meaningEn: 'health', meaningGu: 'તબિયત' },
      { gu: 'જરૂરી', sound: 'jaroori', meaningEn: 'necessary', meaningGu: 'આવશ્યક' },
      { gu: 'ઉત્સાહ', sound: 'utsaah', meaningEn: 'enthusiasm', meaningGu: 'જોશ' },
      { gu: 'જળવાઈ', sound: 'jalvaai', meaningEn: 'is maintained', meaningGu: 'ટકી રહે' },
    ],
  },
  {
    id: 'nature-1',
    category: 'પ્રકૃતિ',
    headlineGu: 'પૃથ્વી બચાવવા વધુ વૃક્ષ વાવવાનો સંકલ્પ',
    bodyGu: 'નવી ઋતુમાં શાળાના બાળકોએ હજારો વૃક્ષો વાવવાની શરૂઆત કરી.',
    summaryEn: 'Resolution to plant more trees to save the Earth. School children started planting thousands of trees in the new season.',
    summaryHi: 'पृथ्वी बचाने के लिए अधिक पेड़ लगाने का संकल्प। नई ऋतु में बच्चों ने पौधे लगाए।',
    words: [
      { gu: 'પૃથ્વી', sound: 'pruthvi', meaningEn: 'Earth', meaningGu: 'ધરતી' },
      { gu: 'વૃક્ષ', sound: 'vruksh', meaningEn: 'tree', meaningGu: 'ઝાડ' },
      { gu: 'સંકલ્પ', sound: 'sankalp', meaningEn: 'resolution', meaningGu: 'નિશ્ચય' },
      { gu: 'ઋતુમાં', sound: 'rutuma', meaningEn: 'in the season', meaningGu: 'મોસમમાં' },
      { gu: 'શરૂઆત', sound: 'sharuaat', meaningEn: 'beginning', meaningGu: 'આરંભ' },
    ],
  },
  {
    id: 'tech-1',
    category: 'ટેક્નોલોજી',
    headlineGu: 'મોબાઈલ અને ઇન્ટરનેટથી શિક્ષણ થયું વધુ સરળ',
    bodyGu: 'હવે ઓનલાઈન વિડિયો અને નવી એપ્લિકેશનથી ઘરે બેઠા જ્ઞાન મળે છે.',
    summaryEn: 'Education has become easier with mobile and internet. Knowledge is now available at home via online videos and apps.',
    summaryHi: 'मोबाइल और इंटरनेट से शिक्षा आसान हुई है। ऑनलाइन वीडियो और ऐप से घर बैठे ज्ञान मिलता है।',
    words: [
      { gu: 'ઇન્ટરનેટથી', sound: 'internetthi', meaningEn: 'by internet', meaningGu: 'નેટ દ્વારા' },
      { gu: 'શિક્ષણ', sound: 'shikshan', meaningEn: 'education', meaningGu: 'ભણતર' },
      { gu: 'સરળ', sound: 'saral', meaningEn: 'easy / simple', meaningGu: 'સહેલું' },
      { gu: 'જ્ઞાન', sound: 'gyaan', meaningEn: 'knowledge', meaningGu: 'જાણકારી' },
      { gu: 'એપ્લિકેશનથી', sound: 'applicationthi', meaningEn: 'via apps', meaningGu: 'એપ દ્વારા' },
    ],
  },
  {
    id: 'sports-1',
    category: 'રમતગમત',
    headlineGu: 'ક્રિકેટ મેચમાં ભારતની શાનદાર જીત અને ઉત્સાહ',
    bodyGu: 'અંતિમ ઓવરમાં બેટ્સમેનોએ ધૈર્ય રાખીને ટીમને વિજય અપાવ્યો.',
    summaryEn: 'Brilliant win for India in the cricket match. Batsmen stayed patient in the final over to seal victory.',
    summaryHi: 'क्रिकेट मैच में भारत की शानदार जीत। अंतिम ओवर में धैर्य रखकर टीम ने जीत हासिल की।',
    words: [
      { gu: 'શાનદાર', sound: 'shaandaar', meaningEn: 'splendid', meaningGu: 'ભવ્ય' },
      { gu: 'અંતિમ', sound: 'antim', meaningEn: 'final', meaningGu: 'છેલ્લી' },
      { gu: 'ધૈર્ય', sound: 'dhairya', meaningEn: 'patience', meaningGu: 'ધીરજ' },
      { gu: 'વિજય', sound: 'vijay', meaningEn: 'victory', meaningGu: 'જીત' },
      { gu: 'અપાવ્યો', sound: 'apaavyo', meaningEn: 'delivered / gave', meaningGu: 'મેળવી આપ્યો' },
    ],
  },
];

export const CONJUNCT_CARDS: ConjunctCard[] = [
  { glyph: 'સ્થ', parts: 'સ્ + થ', sound: 'sth', exampleGu: 'સ્થાન', exampleRoman: 'sthan', tip: 'અડધો ‘સ’ + ‘થ’ (રાજસ્થાન, સ્થિતિ)' },
  { glyph: 'સ્ત્ર', parts: 'સ્ + ત્ + ર', sound: 'str', exampleGu: 'શાસ્ત્ર', exampleRoman: 'shastra', tip: 'બે વાર ‘્’ વાપરી ત્રણ અક્ષર જોડો' },
  { glyph: 'સ્ય', parts: 'સ્ + ય', sound: 'sy', exampleGu: 'સમસ્યા', exampleRoman: 'samasya', tip: 'અડધો ‘સ’ + ‘ય’ (વ્યક્તિ જેવું)' },
  { glyph: 'સ્ત', parts: 'સ્ + ત', sound: 'st', exampleGu: 'પુસ્તક', exampleRoman: 'pustak', tip: 'અડધો ‘સ’ + ‘ત’ (રસ્તો, વ્યસ્ત)' },
  { glyph: 'ક્ષ', parts: 'ક્ + ષ', sound: 'ksh', exampleGu: 'પરીક્ષા', exampleRoman: 'pariksha', tip: '‘ક’ અને ‘ષ’ મળીને બને છે' },
  { glyph: 'જ્ઞ', parts: 'જ્ + ઞ', sound: 'gy / gn', exampleGu: 'જ્ઞાન', exampleRoman: 'gyan', tip: 'ગુજરાતીમાં ‘ગ્ય’ જેવો અવાજ' },
  { glyph: 'ત્ર', parts: 'ત્ + ર', sound: 'tr', exampleGu: 'મિત્ર', exampleRoman: 'mitra', tip: '‘ત’ ની સાથે ‘ર’ જોડાય' },
  { glyph: 'શ્ર', parts: 'શ્ + ર', sound: 'shr', exampleGu: 'શ્રદ્ધા', exampleRoman: 'shraddha', tip: '‘શ’ અને ‘ર’ નો જોડાક્ષર' },
  { glyph: 'દ્વા', parts: 'દ્ + વા', sound: 'dwa', exampleGu: 'દ્વારકા', exampleRoman: 'dwarka', tip: 'અડધો ‘દ’ + ‘વા’' },
  { glyph: 'દ્રા', parts: 'દ્ + રા', sound: 'dra', exampleGu: 'દ્રાક્ષ', exampleRoman: 'draksh', tip: 'અડધો ‘દ’ + ‘રા’' },
  { glyph: 'શૃ', parts: 'શ્ + ઋ', sound: 'shru', exampleGu: 'શૃંગાર', exampleRoman: 'shringar', tip: '‘શ’ સાથે ‘ૃ’ માત્રા' },
  { glyph: 'ઋ', parts: 'સંસ્કૃત સ્વર', sound: 'ru', exampleGu: 'ઋષિ', exampleRoman: 'rushi', tip: 'શરૂઆતમાં ‘ઋ’ વપરાય, ‘રુ’ નહીં' },
  { glyph: 'કૃ', parts: 'ક્ + ઋ', sound: 'kru', exampleGu: 'કૃષ્ણ', exampleRoman: 'krishna', tip: '‘ક’ નીચે અર્ધચંદ્ર ‘ૃ’' },
  { glyph: 'હૃ', parts: 'હ્ + ઋ', sound: 'hru', exampleGu: 'હૃદય', exampleRoman: 'hruday', tip: '‘હ’ માં ‘ૃ’ જોડાય છે' },
  { glyph: 'પૃ', parts: 'પ્ + ઋ', sound: 'pru', exampleGu: 'પૃથ્વી', exampleRoman: 'pruthvi', tip: '‘પ’ નીચે ‘ૃ’ માત્રા' },
  { glyph: 'વૃ', parts: 'વ્ + ઋ', sound: 'vru', exampleGu: 'વૃક્ષ', exampleRoman: 'vruksh', tip: '‘વ’ નીચે ‘ૃ’ માત્રા' },
];

export const SPELLING_QUIZ: SpellingQuizItem[] = [
  {
    id: 'q-pariksha',
    prompt: 'પરીક્ષા માટે સાચી જોડણી કઈ છે?',
    options: ['પરિક્ષા', 'પરીક્ષા', 'પરીક્શા'],
    correctIndex: 1,
    roman: 'pariksha',
    tip: 'અહીં દીર્ઘ ‘ી’ અને ‘ક્ષ’ જોડાક્ષર આવે છે: પરીક્ષા.',
  },
  {
    id: 'q-dwarka',
    prompt: 'Dwarka માટે સાચી ગુજરાતી જોડણી પસંદ કરો:',
    options: ['દવારકા', 'દ્વરકા', 'દ્વારકા'],
    correctIndex: 2,
    roman: 'dwarka',
    tip: '‘દ્ + વા’ જોડાક્ષર સાથે કાનો આવે છે: દ્વારકા.',
  },
  {
    id: 'q-shringar',
    prompt: 'Shringar ની સાચી જોડણી કઈ છે?',
    options: ['શ્રીંગાર', 'શૃંગાર', 'શ્રુંગાર'],
    correctIndex: 1,
    roman: 'shringar',
    tip: '‘શ’ માં ‘ૃ’ માત્રા લાગે છે: શૃંગાર.',
  },
  {
    id: 'q-rushi',
    prompt: 'Rushi માટે સાચો અક્ષર કયો છે?',
    options: ['રુષિ', 'રૂષિ', 'ઋષિ'],
    correctIndex: 2,
    roman: 'rushi',
    tip: 'શરૂઆતમાં સંસ્કૃત સ્વર ‘ઋ’ આવે છે: ઋષિ.',
  },
  {
    id: 'q-draksh',
    prompt: 'Draksh (Grapes) ની સાચી જોડણી કઈ છે?',
    options: ['દરાક્ષ', 'દ્રાક્ષ', 'દ્રક્ષ'],
    correctIndex: 1,
    roman: 'draksh',
    tip: '‘દ્ + રા’ જોડાક્ષર અને ‘ક્ષ’ સાથે: દ્રાક્ષ.',
  },
  {
    id: 'q-ashirvad',
    prompt: 'Ashirvad ની સાચી જોડણી પસંદ કરો:',
    options: ['આશિર્વાદ', 'આર્શિવાદ', 'આશીર્વાદ'],
    correctIndex: 2,
    roman: 'ashirvad',
    tip: '‘શી’ દીર્ઘ હોય છે અને રેફ ‘વ’ પર આવે છે: આશીર્વાદ.',
  },
  {
    id: 'q-krishna',
    prompt: 'Krishna માટે સાચી જોડણી કઈ છે?',
    options: ['ક્રીષ્ણ', 'ક્રુષ્ણ', 'કૃષ્ણ'],
    correctIndex: 2,
    roman: 'krishna',
    tip: '‘ક’ નીચે ‘ૃ’ માત્રા આવે છે: કૃષ્ણ.',
  },
  {
    id: 'q-hruday',
    prompt: 'Hruday (Heart) માટે સાચી જોડણી કઈ છે?',
    options: ['હ્રદય', 'હૃદય', 'હ્રુદય'],
    correctIndex: 1,
    roman: 'hruday',
    tip: '‘હ’ ની અંદર ‘ૃ’ માત્રા લાગે છે: હૃદય.',
  },
  {
    id: 'q-pruthvi',
    prompt: 'Pruthvi (Earth) ની સાચી જોડણી કઈ છે?',
    options: ['પ્રુથ્વી', 'પૃથવિ', 'પૃથ્વી'],
    correctIndex: 2,
    roman: 'pruthvi',
    tip: '‘પૃ’ માત્રા અને અંતે દીર્ઘ ‘ી’: પૃથ્વી.',
  },
  {
    id: 'q-vidyarthi',
    prompt: 'Vidyarthi (Student) ની સાચી જોડણી કઈ છે?',
    options: ['વિદ્યાર્થિ', 'વિધ્યાર્થી', 'વિદ્યાર્થી'],
    correctIndex: 2,
    roman: 'vidyarthi',
    tip: '‘દ્ય’ જોડાક્ષર અને અંતે દીર્ઘ ‘ી’: વિદ્યાર્થી.',
  },
];
