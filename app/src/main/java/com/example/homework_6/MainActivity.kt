package com.example.homework_6


import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.homework_6.databinding.ActivityMainBinding


enum class Language {
    KA, EN,
}

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)





        binding.languageTextView.text = if (binding.switchCompat.isChecked) "EN" else "KA"
        binding.switchCompat.setOnCheckedChangeListener { _, isChecked ->
            binding.languageTextView.text = if (isChecked) "EN" else "KA"
        }



        binding.clearBt.setOnClickListener {
            binding.editText.text.clear()
            binding.textView.text = ""
            binding.textView.visibility = View.INVISIBLE

        }

        binding.convertBt.setOnClickListener {
            binding.editText.clearFocus()
            val imm =
                getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
            imm.hideSoftInputFromWindow(binding.editText.windowToken, 0)
            val input = binding.editText.text.toString().trim()
            if (input.isEmpty()) {
                binding.textView.visibility = View.VISIBLE
                binding.textView.text = getString(R.string.empty_error)
                return@setOnClickListener
            }

            val number = input.toIntOrNull()
            if (number == null) {
                binding.textView.visibility = View.VISIBLE
                binding.textView.text = getString(R.string.integer_error)
                return@setOnClickListener
            }
            if (number !in 1..1000) {
                binding.textView.visibility = View.VISIBLE
                binding.textView.text = getString(R.string.range_error)
                return@setOnClickListener
            }
            val language = if (binding.switchCompat.isChecked) Language.EN else Language.KA
            val result = when (language) {
                Language.KA -> numberToGeorgian(number)
                Language.EN -> numberToEnglish(number)
            }
            binding.textView.visibility = View.VISIBLE
            binding.textView.text = result
        }

    }


    private fun numberToEnglish(number: Int): String {
        if (number == 1000) return "one thousand"
        val ones =
            arrayOf("", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine")
        val teens = arrayOf(
            "ten",
            "eleven",
            "twelve",
            "thirteen",
            "fourteen",
            "fifteen",
            "sixteen",
            "seventeen",
            "eighteen",
            "nineteen"
        )
        val tens = arrayOf(
            "", "", "twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety"
        )
        var result = ""
        if (number >= 100) {
            result += ones[number / 100] + " hundred"
            if (number % 100 != 0) {
                result += " "
            }
        }
        val rem = number % 100
        when {
            rem in 10..19 -> {
                result += teens[rem - 10]
            }

            rem >= 20 -> {
                result += tens[rem / 10]
                if (rem % 10 != 0) {
                    result += " " + ones[rem % 10]
                }
            }

            rem > 0 -> {
                result += ones[rem]
            }
        }
        return result
    }

    private fun numberToGeorgian(number: Int): String {
        if (number == 1000) return "ათასი"
        val units = arrayOf(
            "", "ერთი", "ორი", "სამი", "ოთხი", "ხუთი", "ექვსი", "შვიდი", "რვა", "ცხრა"
        )
        val teens = arrayOf(
            "ათი",
            "თერთმეტი",
            "თორმეტი",
            "ცამეტი",
            "თოთხმეტი",
            "თხუთმეტი",
            "თექვსმეტი",
            "ჩვიდმეტი",
            "თვრამეტი",
            "ცხრამეტი"
        )


        fun belowHundred(n: Int): String {
            if (n < 10) return units[n]
            if (n < 20) return teens[n - 10]
            return when {
                n < 40 -> {
                    val r = n - 20
                    if (r == 0) "ოცი"
                    else "ოცდა${belowHundred(r)}"
                }

                n < 60 -> {
                    val r = n - 40
                    if (r == 0) "ორმოცი"
                    else "ორმოცდა${belowHundred(r)}"
                }

                n < 80 -> {
                    val r = n - 60
                    if (r == 0) "სამოცი"
                    else "სამოცდა${belowHundred(r)}"
                }

                else -> {
                    val r = n - 80
                    if (r == 0) "ოთხმოცი"
                    else "ოთხმოცდა${belowHundred(r)}"

                }
            }
        }
        if (number < 100) {
            return belowHundred(number)
        }
        val hundredsWords = arrayOf(
            "",
            "ასი",
            "ორასი",
            "სამასი",
            "ოთხასი",
            "ხუთასი",
            "ექვსასი",
            "შვიდასი",
            "რვაასი",
            "ცხრაასი"
        )
        val hundredPart = number / 100
        val remainder = number % 100
        return if (remainder == 0) {
            hundredsWords[hundredPart]
        } else {
            val hundredText = when (hundredPart) {
                1 -> "ას"
                2 -> "ორას"
                3 -> "სამას"
                4 -> "ოთხას"
                5 -> "ხუთას"
                6 -> "ექვსას"
                7 -> "შვიდას"
                8 -> "რვაას"
                9 -> "ცხრაას"
                else -> ""
            }
            "$hundredText ${belowHundred(remainder)}"

        }
    }
}


