import { FormEvent, useState } from 'react';
import { Download, Plus, Trash2, X } from 'lucide-react';
import {
  CasingMode,
  QUICK_PHRASES,
  SpellingStyle,
  TransliterationOptions,
  transliterateGujaratiToGujlish,
} from '../utils/gujaratiTransliterator';
import { LearnPanel, LearnProgress } from './LearnPanel';
import { UiCopy, UiLanguage } from '../utils/uiStrings';

export type SheetTab = 'learn' | 'phrases' | 'dictionary' | 'settings';

interface AppSheetProps {
  open: boolean;
  activeTab: SheetTab;
  onChangeTab: (tab: SheetTab) => void;
  onClose: () => void;
  onUsePhrase: (gu: string) => void;
  customDictionary: Record<string, string>;
  onAddCustomWord: (gu: string, en: string) => void;
  onRemoveCustomWord: (gu: string) => void;
  options: TransliterationOptions;
  uiLang: UiLanguage;
  onChangeUiLang: (lang: UiLanguage) => void;
  onChangeSpellingStyle: (style: SpellingStyle) => void;
  onChangeCasing: (casing: CasingMode) => void;
  showHints: boolean;
  onToggleHints: () => void;
  soundEnabled: boolean;
  onToggleSound: () => void;
  recipientOnly: boolean;
  onToggleRecipientOnly: () => void;
  onClearMessages: () => void;
  messageCount: number;
  copy: UiCopy;
  pwaInstallable: boolean;
  pwaInstalled: boolean;
  pwaIsIOS: boolean;
  onInstallPWA: () => void;
  learnProgress: LearnProgress;
  onMarkRead: (id: string) => void;
  onMarkQuizMastered: (id: string) => void;
}

export function AppSheet({
  open,
  activeTab,
  onChangeTab,
  onClose,
  onUsePhrase,
  customDictionary,
  onAddCustomWord,
  onRemoveCustomWord,
  options,
  uiLang,
  onChangeUiLang,
  onChangeSpellingStyle,
  onChangeCasing,
  showHints,
  onToggleHints,
  soundEnabled,
  onToggleSound,
  recipientOnly,
  onToggleRecipientOnly,
  onClearMessages,
  messageCount,
  copy,
  pwaInstallable,
  pwaInstalled,
  pwaIsIOS,
  onInstallPWA,
  learnProgress,
  onMarkRead,
  onMarkQuizMastered,
}: AppSheetProps) {
  const [guWord, setGuWord] = useState('');
  const [enWord, setEnWord] = useState('');
  const [showIOSGuide, setShowIOSGuide] = useState(false);

  if (!open) return null;

  const handleAddSubmit = (e: FormEvent) => {
    e.preventDefault();
    const g = guWord.trim();
    const en = enWord.trim();
    if (!g || !en) return;
    onAddCustomWord(g, en);
    setGuWord('');
    setEnWord('');
  };

  const customEntries = Object.entries(customDictionary);

  return (
    <div
      className="fixed inset-0 z-50 flex items-end sm:items-center justify-center bg-black/40 backdrop-blur-[2px]"
      onClick={onClose}
      role="dialog"
      aria-modal="true"
    >
      <div
        className="w-full sm:max-w-lg max-h-[82dvh] bg-white rounded-t-3xl sm:rounded-2xl shadow-2xl flex flex-col overflow-hidden"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Drag handle on mobile */}
        <div className="sm:hidden pt-2.5 pb-1 flex justify-center">
          <div className="w-10 h-1 rounded-full bg-[#CBD5E1]" />
        </div>

        {/* Sheet header tabs + close */}
        <div className="px-4 py-2.5 border-b border-[#E2E8F0] flex items-center gap-2">
          <div className="flex-1 grid grid-cols-4 gap-1 p-1 bg-[#EEF1F5] rounded-xl">
            {(
              [
                {
                  id: 'learn',
                  label: uiLang === 'hi' ? 'सीखें' : uiLang === 'gu' ? 'શીખો' : 'Learn',
                },
                { id: 'phrases', label: copy.tabPhrases },
                { id: 'dictionary', label: copy.tabDictionary },
                {
                  id: 'settings',
                  label: uiLang === 'hi' ? 'सेटिंग्स' : uiLang === 'gu' ? 'સેટિંગ્સ' : 'Settings',
                },
              ] as const
            ).map((tab) => (
              <button
                key={tab.id}
                type="button"
                onClick={() => onChangeTab(tab.id)}
                className={`min-h-[34px] px-2 rounded-lg text-xs font-semibold whitespace-nowrap truncate transition-colors cursor-pointer ${
                  activeTab === tab.id
                    ? 'bg-white text-[#0F172A] shadow-sm'
                    : 'text-[#475569] hover:text-[#0F172A]'
                }`}
              >
                {tab.label}
              </button>
            ))}
          </div>

          <button
            type="button"
            onClick={onClose}
            aria-label="Close"
            className="w-9 h-9 rounded-full bg-[#F1F5F9] hover:bg-[#E2E8F0] text-[#475569] flex items-center justify-center shrink-0 cursor-pointer"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {/* Sheet body */}
        <div className="flex-1 overflow-y-auto p-4 pb-safe">
          {activeTab === 'learn' && (
            <LearnPanel
              uiLang={uiLang}
              progress={learnProgress}
              onMarkRead={onMarkRead}
              onMarkQuizMastered={onMarkQuizMastered}
              onPracticeInKeyboard={(gu) => {
                onUsePhrase(gu);
                onClose();
              }}
            />
          )}

          {activeTab === 'phrases' && (
            <div className="divide-y divide-[#F1F5F9]">
              {QUICK_PHRASES.map((p) => {
                const converted = transliterateGujaratiToGujlish(p.gu, options);
                return (
                  <button
                    key={p.gu}
                    type="button"
                    onClick={() => {
                      onUsePhrase(p.gu);
                      onClose();
                    }}
                    className="w-full text-left py-3 px-2 hover:bg-[#F8FAFC] rounded-xl flex items-center justify-between gap-3 transition-colors cursor-pointer"
                  >
                    <div className="min-w-0">
                      <p className="font-gujarati text-[15px] font-medium text-[#0F172A] truncate">
                        {p.gu}
                      </p>
                      <p className="text-xs font-semibold text-[#0B5D6B] mt-0.5 truncate">
                        {converted}
                      </p>
                      <p className="text-[11px] text-[#64748B] mt-0.5 truncate">
                        {uiLang === 'en' ? p.meaningEn : p.meaningHi}
                      </p>
                    </div>
                    <span className="shrink-0 text-xs font-semibold text-[#0B5D6B] px-2.5 py-1.5 rounded-lg bg-[#0B5D6B]/10">
                      {copy.usePhrase}
                    </span>
                  </button>
                );
              })}
            </div>
          )}

          {activeTab === 'dictionary' && (
            <div>
              <p className="text-xs text-[#64748B] mb-3 leading-relaxed">{copy.dictDesc}</p>
              <form onSubmit={handleAddSubmit} className="space-y-2 mb-4 pb-4 border-b border-[#E2E8F0]">
                <div className="grid grid-cols-2 gap-2">
                  <input
                    type="text"
                    value={guWord}
                    onChange={(e) => setGuWord(e.target.value)}
                    placeholder={copy.dictGuPlaceholder}
                    className="font-gujarati w-full min-h-[42px] px-3 rounded-xl border border-[#CBD5E1] text-sm text-[#0F172A] placeholder:text-[#94A3B8] focus:outline-none focus:ring-2 focus:ring-[#0B5D6B]/25 focus:border-[#0B5D6B]"
                  />
                  <input
                    type="text"
                    value={enWord}
                    onChange={(e) => setEnWord(e.target.value)}
                    placeholder={copy.dictEnPlaceholder}
                    className="w-full min-h-[42px] px-3 rounded-xl border border-[#CBD5E1] text-sm text-[#0F172A] placeholder:text-[#94A3B8] focus:outline-none focus:ring-2 focus:ring-[#0B5D6B]/25 focus:border-[#0B5D6B]"
                  />
                </div>
                <button
                  type="submit"
                  disabled={!guWord.trim() || !enWord.trim()}
                  className="w-full min-h-[42px] rounded-xl bg-[#0B5D6B] hover:bg-[#084853] disabled:bg-[#CBD5E1] text-white text-sm font-semibold flex items-center justify-center gap-1.5 transition-colors cursor-pointer disabled:cursor-not-allowed"
                >
                  <Plus className="w-4 h-4" />
                  <span>{copy.dictAddBtn}</span>
                </button>
              </form>

              {customEntries.length === 0 ? (
                <p className="text-sm text-[#64748B] text-center py-6">{copy.dictEmpty}</p>
              ) : (
                <div className="divide-y divide-[#F1F5F9]">
                  {customEntries.map(([gu, en]) => (
                    <div key={gu} className="py-2.5 flex items-center justify-between gap-3">
                      <div className="flex items-center gap-2 min-w-0">
                        <span className="font-gujarati text-[15px] font-medium text-[#0F172A]">
                          {gu}
                        </span>
                        <span className="text-[#94A3B8] text-xs">→</span>
                        <span className="text-sm font-semibold text-[#0B5D6B] truncate">{en}</span>
                      </div>
                      <button
                        type="button"
                        onClick={() => onRemoveCustomWord(gu)}
                        className="p-2 rounded-lg text-[#94A3B8] hover:text-red-600 hover:bg-red-50 transition-colors cursor-pointer"
                        aria-label={`Remove ${gu}`}
                      >
                        <Trash2 className="w-4 h-4" />
                      </button>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {activeTab === 'settings' && (
            <div className="space-y-5">
              {/* Language */}
              <div>
                <p className="text-xs font-semibold text-[#475569] mb-2">
                  {uiLang === 'hi' ? 'ऐप भाषा' : uiLang === 'gu' ? 'એપ ભાષા' : 'App Language'}
                </p>
                <div className="grid grid-cols-3 gap-1 p-1 bg-[#EEF1F5] rounded-xl">
                  {(
                    [
                      { id: 'hi', label: 'हिन्दी' },
                      { id: 'en', label: 'English' },
                      { id: 'gu', label: 'ગુજરાતી' },
                    ] as const
                  ).map((l) => (
                    <button
                      key={l.id}
                      type="button"
                      onClick={() => onChangeUiLang(l.id)}
                      className={`min-h-[38px] rounded-lg text-xs font-semibold transition-colors cursor-pointer ${
                        uiLang === l.id
                          ? 'bg-white text-[#0F172A] shadow-sm'
                          : 'text-[#475569]'
                      }`}
                    >
                      {l.label}
                    </button>
                  ))}
                </div>
              </div>

              {/* Spelling Style */}
              <div>
                <p className="text-xs font-semibold text-[#475569] mb-2">
                  {uiLang === 'hi'
                    ? 'स्पेलिंग स्टाइल'
                    : uiLang === 'gu'
                      ? 'સ્પેલિંગ સ્ટાઇલ'
                      : 'Spelling Style'}
                </p>
                <div className="grid grid-cols-2 gap-1 p-1 bg-[#EEF1F5] rounded-xl">
                  <button
                    type="button"
                    onClick={() => onChangeSpellingStyle('casual')}
                    className={`min-h-[38px] rounded-lg text-xs font-semibold transition-colors cursor-pointer ${
                      options.spellingStyle === 'casual'
                        ? 'bg-white text-[#0F172A] shadow-sm'
                        : 'text-[#475569]'
                    }`}
                  >
                    {copy.styleCasual}
                  </button>
                  <button
                    type="button"
                    onClick={() => onChangeSpellingStyle('detailed')}
                    className={`min-h-[38px] rounded-lg text-xs font-semibold transition-colors cursor-pointer ${
                      options.spellingStyle === 'detailed'
                        ? 'bg-white text-[#0F172A] shadow-sm'
                        : 'text-[#475569]'
                    }`}
                  >
                    {copy.styleDetailed}
                  </button>
                </div>
              </div>

              {/* Output Format */}
              <div>
                <p className="text-xs font-semibold text-[#475569] mb-2">
                  {uiLang === 'hi'
                    ? 'अक्षर स्टाइल (Output)'
                    : uiLang === 'gu'
                      ? 'અક્ષર સ્ટાઇલ'
                      : 'Output Format'}
                </p>
                <div className="grid grid-cols-3 sm:grid-cols-5 gap-1 p-1 bg-[#EEF1F5] rounded-xl">
                  {(
                    [
                      { id: 'sentence', label: copy.caseSentence },
                      { id: 'lower', label: copy.caseLower },
                      { id: 'title', label: copy.caseTitle },
                      { id: 'upper', label: copy.caseUpper },
                      { id: 'spaced', label: copy.caseSpaced },
                    ] as const
                  ).map((c) => (
                    <button
                      key={c.id}
                      type="button"
                      onClick={() => onChangeCasing(c.id)}
                      className={`min-h-[36px] px-1 rounded-lg text-xs font-semibold whitespace-nowrap transition-colors cursor-pointer ${
                        options.casing === c.id
                          ? 'bg-white text-[#0B5D6B] shadow-sm'
                          : 'text-[#475569]'
                      }`}
                    >
                      {c.label}
                    </button>
                  ))}
                </div>
              </div>

              {/* Quick toggles */}
              <div className="divide-y divide-[#F1F5F9] border-t border-b border-[#E2E8F0]">
                <button
                  type="button"
                  onClick={onToggleHints}
                  className="w-full py-3 flex items-center justify-between gap-3 cursor-pointer"
                >
                  <span className="text-sm font-medium text-[#0F172A]">{copy.kbHints}</span>
                  <span
                    className={`w-10 h-6 rounded-full p-0.5 transition-colors flex items-center ${
                      showHints ? 'bg-[#0B5D6B] justify-end' : 'bg-[#CBD5E1] justify-start'
                    }`}
                  >
                    <span className="w-5 h-5 rounded-full bg-white shadow-sm" />
                  </span>
                </button>

                <button
                  type="button"
                  onClick={onToggleSound}
                  className="w-full py-3 flex items-center justify-between gap-3 cursor-pointer"
                >
                  <span className="text-sm font-medium text-[#0F172A]">{copy.kbSound}</span>
                  <span
                    className={`w-10 h-6 rounded-full p-0.5 transition-colors flex items-center ${
                      soundEnabled ? 'bg-[#0B5D6B] justify-end' : 'bg-[#CBD5E1] justify-start'
                    }`}
                  >
                    <span className="w-5 h-5 rounded-full bg-white shadow-sm" />
                  </span>
                </button>

                <button
                  type="button"
                  onClick={onToggleRecipientOnly}
                  className="w-full py-3 flex items-center justify-between gap-3 cursor-pointer"
                >
                  <span className="text-sm font-medium text-[#0F172A]">{copy.recipientOnly}</span>
                  <span
                    className={`w-10 h-6 rounded-full p-0.5 transition-colors flex items-center ${
                      recipientOnly ? 'bg-[#0B5D6B] justify-end' : 'bg-[#CBD5E1] justify-start'
                    }`}
                  >
                    <span className="w-5 h-5 rounded-full bg-white shadow-sm" />
                  </span>
                </button>
              </div>

              {/* Install App (PWA) */}
              {!pwaInstalled && (pwaInstallable || pwaIsIOS) && (
                <div className="pt-1">
                  {pwaInstallable ? (
                    <button
                      type="button"
                      onClick={onInstallPWA}
                      className="w-full min-h-[44px] rounded-xl bg-[#0B5D6B] hover:bg-[#084853] text-white text-sm font-semibold flex items-center justify-center gap-2 transition-colors cursor-pointer"
                    >
                      <Download className="w-4 h-4" />
                      <span>
                        {uiLang === 'hi'
                          ? 'फोन / डेस्कटॉप पर ऐप इंस्टॉल करें'
                          : uiLang === 'gu'
                            ? 'ફોનમાં એપ ઇન્સ્ટોલ કરો'
                            : 'Install Keyboard App'}
                      </span>
                    </button>
                  ) : (
                    <div className="space-y-2">
                      <button
                        type="button"
                        onClick={() => setShowIOSGuide((v) => !v)}
                        className="w-full min-h-[42px] rounded-xl border border-[#0B5D6B]/40 text-[#0B5D6B] text-sm font-semibold flex items-center justify-center gap-2 cursor-pointer"
                      >
                        <Download className="w-4 h-4" />
                        <span>Install on iPhone / iPad</span>
                      </button>
                      {showIOSGuide && (
                        <p className="text-xs text-[#475569] leading-relaxed bg-[#F8FAFC] p-3 rounded-xl border border-[#E2E8F0]">
                          1. Safari में नीचे <strong>Share</strong> बटन दबाएं।<br />
                          2. <strong>Add to Home Screen</strong> चुनें।
                        </p>
                      )}
                    </div>
                  )}
                </div>
              )}

              {messageCount > 0 && (
                <button
                  type="button"
                  onClick={() => {
                    onClearMessages();
                    onClose();
                  }}
                  className="w-full min-h-[42px] rounded-xl border border-red-200 text-red-600 hover:bg-red-50 text-sm font-medium transition-colors cursor-pointer"
                >
                  {copy.clearChat}
                </button>
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
