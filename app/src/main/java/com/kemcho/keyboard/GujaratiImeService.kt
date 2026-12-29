package com.kemcho.keyboard

import android.content.Context
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.text.InputType
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat

/**
 * Custom Android InputMethodService that lets users tap pure Gujarati Unicode keys
 * and directly outputs natural, conversational Romanized Gujarati (e.g. "kem cho?")
 * into WhatsApp or any Android text field.
 */
class GujaratiImeService : InputMethodService() {

    private lateinit var prefs: KeyboardPreferences
    private var currentMode: GujaratiRomanizer.Mode = GujaratiRomanizer.Mode.CASUAL
    private var isShiftLayer: Boolean = false
    private var customOverrides: Map<String, String> = emptyMap()

    // Gujarati Unicode character buffer for the word currently being composed
    private val wordBuffer = StringBuilder()

    private lateinit var keyboardRoot: View
    private lateinit var tvPreviewGujarati: TextView
    private lateinit var tvPreviewRoman: TextView
    private lateinit var chipAlt1: TextView
    private lateinit var chipAlt2: TextView
    private var chip1CommitValue: String? = null
    private var chip2CommitValue: String? = null
    private lateinit var btnModeToggle: TextView
    private lateinit var matraRow: LinearLayout
    private lateinit var row1: LinearLayout
    private lateinit var row2: LinearLayout
    private lateinit var row3: LinearLayout
    private lateinit var row4: LinearLayout
    private lateinit var btnShift: ImageButton
    private lateinit var btnGlobe: ImageButton
    private lateinit var btnSpace: TextView
    private lateinit var btnComma: TextView
    private lateinit var btnQuestion: TextView
    private lateinit var btnDot: TextView
    private lateinit var btnEnter: ImageButton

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

    private val matraKeys = listOf(
        KeyItem("ા", "ા", "aa"),
        KeyItem("િ", "િ", "i"),
        KeyItem("ી", "ી", "ee"),
        KeyItem("ુ", "ુ", "u"),
        KeyItem("ૂ", "ૂ", "oo"),
        KeyItem("ે", "ે", "e"),
        KeyItem("ૈ", "ૈ", "ai"),
        KeyItem("ો", "ો", "o"),
        KeyItem("ૌ", "ૌ", "au"),
        KeyItem("ં", "ં", "n/m"),
        KeyItem("્", "્", "half"),
        KeyItem("ૃ", "ૃ", "ru"),
        KeyItem("ઋ", "ઋ", "ru"),
        KeyItem("દ્રા", "દ્રા", "dra"),
        KeyItem("દ્વા", "દ્વા", "dwa"),
        KeyItem("શૃ", "શૃ", "shru")
    )

    // 3 main rows of core Gujarati consonants
    private val consonantRow1 = listOf(
        KeyItem("ક", "ક", "k"),
        KeyItem("ખ", "ખ", "kh"),
        KeyItem("ગ", "ગ", "g"),
        KeyItem("ઘ", "ઘ", "gh"),
        KeyItem("ચ", "ચ", "ch"),
        KeyItem("છ", "છ", "chh"),
        KeyItem("જ", "જ", "j"),
        KeyItem("ઝ", "ઝ", "jh"),
        KeyItem("ટ", "ટ", "t"),
        KeyItem("ઠ", "ઠ", "th")
    )

    private val consonantRow2 = listOf(
        KeyItem("ડ", "ડ", "d"),
        KeyItem("ઢ", "ઢ", "dh"),
        KeyItem("ણ", "ણ", "n"),
        KeyItem("ત", "ત", "t"),
        KeyItem("થ", "થ", "th"),
        KeyItem("દ", "દ", "d"),
        KeyItem("ધ", "ધ", "dh"),
        KeyItem("ન", "ન", "n"),
        KeyItem("પ", "પ", "p"),
        KeyItem("ફ", "ફ", "f")
    )

    private val consonantRow3 = listOf(
        KeyItem("બ", "બ", "b"),
        KeyItem("ભ", "ભ", "bh"),
        KeyItem("મ", "મ", "m"),
        KeyItem("ય", "ય", "y"),
        KeyItem("ર", "ર", "r"),
        KeyItem("લ", "લ", "l"),
        KeyItem("વ", "વ", "v"),
        KeyItem("શ", "શ", "sh"),
        KeyItem("સ", "સ", "s"),
        KeyItem("હ", "હ", "h")
    )

    // Shift / More layer: remaining consonants, vowels, conjuncts, digits & punctuation
    private val moreRow1 = listOf(
        KeyItem("અ", "અ", "a"),
        KeyItem("આ", "આ", "aa"),
        KeyItem("ઇ", "ઇ", "i"),
        KeyItem("ઈ", "ઈ", "ee"),
        KeyItem("ઉ", "ઉ", "u"),
        KeyItem("ઊ", "ઊ", "oo"),
        KeyItem("એ", "એ", "e"),
        KeyItem("ઐ", "ઐ", "ai"),
        KeyItem("ઓ", "ઓ", "o"),
        KeyItem("ઔ", "ઔ", "au")
    )

    private val moreRow2 = listOf(
        KeyItem("1"), KeyItem("2"), KeyItem("3"), KeyItem("4"), KeyItem("5"),
        KeyItem("6"), KeyItem("7"), KeyItem("8"), KeyItem("9"), KeyItem("0")
    )

    private val moreRow3 = listOf(
        KeyItem("ળ", "ળ", "l"),
        KeyItem("ષ", "ષ", "sh"),
        KeyItem("ક્ષ", "ક્ષ", "ksh"),
        KeyItem("જ્ઞ", "જ્ઞ", "gn"),
        KeyItem("ત્ર", "ત્ર", "tr"),
        KeyItem("શ્ર", "શ્ર", "shr"),
        KeyItem("!"),
        KeyItem(":"),
        KeyItem("-")
    )

    override fun onCreate() {
        super.onCreate()
        prefs = KeyboardPreferences(this)
        refreshPreferences()
    }

    override fun onCreateInputView(): View {
        val inflater = LayoutInflater.from(this)
        keyboardRoot = inflater.inflate(R.layout.keyboard_view, null)

        tvPreviewGujarati = keyboardRoot.findViewById(R.id.tvPreviewGujarati)
        tvPreviewRoman = keyboardRoot.findViewById(R.id.tvPreviewRoman)
        chipAlt1 = keyboardRoot.findViewById(R.id.chipAlt1)
        chipAlt2 = keyboardRoot.findViewById(R.id.chipAlt2)
        btnModeToggle = keyboardRoot.findViewById(R.id.btnModeToggle)
        matraRow = keyboardRoot.findViewById(R.id.matraRow)
        row1 = keyboardRoot.findViewById(R.id.row1)
        row2 = keyboardRoot.findViewById(R.id.row2)
        row3 = keyboardRoot.findViewById(R.id.row3)
        row4 = keyboardRoot.findViewById(R.id.row4)
        btnShift = keyboardRoot.findViewById(R.id.btnShift)
        btnGlobe = keyboardRoot.findViewById(R.id.btnGlobe)
        btnSpace = keyboardRoot.findViewById(R.id.btnSpace)
        btnComma = keyboardRoot.findViewById(R.id.btnComma)
        btnQuestion = keyboardRoot.findViewById(R.id.btnQuestion)
        btnDot = keyboardRoot.findViewById(R.id.btnDot)
        btnEnter = keyboardRoot.findViewById(R.id.btnEnter)

        setupStaticControls()
        applyHeightScale()
        renderModeToggle()
        renderMatraBar()
        renderKeyRows()
        updatePreviewAndComposing()

        return keyboardRoot
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        refreshPreferences()
        wordBuffer.setLength(0)
        val inputClass = (info?.inputType ?: 0) and InputType.TYPE_MASK_CLASS
        isShiftLayer = inputClass == InputType.TYPE_CLASS_NUMBER ||
            inputClass == InputType.TYPE_CLASS_PHONE ||
            inputClass == InputType.TYPE_CLASS_DATETIME
        if (::keyboardRoot.isInitialized) {
            applyHeightScale()
            renderModeToggle()
            renderMatraBar()
            renderKeyRows()
            updatePreviewAndComposing()
        }
    }

    override fun onWindowShown() {
        super.onWindowShown()
        refreshPreferences()
        if (::keyboardRoot.isInitialized) {
            applyHeightScale()
            renderModeToggle()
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
        if (wordBuffer.isEmpty()) return
        val hasSelection = newSelStart != newSelEnd
        val noCandidates = candidatesStart == -1 && candidatesEnd == -1
        val cursorLeftCandidate = !noCandidates &&
            (newSelStart < candidatesStart || newSelStart > candidatesEnd)
        if (hasSelection || noCandidates || cursorLeftCandidate) {
            wordBuffer.setLength(0)
            if (::keyboardRoot.isInitialized) {
                tvPreviewGujarati.text = ""
                tvPreviewRoman.text = getString(R.string.preview_placeholder)
                tvPreviewRoman.setTextColor(ContextCompat.getColor(this, R.color.text_muted))
                chip1CommitValue = null
                chip2CommitValue = null
                chipAlt1.visibility = View.GONE
                chipAlt2.visibility = View.GONE
                renderMatraBar()
            }
        }
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        stopBackspaceRepeat()
        commitBuffer()
        currentInputConnection?.finishComposingText()
    }

    override fun onDestroy() {
        stopBackspaceRepeat()
        super.onDestroy()
    }

    private fun refreshPreferences() {
        currentMode = prefs.defaultMode
        customOverrides = prefs.getCustomDictionary()
    }

    private fun applyHeightScale() {
        val scale = prefs.heightScalePercent / 100f
        val rowHeightPx = dpToPx(48f * scale)
        val matraHeightPx = dpToPx(42f * scale)

        listOf(row1, row2, row3, row4).forEach { row ->
            row.layoutParams = row.layoutParams.apply { height = rowHeightPx }
        }
        (matraRow.parent as? ViewGroup)?.let { scroll ->
            scroll.layoutParams = scroll.layoutParams.apply { height = matraHeightPx }
        }
    }

    private fun setupStaticControls() {
        btnModeToggle.setOnClickListener {
            performHaptic(it)
            currentMode = if (currentMode == GujaratiRomanizer.Mode.CASUAL) {
                GujaratiRomanizer.Mode.FORMAL
            } else {
                GujaratiRomanizer.Mode.CASUAL
            }
            prefs.defaultMode = currentMode
            renderModeToggle()
            updatePreviewAndComposing()
        }

        btnShift.setOnClickListener {
            performHaptic(it)
            isShiftLayer = !isShiftLayer
            renderKeyRows()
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
            commitBufferAndAppend(" ")
        }

        btnComma.setOnClickListener {
            performHaptic(it)
            commitBufferAndAppend(",")
        }

        btnQuestion.setOnClickListener {
            performHaptic(it)
            commitBufferAndAppend("?")
        }

        btnDot.setOnClickListener {
            performHaptic(it)
            commitBufferAndAppend(".")
        }

        btnEnter.setOnClickListener {
            performHaptic(it)
            handleEnterAction()
        }

        chipAlt1.setOnClickListener {
            val chosen = chip1CommitValue ?: chipAlt1.text?.toString().orEmpty()
            if (chosen.isNotEmpty()) {
                performHaptic(it)
                commitCustomRoman(chosen, addSpace = true)
            }
        }

        chipAlt2.setOnClickListener {
            val chosen = chip2CommitValue ?: chipAlt2.text?.toString().orEmpty()
            if (chosen.isNotEmpty()) {
                performHaptic(it)
                commitCustomRoman(chosen, addSpace = true)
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
        val lastChar = if (wordBuffer.isNotEmpty()) wordBuffer[wordBuffer.length - 1] else null
        val previewBase = if (lastChar != null && GujaratiRomanizer.isBaseConsonant(lastChar)) {
            lastChar.toString()
        } else {
            null
        }

        val itemWidth = dpToPx(44f)
        val marginH = dpToPx(2f)

        for (item in matraKeys) {
            val btn = createKeyButton(
                primaryText = if (previewBase != null) "$previewBase${item.label}" else "◌${item.label}",
                hintText = item.hint,
                highlightPrimary = previewBase != null
            ) {
                onGujaratiKeyPressed(item.value)
            }
            val lp = LinearLayout.LayoutParams(itemWidth, LinearLayout.LayoutParams.MATCH_PARENT)
            lp.setMargins(marginH, 0, marginH, 0)
            matraRow.addView(btn, lp)
        }
    }

    private fun renderKeyRows() {
        val activeRow1 = if (isShiftLayer) moreRow1 else consonantRow1
        val activeRow2 = if (isShiftLayer) moreRow2 else consonantRow2
        val activeRow3 = if (isShiftLayer) moreRow3 else consonantRow3

        populateRow(row1, activeRow1, includeBackspace = false)
        populateRow(row2, activeRow2, includeBackspace = false)
        populateRow(row3, activeRow3, includeBackspace = true)

        btnShift.alpha = if (isShiftLayer) 1.0f else 0.8f
        btnShift.setBackgroundResource(
            if (isShiftLayer) R.drawable.bg_mode_toggle else R.drawable.bg_key_fn
        )
    }

    private fun populateRow(
        container: LinearLayout,
        items: List<KeyItem>,
        includeBackspace: Boolean
    ) {
        container.removeAllViews()
        val marginH = dpToPx(2f)

        for (item in items) {
            val btn = createKeyButton(
                primaryText = item.label,
                hintText = item.hint,
                highlightPrimary = false
            ) {
                if (item.value.all { GujaratiRomanizer.isGujaratiChar(it) }) {
                    onGujaratiKeyPressed(item.value)
                } else {
                    commitBufferAndAppend(item.value)
                }
            }
            val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
            lp.setMargins(marginH, 0, marginH, 0)
            container.addView(btn, lp)
        }

        if (includeBackspace) {
            val bs = ImageButton(this).apply {
                setImageResource(R.drawable.ic_backspace)
                setBackgroundResource(R.drawable.bg_key_fn)
                contentDescription = getString(R.string.cd_backspace)
                scaleType = android.widget.ImageView.ScaleType.CENTER_INSIDE
                setOnTouchListener { v, event ->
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
            val lp = LinearLayout.LayoutParams(dpToPx(44f), LinearLayout.LayoutParams.MATCH_PARENT)
            lp.setMargins(marginH, 0, marginH, 0)
            container.addView(bs, lp)
        }
    }

    private fun createKeyButton(
        primaryText: String,
        hintText: String?,
        highlightPrimary: Boolean,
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

        val primaryTv = TextView(this).apply {
            text = primaryText
            setTextSize(TypedValue.COMPLEX_UNIT_SP, if (primaryText.length > 2) 15f else 19f)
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

    private fun onGujaratiKeyPressed(text: String) {
        wordBuffer.append(text)
        updatePreviewAndComposing()
        renderMatraBar()
    }

    private fun updatePreviewAndComposing() {
        val ic = currentInputConnection
        if (wordBuffer.isEmpty()) {
            tvPreviewGujarati.text = ""
            tvPreviewRoman.text = getString(R.string.preview_placeholder)
            tvPreviewRoman.setTextColor(ContextCompat.getColor(this, R.color.text_muted))
            chipAlt1.visibility = View.GONE
            chipAlt2.visibility = View.GONE
            ic?.setComposingText("", 1)
            return
        }

        val gujaratiWord = wordBuffer.toString()
        val romanized = GujaratiRomanizer.romanizeWord(gujaratiWord, currentMode, customOverrides)

        tvPreviewGujarati.text = gujaratiWord
        tvPreviewRoman.text = romanized
        tvPreviewRoman.setTextColor(ContextCompat.getColor(this, R.color.accent))

        // Show live converted Romanized text directly inside WhatsApp/target app via composing text
        ic?.setComposingText(romanized, 1)

        chip1CommitValue = null
        chip2CommitValue = null

        val orthoFix = GujaratiRomanizer.getOrthographyCorrection(gujaratiWord)
        val orthoHints = GujaratiRomanizer.getOrthographySuggestions(gujaratiWord)
        val alts = GujaratiRomanizer.getAlternates(gujaratiWord, romanized, currentMode, customOverrides)

        val chipItems = ArrayList<Pair<String, String>>(2)
        if (orthoFix != null) {
            chipItems.add(orthoFix.suggested to orthoFix.roman)
        } else {
            for (hintGu in orthoHints) {
                if (hintGu != gujaratiWord && chipItems.size < 1) {
                    val hintRoman = GujaratiRomanizer.romanizeWord(hintGu, currentMode, customOverrides)
                    chipItems.add(hintGu to hintRoman)
                }
            }
        }
        for (alt in alts) {
            if (chipItems.size >= 2) break
            if (chipItems.none { it.second.equals(alt, ignoreCase = true) }) {
                chipItems.add(alt to alt)
            }
        }

        if (chipItems.isNotEmpty()) {
            chipAlt1.text = chipItems[0].first
            chip1CommitValue = chipItems[0].second
            chipAlt1.visibility = View.VISIBLE
        } else {
            chipAlt1.visibility = View.GONE
        }
        if (chipItems.size > 1) {
            chipAlt2.text = chipItems[1].first
            chip2CommitValue = chipItems[1].second
            chipAlt2.visibility = View.VISIBLE
        } else {
            chipAlt2.visibility = View.GONE
        }
    }

    private fun commitBuffer() {
        if (wordBuffer.isEmpty()) return
        val romanized = GujaratiRomanizer.romanizeWord(
            wordBuffer.toString(),
            currentMode,
            customOverrides
        )
        currentInputConnection?.commitText(romanized, 1)
        wordBuffer.setLength(0)
        updatePreviewAndComposing()
        renderMatraBar()
    }

    private fun commitBufferAndAppend(suffix: String) {
        val ic = currentInputConnection ?: return
        if (wordBuffer.isNotEmpty()) {
            val romanized = GujaratiRomanizer.romanizeWord(
                wordBuffer.toString(),
                currentMode,
                customOverrides
            )
            ic.commitText(romanized + suffix, 1)
            wordBuffer.setLength(0)
            updatePreviewAndComposing()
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
        updatePreviewAndComposing()
        renderMatraBar()
    }

    private fun handleBackspace() {
        val ic = currentInputConnection ?: return
        if (wordBuffer.isNotEmpty()) {
            wordBuffer.deleteCharAt(wordBuffer.length - 1)
            updatePreviewAndComposing()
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

    private fun dpToPx(dp: Float): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            resources.displayMetrics
        ).toInt()
    }
}
