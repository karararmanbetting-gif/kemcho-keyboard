import { useEffect, useMemo, useRef, useState } from 'react';
import {
  ArrowRight,
  BookOpen,
  Check,
  ClipboardPaste,
  Copy,
  Download,
  Eye,
  EyeOff,
  GraduationCap,
  Keyboard,
  Mic,
  MicOff,
  RotateCcw,
  Send,
  Settings2,
  Share2,
  Trash2,
  WifiOff,
  X,
} from 'lucide-react';
import { AppSheet, SheetTab } from './components/AppSheet';
import { GujaratiKeyboard } from './components/GujaratiKeyboard';
import { LearnProgress } from './components/LearnPanel';
import { useGujaratiVoice } from './hooks/useGujaratiVoice';
import { useOnlineStatus, usePWAInstall } from './hooks/usePWAInstall';
import {
  CasingMode,
  SpellingStyle,
  getLetterBreakdown,
  getOrthographyCorrection,
  getWordAlternates,
  transliterateGujaratiToGujlish,
} from './utils/gujaratiTransliterator';
import { UI_COPY, UiLanguage } from './utils/uiStrings';

interface SentMessage {
  id: string;
  gujarati: string;
  gujlish: string;
  timestamp: string;
}

const STORAGE_KEYS = {
  messages: 'kemcho_messages_v1',
  customDict: 'kemcho_custom_dict_v1',
  prefs: 'kemcho_prefs_v1',
  learn: 'kemcho_learn_v1',
};

const DEFAULT_MESSAGES: SentMessage[] = [
  {
    id: 'seed-1',
    gujarati: 'કેમ છો',
    gujlish: 'Kem cho',
    timestamp: '10:02 AM',
  },
  {
    id: 'seed-2',
    gujarati: 'મજામાં છું, તમે શું કરો છો?',
    gujlish: 'Majama chu, tame shu karo cho?',
    timestamp: '10:03 AM',
  },
];

interface UserPrefs {
  uiLang: UiLanguage;
  casing: CasingMode;
  spellingStyle: SpellingStyle;
  showHints: boolean;
  soundEnabled: boolean;
  recipientOnly: boolean;
}

const DEFAULT_PREFS: UserPrefs = {
  uiLang: 'hi',
  casing: 'sentence',
  spellingStyle: 'casual',
  showHints: true,
  soundEnabled: false,
  recipientOnly: false,
};

function loadJson<T>(key: string, fallback: T): T {
  try {
    const raw = localStorage.getItem(key);
    if (!raw) return fallback;
    return JSON.parse(raw) as T;
  } catch {
    return fallback;
  }
}

function formatTimeNow(): string {
  return new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
}

export default function App() {
  const [prefs, setPrefs] = useState<UserPrefs>(() => ({
    ...DEFAULT_PREFS,
    ...loadJson<Partial<UserPrefs>>(STORAGE_KEYS.prefs, {}),
  }));
  const [customDict, setCustomDict] = useState<Record<string, string>>(() =>
    loadJson<Record<string, string>>(STORAGE_KEYS.customDict, {})
  );
  const [messages, setMessages] = useState<SentMessage[]>(() =>
    loadJson<SentMessage[]>(STORAGE_KEYS.messages, DEFAULT_MESSAGES)
  );
  const [learnProgress, setLearnProgress] = useState<LearnProgress>(() =>
    loadJson<LearnProgress>(STORAGE_KEYS.learn, { readIds: [], masteredQuizIds: [] })
  );

  const [inputText, setInputText] = useState<string>('કેમ છો');
  const [cursorPos, setCursorPos] = useState<number>('કેમ છો'.length);
  const [keyboardOpen, setKeyboardOpen] = useState<boolean>(true);
  const [sheetOpen, setSheetOpen] = useState<boolean>(false);
  const [sheetTab, setSheetTab] = useState<SheetTab>('phrases');
  const [copiedKey, setCopiedKey] = useState<string | null>(null);
  const [toast, setToast] = useState<string | null>(null);

  const textareaRef = useRef<HTMLTextAreaElement | null>(null);
  const chatEndRef = useRef<HTMLDivElement | null>(null);
  const copyTimerRef = useRef<number | null>(null);
  const toastTimerRef = useRef<number | null>(null);
  const voiceBaseRef = useRef<string>('');

  const pwa = usePWAInstall();
  const isOnline = useOnlineStatus();
  const copy = UI_COPY[prefs.uiLang];

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEYS.prefs, JSON.stringify(prefs));
    } catch {
      // ignore storage errors
    }
  }, [prefs]);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEYS.customDict, JSON.stringify(customDict));
    } catch {
      // ignore storage errors
    }
  }, [customDict]);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEYS.messages, JSON.stringify(messages));
    } catch {
      // ignore storage errors
    }
  }, [messages]);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEYS.learn, JSON.stringify(learnProgress));
    } catch {
      // ignore storage errors
    }
  }, [learnProgress]);

  useEffect(() => {
    chatEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages.length]);

  useEffect(() => {
    return () => {
      if (copyTimerRef.current !== null) window.clearTimeout(copyTimerRef.current);
      if (toastTimerRef.current !== null) window.clearTimeout(toastTimerRef.current);
    };
  }, []);

  const options = useMemo(
    () => ({
      casing: prefs.casing,
      spellingStyle: prefs.spellingStyle,
      customDictionary: customDict,
    }),
    [prefs.casing, prefs.spellingStyle, customDict]
  );

  const gujlishOutput = useMemo(
    () => transliterateGujaratiToGujlish(inputText, options),
    [inputText, options]
  );

  const letterTokens = useMemo(() => {
    const clean = transliterateGujaratiToGujlish(inputText, {
      ...options,
      casing: prefs.casing === 'lower' ? 'lower' : 'upper',
    }).trim();
    if (!clean || clean.length > 28) return [];
    return getLetterBreakdown(clean);
  }, [inputText, options, prefs.casing]);

  const lastCharBeforeCursor = useMemo(() => {
    const clampedPos = Math.min(Math.max(0, cursorPos), inputText.length);
    return clampedPos > 0 ? inputText.slice(clampedPos - 1, clampedPos) : '';
  }, [inputText, cursorPos]);

  const activeWordInfo = useMemo(() => {
    const clampedPos = Math.min(Math.max(0, cursorPos), inputText.length);
    const isGu = (ch: string) => {
      const code = ch.charCodeAt(0);
      return code >= 0x0a80 && code <= 0x0aff;
    };
    let start = clampedPos;
    while (start > 0 && isGu(inputText[start - 1])) start--;
    let end = clampedPos;
    while (end < inputText.length && isGu(inputText[end])) end++;
    if (start === end) return null;
    const word = inputText.slice(start, end);
    return { word, start, end };
  }, [inputText, cursorPos]);

  const activeWordRoman = useMemo(() => {
    if (!activeWordInfo) return '';
    return transliterateGujaratiToGujlish(activeWordInfo.word, {
      ...options,
      casing: 'lower',
    });
  }, [activeWordInfo, options]);

  const activeWordAlts = useMemo(() => {
    if (!activeWordInfo) return [];
    return getWordAlternates(activeWordInfo.word, activeWordRoman, options);
  }, [activeWordInfo, activeWordRoman, options]);

  const activeOrthographyFix = useMemo(() => {
    if (!activeWordInfo) return null;
    return getOrthographyCorrection(activeWordInfo.word);
  }, [activeWordInfo]);

  const showToast = (msg: string) => {
    setToast(msg);
    if (toastTimerRef.current !== null) window.clearTimeout(toastTimerRef.current);
    toastTimerRef.current = window.setTimeout(() => setToast(null), 2000);
  };

  const voice = useGujaratiVoice({
    onTranscript: (spokenText, isFinal) => {
      const base = voiceBaseRef.current;
      const sep = base && !/\s$/.test(base) ? ' ' : '';
      const next = `${base}${sep}${spokenText}`;
      setInputText(next);
      setCursorPos(next.length);
      if (isFinal) {
        voiceBaseRef.current = next;
      }
    },
    onError: (msg) => showToast(msg),
  });

  const handleToggleVoice = () => {
    if (!voice.isListening) {
      voiceBaseRef.current = inputText;
    }
    voice.toggle();
  };

  const handleCopyText = async (text: string, labelKey: string) => {
    if (!text) return;
    try {
      await navigator.clipboard.writeText(text);
    } catch {
      const temp = document.createElement('textarea');
      temp.value = text;
      temp.style.position = 'fixed';
      temp.style.opacity = '0';
      document.body.appendChild(temp);
      temp.select();
      document.execCommand('copy');
      document.body.removeChild(temp);
    }
    setCopiedKey(labelKey);
    showToast(`${copy.copied}: ${text.length > 24 ? `${text.slice(0, 24)}…` : text}`);
    if (copyTimerRef.current !== null) window.clearTimeout(copyTimerRef.current);
    copyTimerRef.current = window.setTimeout(() => setCopiedKey(null), 1500);
  };

  const handleShare = async () => {
    if (!gujlishOutput.trim()) return;
    if (navigator.share) {
      try {
        await navigator.share({ text: gujlishOutput });
        return;
      } catch {
        // Fallback to copy
      }
    }
    await handleCopyText(gujlishOutput, 'output');
  };

  const handlePaste = async () => {
    try {
      const text = await navigator.clipboard.readText();
      if (text) insertAtCursor(text);
    } catch {
      textareaRef.current?.focus();
    }
  };

  const insertAtCursor = (text: string) => {
    const el = textareaRef.current;
    if (!el) {
      setInputText((prev) => {
        const next = prev + text;
        setCursorPos(next.length);
        return next;
      });
      return;
    }
    const start = el.selectionStart ?? inputText.length;
    const end = el.selectionEnd ?? inputText.length;
    const next = inputText.slice(0, start) + text + inputText.slice(end);
    const nextPos = start + text.length;
    setInputText(next);
    setCursorPos(nextPos);
    window.requestAnimationFrame(() => {
      el.focus();
      el.setSelectionRange(nextPos, nextPos);
    });
  };

  const handleReplaceActiveWord = (word: string) => {
    const el = textareaRef.current;
    if (activeWordInfo) {
      const before = inputText.slice(0, activeWordInfo.start);
      const after = inputText.slice(activeWordInfo.end);
      const needsTrailingSpace = after.length === 0 || !/^\s/.test(after);
      const insertion = `${word}${needsTrailingSpace ? ' ' : ''}`;
      const next = before + insertion + after;
      const nextPos = before.length + insertion.length;
      setInputText(next);
      setCursorPos(nextPos);
      window.requestAnimationFrame(() => {
        if (el) {
          el.focus();
          el.setSelectionRange(nextPos, nextPos);
        }
      });
      return;
    }

    const start = el?.selectionStart ?? inputText.length;
    const before = inputText.slice(0, start);
    const needsLeadingSpace = before.length > 0 && !/\s$/.test(before);
    insertAtCursor(`${needsLeadingSpace ? ' ' : ''}${word} `);
  };

  const handleApplyAlternate = (chosenRoman: string) => {
    if (!activeWordInfo) return;
    const gu = activeWordInfo.word;
    setCustomDict((prev) => ({ ...prev, [gu]: chosenRoman }));
    showToast(`${gu} → ${chosenRoman}`);
  };

  const handleBackspace = () => {
    const el = textareaRef.current;
    if (!el) {
      setInputText((prev) => {
        const next = Array.from(prev).slice(0, -1).join('');
        setCursorPos(next.length);
        return next;
      });
      return;
    }
    const start = el.selectionStart ?? inputText.length;
    const end = el.selectionEnd ?? inputText.length;

    if (start !== end) {
      const next = inputText.slice(0, start) + inputText.slice(end);
      setInputText(next);
      setCursorPos(start);
      window.requestAnimationFrame(() => {
        el.focus();
        el.setSelectionRange(start, start);
      });
      return;
    }

    if (start === 0) return;
    const beforeChars = Array.from(inputText.slice(0, start));
    beforeChars.pop();
    const newBefore = beforeChars.join('');
    const next = newBefore + inputText.slice(end);
    const nextPos = newBefore.length;
    setInputText(next);
    setCursorPos(nextPos);
    window.requestAnimationFrame(() => {
      el.focus();
      el.setSelectionRange(nextPos, nextPos);
    });
  };

  const handleSend = () => {
    const gu = inputText.trim();
    const en = gujlishOutput.trim();
    if (!gu || !en) return;

    setMessages((prev) => [
      ...prev,
      {
        id: `${Date.now()}`,
        gujarati: gu,
        gujlish: en,
        timestamp: formatTimeNow(),
      },
    ]);
    setInputText('');
    setCursorPos(0);
    showToast(`${copy.sentLabel}: ${en}`);
  };

  const handleLoadGujarati = (text: string) => {
    setInputText(text);
    setCursorPos(text.length);
    setKeyboardOpen(true);
    window.requestAnimationFrame(() => {
      const el = textareaRef.current;
      if (el) {
        el.focus();
        el.setSelectionRange(text.length, text.length);
      }
    });
  };

  const openSheet = (tab: SheetTab) => {
    setSheetTab(tab);
    setSheetOpen(true);
  };

  const canSend = gujlishOutput.trim().length > 0;

  return (
    <div className="h-[100dvh] w-full flex flex-col bg-[#F1F3F6] overflow-hidden">
      {/* Compact Native App Bar */}
      <header className="shrink-0 pt-safe bg-[#0B5D6B] text-white shadow-sm z-20">
        <div className="max-w-3xl mx-auto h-12 px-3 sm:px-4 flex items-center justify-between gap-2">
          <div className="flex items-center gap-2.5 min-w-0">
            <img
              src="/icon.svg"
              alt="KemCho"
              className="w-7 h-7 rounded-lg shrink-0"
              referrerPolicy="no-referrer"
            />
            <span className="text-[16px] font-bold tracking-tight truncate">KemCho</span>
          </div>

          <div className="flex items-center gap-1 shrink-0">
            {!isOnline && (
              <span
                className="inline-flex items-center gap-1 px-2 py-1 rounded-md bg-white/15 text-[11px] font-medium"
                title="Offline ready"
              >
                <WifiOff className="w-3.5 h-3.5" />
                <span className="hidden sm:inline">Offline</span>
              </span>
            )}

            {!pwa.isInstalled && pwa.isInstallable && (
              <button
                type="button"
                onClick={pwa.install}
                className="h-8 px-2.5 rounded-lg bg-white text-[#0B5D6B] hover:bg-white/90 text-xs font-semibold inline-flex items-center gap-1.5 whitespace-nowrap cursor-pointer"
              >
                <Download className="w-3.5 h-3.5" />
                <span>Install</span>
              </button>
            )}

            <button
              type="button"
              onClick={() =>
                setPrefs((p) => ({ ...p, recipientOnly: !p.recipientOnly }))
              }
              title={prefs.recipientOnly ? copy.showOriginal : copy.recipientOnly}
              aria-label={prefs.recipientOnly ? copy.showOriginal : copy.recipientOnly}
              className={`w-9 h-9 rounded-lg flex items-center justify-center transition-colors cursor-pointer ${
                prefs.recipientOnly ? 'bg-white/25' : 'hover:bg-white/15'
              }`}
            >
              {prefs.recipientOnly ? (
                <EyeOff className="w-[18px] h-[18px]" />
              ) : (
                <Eye className="w-[18px] h-[18px]" />
              )}
            </button>

            <button
              type="button"
              onClick={() => openSheet('learn')}
              title={prefs.uiLang === 'en' ? 'Learn Gujarati' : prefs.uiLang === 'hi' ? 'गुजराती सीखें' : 'ગુજરાતી શીખો'}
              aria-label="Learn Gujarati"
              className="w-9 h-9 rounded-lg hover:bg-white/15 flex items-center justify-center transition-colors cursor-pointer"
            >
              <GraduationCap className="w-[19px] h-[19px]" />
            </button>

            <button
              type="button"
              onClick={() => openSheet('phrases')}
              title={copy.tabPhrases}
              aria-label={copy.tabPhrases}
              className="w-9 h-9 rounded-lg hover:bg-white/15 flex items-center justify-center transition-colors cursor-pointer"
            >
              <BookOpen className="w-[18px] h-[18px]" />
            </button>

            <button
              type="button"
              onClick={() => openSheet('settings')}
              title="Settings"
              aria-label="Settings"
              className="w-9 h-9 rounded-lg hover:bg-white/15 flex items-center justify-center transition-colors cursor-pointer"
            >
              <Settings2 className="w-[18px] h-[18px]" />
            </button>
          </div>
        </div>
      </header>

      {/* Scrollable Message Thread Area (feels like a real messaging app screen) */}
      <main className="flex-1 min-h-0 overflow-y-auto px-3 sm:px-4 py-3">
        <div className="max-w-3xl mx-auto flex flex-col gap-2.5">
          {messages.length === 0 ? (
            <div className="py-14 text-center px-6">
              <p className="font-gujarati text-2xl font-semibold text-[#0F172A] mb-1">
                કેમ છો → Kem cho
              </p>
              <p className="text-sm text-[#64748B]">{copy.emptyChat}</p>
            </div>
          ) : (
            messages.map((msg) => {
              const isCopied = copiedKey === `msg-${msg.id}`;
              return (
                <div key={msg.id} className="flex flex-col items-end">
                  <button
                    type="button"
                    onClick={() => handleCopyText(msg.gujlish, `msg-${msg.id}`)}
                    className="text-left max-w-[88%] sm:max-w-[75%] rounded-2xl rounded-br-sm bg-white border border-[#E2E8F0] px-3.5 py-2.5 shadow-[0_1px_2px_rgba(15,23,42,0.04)] active:scale-[0.99] transition-transform cursor-pointer"
                  >
                    <p className="text-[16px] font-semibold text-[#0F172A] leading-snug break-words whitespace-pre-wrap">
                      {msg.gujlish}
                    </p>
                    {!prefs.recipientOnly && (
                      <p className="font-gujarati text-[12px] text-[#64748B] mt-1 pt-1 border-t border-[#F1F5F9] break-words">
                        {msg.gujarati}
                      </p>
                    )}
                  </button>

                  <div className="flex items-center gap-2 mt-1 px-1 text-[11px] text-[#64748B]">
                    <span className="tabular-nums">{msg.timestamp}</span>
                    <button
                      type="button"
                      onClick={() => handleCopyText(msg.gujlish, `msg-${msg.id}`)}
                      className="p-0.5 hover:text-[#0B5D6B] cursor-pointer"
                      aria-label={copy.copyMessage}
                    >
                      {isCopied ? (
                        <Check className="w-3.5 h-3.5 text-[#0B5D6B]" />
                      ) : (
                        <Copy className="w-3.5 h-3.5" />
                      )}
                    </button>
                    <button
                      type="button"
                      onClick={() => handleLoadGujarati(msg.gujarati)}
                      className="p-0.5 hover:text-[#0B5D6B] cursor-pointer"
                      aria-label="Edit"
                    >
                      <RotateCcw className="w-3.5 h-3.5" />
                    </button>
                    <button
                      type="button"
                      onClick={() =>
                        setMessages((prev) => prev.filter((m) => m.id !== msg.id))
                      }
                      className="p-0.5 hover:text-red-600 cursor-pointer"
                      aria-label="Delete"
                    >
                      <Trash2 className="w-3.5 h-3.5" />
                    </button>
                  </div>
                </div>
              );
            })
          )}
          <div ref={chatEndRef} />
        </div>
      </main>

      {/* Bottom-Docked App Composer + Live Gujlish Strip + Gujarati Keyboard */}
      <div className="shrink-0 bg-white border-t border-[#CFD6E0] shadow-[0_-4px_16px_rgba(15,23,42,0.06)] z-10">
        {/* Live Gujlish Conversion Banner right above input */}
        <div className="bg-[#F4F8F9] border-b border-[#E2E8F0]">
          <div className="max-w-3xl mx-auto px-3 sm:px-4 py-1.5 flex items-center justify-between gap-2 min-h-[38px]">
            <div className="flex items-center gap-2 min-w-0 overflow-x-auto no-scrollbar">
              <ArrowRight className="w-3.5 h-3.5 text-[#0B5D6B] shrink-0" />
              {gujlishOutput ? (
                <div className="flex items-center gap-2 min-w-0">
                  <span
                    className={`text-[15px] sm:text-[17px] font-bold text-[#0B5D6B] whitespace-nowrap ${
                      prefs.casing === 'spaced' ? 'font-mono text-[14px]' : ''
                    }`}
                  >
                    {gujlishOutput}
                  </span>

                  {activeOrthographyFix && activeWordInfo && (
                    <button
                      type="button"
                      onClick={() => handleReplaceActiveWord(activeOrthographyFix.suggested)}
                      title={`${activeWordInfo.word} → ${activeOrthographyFix.suggested} (${activeOrthographyFix.reason})`}
                      className="h-[24px] px-2 rounded-md bg-amber-50 border border-amber-400/70 text-amber-900 hover:bg-amber-500 hover:text-white text-[11px] font-semibold whitespace-nowrap transition-colors cursor-pointer shrink-0 flex items-center gap-1"
                    >
                      <span className="font-gujarati">{activeOrthographyFix.suggested}</span>
                      <span className="opacity-70 font-mono text-[10px]">
                        {activeOrthographyFix.roman}
                      </span>
                    </button>
                  )}

                  {activeWordAlts.length > 0 && activeWordInfo ? (
                    <div className="flex items-center gap-1 pl-2 border-l border-[#CBD5E1] shrink-0">
                      {activeWordAlts.map((alt) => (
                        <button
                          key={alt}
                          type="button"
                          onClick={() => handleApplyAlternate(alt)}
                          title={`${activeWordInfo.word} → ${alt}`}
                          className="h-[24px] px-2 rounded-md bg-white border border-[#0B5D6B]/30 text-[#0B5D6B] hover:bg-[#0B5D6B] hover:text-white text-[11px] font-semibold font-mono whitespace-nowrap transition-colors cursor-pointer"
                        >
                          {alt}
                        </button>
                      ))}
                    </div>
                  ) : (
                    letterTokens.length > 0 &&
                    prefs.casing !== 'spaced' && (
                      <div className="hidden sm:flex items-center gap-1 pl-2 border-l border-[#CBD5E1]">
                        {letterTokens.map((tok, idx) =>
                          tok.isSpace ? (
                            <span key={idx} className="w-1.5" aria-hidden="true" />
                          ) : (
                            <span
                              key={idx}
                              className="font-mono text-[10px] font-semibold text-[#334155] bg-white border border-[#CBD5E1] rounded min-w-[18px] h-[20px] px-0.5 inline-flex items-center justify-center"
                            >
                              {tok.char}
                            </span>
                          )
                        )}
                      </div>
                    )
                  )}
                </div>
              ) : (
                <span className="text-xs text-[#94A3B8] truncate">{copy.outputEmpty}</span>
              )}
            </div>

            <div className="flex items-center gap-1 shrink-0">
              <button
                type="button"
                onClick={handleShare}
                disabled={!canSend}
                aria-label={copy.shareBtn}
                title={copy.shareBtn}
                className="w-8 h-8 rounded-lg text-[#475569] hover:bg-white hover:text-[#0B5D6B] disabled:opacity-40 flex items-center justify-center cursor-pointer"
              >
                <Share2 className="w-4 h-4" />
              </button>
              <button
                type="button"
                onClick={() => handleCopyText(gujlishOutput, 'output')}
                disabled={!canSend}
                className="h-8 px-2.5 rounded-lg bg-white border border-[#CBD5E1] text-[#0B5D6B] hover:border-[#0B5D6B] disabled:opacity-40 text-xs font-semibold inline-flex items-center gap-1 whitespace-nowrap cursor-pointer"
              >
                {copiedKey === 'output' ? (
                  <Check className="w-3.5 h-3.5" />
                ) : (
                  <Copy className="w-3.5 h-3.5" />
                )}
                <span>{copiedKey === 'output' ? copy.copied : 'Copy'}</span>
              </button>
            </div>
          </div>
        </div>

        {/* Docked Gujarati Input Field Row */}
        <div className="max-w-3xl mx-auto px-2 sm:px-3 py-1.5 flex items-end gap-1.5">
          <button
            type="button"
            onClick={() => setKeyboardOpen((v) => !v)}
            aria-label={keyboardOpen ? copy.kbHide : copy.kbShow}
            title={keyboardOpen ? copy.kbHide : copy.kbShow}
            className={`w-10 h-10 rounded-full flex items-center justify-center shrink-0 transition-colors cursor-pointer ${
              keyboardOpen
                ? 'bg-[#0B5D6B]/10 text-[#0B5D6B]'
                : 'bg-[#F1F5F9] text-[#475569]'
            }`}
          >
            <Keyboard className="w-5 h-5" />
          </button>

          <div className="flex-1 min-w-0 flex items-center bg-[#F1F5F9] rounded-2xl px-3 py-1 border border-[#E2E8F0] focus-within:border-[#0B5D6B] focus-within:bg-white transition-colors">
            <textarea
              id="gujarati-input"
              ref={textareaRef}
              value={inputText}
              onChange={(e) => {
                setInputText(e.target.value);
                setCursorPos(e.target.selectionStart ?? e.target.value.length);
              }}
              onSelect={(e) => setCursorPos(e.currentTarget.selectionStart ?? inputText.length)}
              onClick={(e) => setCursorPos(e.currentTarget.selectionStart ?? inputText.length)}
              onKeyUp={(e) => setCursorPos(e.currentTarget.selectionStart ?? inputText.length)}
              onKeyDown={(e) => {
                if ((e.metaKey || e.ctrlKey) && e.key === 'Enter' && canSend) {
                  e.preventDefault();
                  handleSend();
                }
              }}
              rows={1}
              placeholder={copy.inputPlaceholder}
              className="font-gujarati flex-1 min-w-0 bg-transparent text-[18px] sm:text-[20px] leading-[1.35] font-medium text-[#0F172A] placeholder:text-[#94A3B8] placeholder:text-sm focus:outline-none resize-none max-h-[76px] py-1"
            />
            {inputText ? (
              <button
                type="button"
                onClick={() => {
                  setInputText('');
                  setCursorPos(0);
                  textareaRef.current?.focus();
                }}
                aria-label={copy.clearBtn}
                className="w-7 h-7 rounded-full text-[#64748B] hover:text-[#0F172A] flex items-center justify-center shrink-0 cursor-pointer"
              >
                <X className="w-4 h-4" />
              </button>
            ) : (
              <button
                type="button"
                onClick={handlePaste}
                aria-label={copy.pasteBtn}
                className="w-7 h-7 rounded-full text-[#64748B] hover:text-[#0B5D6B] flex items-center justify-center shrink-0 cursor-pointer"
              >
                <ClipboardPaste className="w-4 h-4" />
              </button>
            )}
          </div>

          <button
            type="button"
            onClick={handleToggleVoice}
            aria-label={voice.isListening ? 'Stop voice typing' : 'Voice typing'}
            title={voice.isListening ? 'Stop voice typing' : 'Gujarati voice typing'}
            className={`w-10 h-10 rounded-full flex items-center justify-center shrink-0 transition-colors cursor-pointer ${
              voice.isListening
                ? 'bg-red-500 text-white animate-pulse'
                : 'bg-[#F1F5F9] text-[#475569] hover:text-[#0B5D6B]'
            }`}
          >
            {voice.isListening ? (
              <MicOff className="w-[18px] h-[18px]" />
            ) : (
              <Mic className="w-[18px] h-[18px]" />
            )}
          </button>

          <button
            type="button"
            onClick={handleSend}
            disabled={!canSend}
            aria-label={copy.sendBtn}
            className="w-10 h-10 rounded-full bg-[#0B5D6B] hover:bg-[#084853] disabled:bg-[#CBD5E1] text-white flex items-center justify-center shrink-0 transition-colors cursor-pointer disabled:cursor-not-allowed"
          >
            <Send className="w-[18px] h-[18px]" />
          </button>
        </div>

        {/* Edge-to-Edge Docked Gujarati Virtual Keyboard */}
        {keyboardOpen && (
          <GujaratiKeyboard
            lastChar={lastCharBeforeCursor}
            activeWordPrefix={activeWordInfo?.word ?? ''}
            customDictionary={customDict}
            transliterationOptions={options}
            showHints={prefs.showHints}
            soundEnabled={prefs.soundEnabled}
            onInsert={insertAtCursor}
            onReplaceActiveWord={handleReplaceActiveWord}
            onBackspace={handleBackspace}
            onEnter={() => insertAtCursor('\n')}
            onSend={handleSend}
            canSend={canSend}
            copy={copy}
          />
        )}
      </div>

      {/* Phrases / Custom Dictionary / Settings Bottom Sheet */}
      <AppSheet
        open={sheetOpen}
        activeTab={sheetTab}
        onChangeTab={setSheetTab}
        onClose={() => setSheetOpen(false)}
        onUsePhrase={handleLoadGujarati}
        customDictionary={customDict}
        onAddCustomWord={(gu, en) => {
          setCustomDict((prev) => ({ ...prev, [gu]: en }));
          showToast(`${gu} → ${en}`);
        }}
        onRemoveCustomWord={(gu) =>
          setCustomDict((prev) => {
            const next = { ...prev };
            delete next[gu];
            return next;
          })
        }
        options={options}
        uiLang={prefs.uiLang}
        onChangeUiLang={(uiLang) => setPrefs((p) => ({ ...p, uiLang }))}
        onChangeSpellingStyle={(spellingStyle) =>
          setPrefs((p) => ({ ...p, spellingStyle }))
        }
        onChangeCasing={(casing) => setPrefs((p) => ({ ...p, casing }))}
        showHints={prefs.showHints}
        onToggleHints={() => setPrefs((p) => ({ ...p, showHints: !p.showHints }))}
        soundEnabled={prefs.soundEnabled}
        onToggleSound={() => setPrefs((p) => ({ ...p, soundEnabled: !p.soundEnabled }))}
        recipientOnly={prefs.recipientOnly}
        onToggleRecipientOnly={() =>
          setPrefs((p) => ({ ...p, recipientOnly: !p.recipientOnly }))
        }
        onClearMessages={() => setMessages([])}
        messageCount={messages.length}
        copy={copy}
        pwaInstallable={pwa.isInstallable}
        pwaInstalled={pwa.isInstalled}
        pwaIsIOS={pwa.isIOS}
        onInstallPWA={pwa.install}
        learnProgress={learnProgress}
        onMarkRead={(id) =>
          setLearnProgress((prev) =>
            prev.readIds.includes(id) ? prev : { ...prev, readIds: [...prev.readIds, id] }
          )
        }
        onMarkQuizMastered={(id) =>
          setLearnProgress((prev) =>
            prev.masteredQuizIds.includes(id)
              ? prev
              : { ...prev, masteredQuizIds: [...prev.masteredQuizIds, id] }
          )
        }
      />

      {/* Quick Toast Feedback */}
      {toast && (
        <div
          role="status"
          aria-live="polite"
          className="fixed top-14 left-1/2 -translate-x-1/2 z-50 px-3.5 py-2 rounded-full bg-[#0F172A]/90 text-white text-xs font-medium shadow-lg flex items-center gap-1.5 whitespace-nowrap max-w-[90vw] truncate"
        >
          <Check className="w-3.5 h-3.5 text-[#5EEAD4] shrink-0" />
          <span className="truncate">{toast}</span>
        </div>
      )}
    </div>
  );
}
