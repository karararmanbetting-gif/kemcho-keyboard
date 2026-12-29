package com.kemcho.keyboard

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.kemcho.keyboard.databinding.ActivityMainBinding
import com.kemcho.keyboard.databinding.DialogAddWordBinding

/**
 * Companion setup & configuration activity for KemCho Gujarati Keyboard.
 * Guides the user through enabling & selecting the IME, provides a test typing box,
 * and exposes Casual/Formal default, vibration, height slider, and custom dictionary overrides.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: KeyboardPreferences
    private lateinit var customWordAdapter: CustomWordAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = KeyboardPreferences(this)

        setupButtons()
        setupSettingsControls()
        setupCustomDictionary()
        updateImeStatus()
    }

    override fun onResume() {
        super.onResume()
        updateImeStatus()
        reloadCustomDictionary()
    }

    private fun setupButtons() {
        binding.btnEnableKeyboard.setOnClickListener {
            val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        }

        binding.btnSelectKeyboard.setOnClickListener {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }
    }

    private fun setupSettingsControls() {
        val checkedId = if (prefs.defaultMode == GujaratiRomanizer.Mode.FORMAL) {
            R.id.btnModeFormal
        } else {
            R.id.btnModeCasual
        }
        binding.toggleDefaultMode.check(checkedId)
        binding.toggleDefaultMode.addOnButtonCheckedListener { _, id, isChecked ->
            if (isChecked) {
                prefs.defaultMode = if (id == R.id.btnModeFormal) {
                    GujaratiRomanizer.Mode.FORMAL
                } else {
                    GujaratiRomanizer.Mode.CASUAL
                }
            }
        }

        binding.switchVibration.isChecked = prefs.vibrationEnabled
        binding.switchVibration.setOnCheckedChangeListener { _, isChecked ->
            prefs.vibrationEnabled = isChecked
        }

        val initialHeight = prefs.heightScalePercent
        binding.sliderHeight.value = initialHeight.toFloat()
        binding.tvHeightValue.text = "$initialHeight%"
        binding.sliderHeight.addOnChangeListener { _, value, fromUser ->
            val pct = value.toInt()
            binding.tvHeightValue.text = "$pct%"
            if (fromUser) {
                prefs.heightScalePercent = pct
            }
        }
    }

    private fun setupCustomDictionary() {
        customWordAdapter = CustomWordAdapter(
            onEdit = { entry -> showWordDialog(existing = entry) },
            onDelete = { entry ->
                prefs.removeCustomWord(entry.gujarati)
                reloadCustomDictionary()
            }
        )

        binding.rvCustomWords.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = customWordAdapter
            addItemDecoration(
                DividerItemDecoration(this@MainActivity, DividerItemDecoration.VERTICAL)
            )
        }

        binding.btnAddWord.setOnClickListener {
            showWordDialog(existing = null)
        }

        reloadCustomDictionary()
    }

    private fun reloadCustomDictionary() {
        val entries = prefs.getCustomDictionary().map { (gu, en) ->
            CustomWordEntry(gujarati = gu, roman = en)
        }
        customWordAdapter.submitList(entries)
        binding.tvEmptyDict.visibility = if (entries.isEmpty()) View.VISIBLE else View.GONE
        binding.rvCustomWords.visibility = if (entries.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun showWordDialog(existing: CustomWordEntry?) {
        val dialogBinding = DialogAddWordBinding.inflate(LayoutInflater.from(this))
        if (existing != null) {
            dialogBinding.etGujaratiWord.setText(existing.gujarati)
            dialogBinding.etRomanWord.setText(existing.roman)
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(if (existing == null) R.string.add_word else R.string.edit_word)
            .setView(dialogBinding.root)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.save) { _, _ ->
                val gu = dialogBinding.etGujaratiWord.text?.toString()?.trim().orEmpty()
                val en = dialogBinding.etRomanWord.text?.toString()?.trim().orEmpty()
                if (gu.isNotEmpty() && en.isNotEmpty()) {
                    if (existing != null && existing.gujarati != gu) {
                        prefs.removeCustomWord(existing.gujarati)
                    }
                    prefs.saveCustomWord(gu, en)
                    reloadCustomDictionary()
                }
            }
            .show()
    }

    private fun updateImeStatus() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val imeId = "$packageName/.GujaratiImeService"
        val isEnabled = imm.enabledInputMethodList.any {
            it.packageName == packageName && it.serviceName == GujaratiImeService::class.java.name
        }
        val currentDefault = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.DEFAULT_INPUT_METHOD
        ).orEmpty()
        val isSelected = currentDefault == imeId ||
            currentDefault == "$packageName/${GujaratiImeService::class.java.name}"

        binding.tvStep1Status.visibility = if (isEnabled) View.VISIBLE else View.GONE
        binding.tvStep2Status.visibility = if (isSelected) View.VISIBLE else View.GONE
    }
}
