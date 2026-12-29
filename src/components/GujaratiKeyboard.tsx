import { useEffect, useMemo, useRef, useState } from 'react';
import { CornerDownLeft, Delete, Smile } from 'lucide-react';
import {
  TransliterationOptions,
  getPredictiveWords,
  transliterateGujaratiToGujlish,
} from '../utils/gujaratiTransliterator';
import { playKeyClick } from '../utils/sound';
import { UiCopy } from '../utils/uiStrings';

type KeyboardLayer = 'consonants' | 'vowels' | 'symbols' | 'emoji';

interface KeyDef {
  ch: string;
  hint?: string;
}

const MATRA_DEFS: KeyDef[] = [
  { ch: 'ા', hint: 'aa' },
  { ch: 'િ', hint: 'i' },
  { ch: 'ી', hint: 'ee' },
  { ch: 'ુ', hint: 'u' },
  { ch: 'ૂ', hint: 'oo' },
  { ch: 'ે', hint: 'e' },
  { ch: 'ૈ', hint: 'ai' },
  { ch: 'ો', hint: 'o' },
  { ch: 'ૌ', hint: 'au' },
  { ch: 'ં', hint: 'n/m' },
  { ch: '્', hint: 'half' },
  { ch: 'ૃ', hint: 'ru' },
];

const CONSONANT_ROWS: KeyDef[][] = [
  [
    { ch: 'ક', hint: 'k' },
    { ch: 'ખ', hint: 'kh' },
    { ch: 'ગ', hint: 'g' },
    { ch: 'ઘ', hint: 'gh' },
    { ch: 'ચ', hint: 'ch' },
    { ch: 'છ', hint: 'chh' },
    { ch: 'જ', hint: 'j' },
    { ch: 'ઝ', hint: 'jh' },
    { ch: 'ટ', hint: 't' },
  ],
  [
    { ch: 'ઠ', hint: 'th' },
    { ch: 'ડ', hint: 'd' },
    { ch: 'ઢ', hint: 'dh' },
    { ch: 'ણ', hint: 'n' },
    { ch: 'ત', hint: 't' },
    { ch: 'થ', hint: 'th' },
    { ch: 'દ', hint: 'd' },
    { ch: 'ધ', hint: 'dh' },
    { ch: 'ન', hint: 'n' },
  ],
  [
    { ch: 'પ', hint: 'p' },
    { ch: 'ફ', hint: 'f' },
    { ch: 'બ', hint: 'b' },
    { ch: 'ભ', hint: 'bh' },
    { ch: 'મ', hint: 'm' },
    { ch: 'ય', hint: 'y' },
    { ch: 'ર', hint: 'r' },
    { ch: 'લ', hint: 'l' },
    { ch: 'વ', hint: 'v' },
  ],
  [
    { ch: 'શ', hint: 'sh' },
    { ch: 'ષ', hint: 'sh' },
    { ch: 'સ', hint: 's' },
    { ch: 'હ', hint: 'h' },
    { ch: 'ળ', hint: 'l' },
    { ch: 'ક્ષ', hint: 'ksh' },
    { ch: 'જ્ઞ', hint: 'gn' },
  ],
];

const VOWEL_ROWS: KeyDef[][] = [
  [
    { ch: 'અ', hint: 'a' },
    { ch: 'આ', hint: 'aa' },
    { ch: 'ઇ', hint: 'i' },
    { ch: 'ઈ', hint: 'ee' },
    { ch: 'ઉ', hint: 'u' },
    { ch: 'ઊ', hint: 'oo' },
    { ch: 'ઋ', hint: 'ru' },
  ],
  [
    { ch: 'એ', hint: 'e' },
    { ch: 'ઐ', hint: 'ai' },
    { ch: 'ઓ', hint: 'o' },
    { ch: 'ઔ', hint: 'au' },
    { ch: 'અં', hint: 'am' },
    { ch: 'અઃ', hint: 'ah' },
    { ch: 'ઍ', hint: 'ae' },
  ],
  [
    { ch: 'ત્ર', hint: 'tr' },
    { ch: 'શ્ર', hint: 'shr' },
    { ch: 'શૃ', hint: 'shru' },
    { ch: 'દ્રા', hint: 'dra' },
    { ch: 'દ્વા', hint: 'dwa' },
    { ch: 'કૃ', hint: 'kru' },
    { ch: 'હૃ', hint: 'hru' },
  ],
  [
    { ch: '।', hint: '.' },
    { ch: ',', hint: ',' },
    { ch: '?', hint: '?' },
    { ch: '!', hint: '!' },
    { ch: 'ઑ', hint: 'ao' },
    { ch: 'ઁ', hint: 'n' },
  ],
];

const SYMBOL_ROWS: KeyDef[][] = [
  [
    { ch: '૧', hint: '1' },
    { ch: '૨', hint: '2' },
    { ch: '૩', hint: '3' },
    { ch: '૪', hint: '4' },
    { ch: '૫', hint: '5' },
    { ch: '૬', hint: '6' },
    { ch: '૭', hint: '7' },
    { ch: '૮', hint: '8' },
    { ch: '૯', hint: '9' },
    { ch: '૦', hint: '0' },
  ],
  [
    { ch: '1' },
    { ch: '2' },
    { ch: '3' },
    { ch: '4' },
    { ch: '5' },
    { ch: '6' },
    { ch: '7' },
    { ch: '8' },
    { ch: '9' },
    { ch: '0' },
  ],
  [
    { ch: '?' },
    { ch: '!' },
    { ch: ',' },
    { ch: '.' },
    { ch: ':' },
    { ch: ';' },
    { ch: '-' },
    { ch: '(' },
    { ch: ')' },
    { ch: '@' },
  ],
  [
    { ch: '₹' },
    { ch: '/' },
    { ch: '&' },
    { ch: '+' },
    { ch: '=' },
    { ch: '"' },
    { ch: "'" },
    { ch: '*' },
    { ch: '#' },
    { ch: '%' },
  ],
];

const EMOJI_ROWS: KeyDef[][] = [
  [
    { ch: '😂' },
    { ch: '🤣' },
    { ch: '❤️' },
    { ch: '🙏' },
    { ch: '👍' },
    { ch: '👌' },
    { ch: '😍' },
    { ch: '🥰' },
  ],
  [
    { ch: '😊' },
    { ch: '😅' },
    { ch: '🔥' },
    { ch: '😎' },
    { ch: '💯' },
    { ch: '🎉' },
    { ch: '✨' },
    { ch: '🤝' },
  ],
  [
    { ch: '🤗' },
    { ch: '😘' },
    { ch: '🥳' },
    { ch: '😇' },
    { ch: '🤔' },
    { ch: '🙌' },
    { ch: '👏' },
    { ch: '💪' },
  ],
  [
    { ch: '😭' },
    { ch: '😜' },
    { ch: '🤩' },
    { ch: '🫶' },
    { ch: '☕' },
    { ch: '🍕' },
  ],
];

const BASE_CONSONANTS = new Set([
  'ક', 'ખ', 'ગ', 'ઘ', 'ઙ', 'ચ', 'છ', 'જ', 'ઝ', 'ઞ',
  'ટ', 'ઠ', 'ડ', 'ઢ', 'ણ', 'ત', 'થ', 'દ', 'ધ', 'ન',
  'પ', 'ફ', 'બ', 'ભ', 'મ', 'ય', 'ર', 'લ', 'ળ', 'વ',
  'શ', 'ષ', 'સ', 'હ',
]);

interface GujaratiKeyboardProps {
  lastChar: string;
  activeWordPrefix: string;
  customDictionary: Record<string, string>;
  transliterationOptions: TransliterationOptions;
  showHints: boolean;
  soundEnabled: boolean;
  onInsert: (text: string) => void;
  onReplaceActiveWord: (word: string) => void;
  onBackspace: () => void;
  onEnter: () => void;
  onSend: () => void;
  canSend: boolean;
  copy: UiCopy;
}

export function GujaratiKeyboard({
  lastChar,
  activeWordPrefix,
  customDictionary,
  transliterationOptions,
  showHints,
  soundEnabled,
  onInsert,
  onReplaceActiveWord,
  onBackspace,
  onEnter,
  onSend,
  canSend,
  copy,
}: GujaratiKeyboardProps) {
  const [layer, setLayer] = useState<KeyboardLayer>('consonants');
  const holdTimeoutRef = useRef<number | null>(null);
  const holdIntervalRef = useRef<number | null>(null);

  const stopBackspaceRepeat = () => {
    if (holdTimeoutRef.current !== null) {
      window.clearTimeout(holdTimeoutRef.current);
      holdTimeoutRef.current = null;
    }
    if (holdIntervalRef.current !== null) {
      window.clearInterval(holdIntervalRef.current);
      holdIntervalRef.current = null;
    }
  };

  useEffect(() => {
    return () => stopBackspaceRepeat();
  }, []);

  const handleKeyPress = (ch: string) => {
    if (soundEnabled) playKeyClick(false);
    onInsert(ch);
  };

  const handleSpecialPress = (fn: () => void) => {
    if (soundEnabled) playKeyClick(true);
    fn();
  };

  const startBackspaceRepeat = () => {
    stopBackspaceRepeat();
    handleSpecialPress(onBackspace);
    holdTimeoutRef.current = window.setTimeout(() => {
      holdIntervalRef.current = window.setInterval(() => {
        onBackspace();
      }, 65);
    }, 380);
  };

  const previewBase = BASE_CONSONANTS.has(lastChar) ? lastChar : '';
  const activeRows =
    layer === 'consonants'
      ? CONSONANT_ROWS
      : layer === 'vowels'
        ? VOWEL_ROWS
        : layer === 'symbols'
          ? SYMBOL_ROWS
          : EMOJI_ROWS;

  const predictedWords = useMemo(() => {
    const words = getPredictiveWords(activeWordPrefix, customDictionary);
    return words.map((gu) => ({
      gu,
      en: transliterateGujaratiToGujlish(gu, {
        ...transliterationOptions,
        casing: 'lower',
      }),
    }));
  }, [activeWordPrefix, customDictionary, transliterationOptions]);

  const isFiltering = activeWordPrefix.trim().length > 0;

  return (
    <div
      className="w-full bg-[#E5E9EF] select-none pb-safe"
      role="group"
      aria-label="Gujarati Keyboard"
    >
      <div className="max-w-3xl mx-auto px-1.5 sm:px-3 pt-1.5">
        {/* Live Predictive Word Strip with tiny Gujlish preview */}
        <div className="flex items-center gap-1 overflow-x-auto no-scrollbar pb-1.5 mb-1 border-b border-[#D2D8E2]">
          {predictedWords.map(({ gu, en }, idx) => {
            const isPrimary = isFiltering && idx === 0 && gu.startsWith(activeWordPrefix.trim());
            return (
              <button
                key={gu}
                type="button"
                onClick={() => handleSpecialPress(() => onReplaceActiveWord(gu))}
                className={`shrink-0 whitespace-nowrap min-h-[38px] px-2.5 py-0.5 rounded-md flex flex-col items-center justify-center transition-colors cursor-pointer ${
                  isPrimary
                    ? 'bg-[#0B5D6B]/12 text-[#0B5D6B] ring-1 ring-[#0B5D6B]/25 hover:bg-[#0B5D6B] hover:text-white group'
                    : 'text-[#1E293B] hover:bg-white active:bg-[#0B5D6B] active:text-white group'
                }`}
              >
                <span className="font-gujarati text-[14px] leading-tight font-medium">
                  {gu}
                </span>
                <span
                  className={`text-[9px] leading-tight font-mono ${
                    isPrimary
                      ? 'text-[#0B5D6B]/80 group-hover:text-white/85'
                      : 'text-[#64748B] group-active:text-white/85'
                  }`}
                >
                  {en}
                </span>
              </button>
            );
          })}
        </div>

        {/* Dynamic Barakhadi / Matra Row */}
        <div className="flex items-center gap-1 overflow-x-auto no-scrollbar pb-1.5 mb-1.5">
          {MATRA_DEFS.map((m) => (
            <button
              key={m.ch}
              type="button"
              onClick={() => handleKeyPress(m.ch)}
              className="keycap shrink-0 flex-1 min-w-[34px] h-[38px] sm:h-[42px] px-0.5 rounded-[7px] flex flex-col items-center justify-center cursor-pointer"
              title={`${previewBase || 'ક'}${m.ch} (${m.hint})`}
            >
              <span
                className={`font-gujarati text-[16px] sm:text-[18px] leading-none font-semibold ${
                  previewBase ? 'text-[#0B5D6B]' : 'text-[#0F172A]'
                }`}
              >
                {previewBase ? `${previewBase}${m.ch}` : `◌${m.ch}`}
              </span>
              {showHints && m.hint && (
                <span className="text-[9px] leading-none text-[#64748B] mt-0.5 font-mono">
                  {m.hint}
                </span>
              )}
            </button>
          ))}
        </div>

        {/* Keycap Rows */}
        <div className="flex flex-col gap-1.5">
          {activeRows.map((row, rowIdx) => {
            const isLastRow = rowIdx === activeRows.length - 1;
            return (
              <div key={`${layer}-${rowIdx}`} className="flex items-center justify-center gap-1 sm:gap-1.5">
                {isLastRow && (
                  <button
                    type="button"
                    onClick={() =>
                      handleSpecialPress(() =>
                        setLayer((prev) => (prev === 'vowels' ? 'consonants' : 'vowels'))
                      )
                    }
                    className="keycap-fn font-gujarati min-w-[44px] sm:min-w-[58px] h-[42px] sm:h-[48px] px-1.5 rounded-[7px] text-[12px] sm:text-[13px] font-semibold text-[#1E293B] flex items-center justify-center shrink-0 whitespace-nowrap cursor-pointer"
                  >
                    {layer === 'vowels' ? copy.kbConsonants : copy.kbVowels}
                  </button>
                )}

                {row.map((key) => (
                  <button
                    key={`${layer}-${key.ch}`}
                    type="button"
                    onClick={() => handleKeyPress(key.ch)}
                    className="keycap flex-1 min-w-0 h-[42px] sm:h-[48px] rounded-[7px] flex flex-col items-center justify-center cursor-pointer"
                  >
                    <span
                      className={`leading-none ${
                        layer === 'emoji'
                          ? 'text-[22px] sm:text-[24px]'
                          : 'font-gujarati text-[18px] sm:text-[21px] font-medium text-[#0F172A]'
                      }`}
                    >
                      {key.ch}
                    </span>
                    {layer !== 'emoji' && showHints && key.hint && (
                      <span className="text-[9px] sm:text-[10px] leading-none text-[#64748B] mt-0.5 font-mono">
                        {key.hint}
                      </span>
                    )}
                  </button>
                ))}

                {isLastRow && (
                  <button
                    type="button"
                    onPointerDown={startBackspaceRepeat}
                    onPointerUp={stopBackspaceRepeat}
                    onPointerLeave={stopBackspaceRepeat}
                    onPointerCancel={stopBackspaceRepeat}
                    aria-label="Backspace"
                    className="keycap-fn min-w-[44px] sm:min-w-[58px] h-[42px] sm:h-[48px] rounded-[7px] text-[#1E293B] flex items-center justify-center shrink-0 cursor-pointer"
                  >
                    <Delete className="w-[18px] h-[18px] sm:w-5 sm:h-5" />
                  </button>
                )}
              </div>
            );
          })}

          {/* Bottom Space / Return / Send Row */}
          <div className="flex items-center gap-1 sm:gap-1.5 pt-0.5">
            <button
              type="button"
              onClick={() =>
                handleSpecialPress(() =>
                  setLayer((prev) => (prev === 'symbols' ? 'consonants' : 'symbols'))
                )
              }
              className="keycap-fn font-gujarati min-w-[48px] sm:min-w-[66px] h-[42px] sm:h-[46px] px-1.5 rounded-[7px] text-[12px] sm:text-[13px] font-semibold text-[#1E293B] flex items-center justify-center shrink-0 whitespace-nowrap cursor-pointer"
            >
              {layer === 'symbols' ? copy.kbConsonants : copy.kbSymbols}
            </button>

            <button
              type="button"
              onClick={() =>
                handleSpecialPress(() =>
                  setLayer((prev) => (prev === 'emoji' ? 'consonants' : 'emoji'))
                )
              }
              aria-label={layer === 'emoji' ? copy.kbConsonants : 'Emoji'}
              title={layer === 'emoji' ? copy.kbConsonants : 'Emoji'}
              className={`min-w-[36px] sm:min-w-[44px] h-[42px] sm:h-[46px] rounded-[7px] flex items-center justify-center shrink-0 cursor-pointer ${
                layer === 'emoji'
                  ? 'bg-[#0B5D6B] text-white'
                  : 'keycap-fn text-[#1E293B]'
              }`}
            >
              <Smile className="w-[18px] h-[18px] sm:w-5 sm:h-5" />
            </button>

            <button
              type="button"
              onClick={() => handleKeyPress(' ')}
              className="keycap flex-1 h-[42px] sm:h-[46px] px-3 rounded-[7px] text-[13px] font-medium text-[#475569] flex items-center justify-center gap-1.5 cursor-pointer"
            >
              <span className="truncate font-gujarati">ગુજરાતી → Kem cho</span>
            </button>

            <button
              type="button"
              onClick={() => handleKeyPress('.')}
              className="keycap-fn min-w-[34px] sm:min-w-[42px] h-[42px] sm:h-[46px] rounded-[7px] text-[18px] font-semibold text-[#1E293B] flex items-center justify-center shrink-0 cursor-pointer"
            >
              .
            </button>

            <button
              type="button"
              onClick={() => handleSpecialPress(onEnter)}
              title="New line"
              aria-label="New line"
              className="keycap-fn min-w-[38px] sm:min-w-[46px] h-[42px] sm:h-[46px] rounded-[7px] text-[#1E293B] flex items-center justify-center shrink-0 cursor-pointer"
            >
              <CornerDownLeft className="w-4 h-4" />
            </button>

            <button
              type="button"
              onClick={() => {
                if (canSend) handleSpecialPress(onSend);
              }}
              disabled={!canSend}
              className={`min-w-[66px] sm:min-w-[88px] h-[42px] sm:h-[46px] px-2.5 sm:px-3.5 rounded-[7px] text-[13px] font-semibold text-white flex items-center justify-center shrink-0 whitespace-nowrap cursor-pointer ${
                canSend ? 'keycap-accent' : 'bg-[#94A3B8] cursor-not-allowed opacity-70'
              }`}
            >
              {copy.kbSend}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
