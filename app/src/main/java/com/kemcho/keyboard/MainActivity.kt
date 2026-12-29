package com.kemcho.keyboard

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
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
    private lateinit var langPackManager: LanguagePackManager
    private lateinit var customWordAdapter: CustomWordAdapter

    private val requestMicPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        updateMicButtonState()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = KeyboardPreferences(this)
        langPackManager = LanguagePackManager(this)

        setupButtons()
        setupSettingsControls()
        setupCustomDictionary()
        setupLanguageModules()
        setupOnlineMediaFeed()
        updateImeStatus()
        updateMicButtonState()
        bindAppVersion()
    }

    override fun onResume() {
        super.onResume()
        updateImeStatus()
        updateMicButtonState()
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

        binding.btnGrantMic.setOnClickListener {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                requestMicPermission.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    private fun updateMicButtonState() {
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        binding.btnGrantMic.text = getString(
            if (granted) R.string.voice_perm_enabled else R.string.voice_perm_grant
        )
        binding.btnGrantMic.isEnabled = !granted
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

    private fun bindAppVersion() {
        try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(packageName, 0)
            }
            val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
            val name = info.versionName.orEmpty()
            binding.tvAppVersion.text = getString(R.string.version_format, name, code)
        } catch (_: Exception) {
            binding.tvAppVersion.visibility = View.GONE
        }
    }

    private fun setupLanguageModules() {
        binding.switchLangHindi.isChecked = langPackManager.isLanguageEnabled(LanguagePackManager.LanguageCode.HINDI)
        binding.switchLangEnglish.isChecked = langPackManager.isLanguageEnabled(LanguagePackManager.LanguageCode.ENGLISH)

        binding.switchLangHindi.setOnCheckedChangeListener { _, isChecked ->
            langPackManager.setLanguageEnabled(LanguagePackManager.LanguageCode.HINDI, isChecked)
        }
        binding.switchLangEnglish.setOnCheckedChangeListener { _, isChecked ->
            langPackManager.setLanguageEnabled(LanguagePackManager.LanguageCode.ENGLISH, isChecked)
        }

        binding.btnDownloadGuPack.setOnClickListener {
            val url = binding.etPackUrl.text?.toString().orEmpty()
            downloadLanguagePack(LanguagePackManager.LanguageCode.GUJARATI, url)
        }
        binding.btnDownloadHiPack.setOnClickListener {
            val url = binding.etPackUrl.text?.toString().orEmpty()
            downloadLanguagePack(LanguagePackManager.LanguageCode.HINDI, url)
        }

        refreshLanguagePackLabels()
    }

    private fun downloadLanguagePack(lang: LanguagePackManager.LanguageCode, url: String) {
        binding.btnDownloadGuPack.isEnabled = false
        binding.btnDownloadHiPack.isEnabled = false
        langPackManager.downloadPackFromUrl(lang, url) { result ->
            binding.btnDownloadGuPack.isEnabled = true
            binding.btnDownloadHiPack.isEnabled = true
            when (result) {
                is LanguagePackManager.DownloadResult.Success -> {
                    Toast.makeText(
                        this,
                        "${lang.displayName}: ${result.wordCount} words installed",
                        Toast.LENGTH_SHORT
                    ).show()
                    binding.switchLangHindi.isChecked = langPackManager.isLanguageEnabled(LanguagePackManager.LanguageCode.HINDI)
                    refreshLanguagePackLabels()
                }
                is LanguagePackManager.DownloadResult.Error -> {
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun refreshLanguagePackLabels() {
        val guExtra = langPackManager.getPackWordCount(LanguagePackManager.LanguageCode.GUJARATI)
        binding.tvGuPackInfo.text = if (guExtra > 0) {
            getString(R.string.pack_extra_count, guExtra)
        } else {
            getString(R.string.lang_gu_desc)
        }
        val hiExtra = langPackManager.getPackWordCount(LanguagePackManager.LanguageCode.HINDI)
        binding.tvHiPackInfo.text = if (hiExtra > 0) {
            getString(R.string.pack_extra_count, hiExtra)
        } else {
            getString(R.string.lang_hi_desc)
        }
    }

    private fun setupOnlineMediaFeed() {
        binding.etMediaFeedUrl.setText(prefs.onlineMediaFeedUrl)
        binding.btnSaveMediaFeed.setOnClickListener {
            val url = binding.etMediaFeedUrl.text?.toString()?.trim().orEmpty()
            if (url.isEmpty()) {
                prefs.onlineMediaFeedUrl = ""
                Toast.makeText(this, R.string.media_feed_cleared, Toast.LENGTH_SHORT).show()
            } else if (!OnlineMediaRepository.isValidHttpsUrl(url)) {
                Toast.makeText(this, "Enter a valid https:// JSON feed URL.", Toast.LENGTH_LONG).show()
            } else {
                prefs.onlineMediaFeedUrl = url
                Toast.makeText(this, R.string.media_feed_saved, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
