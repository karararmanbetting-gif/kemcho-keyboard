package com.kemcho.keyboard

import android.Manifest
import android.content.ClipDescription
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Paint
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.text.InputType
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.inputmethod.EditorInfoCompat
import androidx.core.view.inputmethod.InputConnectionCompat
import androidx.core.view.inputmethod.InputContentInfoCompat

/**
 * Multi-language Android InputMethodService supporting:
 * - Offline Gujarati-script to natural Romanized Gujarati transliteration
 * - Offline Hindi (Devanagari) to Hinglish transliteration (toggleable pack)
 * - Built-in English QWERTY layout & symbols toggle (no external IME switch required)
 * - Inline live spell-check markers + dynamic 3-slot suggestion strip
 * - Built-in Emoji, Gujarati/Hindi phrase stickers, and HTTPS-fetched GIFs/Stickers
 * - Gujarati voice typing via SpeechRecognizer (gu-IN)
 */
class GujaratiImeService : InputMethodService() {

    private enum class ActiveMode {
        GUJARATI,
        HINDI,
        ENGLISH,
        MEDIA
    }

    private enum class MediaTab {
        EMOJI,
        STICKERS,
        GIFS
    }

    private lateinit var prefs: KeyboardPreferences
    private lateinit var langPackManager: LanguagePackManager
    private lateinit var onlineMediaRepo: OnlineMediaRepository

    private var currentMode: GujaratiRomanizer.Mode = GujaratiRomanizer.Mode.CASUAL
    private var activeMode: ActiveMode = ActiveMode.GUJARATI
    private var lastTypingMode: ActiveMode = ActiveMode.GUJARATI
    private var activeMediaTab: MediaTab = MediaTab.EMOJI
    private var activeGifQuery: String = "Trending"
    private var isShiftLayer: Boolean = false
    private var englishShift: Boolean = false
    private var englishSymbols: Boolean = false

    private var enabledLanguages: List<LanguagePackManager.LanguageCode> =
        listOf(LanguagePackManager.LanguageCode.GUJARATI, LanguagePackManager.LanguageCode.HINDI, LanguagePackManager.LanguageCode.ENGLISH)
    private var customOverrides: Map<String, String> = emptyMap()
    private var gujaratiMergedOverrides: Map<String, String> = emptyMap()
    private var hindiMergedOverrides: Map<String, String> = emptyMap()

    private val wordBuffer = StringBuilder()
    private val slotCommitValues = arrayOfNulls<String>(3)

    private lateinit var keyboardRoot: View
    private lateinit var tvPreviewGujarati: TextView
    private lateinit var tvSpellBadge: TextView
    private lateinit var tvPreviewRoman: TextView
    private lateinit var btnMic: ImageButton
    private lateinit var btnModeToggle: TextView

    private lateinit var slotContainers: List<LinearLayout>
    private lateinit var slotTitles: List<TextView>
    private lateinit var slotHints: List<TextView>

    private lateinit var keyboardBody: View
    private lateinit var typingContainer: View
    private lateinit var topBarSlot: View
    private lateinit var matraScroll: View
    private lateinit var matraRow: LinearLayout
    private lateinit var englishTopRow: LinearLayout
    private lateinit var row1: LinearLayout
    private lateinit var row2: LinearLayout
    private lateinit var row3: LinearLayout
    private lateinit var row4: LinearLayout
    private lateinit var btnShift: ImageButton
    private lateinit var btnSymbols: TextView
    private lateinit var btnEmoji: ImageButton
    private lateinit var btnLangToggle: TextView
    private lateinit var btnGlobe: ImageButton
    private lateinit var btnComma: TextView
    private lateinit var btnSpace: TextView
    private lateinit var btnDot: TextView
    private lateinit var btnEnter: ImageButton

    private lateinit var mediaPanel: View
    private lateinit var tabEmojis: TextView
    private lateinit var tabStickers: TextView
    private lateinit var tabGifs: TextView
    private lateinit var gifFilterScroll: View
    private lateinit var gifFilterRow: LinearLayout
    private lateinit var mediaScroll: ScrollView
    private lateinit var mediaGridContainer: LinearLayout
    private lateinit var btnMediaBack: TextView
    private lateinit var btnMediaBackspace: ImageButton

    private var speechRecognizer: SpeechRecognizer? = null
    private var isListening: Boolean = false

    private val repeatHandler = Handler(Looper.getMainLooper())
    private var backspaceRepeating = false
    private val backspaceRunnable = object : Runnable {
        override fun run() {
            if (backspaceRepeating) {
                handleBackspace()
                repeatHandler.postDelayed(this, 65L)
            }
        }
    }

    private data class KeyItem(val label: String, val value: String = label, val hint: String? = null)

    // Gujarati key layers
    private val guMatraKeys = listOf(
        KeyItem("ા", "ા", "aa"), KeyItem("િ", "િ", "i"), KeyItem("ી", "ી", "ee"),
        KeyItem("ુ", "ુ", "u"), KeyItem("ૂ", "ૂ", "oo"), KeyItem("ે", "ે", "e"),
        KeyItem("ૈ", "ૈ", "ai"), KeyItem("ો", "ો", "o"), KeyItem("ૌ", "ૌ", "au"),
        KeyItem("ં", "ં", "n/m"), KeyItem("્", "્", "half"), KeyItem("ૃ", "ૃ", "ru"),
        KeyItem("ઋ", "ઋ", "ru"), KeyItem("દ્રા", "દ્રા", "dra"),
        KeyItem("દ્વા", "દ્વા", "dwa"), KeyItem("શૃ", "શૃ", "shru")
    )

    private val guRow1 = listOf(
        KeyItem("ક", "ક", "k"), KeyItem("ખ", "ખ", "kh"), KeyItem("ગ", "ગ", "g"),
        KeyItem("ઘ", "ઘ", "gh"), KeyItem("ચ", "ચ", "ch"), KeyItem("છ", "છ", "chh"),
        KeyItem("જ", "જ", "j"), KeyItem("ઝ", "ઝ", "jh"), KeyItem("ટ", "ટ", "t"),
        KeyItem("ઠ", "ઠ", "th")
    )

    private val guRow2 = listOf(
        KeyItem("ડ", "ડ", "d"), KeyItem("ઢ", "ઢ", "dh"), KeyItem("ણ", "ણ", "n"),
        KeyItem("ત", "ત", "t"), KeyItem("થ", "થ", "th"), KeyItem("દ", "દ", "d"),
        KeyItem("ધ", "ધ", "dh"), KeyItem("ન", "ન", "n"), KeyItem("પ", "પ", "p"),
        KeyItem("ફ", "ફ", "f")
    )

    private val guRow3 = listOf(
        KeyItem("બ", "બ", "b"), KeyItem("ભ", "ભ", "bh"), KeyItem("મ", "મ", "m"),
        KeyItem("ય", "ય", "y"), KeyItem("ર", "ર", "r"), KeyItem("લ", "લ", "l"),
        KeyItem("વ", "વ", "v"), KeyItem("શ", "શ", "sh"), KeyItem("સ", "સ", "s"),
        KeyItem("હ", "હ", "h")
    )

    private val guMoreRow1 = listOf(
        KeyItem("અ", "અ", "a"), KeyItem("આ", "આ", "aa"), KeyItem("ઇ", "ઇ", "i"),
        KeyItem("ઈ", "ઈ", "ee"), KeyItem("ઉ", "ઉ", "u"), KeyItem("ઊ", "ઊ", "oo"),
        KeyItem("એ", "એ", "e"), KeyItem("ઐ", "ઐ", "ai"), KeyItem("ઓ", "ઓ", "o"),
        KeyItem("ઔ", "ઔ", "au")
    )

    private val guMoreRow2 = listOf(
        KeyItem("1"), KeyItem("2"), KeyItem("3"), KeyItem("4"), KeyItem("5"),
        KeyItem("6"), KeyItem("7"), KeyItem("8"), KeyItem("9"), KeyItem("0")
    )

    private val guMoreRow3 = listOf(
        KeyItem("ળ", "ળ", "l"), KeyItem("ષ", "ષ", "sh"), KeyItem("ક્ષ", "ક્ષ", "ksh"),
        KeyItem("જ્ઞ", "જ્ઞ", "gn"), KeyItem("ત્ર", "ત્ર", "tr"), KeyItem("શ્ર", "શ્ર", "shr"),
        KeyItem("?"), KeyItem("!"), KeyItem("-")
    )

    // Hindi (Devanagari) key layers
    private val hiMatraKeys = listOf(
        KeyItem("ा", "ा", "aa"), KeyItem("ि", "ि", "i"), KeyItem("ी", "ी", "ee"),
        KeyItem("ु", "ु", "u"), KeyItem("ू", "ू", "oo"), KeyItem("े", "े", "e"),
        KeyItem("ै", "ै", "ai"), KeyItem("ो", "ो", "o"), KeyItem("ौ", "ौ", "au"),
        KeyItem("ं", "ं", "n/m"), KeyItem("ँ", "ँ", "n"), KeyItem("्", "्", "half"),
        KeyItem("ृ", "ृ", "ri"), KeyItem("ऋ", "ऋ", "ri"), KeyItem("क्ष", "क्ष", "ksh"),
        KeyItem("श्रृ", "श्रृ", "shri")
    )

    private val hiRow1 = listOf(
        KeyItem("क", "क", "k"), KeyItem("ख", "ख", "kh"), KeyItem("ग", "ग", "g"),
        KeyItem("घ", "घ", "gh"), KeyItem("च", "च", "ch"), KeyItem("छ", "छ", "chh"),
        KeyItem("ज", "ज", "j"), KeyItem("झ", "झ", "jh"), KeyItem("ट", "ट", "t"),
        KeyItem("ठ", "ठ", "th")
    )

    private val hiRow2 = listOf(
        KeyItem("ड", "ड", "d"), KeyItem("ढ", "ढ", "dh"), KeyItem("ण", "ण", "n"),
        KeyItem("त", "त", "t"), KeyItem("थ", "थ", "th"), KeyItem("द", "द", "d"),
        KeyItem("ध", "ध", "dh"), KeyItem("न", "न", "n"), KeyItem("प", "प", "p"),
        KeyItem("फ", "फ", "f")
    )

    private val hiRow3 = listOf(
        KeyItem("ब", "ब", "b"), KeyItem("भ", "भ", "bh"), KeyItem("म", "म", "m"),
        KeyItem("य", "य", "y"), KeyItem("र", "र", "r"), KeyItem("ल", "ल", "l"),
        KeyItem("व", "व", "v"), KeyItem("श", "श", "sh"), KeyItem("स", "स", "s"),
        KeyItem("ह", "ह", "h")
    )

    private val hiMoreRow1 = listOf(
        KeyItem("अ", "अ", "a"), KeyItem("आ", "आ", "aa"), KeyItem("इ", "इ", "i"),
        KeyItem("ई", "ई", "ee"), KeyItem("उ", "उ", "u"), KeyItem("ऊ", "ऊ", "oo"),
        KeyItem("ए", "ए", "e"), KeyItem("ऐ", "ऐ", "ai"), KeyItem("ओ", "ओ", "o"),
        KeyItem("औ", "औ", "au")
    )

    private val hiMoreRow2 = guMoreRow2

    private val hiMoreRow3 = listOf(
        KeyItem("ड़", "ड़", "d"), KeyItem("ष", "ष", "sh"), KeyItem("क्ष", "क्ष", "ksh"),
        KeyItem("ज्ञ", "ज्ञ", "gy"), KeyItem("त्र", "त्र", "tr"), KeyItem("श्र", "श्र", "shr"),
        KeyItem("?"), KeyItem("!"), KeyItem("-")
    )

    // English QWERTY & Symbols
    private val englishNumbers = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
    private val englishRow1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
    private val englishRow2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
    private val englishRow3 = listOf("z", "x", "c", "v", "b", "n", "m")
    private val englishSymRow1 = listOf("!", "@", "#", "$", "%", "^", "&", "*", "(", ")")
    private val englishSymRow2 = listOf("-", "_", "=", "+", "[", "]", ";", ":", "\"")
    private val englishSymRow3 = listOf("'", ",", "?", "/", "\\", "<", ">")
    private val englishQuickSlots = listOf("ok", "thanks", "please")

    private val gifQueries = listOf("Trending", "Kem cho", "Happy", "Thanks", "Funny", "GM")

    override fun onCreate() {
        super.onCreate()
        prefs = KeyboardPreferences(this)
        langPackManager = LanguagePackManager(this)
        onlineMediaRepo = OnlineMediaRepository(this)
        refreshPreferences()
    }

    override fun onCreateInputView(): View {
        val inflater = LayoutInflater.from(this)
        keyboardRoot = inflater.inflate(R.layout.keyboard_view, null)

        tvPreviewGujarati = keyboardRoot.findViewById(R.id.tvPreviewGujarati)
        tvSpellBadge = keyboardRoot.findViewById(R.id.tvSpellBadge)
        tvPreviewRoman = keyboardRoot.findViewById(R.id.tvPreviewRoman)
        btnMic = keyboardRoot.findViewById(R.id.btnMic)
        btnModeToggle = keyboardRoot.findViewById(R.id.btnModeToggle)

        slotContainers = listOf(
            keyboardRoot.findViewById(R.id.slotSuggestion1),
            keyboardRoot.findViewById(R.id.slotSuggestion2),
            keyboardRoot.findViewById(R.id.slotSuggestion3)
        )
        slotTitles = listOf(
            keyboardRoot.findViewById(R.id.tvSuggestion1),
            keyboardRoot.findViewById(R.id.tvSuggestion2),
            keyboardRoot.findViewById(R.id.tvSuggestion3)
        )
        slotHints = listOf(
            keyboardRoot.findViewById(R.id.tvSuggestionHint1),
            keyboardRoot.findViewById(R.id.tvSuggestionHint2),
            keyboardRoot.findViewById(R.id.tvSuggestionHint3)
        )

        keyboardBody = keyboardRoot.findViewById(R.id.keyboardBody)
        typingContainer = keyboardRoot.findViewById(R.id.typingContainer)
        topBarSlot = keyboardRoot.findViewById(R.id.topBarSlot)
        matraScroll = keyboardRoot.findViewById(R.id.matraScroll)
        matraRow = keyboardRoot.findViewById(R.id.matraRow)
        englishTopRow = keyboardRoot.findViewById(R.id.englishTopRow)
        row1 = keyboardRoot.findViewById(R.id.row1)
        row2 = keyboardRoot.findViewById(R.id.row2)
        row3 = keyboardRoot.findViewById(R.id.row3)
        row4 = keyboardRoot.findViewById(R.id.row4)
        btnShift = keyboardRoot.findViewById(R.id.btnShift)
        btnSymbols = keyboardRoot.findViewById(R.id.btnSymbols)
        btnEmoji = keyboardRoot.findViewById(R.id.btnEmoji)
        btnLangToggle = keyboardRoot.findViewById(R.id.btnLangToggle)
        btnGlobe = keyboardRoot.findViewById(R.id.btnGlobe)
        btnComma = keyboardRoot.findViewById(R.id.btnComma)
        btnSpace = keyboardRoot.findViewById(R.id.btnSpace)
        btnDot = keyboardRoot.findViewById(R.id.btnDot)
        btnEnter = keyboardRoot.findViewById(R.id.btnEnter)

        mediaPanel = keyboardRoot.findViewById(R.id.mediaPanel)
        tabEmojis = keyboardRoot.findViewById(R.id.tabEmojis)
        tabStickers = keyboardRoot.findViewById(R.id.tabStickers)
        tabGifs = keyboardRoot.findViewById(R.id.tabGifs)
        gifFilterScroll = keyboardRoot.findViewById(R.id.gifFilterScroll)
        gifFilterRow = keyboardRoot.findViewById(R.id.gifFilterRow)
        mediaScroll = keyboardRoot.findViewById(R.id.mediaScroll)
        mediaGridContainer = keyboardRoot.findViewById(R.id.mediaGridContainer)
        btnMediaBack = keyboardRoot.findViewById(R.id.btnMediaBack)
        btnMediaBackspace = keyboardRoot.findViewById(R.id.btnMediaBackspace)

        setupStaticControls()
        renderGifFilterChips()
        applyHeightScale()
        renderActiveMode()

        return keyboardRoot
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        refreshPreferences()
        wordBuffer.setLength(0)
        englishSymbols = false
        englishShift = false

        val inputClass = (info?.inputType ?: 0) and InputType.TYPE_MASK_CLASS
        val inputVariation = (info?.inputType ?: 0) and InputType.TYPE_MASK_VARIATION
        val isPasswordField = inputVariation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
            inputVariation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
            inputVariation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
            inputVariation == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS ||
            inputVariation == InputType.TYPE_TEXT_VARIATION_URI

        if (isPasswordField && enabledLanguages.contains(LanguagePackManager.LanguageCode.ENGLISH)) {
            activeMode = ActiveMode.ENGLISH
            lastTypingMode = ActiveMode.ENGLISH
            isShiftLayer = false
        } else if (
            inputClass == InputType.TYPE_CLASS_NUMBER ||
            inputClass == InputType.TYPE_CLASS_PHONE ||
            inputClass == InputType.TYPE_CLASS_DATETIME
        ) {
            activeMode = ActiveMode.GUJARATI
            lastTypingMode = ActiveMode.GUJARATI
            isShiftLayer = true
        } else {
            if (activeMode == ActiveMode.MEDIA) {
                activeMode = lastTypingMode
            }
            if (!isModeEnabled(activeMode)) {
                activeMode = ActiveMode.GUJARATI
                lastTypingMode = ActiveMode.GUJARATI
            }
            isShiftLayer = false
        }

        if (::keyboardRoot.isInitialized) {
            applyHeightScale()
            renderActiveMode()
        }
    }

    override fun onWindowShown() {
        super.onWindowShown()
        refreshPreferences()
        if (::keyboardRoot.isInitialized) {
            if (activeMode != ActiveMode.MEDIA && !isModeEnabled(activeMode)) {
                activeMode = ActiveMode.GUJARATI
                lastTypingMode = ActiveMode.GUJARATI
                renderActiveMode()
            } else {
                applyHeightScale()
                renderModeToggle()
                updateLangToggleLabel()
            }
        }
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int
    ) {
        super.onUpdateSelection(
            oldSelStart,
            oldSelEnd,
            newSelStart,
            newSelEnd,
            candidatesStart,
            candidatesEnd
        )
        if (!isIndicTypingMode() || wordBuffer.isEmpty()) return
        val hasSelection = newSelStart != newSelEnd
        val noCandidates = candidatesStart == -1 && candidatesEnd == -1
        val cursorLeftCandidate = !noCandidates &&
            (newSelStart < candidatesStart || newSelStart > candidatesEnd)
        if (hasSelection || noCandidates || cursorLeftCandidate) {
            wordBuffer.setLength(0)
            if (::keyboardRoot.isInitialized) {
                updatePreviewAndSuggestions()
                renderMatraBar()
            }
        }
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        stopBackspaceRepeat()
        stopVoiceTyping()
        commitBuffer()
        currentInputConnection?.finishComposingText()
    }

    override fun onDestroy() {
        stopBackspaceRepeat()
        destroySpeechRecognizer()
        super.onDestroy()
    }

    private fun refreshPreferences() {
        currentMode = prefs.defaultMode
        enabledLanguages = langPackManager.getEnabledLanguages()
        customOverrides = prefs.getCustomDictionary()

        // Priority: User Custom Overrides > Downloaded Pack JSON > Built-in Dictionary
        val guPack = langPackManager.loadPackWords(LanguagePackManager.LanguageCode.GUJARATI)
        gujaratiMergedOverrides = LinkedHashMap<String, String>().apply {
            putAll(guPack)
            putAll(customOverrides)
        }
        val hiPack = langPackManager.loadPackWords(LanguagePackManager.LanguageCode.HINDI)
        hindiMergedOverrides = LinkedHashMap<String, String>().apply {
            putAll(hiPack)
            putAll(customOverrides)
        }
    }

    private fun isIndicTypingMode(): Boolean {
        return activeMode == ActiveMode.GUJARATI || activeMode == ActiveMode.HINDI
    }

    private fun isModeEnabled(mode: ActiveMode): Boolean {
        return when (mode) {
            ActiveMode.GUJARATI -> true
            ActiveMode.HINDI -> enabledLanguages.contains(LanguagePackManager.LanguageCode.HINDI)
            ActiveMode.ENGLISH -> enabledLanguages.contains(LanguagePackManager.LanguageCode.ENGLISH)
            ActiveMode.MEDIA -> true
        }
    }

    private fun modeToLanguageCode(mode: ActiveMode): LanguagePackManager.LanguageCode {
        return when (mode) {
            ActiveMode.HINDI -> LanguagePackManager.LanguageCode.HINDI
            ActiveMode.ENGLISH -> LanguagePackManager.LanguageCode.ENGLISH
            else -> LanguagePackManager.LanguageCode.GUJARATI
        }
    }

    private fun languageCodeToMode(code: LanguagePackManager.LanguageCode): ActiveMode {
        return when (code) {
            LanguagePackManager.LanguageCode.HINDI -> ActiveMode.HINDI
            LanguagePackManager.LanguageCode.ENGLISH -> ActiveMode.ENGLISH
            LanguagePackManager.LanguageCode.GUJARATI -> ActiveMode.GUJARATI
        }
    }

    private fun nextLanguageCode(): LanguagePackManager.LanguageCode {
        val currentCode = modeToLanguageCode(if (activeMode == ActiveMode.MEDIA) lastTypingMode else activeMode)
        val idx = enabledLanguages.indexOf(currentCode)
        val nextIdx = if (idx == -1) 0 else (idx + 1) % enabledLanguages.size
        return enabledLanguages[nextIdx]
    }

    private fun updateLangToggleLabel() {
        btnLangToggle.text = nextLanguageCode().badge
        btnLangToggle.visibility = if (enabledLanguages.size > 1) View.VISIBLE else View.GONE
    }

    private fun applyHeightScale() {
        val scale = prefs.heightScalePercent / 100f
        val rowHeightPx = dpToPx(48f * scale)
        val topBarHeightPx = dpToPx(42f * scale)
        val bodyHeightPx = topBarHeightPx + (rowHeightPx * 4)

        keyboardBody.layoutParams = keyboardBody.layoutParams.apply { height = bodyHeightPx }
        topBarSlot.layoutParams = topBarSlot.layoutParams.apply { height = topBarHeightPx }

        for (row in listOf(row1, row2, row3, row4)) {
            row.layoutParams = row.layoutParams.apply { height = rowHeightPx }
        }
    }

    private fun setupStaticControls() {
        btnMic.setOnClickListener {
            performHaptic(it)
            toggleVoiceTyping()
        }

        btnModeToggle.setOnClickListener {
            performHaptic(it)
            currentMode = if (currentMode == GujaratiRomanizer.Mode.CASUAL) {
                GujaratiRomanizer.Mode.FORMAL
            } else {
                GujaratiRomanizer.Mode.CASUAL
            }
            prefs.defaultMode = currentMode
            renderModeToggle()
            updatePreviewAndSuggestions()
        }

        for (index in slotContainers.indices) {
            slotContainers[index].setOnClickListener {
                val chosen = slotCommitValues[index]
                if (!chosen.isNullOrEmpty()) {
                    performHaptic(it)
                    if (isIndicTypingMode()) {
                        commitCustomRoman(chosen, addSpace = true)
                    } else {
                        currentInputConnection?.commitText("$chosen ", 1)
                    }
                }
            }
        }

        btnShift.setOnClickListener {
            performHaptic(it)
            isShiftLayer = !isShiftLayer
            renderIndicRows()
        }

        btnSymbols.setOnClickListener {
            performHaptic(it)
            englishSymbols = !englishSymbols
            renderEnglishRows()
        }

        btnEmoji.setOnClickListener {
            performHaptic(it)
            if (activeMode == ActiveMode.MEDIA) {
                activeMode = lastTypingMode
            } else {
                commitBuffer()
                lastTypingMode = activeMode
                activeMode = ActiveMode.MEDIA
            }
            renderActiveMode()
        }

        btnLangToggle.setOnClickListener {
            performHaptic(it)
            commitBuffer()
            val nextMode = languageCodeToMode(nextLanguageCode())
            activeMode = nextMode
            lastTypingMode = nextMode
            isShiftLayer = false
            englishSymbols = false
            renderActiveMode()
        }

        btnGlobe.setOnClickListener {
            performHaptic(it)
            commitBuffer()
            val switched = try {
                switchToNextInputMethod(false)
            } catch (_: Exception) {
                false
            }
            if (!switched) {
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                imm?.showInputMethodPicker()
            }
        }

        btnSpace.setOnClickListener {
            performHaptic(it)
            if (activeMode == ActiveMode.ENGLISH) {
                currentInputConnection?.commitText(" ", 1)
            } else {
                commitBufferAndAppend(" ")
            }
        }

        btnComma.setOnClickListener {
            performHaptic(it)
            if (activeMode == ActiveMode.ENGLISH) {
                currentInputConnection?.commitText(",", 1)
            } else {
                commitBufferAndAppend(",")
            }
        }

        btnDot.setOnClickListener {
            performHaptic(it)
            if (activeMode == ActiveMode.ENGLISH) {
                currentInputConnection?.commitText(".", 1)
            } else {
                commitBufferAndAppend(".")
            }
        }

        btnEnter.setOnClickListener {
            performHaptic(it)
            handleEnterAction()
        }

        tabEmojis.setOnClickListener {
            performHaptic(it)
            activeMediaTab = MediaTab.EMOJI
            renderMediaPanel()
        }

        tabStickers.setOnClickListener {
            performHaptic(it)
            activeMediaTab = MediaTab.STICKERS
            renderMediaPanel()
        }

        tabGifs.setOnClickListener {
            performHaptic(it)
            activeMediaTab = MediaTab.GIFS
            renderMediaPanel()
        }

        btnMediaBack.setOnClickListener {
            performHaptic(it)
            activeMode = lastTypingMode
            renderActiveMode()
        }

        attachBackspaceTouchListener(btnMediaBackspace)
    }

    private fun renderGifFilterChips() {
        gifFilterRow.removeAllViews()
        val gap = dpToPx(3f)
        for (q in gifQueries) {
            val active = q.equals(activeGifQuery, ignoreCase = true)
            val chip = TextView(this).apply {
                text = q
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                setTextColor(
                    ContextCompat.getColor(
                        this@GujaratiImeService,
                        if (active) R.color.accent else R.color.text_secondary
                    )
                )
                setBackgroundResource(if (active) R.drawable.bg_mode_toggle else R.drawable.bg_chip)
                gravity = Gravity.CENTER
                setPadding(dpToPx(9f), 0, dpToPx(9f), 0)
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    performHaptic(it)
                    activeGifQuery = q
                    renderGifFilterChips()
                    loadOnlineGifs()
                }
            }
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                dpToPx(24f)
            )
            lp.setMargins(gap, 0, gap, 0)
            gifFilterRow.addView(chip, lp)
        }
    }

    private fun renderActiveMode() {
        renderModeToggle()
        updateLangToggleLabel()

        when (activeMode) {
            ActiveMode.GUJARATI -> {
                typingContainer.visibility = View.VISIBLE
                mediaPanel.visibility = View.GONE
                matraScroll.visibility = View.VISIBLE
                englishTopRow.visibility = View.GONE
                btnShift.visibility = View.VISIBLE
                btnSymbols.visibility = View.GONE
                btnModeToggle.visibility = View.VISIBLE
                btnSpace.text = getString(R.string.space_label)
                btnEmoji.setBackgroundResource(R.drawable.bg_key_fn)

                renderMatraBar()
                renderIndicRows()
                updatePreviewAndSuggestions()
            }

            ActiveMode.HINDI -> {
                typingContainer.visibility = View.VISIBLE
                mediaPanel.visibility = View.GONE
                matraScroll.visibility = View.VISIBLE
                englishTopRow.visibility = View.GONE
                btnShift.visibility = View.VISIBLE
                btnSymbols.visibility = View.GONE
                btnModeToggle.visibility = View.VISIBLE
                btnSpace.text = getString(R.string.space_label_hi)
                btnEmoji.setBackgroundResource(R.drawable.bg_key_fn)

                renderMatraBar()
                renderIndicRows()
                updatePreviewAndSuggestions()
            }

            ActiveMode.ENGLISH -> {
                typingContainer.visibility = View.VISIBLE
                mediaPanel.visibility = View.GONE
                matraScroll.visibility = View.GONE
                englishTopRow.visibility = View.VISIBLE
                btnShift.visibility = View.GONE
                btnSymbols.visibility = View.VISIBLE
                btnModeToggle.visibility = View.GONE
                btnSpace.text = getString(R.string.space_label_en)
                btnEmoji.setBackgroundResource(R.drawable.bg_key_fn)

                renderEnglishTopRow()
                renderEnglishRows()
                updateEnglishHeaderAndSlots()
            }

            ActiveMode.MEDIA -> {
                typingContainer.visibility = View.GONE
                mediaPanel.visibility = View.VISIBLE
                btnModeToggle.visibility = if (lastTypingMode == ActiveMode.ENGLISH) View.GONE else View.VISIBLE
                btnEmoji.setBackgroundResource(R.drawable.bg_mode_toggle)
                btnMediaBack.text = when (lastTypingMode) {
                    ActiveMode.ENGLISH -> getString(R.string.english_abc_label)
                    ActiveMode.HINDI -> getString(R.string.hindi_abc_label)
                    else -> getString(R.string.gujarati_abc_label)
                }
                renderMediaPanel()
            }
        }
    }

    private fun renderModeToggle() {
        btnModeToggle.text = if (currentMode == GujaratiRomanizer.Mode.CASUAL) {
            getString(R.string.mode_casual)
        } else {
            getString(R.string.mode_formal)
        }
    }

    private fun renderMatraBar() {
        matraRow.removeAllViews()
        val isHindi = activeMode == ActiveMode.HINDI
        val keys = if (isHindi) hiMatraKeys else guMatraKeys
        val lastChar = if (wordBuffer.isNotEmpty()) wordBuffer[wordBuffer.length - 1] else null
        val isConsonant = lastChar != null && if (isHindi) {
            HindiRomanizer.isBaseConsonant(lastChar)
        } else {
            GujaratiRomanizer.isBaseConsonant(lastChar)
        }
        val previewBase = if (isConsonant) lastChar.toString() else null

        val itemWidth = dpToPx(44f)
        val marginH = dpToPx(2f)

        for (item in keys) {
            val isCombining = item.label.length == 1 && (
                (!isHindi && GujaratiRomanizer.isGujaratiChar(item.label[0]) && !GujaratiRomanizer.isBaseConsonant(item.label[0]) && item.label != "ઋ") ||
                    (isHindi && HindiRomanizer.isHindiChar(item.label[0]) && !HindiRomanizer.isBaseConsonant(item.label[0]) && item.label != "ऋ")
                )
            val labelText = when {
                !isCombining -> item.label
                previewBase != null -> "$previewBase${item.label}"
                else -> "◌${item.label}"
            }
            val btn = createKeyButton(
                primaryText = labelText,
                hintText = item.hint,
                highlightPrimary = previewBase != null && isCombining
            ) {
                onIndicKeyPressed(item.value)
            }
            val lp = LinearLayout.LayoutParams(itemWidth, LinearLayout.LayoutParams.MATCH_PARENT)
            lp.setMargins(marginH, 0, marginH, 0)
            matraRow.addView(btn, lp)
        }
    }

    private fun renderIndicRows() {
        val isHindi = activeMode == ActiveMode.HINDI
        val r1 = if (isHindi) (if (isShiftLayer) hiMoreRow1 else hiRow1) else (if (isShiftLayer) guMoreRow1 else guRow1)
        val r2 = if (isHindi) (if (isShiftLayer) hiMoreRow2 else hiRow2) else (if (isShiftLayer) guMoreRow2 else guRow2)
        val r3 = if (isHindi) (if (isShiftLayer) hiMoreRow3 else hiRow3) else (if (isShiftLayer) guMoreRow3 else guRow3)

        populateIndicRow(row1, r1, includeBackspace = false)
        populateIndicRow(row2, r2, includeBackspace = false)
        populateIndicRow(row3, r3, includeBackspace = true)

        btnShift.alpha = if (isShiftLayer) 1.0f else 0.8f
        btnShift.setBackgroundResource(
            if (isShiftLayer) R.drawable.bg_mode_toggle else R.drawable.bg_key_fn
        )
    }

    private fun populateIndicRow(
        container: LinearLayout,
        items: List<KeyItem>,
        includeBackspace: Boolean
    ) {
        container.removeAllViews()
        val marginH = dpToPx(2f)
        val isHindi = activeMode == ActiveMode.HINDI

        for (item in items) {
            val btn = createKeyButton(
                primaryText = item.label,
                hintText = item.hint,
                highlightPrimary = false
            ) {
                val isScriptChar = item.value.all { ch ->
                    if (isHindi) HindiRomanizer.isHindiChar(ch) else GujaratiRomanizer.isGujaratiChar(ch)
                }
                if (isScriptChar) {
                    onIndicKeyPressed(item.value)
                } else {
                    commitBufferAndAppend(item.value)
                }
            }
            val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
            lp.setMargins(marginH, 0, marginH, 0)
            container.addView(btn, lp)
        }

        if (includeBackspace) {
            container.addView(createBackspaceButton(), createBackspaceLayoutParams(marginH))
        }
    }

    private fun renderEnglishTopRow() {
        englishTopRow.removeAllViews()
        val marginH = dpToPx(2f)
        for (digit in englishNumbers) {
            val btn = createKeyButton(
                primaryText = digit,
                hintText = null,
                highlightPrimary = false,
                textSizeSp = 16f
            ) {
                currentInputConnection?.commitText(digit, 1)
            }
            val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
            lp.setMargins(marginH, 0, marginH, 0)
            englishTopRow.addView(btn, lp)
        }
    }

    private fun renderEnglishRows() {
        btnSymbols.text = if (englishSymbols) {
            getString(R.string.english_abc_label)
        } else {
            getString(R.string.english_sym_label)
        }

        val r1 = if (englishSymbols) englishSymRow1 else englishRow1
        val r2 = if (englishSymbols) englishSymRow2 else englishRow2
        val r3 = if (englishSymbols) englishSymRow3 else englishRow3

        populateEnglishRow(row1, r1, includeShift = false, includeBackspace = false)
        populateEnglishRow(row2, r2, includeShift = false, includeBackspace = false)
        populateEnglishRow(row3, r3, includeShift = !englishSymbols, includeBackspace = true)
    }

    private fun populateEnglishRow(
        container: LinearLayout,
        chars: List<String>,
        includeShift: Boolean,
        includeBackspace: Boolean
    ) {
        container.removeAllViews()
        val marginH = dpToPx(2f)

        if (includeShift) {
            val shiftBtn = ImageButton(this).apply {
                setImageResource(R.drawable.ic_shift)
                setBackgroundResource(
                    if (englishShift) R.drawable.bg_mode_toggle else R.drawable.bg_key_fn
                )
                contentDescription = getString(R.string.cd_shift)
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                setOnClickListener {
                    performHaptic(it)
                    englishShift = !englishShift
                    renderEnglishRows()
                }
            }
            val lp = LinearLayout.LayoutParams(dpToPx(44f), LinearLayout.LayoutParams.MATCH_PARENT)
            lp.setMargins(marginH, 0, marginH, 0)
            container.addView(shiftBtn, lp)
        }

        for (ch in chars) {
            val display = if (!englishSymbols && englishShift) ch.uppercase() else ch
            val btn = createKeyButton(
                primaryText = display,
                hintText = null,
                highlightPrimary = false,
                textSizeSp = 19f
            ) {
                currentInputConnection?.commitText(display, 1)
                if (!englishSymbols && englishShift) {
                    englishShift = false
                    renderEnglishRows()
                }
            }
            val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
            lp.setMargins(marginH, 0, marginH, 0)
            container.addView(btn, lp)
        }

        if (includeBackspace) {
            container.addView(createBackspaceButton(), createBackspaceLayoutParams(marginH))
        }
    }

    private fun renderMediaPanel() {
        styleMediaTab(tabEmojis, activeMediaTab == MediaTab.EMOJI)
        styleMediaTab(tabStickers, activeMediaTab == MediaTab.STICKERS)
        styleMediaTab(tabGifs, activeMediaTab == MediaTab.GIFS)

        gifFilterScroll.visibility = if (activeMediaTab == MediaTab.GIFS) View.VISIBLE else View.GONE
        mediaGridContainer.removeAllViews()
        mediaScroll.scrollTo(0, 0)

        when (activeMediaTab) {
            MediaTab.EMOJI -> renderEmojiGrid()
            MediaTab.STICKERS -> renderStickerGrid()
            MediaTab.GIFS -> loadOnlineGifs()
        }
    }

    private fun styleMediaTab(tab: TextView, active: Boolean) {
        tab.setBackgroundResource(if (active) R.drawable.bg_mode_toggle else R.drawable.bg_chip)
        tab.setTextColor(
            ContextCompat.getColor(this, if (active) R.color.accent else R.color.text_secondary)
        )
    }

    private fun renderEmojiGrid() {
        val columns = 8
        val rowHeight = dpToPx(40f)
        val gap = dpToPx(2f)
        val emojis = KeyboardMediaCatalog.emojis
        var idx = 0
        while (idx < emojis.size) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            for (c in 0 until columns) {
                val itemIdx = idx + c
                if (itemIdx < emojis.size) {
                    val emoji = emojis[itemIdx]
                    val tv = TextView(this).apply {
                        text = emoji
                        gravity = Gravity.CENTER
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
                        setBackgroundResource(R.drawable.bg_key)
                        isClickable = true
                        isFocusable = true
                        setOnClickListener {
                            performHaptic(it)
                            currentInputConnection?.commitText(emoji, 1)
                        }
                    }
                    val lp = LinearLayout.LayoutParams(0, rowHeight, 1f)
                    lp.setMargins(gap, gap, gap, gap)
                    row.addView(tv, lp)
                } else {
                    row.addView(View(this), LinearLayout.LayoutParams(0, rowHeight, 1f))
                }
            }
            mediaGridContainer.addView(
                row,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )
            idx += columns
        }
    }

    private fun renderStickerGrid() {
        val columns = 2
        val cardHeight = dpToPx(42f)
        val gap = dpToPx(3f)
        val stickers = KeyboardMediaCatalog.stickers
        var idx = 0
        while (idx < stickers.size) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            for (c in 0 until columns) {
                val itemIdx = idx + c
                if (itemIdx < stickers.size) {
                    val sticker = stickers[itemIdx]
                    val tv = TextView(this).apply {
                        text = sticker.label
                        gravity = Gravity.CENTER
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
                        setTextColor(ContextCompat.getColor(this@GujaratiImeService, R.color.key_text))
                        setBackgroundResource(R.drawable.bg_chip)
                        maxLines = 1
                        ellipsize = TextUtils.TruncateAt.END
                        setPadding(dpToPx(8f), 0, dpToPx(8f), 0)
                        isClickable = true
                        isFocusable = true
                        setOnClickListener {
                            performHaptic(it)
                            currentInputConnection?.commitText(sticker.commitText, 1)
                        }
                    }
                    val lp = LinearLayout.LayoutParams(0, cardHeight, 1f)
                    lp.setMargins(gap, gap, gap, gap)
                    row.addView(tv, lp)
                } else {
                    row.addView(View(this), LinearLayout.LayoutParams(0, cardHeight, 1f))
                }
            }
            mediaGridContainer.addView(
                row,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )
            idx += columns
        }

        val feedUrl = prefs.onlineMediaFeedUrl
        if (OnlineMediaRepository.isValidHttpsUrl(feedUrl)) {
            onlineMediaRepo.fetchMedia(feedUrl, "", gifsOnly = false) { result ->
                if (!::keyboardRoot.isInitialized || activeMode != ActiveMode.MEDIA || activeMediaTab != MediaTab.STICKERS) {
                    return@fetchMedia
                }
                if (result is OnlineMediaRepository.FetchResult.Success && result.items.isNotEmpty()) {
                    appendOnlineMediaSection(result.items)
                }
            }
        }
    }

    private fun loadOnlineGifs() {
        mediaGridContainer.removeAllViews()
        val feedUrl = prefs.onlineMediaFeedUrl
        if (feedUrl.isEmpty()) {
            renderMediaStateMessage(getString(R.string.gifs_no_feed), showStickerButton = true)
            return
        }

        renderMediaStateMessage(getString(R.string.gifs_loading), showStickerButton = false)
        onlineMediaRepo.fetchMedia(feedUrl, activeGifQuery, gifsOnly = true) { result ->
            if (!::keyboardRoot.isInitialized || activeMode != ActiveMode.MEDIA || activeMediaTab != MediaTab.GIFS) {
                return@fetchMedia
            }
            mediaGridContainer.removeAllViews()
            when (result) {
                is OnlineMediaRepository.FetchResult.Success -> {
                    if (result.items.isEmpty()) {
                        renderMediaStateMessage(getString(R.string.gifs_empty), showStickerButton = true)
                    } else {
                        appendOnlineMediaSection(result.items)
                    }
                }
                OnlineMediaRepository.FetchResult.NoFeedConfigured -> {
                    renderMediaStateMessage(getString(R.string.gifs_no_feed), showStickerButton = true)
                }
                OnlineMediaRepository.FetchResult.Offline -> {
                    renderMediaStateMessage(getString(R.string.gifs_offline), showStickerButton = true)
                }
                is OnlineMediaRepository.FetchResult.Error -> {
                    renderMediaStateMessage(result.message, showStickerButton = true)
                }
            }
        }
    }

    private fun appendOnlineMediaSection(items: List<OnlineMediaRepository.OnlineMediaItem>) {
        val columns = 2
        val cardHeight = dpToPx(44f)
        val gap = dpToPx(3f)
        var idx = 0
        while (idx < items.size) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            for (c in 0 until columns) {
                val itemIdx = idx + c
                if (itemIdx < items.size) {
                    val item = items[itemIdx]
                    val tv = TextView(this).apply {
                        text = if (item.isGif) "GIF · ${item.title}" else item.title
                        gravity = Gravity.CENTER
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                        setTextColor(ContextCompat.getColor(this@GujaratiImeService, R.color.accent))
                        setBackgroundResource(R.drawable.bg_suggestion_primary)
                        maxLines = 1
                        ellipsize = TextUtils.TruncateAt.END
                        setPadding(dpToPx(8f), 0, dpToPx(8f), 0)
                        isClickable = true
                        isFocusable = true
                        setOnClickListener {
                            performHaptic(it)
                            sendOnlineMediaItem(item)
                        }
                    }
                    val lp = LinearLayout.LayoutParams(0, cardHeight, 1f)
                    lp.setMargins(gap, gap, gap, gap)
                    row.addView(tv, lp)
                } else {
                    row.addView(View(this), LinearLayout.LayoutParams(0, cardHeight, 1f))
                }
            }
            mediaGridContainer.addView(
                row,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )
            idx += columns
        }
    }

    private fun sendOnlineMediaItem(item: OnlineMediaRepository.OnlineMediaItem) {
        val ic = currentInputConnection ?: return
        val info = currentInputEditorInfo
        val supportedMimes = if (info != null) EditorInfoCompat.getContentMimeTypes(info) else emptyArray()
        val supportsRichMedia = supportedMimes.any { mime ->
            ClipDescription.compareMimeTypes(item.mimeType, mime)
        }

        if (!supportsRichMedia) {
            ic.commitText(item.title, 1)
            return
        }

        Toast.makeText(this, R.string.gifs_sending, Toast.LENGTH_SHORT).show()
        onlineMediaRepo.downloadToCache(item) { result ->
            when (result) {
                is OnlineMediaRepository.DownloadMediaResult.Success -> {
                    try {
                        val contentUri = FileProvider.getUriForFile(
                            this,
                            "$packageName.fileprovider",
                            result.file
                        )
                        val desc = ClipDescription(item.title, arrayOf(result.mimeType))
                        val contentInfo = InputContentInfoCompat(contentUri, desc, null)
                        val committed = InputConnectionCompat.commitContent(
                            ic,
                            info ?: return@downloadToCache,
                            contentInfo,
                            InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION,
                            null
                        )
                        if (!committed) {
                            ic.commitText(item.title, 1)
                        }
                    } catch (_: Exception) {
                        ic.commitText(item.title, 1)
                    }
                }
                is OnlineMediaRepository.DownloadMediaResult.Error -> {
                    ic.commitText(item.title, 1)
                }
            }
        }
    }

    private fun renderMediaStateMessage(message: String, showStickerButton: Boolean) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dpToPx(16f), dpToPx(20f), dpToPx(16f), dpToPx(16f))
        }
        val tv = TextView(this).apply {
            text = message
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            setTextColor(ContextCompat.getColor(this@GujaratiImeService, R.color.text_secondary))
        }
        box.addView(tv)

        if (showStickerButton) {
            val btn = TextView(this).apply {
                text = getString(R.string.gifs_open_stickers)
                gravity = Gravity.CENTER
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                setTextColor(ContextCompat.getColor(this@GujaratiImeService, R.color.accent))
                setBackgroundResource(R.drawable.bg_mode_toggle)
                setPadding(dpToPx(14f), dpToPx(6f), dpToPx(14f), dpToPx(6f))
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    performHaptic(it)
                    activeMediaTab = MediaTab.STICKERS
                    renderMediaPanel()
                }
            }
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dpToPx(10f) }
            box.addView(btn, lp)
        }

        mediaGridContainer.addView(
            box,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )
    }

    private fun createBackspaceButton(): ImageButton {
        return ImageButton(this).apply {
            setImageResource(R.drawable.ic_backspace)
            setBackgroundResource(R.drawable.bg_key_fn)
            contentDescription = getString(R.string.cd_backspace)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            attachBackspaceTouchListener(this)
        }
    }

    private fun createBackspaceLayoutParams(marginH: Int): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(dpToPx(44f), LinearLayout.LayoutParams.MATCH_PARENT).apply {
            setMargins(marginH, 0, marginH, 0)
        }
    }

    private fun attachBackspaceTouchListener(view: View) {
        view.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    v.isPressed = true
                    performHaptic(v)
                    handleBackspace()
                    backspaceRepeating = true
                    repeatHandler.postDelayed(backspaceRunnable, 380L)
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    v.isPressed = false
                    stopBackspaceRepeat()
                    true
                }
                else -> false
            }
        }
    }

    private fun createKeyButton(
        primaryText: String,
        hintText: String?,
        highlightPrimary: Boolean,
        textSizeSp: Float? = null,
        onClick: () -> Unit
    ): View {
        val wrapper = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundResource(R.drawable.bg_key)
            isClickable = true
            isFocusable = true
            setOnClickListener {
                performHaptic(it)
                onClick()
            }
        }

        val resolvedSize = textSizeSp ?: if (primaryText.length > 2) 14.5f else 19f
        val primaryTv = TextView(this).apply {
            text = primaryText
            setTextSize(TypedValue.COMPLEX_UNIT_SP, resolvedSize)
            setTextColor(
                ContextCompat.getColor(
                    this@GujaratiImeService,
                    if (highlightPrimary) R.color.accent else R.color.key_text
                )
            )
            includeFontPadding = false
            gravity = Gravity.CENTER
        }
        wrapper.addView(primaryTv)

        if (!hintText.isNullOrEmpty()) {
            val hintTv = TextView(this).apply {
                text = hintText
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f)
                setTextColor(ContextCompat.getColor(this@GujaratiImeService, R.color.key_hint))
                includeFontPadding = false
                gravity = Gravity.CENTER
            }
            wrapper.addView(hintTv)
        }

        return wrapper
    }

    private fun onIndicKeyPressed(text: String) {
        wordBuffer.append(text)
        updatePreviewAndSuggestions()
        renderMatraBar()
    }

    private fun romanizeActiveBuffer(word: String): String {
        return if (activeMode == ActiveMode.HINDI) {
            HindiRomanizer.romanizeWord(word, currentMode, hindiMergedOverrides)
        } else {
            GujaratiRomanizer.romanizeWord(word, currentMode, gujaratiMergedOverrides)
        }
    }

    private fun updateEnglishHeaderAndSlots() {
        tvPreviewGujarati.text = ""
        tvSpellBadge.visibility = View.GONE
        tvPreviewRoman.text = getString(R.string.english_mode_label)
        tvPreviewRoman.setTextColor(ContextCompat.getColor(this, R.color.text_muted))
        tvPreviewRoman.paintFlags = tvPreviewRoman.paintFlags and Paint.UNDERLINE_TEXT_FLAG.inv()

        for (i in 0 until 3) {
            val word = englishQuickSlots.getOrNull(i)
            slotCommitValues[i] = word
            if (word != null) {
                slotContainers[i].isEnabled = true
                slotContainers[i].alpha = 1f
                slotContainers[i].setBackgroundResource(
                    if (i == 0) R.drawable.bg_suggestion_primary else R.drawable.bg_suggestion_slot
                )
                slotTitles[i].text = word
                slotTitles[i].setTextColor(
                    ContextCompat.getColor(this, if (i == 0) R.color.accent else R.color.key_text)
                )
                slotHints[i].visibility = View.GONE
            } else {
                slotContainers[i].isEnabled = false
                slotContainers[i].alpha = 0.4f
                slotTitles[i].text = ""
                slotHints[i].visibility = View.GONE
            }
        }
    }

    private fun updatePreviewAndSuggestions() {
        val ic = currentInputConnection
        val sourceWord = wordBuffer.toString()
        val analysis = if (activeMode == ActiveMode.HINDI) {
            HindiRomanizer.analyzeBuffer(sourceWord, currentMode, hindiMergedOverrides)
        } else {
            GujaratiRomanizer.analyzeBuffer(sourceWord, currentMode, gujaratiMergedOverrides)
        }

        if (sourceWord.isEmpty()) {
            tvPreviewGujarati.text = ""
            tvSpellBadge.visibility = View.GONE
            tvPreviewRoman.text = getString(
                if (activeMode == ActiveMode.HINDI) R.string.preview_placeholder_hi else R.string.preview_placeholder
            )
            tvPreviewRoman.setTextColor(ContextCompat.getColor(this, R.color.text_muted))
            tvPreviewRoman.paintFlags = tvPreviewRoman.paintFlags and Paint.UNDERLINE_TEXT_FLAG.inv()
            ic?.setComposingText("", 1)
        } else {
            tvPreviewGujarati.text = sourceWord
            tvPreviewRoman.text = analysis.roman
            ic?.setComposingText(analysis.roman, 1)

            when (analysis.status) {
                GujaratiRomanizer.SpellStatus.CORRECTION_AVAILABLE -> {
                    tvSpellBadge.text = getString(R.string.spell_fix)
                    tvSpellBadge.setBackgroundResource(R.drawable.bg_badge_warn)
                    tvSpellBadge.setTextColor(ContextCompat.getColor(this, R.color.status_warn))
                    tvSpellBadge.visibility = View.VISIBLE
                    tvPreviewRoman.setTextColor(ContextCompat.getColor(this, R.color.status_warn))
                    tvPreviewRoman.paintFlags = tvPreviewRoman.paintFlags or Paint.UNDERLINE_TEXT_FLAG
                }
                GujaratiRomanizer.SpellStatus.CUSTOM -> {
                    tvSpellBadge.text = getString(R.string.spell_custom)
                    tvSpellBadge.setBackgroundResource(R.drawable.bg_badge_ok)
                    tvSpellBadge.setTextColor(ContextCompat.getColor(this, R.color.status_ok))
                    tvSpellBadge.visibility = View.VISIBLE
                    tvPreviewRoman.setTextColor(ContextCompat.getColor(this, R.color.accent))
                    tvPreviewRoman.paintFlags = tvPreviewRoman.paintFlags and Paint.UNDERLINE_TEXT_FLAG.inv()
                }
                GujaratiRomanizer.SpellStatus.VALID -> {
                    tvSpellBadge.text = getString(R.string.spell_ok)
                    tvSpellBadge.setBackgroundResource(R.drawable.bg_badge_ok)
                    tvSpellBadge.setTextColor(ContextCompat.getColor(this, R.color.status_ok))
                    tvSpellBadge.visibility = View.VISIBLE
                    tvPreviewRoman.setTextColor(ContextCompat.getColor(this, R.color.accent))
                    tvPreviewRoman.paintFlags = tvPreviewRoman.paintFlags and Paint.UNDERLINE_TEXT_FLAG.inv()
                }
                GujaratiRomanizer.SpellStatus.UNKNOWN -> {
                    tvSpellBadge.visibility = View.GONE
                    tvPreviewRoman.setTextColor(ContextCompat.getColor(this, R.color.accent))
                    tvPreviewRoman.paintFlags = tvPreviewRoman.paintFlags and Paint.UNDERLINE_TEXT_FLAG.inv()
                }
            }
        }

        for (i in 0 until 3) {
            val slot = analysis.suggestions.getOrNull(i)
            slotCommitValues[i] = slot?.commitText
            if (slot != null) {
                slotContainers[i].isEnabled = true
                slotContainers[i].alpha = 1f
                slotTitles[i].text = slot.display

                if (slot.isCorrection) {
                    slotContainers[i].setBackgroundResource(R.drawable.bg_suggestion_warn)
                    slotTitles[i].setTextColor(ContextCompat.getColor(this, R.color.status_warn))
                } else if (i == 0) {
                    slotContainers[i].setBackgroundResource(R.drawable.bg_suggestion_primary)
                    slotTitles[i].setTextColor(ContextCompat.getColor(this, R.color.accent))
                } else {
                    slotContainers[i].setBackgroundResource(R.drawable.bg_suggestion_slot)
                    slotTitles[i].setTextColor(ContextCompat.getColor(this, R.color.key_text))
                }

                if (!slot.hint.isNullOrEmpty()) {
                    slotHints[i].text = slot.hint
                    slotHints[i].visibility = View.VISIBLE
                } else {
                    slotHints[i].visibility = View.GONE
                }
            } else {
                slotContainers[i].isEnabled = false
                slotContainers[i].alpha = 0.45f
                slotContainers[i].setBackgroundResource(R.drawable.bg_suggestion_slot)
                slotTitles[i].text = ""
                slotHints[i].visibility = View.GONE
            }
        }
    }

    private fun commitBuffer() {
        if (wordBuffer.isEmpty()) return
        val romanized = romanizeActiveBuffer(wordBuffer.toString())
        currentInputConnection?.commitText(romanized, 1)
        wordBuffer.setLength(0)
        if (isIndicTypingMode()) {
            updatePreviewAndSuggestions()
            renderMatraBar()
        }
    }

    private fun commitBufferAndAppend(suffix: String) {
        val ic = currentInputConnection ?: return
        if (wordBuffer.isNotEmpty()) {
            val romanized = romanizeActiveBuffer(wordBuffer.toString())
            ic.commitText(romanized + suffix, 1)
            wordBuffer.setLength(0)
            updatePreviewAndSuggestions()
            renderMatraBar()
        } else {
            ic.commitText(suffix, 1)
        }
    }

    private fun commitCustomRoman(chosen: String, addSpace: Boolean) {
        val ic = currentInputConnection ?: return
        val text = if (addSpace) "$chosen " else chosen
        ic.commitText(text, 1)
        wordBuffer.setLength(0)
        updatePreviewAndSuggestions()
        renderMatraBar()
    }

    private fun handleBackspace() {
        val ic = currentInputConnection ?: return
        if (isIndicTypingMode() && wordBuffer.isNotEmpty()) {
            wordBuffer.deleteCharAt(wordBuffer.length - 1)
            updatePreviewAndSuggestions()
            renderMatraBar()
        } else {
            val selected = ic.getSelectedText(0)
            if (!selected.isNullOrEmpty()) {
                ic.commitText("", 1)
            } else {
                ic.deleteSurroundingText(1, 0)
            }
        }
    }

    private fun handleEnterAction() {
        commitBuffer()
        val ic = currentInputConnection ?: return
        val info = currentInputEditorInfo
        val imeOptions = info?.imeOptions ?: 0
        val actionId = imeOptions and EditorInfo.IME_MASK_ACTION
        val hasEnterAction = info != null &&
            actionId != EditorInfo.IME_ACTION_NONE &&
            actionId != EditorInfo.IME_ACTION_UNSPECIFIED &&
            (imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) == 0

        if (hasEnterAction) {
            ic.performEditorAction(actionId)
        } else {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }
    }

    private fun stopBackspaceRepeat() {
        backspaceRepeating = false
        repeatHandler.removeCallbacks(backspaceRunnable)
    }

    private fun performHaptic(view: View) {
        if (!prefs.vibrationEnabled) return
        view.performHapticFeedback(
            HapticFeedbackConstants.KEYBOARD_TAP,
            HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
        )
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(18L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(18L)
            }
        } catch (_: Exception) {
            // Haptic feedback fallback handled by View.performHapticFeedback
        }
    }

    private fun toggleVoiceTyping() {
        if (isListening) {
            stopVoiceTyping()
            return
        }

        val hasPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasPermission) {
            Toast.makeText(this, R.string.voice_perm_needed, Toast.LENGTH_SHORT).show()
            return
        }

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, R.string.voice_unavailable, Toast.LENGTH_SHORT).show()
            return
        }

        commitBuffer()

        try {
            if (speechRecognizer == null) {
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
                    setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            isListening = true
                            renderMicState()
                            if (::keyboardRoot.isInitialized) {
                                tvSpellBadge.visibility = View.GONE
                                tvPreviewRoman.text = getString(R.string.voice_listening)
                                tvPreviewRoman.setTextColor(
                                    ContextCompat.getColor(this@GujaratiImeService, R.color.accent)
                                )
                            }
                        }

                        override fun onBeginningOfSpeech() {}
                        override fun onRmsChanged(rmsdB: Float) {}
                        override fun onBufferReceived(buffer: ByteArray?) {}

                        override fun onEndOfSpeech() {
                            isListening = false
                            renderMicState()
                        }

                        override fun onError(error: Int) {
                            isListening = false
                            renderMicState()
                            if (activeMode == ActiveMode.ENGLISH) {
                                updateEnglishHeaderAndSlots()
                            } else {
                                updatePreviewAndSuggestions()
                            }
                        }

                        override fun onResults(results: Bundle?) {
                            isListening = false
                            renderMicState()
                            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            val spoken = matches?.firstOrNull()?.trim().orEmpty()
                            if (spoken.isNotEmpty()) {
                                val roman = if (activeMode == ActiveMode.HINDI) {
                                    HindiRomanizer.romanizeText(spoken, currentMode, hindiMergedOverrides)
                                } else {
                                    GujaratiRomanizer.romanizeText(spoken, currentMode, gujaratiMergedOverrides)
                                }
                                currentInputConnection?.commitText("$roman ", 1)
                            }
                            if (activeMode == ActiveMode.ENGLISH) {
                                updateEnglishHeaderAndSlots()
                            } else {
                                updatePreviewAndSuggestions()
                            }
                        }

                        override fun onPartialResults(partialResults: Bundle?) {
                            val matches = partialResults?.getStringArrayList(
                                SpeechRecognizer.RESULTS_RECOGNITION
                            )
                            val spoken = matches?.firstOrNull()?.trim().orEmpty()
                            if (spoken.isNotEmpty()) {
                                val roman = if (activeMode == ActiveMode.HINDI) {
                                    HindiRomanizer.romanizeText(spoken, currentMode, hindiMergedOverrides)
                                } else {
                                    GujaratiRomanizer.romanizeText(spoken, currentMode, gujaratiMergedOverrides)
                                }
                                if (::keyboardRoot.isInitialized) {
                                    tvPreviewGujarati.text = spoken
                                    tvPreviewRoman.text = roman
                                }
                                currentInputConnection?.setComposingText(roman, 1)
                            }
                        }

                        override fun onEvent(eventType: Int, params: Bundle?) {}
                    })
                }
            }

            val voiceLocale = if (activeMode == ActiveMode.HINDI) "hi-IN" else "gu-IN"
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, voiceLocale)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, voiceLocale)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, packageName)
            }

            isListening = true
            renderMicState()
            speechRecognizer?.startListening(intent)
        } catch (_: Exception) {
            isListening = false
            renderMicState()
            Toast.makeText(this, R.string.voice_unavailable, Toast.LENGTH_SHORT).show()
        }
    }

    private fun stopVoiceTyping() {
        isListening = false
        renderMicState()
        try {
            speechRecognizer?.stopListening()
        } catch (_: Exception) {
            // ignore stop errors
        }
    }

    private fun destroySpeechRecognizer() {
        isListening = false
        try {
            speechRecognizer?.destroy()
        } catch (_: Exception) {
            // ignore cleanup errors
        }
        speechRecognizer = null
    }

    private fun renderMicState() {
        if (!::keyboardRoot.isInitialized) return
        btnMic.setBackgroundResource(
            if (isListening) R.drawable.bg_mode_toggle else R.drawable.bg_key_fn
        )
        btnMic.alpha = if (isListening) 1.0f else 0.85f
    }

    private fun dpToPx(dp: Float): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            resources.displayMetrics
        ).toInt()
    }
}
