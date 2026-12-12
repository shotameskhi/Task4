package com.example.homework_7

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import com.example.homework_7.databinding.ActivityGameBinding

class GameActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGameBinding
    private var secretNumber = (1..100).random()
    private val answerHistory = mutableListOf<Int>()
    private var attempts = 7
    private var isPaused = false

    companion object {
        private const val TAG = "GameActivityLifecycle"
        private const val KEY_SECRET_NUMBER = "key_secret_number"
        private const val KEY_ATTEMPTS = "key_attempts"
        private const val KEY_HISTORY = "key_history"
        private const val KEY_IS_PAUSED = "key_is_paused"
        private const val KEY_INPUT_ENABLED = "key_input_enabled"
        private const val KEY_BUTTON_TEXT = "key_button_text"
        private const val KEY_ANSWER_TEXT = "key_answer_text"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate called")
        enableEdgeToEdge()
        binding = ActivityGameBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState != null) {
            secretNumber = savedInstanceState.getInt(KEY_SECRET_NUMBER, (1..100).random())
            attempts = savedInstanceState.getInt(KEY_ATTEMPTS, 7)
            val savedHistory = savedInstanceState.getIntegerArrayList(KEY_HISTORY)
            if (savedHistory != null) {
                answerHistory.clear()
                answerHistory.addAll(savedHistory)
            }
            isPaused = savedInstanceState.getBoolean(KEY_IS_PAUSED, false)

            binding.numberEditText.isEnabled = savedInstanceState.getBoolean(KEY_INPUT_ENABLED, true)
            binding.checkButton.text = savedInstanceState.getCharSequence(KEY_BUTTON_TEXT, getString(R.string.check))
            binding.answerTextView.text = savedInstanceState.getCharSequence(KEY_ANSWER_TEXT, "")

            binding.attemptTextView.text = getString(R.string.attempts_remaining, attempts)
            showHistory()
            updateBars()

            val btnText = binding.checkButton.text.toString()
            binding.checkButton.setOnClickListener {
                when (btnText) {
                    getString(R.string.restart) -> restartGame()
                    getString(R.string.resume) -> resumeGame()
                    else -> checkNumber()
                }
            }
        } else {
            binding.attemptTextView.text = getString(R.string.attempts_remaining, attempts)
            binding.checkButton.setOnClickListener {
                checkNumber()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart called")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume called")
        if (isPaused) {
            binding.answerTextView.text = getString(R.string.game_paused)
            binding.numberEditText.isEnabled = false
            binding.checkButton.text = getString(R.string.resume)
            binding.checkButton.setOnClickListener {
                resumeGame()
            }
        }
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause called")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop called")
        // თუ თამაში მიმდინარეობს (არ არის დასრულებული და არც უკვე დაპაუზებული)
        if (binding.numberEditText.isEnabled && (binding.checkButton.text.toString() != getString(R.string.restart))) {
            isPaused = true
        }
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "onRestart called")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy called")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        Log.d(TAG, "onSaveInstanceState called")
        outState.putInt(KEY_SECRET_NUMBER, secretNumber)
        outState.putInt(KEY_ATTEMPTS, attempts)
        outState.putIntegerArrayList(KEY_HISTORY, ArrayList(answerHistory))
        outState.putBoolean(KEY_IS_PAUSED, isPaused)
        outState.putBoolean(KEY_INPUT_ENABLED, binding.numberEditText.isEnabled)
        outState.putCharSequence(KEY_BUTTON_TEXT, binding.checkButton.text)
        outState.putCharSequence(KEY_ANSWER_TEXT, binding.answerTextView.text)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        Log.d(TAG, "onRestoreInstanceState called")
    }

    private fun resumeGame() {
        isPaused = false
        binding.numberEditText.isEnabled = true
        binding.checkButton.text = getString(R.string.check)
        binding.answerTextView.text = ""
        binding.checkButton.setOnClickListener {
            checkNumber()
        }
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        val view = currentFocus ?: View(this)
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }

    private fun checkNumber() {
        hideKeyboard() // კლავიატურის ავტომატურად ჩაკეცვა
        
        val input = binding.numberEditText.text.toString()
        if (input.isBlank()) {
            binding.answerTextView.text = getString(R.string.enter_number)
            return
        }

        val userNumber = input.toIntOrNull()
        if (userNumber == null || userNumber < 1 || userNumber > 100) {
            binding.answerTextView.text = getString(R.string.invalid_range)
            return
        }

        if (answerHistory.contains(userNumber)) {
            binding.answerTextView.text = getString(R.string.already_tried)
            return
        }

        answerHistory.add(userNumber)
        showHistory()
        attempts--
        binding.attemptTextView.text = getString(R.string.attempts_remaining, attempts)
        updateBars()

        when {
            userNumber < secretNumber -> {
                binding.answerTextView.text = getString(R.string.try_larger)
            }
            userNumber > secretNumber -> {
                binding.answerTextView.text = getString(R.string.try_smaller)
            }
            else -> {
                binding.answerTextView.text = getString(R.string.win_message_format, secretNumber, 7 - attempts)
                finishGame()
                return
            }
        }

        if (attempts == 0) {
            binding.answerTextView.text = getString(R.string.lose_message_format, secretNumber, 7)
            finishGame()
            return
        }

        binding.numberEditText.text.clear()
    }

    private fun showHistory() {
        binding.historyLinearLayout.removeAllViews()
        for (number in answerHistory) {
            val textView = TextView(this)
            textView.text = number.toString()
            textView.setPadding(30, 20, 30, 20)
            textView.setBackgroundResource(R.drawable.droveble_history_box)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            )
            params.marginEnd = 16
            textView.layoutParams = params
            binding.historyLinearLayout.addView(textView)
        }
    }

    private fun updateBars() {
        val bars = listOf(
            binding.bar1,
            binding.bar2,
            binding.bar3,
            binding.bar4,
            binding.bar5,
            binding.bar6,
            binding.bar7,
        )
        val usedBars = 7 - attempts
        for (i in bars.indices) {
            if (i < usedBars) {
                bars[i].setBackgroundColor(
                    Color.LTGRAY,
                )
            }
        }
    }

    private fun finishGame() {
        hideKeyboard()
        isPaused = false
        binding.numberEditText.isEnabled = false
        binding.checkButton.text = getString(R.string.restart)
        binding.checkButton.setOnClickListener {
            restartGame()
        }
    }

    private fun restartGame() {
        hideKeyboard()
        isPaused = false
        secretNumber = (1..100).random()
        attempts = 7
        answerHistory.clear()
        binding.numberEditText.isEnabled = true
        binding.numberEditText.text.clear()
        binding.attemptTextView.text = getString(R.string.attempts_remaining, attempts)
        binding.answerTextView.text = ""
        binding.historyLinearLayout.removeAllViews()

        val activeColor = "#009688".toColorInt()
        val bars = listOf(
            binding.bar1,
            binding.bar2,
            binding.bar3,
            binding.bar4,
            binding.bar5,
            binding.bar6,
            binding.bar7,
        )

        bars.forEach {
            it.setBackgroundColor(activeColor)
        }
        binding.checkButton.text = getString(R.string.check)
        binding.checkButton.setOnClickListener {
            checkNumber()
        }
    }
}
