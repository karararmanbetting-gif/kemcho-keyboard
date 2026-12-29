import { useState } from 'react';
import {
  ArrowRight,
  CheckCircle2,
  Eye,
  EyeOff,
  Keyboard,
  RotateCcw,
  Volume2,
  XCircle,
} from 'lucide-react';
import {
  CONJUNCT_CARDS,
  NEWSPAPER_SNIPPETS,
  SPELLING_QUIZ,
} from '../utils/gujaratiLessons';
import { transliterateGujaratiToGujlish } from '../utils/gujaratiTransliterator';
import { UiLanguage } from '../utils/uiStrings';

type LearnSubTab = 'read' | 'quiz' | 'conjuncts';

interface HalfCharDemo {
  id: 'sth' | 'str' | 'sya';
  label: string;
  sound: string;
  keys: { ch: string; isHalant?: boolean }[];
  stages: string[];
  exampleGu: string;
  exampleRoman: string;
  noteEn: string;
  noteHi: string;
  noteGu: string;
}

const HALF_CHAR_DEMOS: HalfCharDemo[] = [
  {
    id: 'sth',
    label: 'સ્થ',
    sound: 'sth',
    keys: [
      { ch: 'સ' },
      { ch: '◌્', isHalant: true },
      { ch: 'થ' },
    ],
    stages: ['સ', 'સ્', 'સ્થ'],
    exampleGu: 'સ્થાન',
    exampleRoman: 'sthan',
    noteEn: 'Tap સ, then tap the half-key (◌્) so it becomes સ્, then tap થ.',
    noteHi: 'पहले સ दबाएँ, फिर आधा करने वाली कुंजी (◌્) दबाएँ (સ્), और फिर થ दबाएँ।',
    noteGu: 'પહેલા સ દબાવો, પછી અડધો કરવાની કી (◌્) દબાવો (સ્), અને પછી થ દબાવો.',
  },
  {
    id: 'str',
    label: 'સ્ત્ર',
    sound: 'str',
    keys: [
      { ch: 'સ' },
      { ch: '◌્', isHalant: true },
      { ch: 'ત' },
      { ch: '◌્', isHalant: true },
      { ch: 'ર' },
    ],
    stages: ['સ', 'સ્', 'સ્ત', 'સ્ત્', 'સ્ત્ર'],
    exampleGu: 'શાસ્ત્ર',
    exampleRoman: 'shastra',
    noteEn: 'Chain two halants (◌્) to join three letters seamlessly: સ્ + ત્ + ર.',
    noteHi: 'तीन अक्षर जोड़ने के लिए दो बार (◌્) दबाएँ: સ્ + ત્ + ર.',
    noteGu: 'ત્રણ અક્ષર જોડવા માટે બે વાર અડધો (◌્) દબાવો: સ્ + ત્ + ર.',
  },
  {
    id: 'sya',
    label: 'સ્યા',
    sound: 'sya',
    keys: [
      { ch: 'સ' },
      { ch: '◌્', isHalant: true },
      { ch: 'ય' },
      { ch: 'ા' },
    ],
    stages: ['સ', 'સ્', 'સ્ય', 'સ્યા'],
    exampleGu: 'સમસ્યા',
    exampleRoman: 'samasya',
    noteEn: 'Great for words like સમસ્યા — press સ, then ◌્ (સ્), then ય and ા.',
    noteHi: 'સમસ્યા जैसे शब्दों के लिए સ → ◌્ (સ્) → ય → ા दबाएँ।',
    noteGu: 'સમસ્યા જેવા શબ્દો માટે સ → ◌્ (સ્) → ય → ા દબાવો.',
  },
];

export interface LearnProgress {
  readIds: string[];
  masteredQuizIds: string[];
}

interface LearnPanelProps {
  uiLang: UiLanguage;
  progress: LearnProgress;
  onMarkRead: (id: string) => void;
  onMarkQuizMastered: (id: string) => void;
  onPracticeInKeyboard: (gujaratiText: string) => void;
}

function speakGujarati(text: string) {
  if (typeof window === 'undefined' || !('speechSynthesis' in window)) return;
  try {
    window.speechSynthesis.cancel();
    const utter = new SpeechSynthesisUtterance(text);
    utter.lang = 'gu-IN';
    utter.rate = 0.85;
    window.speechSynthesis.speak(utter);
  } catch {
    // ignore speech synthesis errors on unsupported browsers
  }
}

export function LearnPanel({
  uiLang,
  progress,
  onMarkRead,
  onMarkQuizMastered,
  onPracticeInKeyboard,
}: LearnPanelProps) {
  const [subTab, setSubTab] = useState<LearnSubTab>('read');
  const [snippetIdx, setSnippetIdx] = useState<number>(0);
  const [showHelper, setShowHelper] = useState<boolean>(true);
  const [selectedWordKey, setSelectedWordKey] = useState<string | null>(null);

  const [quizIdx, setQuizIdx] = useState<number>(0);
  const [pickedOption, setPickedOption] = useState<number | null>(null);
  const [demoId, setDemoId] = useState<HalfCharDemo['id']>('sth');

  const snippet = NEWSPAPER_SNIPPETS[snippetIdx];
  const quiz = SPELLING_QUIZ[quizIdx];
  const activeDemo = HALF_CHAR_DEMOS.find((d) => d.id === demoId) ?? HALF_CHAR_DEMOS[0];
  const isSnippetRead = progress.readIds.includes(snippet.id);

  const handleSelectOption = (idx: number) => {
    if (pickedOption !== null) return;
    setPickedOption(idx);
    if (idx === quiz.correctIndex) {
      onMarkQuizMastered(quiz.id);
    }
  };

  const handleNextQuiz = () => {
    setPickedOption(null);
    setQuizIdx((prev) => (prev + 1) % SPELLING_QUIZ.length);
  };

  const handleNextSnippet = () => {
    setSelectedWordKey(null);
    setSnippetIdx((prev) => (prev + 1) % NEWSPAPER_SNIPPETS.length);
  };

  const activeWord = snippet.words.find((w) => w.gu === selectedWordKey) ?? null;

  return (
    <div className="space-y-3.5">
      {/* Compact genuine progress summary */}
      <div className="flex items-center justify-between gap-2 px-3 py-2 rounded-xl bg-[#F4F8F9] border border-[#E2E8F0] text-xs text-[#334155]">
        <span>
          {uiLang === 'en' ? 'Read' : uiLang === 'hi' ? 'पढ़ा' : 'વાંચ્યું'}:{' '}
          <strong className="text-[#0B5D6B] tabular-nums">
            {progress.readIds.length}/{NEWSPAPER_SNIPPETS.length}
          </strong>
        </span>
        <span>
          {uiLang === 'en' ? 'Quiz mastered' : uiLang === 'hi' ? 'क्विज़ सीखा' : 'જોડણી શીખી'}:{' '}
          <strong className="text-[#0B5D6B] tabular-nums">
            {progress.masteredQuizIds.length}/{SPELLING_QUIZ.length}
          </strong>
        </span>
      </div>

      {/* Sub-mode switcher */}
      <div className="grid grid-cols-3 gap-1 p-1 bg-[#EEF1F5] rounded-xl">
        {(
          [
            {
              id: 'read',
              label:
                uiLang === 'en' ? 'Read News' : uiLang === 'hi' ? 'समाचार पढ़ें' : 'સમાચાર વાંચન',
            },
            {
              id: 'quiz',
              label:
                uiLang === 'en' ? 'Exam Quiz' : uiLang === 'hi' ? 'परीक्षा क्विज़' : 'પરીક્ષા ક્વિઝ',
            },
            {
              id: 'conjuncts',
              label:
                uiLang === 'en' ? 'Conjuncts' : uiLang === 'hi' ? 'जोड़ाक्षर' : 'જોડાક્ષર',
            },
          ] as const
        ).map((t) => (
          <button
            key={t.id}
            type="button"
            onClick={() => setSubTab(t.id)}
            className={`min-h-[34px] px-1.5 rounded-lg text-[11px] font-semibold whitespace-nowrap truncate transition-colors cursor-pointer ${
              subTab === t.id
                ? 'bg-white text-[#0B5D6B] shadow-sm'
                : 'text-[#475569] hover:text-[#0F172A]'
            }`}
          >
            {t.label}
          </button>
        ))}
      </div>

      {/* Subtle visual indicator banner jumping straight to the joḍākṣar tutorial */}
      {subTab !== 'conjuncts' && (
        <button
          type="button"
          onClick={() => setSubTab('conjuncts')}
          className="w-full px-3 py-2 rounded-xl border border-[#0B5D6B]/25 bg-[#F4F8F9] hover:bg-[#E7F2F4] transition-colors flex items-center justify-between gap-2 text-left cursor-pointer"
        >
          <div className="flex items-center gap-2 min-w-0">
            <span className="font-gujarati inline-flex items-center justify-center w-7 h-7 rounded-lg bg-white border border-[#0B5D6B]/40 text-[#0B5D6B] text-sm font-bold shadow-[0_1px_0_rgba(11,93,107,0.2)] shrink-0">
              ◌્
            </span>
            <div className="min-w-0">
              <p className="text-[11px] font-bold text-[#0F172A] leading-tight truncate">
                {uiLang === 'en'
                  ? 'How to type half-letters (joḍākṣar)'
                  : uiLang === 'hi'
                    ? 'आधा अक्षर (जोड़ाक्षर) कैसे लिखें'
                    : 'અડધો અક્ષર (જોડાક્ષર) કેવી રીતે લખવો'}
              </p>
              <p className="font-gujarati text-[10px] text-[#475569] leading-tight truncate">
                {uiLang === 'en'
                  ? 'Quick visual guide for સ્થ, સ્ત્ર & સ્યા'
                  : uiLang === 'hi'
                    ? 'સ્થ, સ્ત્ર और સ્યા का आसान तरीका देखें'
                    : 'સ્થ, સ્ત્ર અને સ્યા માટે સરળ રીત જુઓ'}
              </p>
            </div>
          </div>
          <ArrowRight className="w-4 h-4 text-[#0B5D6B] shrink-0" />
        </button>
      )}

      {subTab === 'read' && (
        <div className="space-y-3">
          {/* Category + Helper toggle */}
          <div className="flex items-center justify-between gap-2">
            <span className="font-gujarati text-xs font-semibold text-[#0B5D6B]">
              {snippet.category} · {snippetIdx + 1}/{NEWSPAPER_SNIPPETS.length}
            </span>
            <div className="flex items-center gap-1.5">
              <button
                type="button"
                onClick={() => speakGujarati(`${snippet.headlineGu}. ${snippet.bodyGu}`)}
                className="h-7 px-2 rounded-lg bg-[#F1F5F9] hover:bg-[#E2E8F0] text-[#0F172A] text-[11px] font-semibold inline-flex items-center gap-1 cursor-pointer"
                title="Listen"
              >
                <Volume2 className="w-3.5 h-3.5 text-[#0B5D6B]" />
                <span>{uiLang === 'en' ? 'Listen' : uiLang === 'hi' ? 'सुनें' : 'સાંભળો'}</span>
              </button>
              <button
                type="button"
                onClick={() => setShowHelper((v) => !v)}
                className="h-7 px-2 rounded-lg bg-[#F1F5F9] hover:bg-[#E2E8F0] text-[#334155] text-[11px] font-semibold inline-flex items-center gap-1 cursor-pointer"
              >
                {showHelper ? (
                  <EyeOff className="w-3.5 h-3.5" />
                ) : (
                  <Eye className="w-3.5 h-3.5" />
                )}
                <span>
                  {showHelper
                    ? uiLang === 'en'
                      ? 'Test me'
                      : 'છુપાવો'
                    : uiLang === 'en'
                      ? 'Hint'
                      : 'મદદ'}
                </span>
              </button>
            </div>
          </div>

          {/* Newspaper snippet card */}
          <div className="rounded-2xl border border-[#CBD5E1] bg-white p-3.5 space-y-2">
            <p className="font-gujarati text-[18px] font-bold text-[#0F172A] leading-snug">
              {snippet.headlineGu}
            </p>
            <p className="font-gujarati text-[15px] text-[#334155] leading-relaxed">
              {snippet.bodyGu}
            </p>

            {showHelper && (
              <div className="pt-2 border-t border-[#F1F5F9] space-y-1">
                <p className="text-xs font-semibold text-[#0B5D6B] leading-relaxed">
                  {transliterateGujaratiToGujlish(snippet.headlineGu, {
                    casing: 'sentence',
                    spellingStyle: 'casual',
                    customDictionary: {},
                  })}
                </p>
                <p className="text-[11px] text-[#64748B] leading-relaxed">
                  {uiLang === 'en' ? snippet.summaryEn : snippet.summaryHi}
                </p>
              </div>
            )}
          </div>

          {/* Tappable difficult words from this article */}
          <div>
            <p className="text-[11px] font-semibold text-[#64748B] mb-1.5">
              {uiLang === 'en'
                ? 'Tap a word to hear & learn it:'
                : uiLang === 'hi'
                  ? 'अर्थ और उच्चारण जानने के लिए शब्द दबाएं:'
                  : 'અર્થ અને ઉચ્ચાર જાણવા શબ્દ પર ટૅપ કરો:'}
            </p>
            <div className="flex flex-wrap gap-1.5">
              {snippet.words.map((w) => {
                const isSelected = selectedWordKey === w.gu;
                return (
                  <button
                    key={w.gu}
                    type="button"
                    onClick={() => {
                      setSelectedWordKey(w.gu);
                      speakGujarati(w.gu);
                    }}
                    className={`font-gujarati h-8 px-2.5 rounded-lg border text-[14px] font-medium transition-colors cursor-pointer ${
                      isSelected
                        ? 'bg-[#0B5D6B] border-[#0B5D6B] text-white'
                        : 'bg-white border-[#CBD5E1] text-[#0F172A] hover:border-[#0B5D6B]'
                    }`}
                  >
                    {w.gu}
                  </button>
                );
              })}
            </div>

            {activeWord && (
              <div className="mt-2 px-3 py-2 rounded-xl bg-amber-50 border border-amber-200 flex items-center justify-between gap-2">
                <div className="min-w-0">
                  <p className="font-gujarati text-sm font-bold text-[#0F172A]">
                    {activeWord.gu}{' '}
                    <span className="font-mono text-xs font-semibold text-[#0B5D6B]">
                      ({activeWord.sound})
                    </span>
                  </p>
                  <p className="text-xs text-[#475569]">
                    {activeWord.meaningGu} · {activeWord.meaningEn}
                  </p>
                </div>
                <button
                  type="button"
                  onClick={() => speakGujarati(activeWord.gu)}
                  aria-label="Speak word"
                  className="w-8 h-8 rounded-full bg-white border border-amber-200 flex items-center justify-center shrink-0 cursor-pointer"
                >
                  <Volume2 className="w-4 h-4 text-[#0B5D6B]" />
                </button>
              </div>
            )}
          </div>

          {/* Actions */}
          <div className="flex items-center gap-2 pt-1">
            <button
              type="button"
              onClick={() => onMarkRead(snippet.id)}
              className={`flex-1 min-h-[40px] rounded-xl text-xs font-semibold inline-flex items-center justify-center gap-1.5 transition-colors cursor-pointer ${
                isSnippetRead
                  ? 'bg-emerald-50 border border-emerald-300 text-emerald-800'
                  : 'bg-[#0B5D6B] hover:bg-[#084853] text-white'
              }`}
            >
              <CheckCircle2 className="w-4 h-4" />
              <span>
                {isSnippetRead
                  ? uiLang === 'en'
                    ? 'Done reading'
                    : 'વંચાઈ ગયું'
                  : uiLang === 'en'
                    ? 'Mark Read'
                    : 'વાંચી લીધું'}
              </span>
            </button>

            <button
              type="button"
              onClick={() => onPracticeInKeyboard(snippet.headlineGu)}
              className="min-h-[40px] px-3 rounded-xl border border-[#CBD5E1] bg-white hover:border-[#0B5D6B] text-[#0F172A] text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer"
              title="Practice in Keyboard"
            >
              <Keyboard className="w-4 h-4 text-[#0B5D6B]" />
              <span>{uiLang === 'en' ? 'Type' : 'લખો'}</span>
            </button>

            <button
              type="button"
              onClick={handleNextSnippet}
              className="min-h-[40px] px-3 rounded-xl bg-[#F1F5F9] hover:bg-[#E2E8F0] text-[#0F172A] text-xs font-semibold cursor-pointer"
            >
              {uiLang === 'en' ? 'Next →' : 'આગળ →'}
            </button>
          </div>
        </div>
      )}

      {subTab === 'quiz' && (
        <div className="space-y-3">
          <div className="flex items-center justify-between text-xs text-[#64748B]">
            <span>
              {uiLang === 'en' ? 'Question' : 'પ્રશ્ન'} {quizIdx + 1}/{SPELLING_QUIZ.length}
            </span>
            <span className="font-mono text-[#0B5D6B] font-semibold">{quiz.roman}</span>
          </div>

          <div className="rounded-2xl border border-[#CBD5E1] bg-white p-4 space-y-3">
            <p className="font-gujarati text-[16px] font-bold text-[#0F172A] leading-snug">
              {quiz.prompt}
            </p>

            <div className="space-y-2">
              {quiz.options.map((opt, idx) => {
                const isPicked = pickedOption === idx;
                const isRight = idx === quiz.correctIndex;
                let styleClass =
                  'bg-[#F8FAFC] border-[#CBD5E1] text-[#0F172A] hover:border-[#0B5D6B]';
                if (pickedOption !== null) {
                  if (isRight) {
                    styleClass = 'bg-emerald-50 border-emerald-500 text-emerald-900';
                  } else if (isPicked) {
                    styleClass = 'bg-red-50 border-red-400 text-red-900';
                  } else {
                    styleClass = 'bg-[#F8FAFC] border-[#E2E8F0] text-[#94A3B8]';
                  }
                }

                return (
                  <button
                    key={opt}
                    type="button"
                    onClick={() => handleSelectOption(idx)}
                    className={`font-gujarati w-full min-h-[44px] px-3.5 rounded-xl border text-[16px] font-semibold flex items-center justify-between transition-colors cursor-pointer ${styleClass}`}
                  >
                    <span>{opt}</span>
                    {pickedOption !== null && isRight && (
                      <CheckCircle2 className="w-4 h-4 text-emerald-600 shrink-0" />
                    )}
                    {pickedOption !== null && isPicked && !isRight && (
                      <XCircle className="w-4 h-4 text-red-500 shrink-0" />
                    )}
                  </button>
                );
              })}
            </div>

            {pickedOption !== null && (
              <div className="pt-2 border-t border-[#F1F5F9] space-y-2">
                <p className="font-gujarati text-xs text-[#334155] leading-relaxed">{quiz.tip}</p>
                <div className="flex items-center gap-2">
                  <button
                    type="button"
                    onClick={() => onPracticeInKeyboard(quiz.options[quiz.correctIndex])}
                    className="min-h-[38px] px-3 rounded-xl border border-[#CBD5E1] text-xs font-semibold text-[#0F172A] inline-flex items-center gap-1.5 cursor-pointer"
                  >
                    <Keyboard className="w-3.5 h-3.5 text-[#0B5D6B]" />
                    <span>{uiLang === 'en' ? 'Type it' : 'લખીને જુઓ'}</span>
                  </button>
                  <button
                    type="button"
                    onClick={handleNextQuiz}
                    className="flex-1 min-h-[38px] rounded-xl bg-[#0B5D6B] hover:bg-[#084853] text-white text-xs font-semibold cursor-pointer"
                  >
                    {uiLang === 'en' ? 'Next Question →' : 'બીજો પ્રશ્ન →'}
                  </button>
                </div>
              </div>
            )}
          </div>

          <button
            type="button"
            onClick={() => {
              setPickedOption(null);
              setQuizIdx(0);
            }}
            className="text-xs text-[#64748B] hover:text-[#0B5D6B] inline-flex items-center gap-1 cursor-pointer"
          >
            <RotateCcw className="w-3.5 h-3.5" />
            <span>{uiLang === 'en' ? 'Restart quiz' : 'ફરીથી શરૂ કરો'}</span>
          </button>
        </div>
      )}

      {subTab === 'conjuncts' && (
        <div className="space-y-3">
          {/* Dedicated Half-Character (Joḍākṣar) Tutorial Card */}
          <div className="rounded-2xl border border-[#0B5D6B]/30 bg-gradient-to-br from-[#F4F8F9] to-white p-3.5 space-y-3">
            <div className="flex items-start justify-between gap-2">
              <div className="flex items-center gap-2.5 min-w-0">
                <div className="relative shrink-0">
                  <span
                    aria-hidden="true"
                    className="font-gujarati inline-flex flex-col items-center justify-center w-11 h-11 rounded-xl bg-white border-2 border-[#0B5D6B] text-[#0B5D6B] shadow-[0_2px_0_rgba(11,93,107,0.22)]"
                  >
                    <span className="text-lg font-bold leading-none">◌્</span>
                    <span className="text-[8px] font-semibold uppercase tracking-wide leading-none mt-0.5">
                      {uiLang === 'hi' ? 'आधा' : uiLang === 'gu' ? 'અડધો' : 'half'}
                    </span>
                  </span>
                </div>
                <div className="min-w-0">
                  <p className="text-xs font-bold text-[#0F172A] leading-snug">
                    {uiLang === 'en'
                      ? 'Half-Character (Joḍākṣar) Guide'
                      : uiLang === 'hi'
                        ? 'आधा अक्षर (जोड़ाक्षर) गाइड'
                        : 'અડધો અક્ષર (જોડાક્ષર) માર્ગદર્શિકા'}
                  </p>
                  <p className="text-[11px] text-[#475569] leading-snug mt-0.5">
                    {uiLang === 'en'
                      ? 'Tap the highlighted ◌્ key after any consonant to make it half.'
                      : uiLang === 'hi'
                        ? 'किसी भी व्यंजन के बाद ◌્ कुंजी दबाकर उसे आधा बनाएँ।'
                        : 'કોઈપણ વ્યંજન પછી ◌્ કી દબાવીને તેને અડધો બનાવો.'}
                  </p>
                </div>
              </div>
              <span className="font-gujarati text-[11px] font-bold px-2 py-0.5 rounded-md bg-amber-50 border border-amber-200 text-amber-800 whitespace-nowrap shrink-0">
                સ્ + થ = સ્થ
              </span>
            </div>

            {/* Interactive example selector */}
            <div className="flex items-center gap-1.5">
              {HALF_CHAR_DEMOS.map((demo) => {
                const active = demo.id === activeDemo.id;
                return (
                  <button
                    key={demo.id}
                    type="button"
                    onClick={() => setDemoId(demo.id)}
                    className={`flex-1 min-h-[34px] px-2 rounded-lg border text-xs font-semibold inline-flex items-center justify-center gap-1.5 transition-colors cursor-pointer ${
                      active
                        ? 'bg-[#0B5D6B] border-[#0B5D6B] text-white'
                        : 'bg-white border-[#CBD5E1] text-[#0F172A] hover:border-[#0B5D6B]'
                    }`}
                  >
                    <span className="font-gujarati text-[15px] leading-none">{demo.label}</span>
                    <span
                      className={`font-mono text-[10px] ${
                        active ? 'text-white/80' : 'text-[#64748B]'
                      }`}
                    >
                      {demo.sound}
                    </span>
                  </button>
                );
              })}
            </div>

            {/* Visual keycap sequence */}
            <div className="rounded-xl bg-white border border-[#E2E8F0] p-2.5 space-y-2">
              <div className="flex flex-wrap items-center justify-center gap-1">
                {activeDemo.keys.map((k, idx) => (
                  <div key={`${activeDemo.id}-${idx}`} className="inline-flex items-center gap-1">
                    <span
                      className={`font-gujarati inline-flex flex-col items-center justify-center min-w-[34px] h-9 px-2 rounded-lg border text-[16px] font-bold ${
                        k.isHalant
                          ? 'bg-[#0B5D6B]/10 border-[#0B5D6B] text-[#0B5D6B] shadow-[0_2px_0_rgba(11,93,107,0.2)]'
                          : 'bg-[#F8FAFC] border-[#CBD5E1] text-[#0F172A] shadow-[0_2px_0_#E2E8F0]'
                      }`}
                    >
                      {k.ch}
                    </span>
                    {idx < activeDemo.keys.length - 1 && (
                      <span className="text-[11px] font-bold text-[#94A3B8]">+</span>
                    )}
                  </div>
                ))}
                <span className="text-xs font-bold text-[#94A3B8] mx-0.5">=</span>
                <span className="font-gujarati inline-flex items-center justify-center h-9 px-2.5 rounded-lg bg-amber-50 border border-amber-300 text-[#0F172A] text-[18px] font-bold">
                  {activeDemo.label}
                </span>
              </div>

              {/* Live formation stage indicator */}
              <div className="flex flex-wrap items-center justify-center gap-1 pt-1.5 border-t border-[#F1F5F9]">
                {activeDemo.stages.map((stage, idx) => {
                  const isLast = idx === activeDemo.stages.length - 1;
                  return (
                    <div key={`${activeDemo.id}-st-${idx}`} className="inline-flex items-center gap-1">
                      <span
                        className={`font-gujarati px-1.5 py-0.5 rounded text-[12px] font-semibold ${
                          isLast
                            ? 'bg-emerald-50 text-emerald-800 border border-emerald-200'
                            : 'bg-[#F1F5F9] text-[#475569]'
                        }`}
                      >
                        {stage}
                      </span>
                      {!isLast && <span className="text-[10px] text-[#94A3B8]">→</span>}
                    </div>
                  );
                })}
              </div>

              <p className="text-[11px] text-[#475569] leading-relaxed text-center">
                {uiLang === 'en'
                  ? activeDemo.noteEn
                  : uiLang === 'hi'
                    ? activeDemo.noteHi
                    : activeDemo.noteGu}
              </p>
            </div>

            {/* Quick try & listen actions */}
            <div className="flex items-center gap-2">
              <button
                type="button"
                onClick={() => speakGujarati(activeDemo.exampleGu)}
                className="min-h-[36px] px-3 rounded-xl bg-white border border-[#CBD5E1] hover:border-[#0B5D6B] text-[#0F172A] text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer"
              >
                <Volume2 className="w-3.5 h-3.5 text-[#0B5D6B]" />
                <span className="font-gujarati">{activeDemo.exampleGu}</span>
                <span className="font-mono text-[10px] text-[#64748B]">
                  ({activeDemo.exampleRoman})
                </span>
              </button>
              <button
                type="button"
                onClick={() => onPracticeInKeyboard(activeDemo.exampleGu)}
                className="flex-1 min-h-[36px] px-3 rounded-xl bg-[#0B5D6B] hover:bg-[#084853] text-white text-xs font-semibold inline-flex items-center justify-center gap-1.5 cursor-pointer"
              >
                <Keyboard className="w-3.5 h-3.5" />
                <span>
                  {uiLang === 'en'
                    ? 'Try in keyboard'
                    : uiLang === 'hi'
                      ? 'कीबोर्ड में आज़माएँ'
                      : 'કીબોર્ડમાં લખી જુઓ'}
                </span>
              </button>
            </div>
          </div>

          <div className="grid grid-cols-2 gap-2">
            {CONJUNCT_CARDS.map((card) => (
              <button
                key={card.glyph}
                type="button"
                onClick={() => {
                  speakGujarati(card.exampleGu);
                  onPracticeInKeyboard(card.exampleGu);
                }}
                className="text-left p-2.5 rounded-xl border border-[#E2E8F0] bg-white hover:border-[#0B5D6B] transition-colors cursor-pointer"
              >
                <div className="flex items-baseline justify-between gap-1">
                  <span className="font-gujarati text-2xl font-bold text-[#0B5D6B]">
                    {card.glyph}
                  </span>
                  <span className="font-mono text-[11px] font-semibold text-[#64748B]">
                    {card.sound}
                  </span>
                </div>
                <p className="font-gujarati text-[11px] text-[#475569] mt-0.5">{card.parts}</p>
                <p className="font-gujarati text-[13px] font-semibold text-[#0F172A] mt-1">
                  {card.exampleGu}{' '}
                  <span className="font-mono text-[10px] font-normal text-[#64748B]">
                    {card.exampleRoman}
                  </span>
                </p>
                <p className="font-gujarati text-[10px] text-[#64748B] mt-0.5 leading-snug">
                  {card.tip}
                </p>
              </button>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
