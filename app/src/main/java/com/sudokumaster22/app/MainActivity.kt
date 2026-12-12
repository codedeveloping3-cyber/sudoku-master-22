package com.sudokumaster22.app

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale
import kotlin.math.max

class MainActivity : Activity() {
    private val bg = Color.rgb(13, 14, 18)
    private val panel = Color.rgb(25, 26, 32)
    private val gold = Color.rgb(222, 180, 91)
    private val white = Color.rgb(241, 239, 232)
    private val muted = Color.rgb(155, 154, 151)
    private val red = Color.rgb(235, 100, 100)
    private val green = Color.rgb(105, 195, 135)

    private var language = "uz"
    private var difficulty = 1
    private var puzzle = Array(9) { IntArray(9) }
    private var solution = Array(9) { IntArray(9) }
    private var fixed = Array(9) { BooleanArray(9) }
    private var selectedRow = -1
    private var selectedCol = -1
    private var elapsedSeconds = 0
    private var mistakes = 0
    private var finished = false
    private lateinit var timerText: TextView
    private lateinit var statusText: TextView
    private lateinit var grid: GridLayout
    private lateinit var cells: Array<Array<TextView>>
    private val handler = Handler(Looper.getMainLooper())

    private val ticker = object : Runnable {
        override fun run() {
            if (!finished) {
                elapsedSeconds++
                timerText.text = formatTime()
                handler.postDelayed(this, 1000)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        newGame()
        buildScreen()
        handler.postDelayed(ticker, 1000)
    }

    override fun onDestroy() {
        handler.removeCallbacks(ticker)
        super.onDestroy()
    }

    private fun t(key: String): String {
        val uz = mapOf(
            "subtitle" to "MANTIQINGIZNI SINAB KO‘RING", "new" to "YANGI O‘YIN", "easy" to "Oson", "medium" to "O‘rta", "hard" to "Qiyin",
            "level" to "DARAJA", "time" to "VAQT", "mistakes" to "XATOLAR", "choose" to "Avval katakni tanlang",
            "check" to "TEKSHIRISH", "clear" to "TOZALASH", "language" to "Tilni tanlang", "win" to "Tabriklaymiz! Sudoku yechildi!",
            "wrong" to "Bu raqam noto‘g‘ri. Yana urinib ko‘ring.", "correct" to "Hozircha hammasi to‘g‘ri!", "selectLevel" to "Qiyinlik darajasini tanlang",
            "ok" to "Tushunarli", "fixed" to "Bu katakni o‘zgartirib bo‘lmaydi"
        )
        val ru = mapOf(
            "subtitle" to "ПРОВЕРЬТЕ СВОЮ ЛОГИКУ", "new" to "НОВАЯ ИГРА", "easy" to "Легко", "medium" to "Средне", "hard" to "Сложно",
            "level" to "УРОВЕНЬ", "time" to "ВРЕМЯ", "mistakes" to "ОШИБКИ", "choose" to "Сначала выберите клетку",
            "check" to "ПРОВЕРИТЬ", "clear" to "ОЧИСТИТЬ", "language" to "Выберите язык", "win" to "Поздравляем! Судоку решено!",
            "wrong" to "Неверное число. Попробуйте ещё раз.", "correct" to "Пока всё правильно!", "selectLevel" to "Выберите сложность",
            "ok" to "Понятно", "fixed" to "Эту клетку нельзя изменить"
        )
        val en = mapOf(
            "subtitle" to "CHALLENGE YOUR MIND", "new" to "NEW GAME", "easy" to "Easy", "medium" to "Medium", "hard" to "Hard",
            "level" to "LEVEL", "time" to "TIME", "mistakes" to "MISTAKES", "choose" to "Select a cell first",
            "check" to "CHECK", "clear" to "CLEAR", "language" to "Choose language", "win" to "Congratulations! Sudoku solved!",
            "wrong" to "That number is incorrect. Try again.", "correct" to "Everything is correct so far!", "selectLevel" to "Choose difficulty",
            "ok" to "OK", "fixed" to "This cell cannot be changed"
        )
        return when (language) { "ru" -> ru[key] ?: key; "en" -> en[key] ?: key; else -> uz[key] ?: key }
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(12), dp(18), dp(12)); setBackgroundColor(bg) }
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val titleBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
        titleBox.addView(label("SUDOKU MASTER 22", 22f, gold, true))
        titleBox.addView(label(t("subtitle"), 10f, muted, true))
        header.addView(titleBox)
        val langButton = Button(this).apply { text = "${language.uppercase(Locale.ROOT)} ▾"; setTextColor(gold); textSize = 12f; background = rounded(panel, 12); setOnClickListener { chooseLanguage() } }
        header.addView(langButton, LinearLayout.LayoutParams(dp(76), dp(42)))
        root.addView(header)

        val info = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; setPadding(0, dp(18), 0, dp(14)) }
        val levelBox = infoBox(t("level"), difficultyName())
        val timeBox = infoBox(t("time"), "00:00")
        timerText = timeBox.second
        val mistakesBox = infoBox(t("mistakes"), "0/3")
        statusText = mistakesBox.second
        info.addView(levelBox.first, LinearLayout.LayoutParams(0, dp(64), 1f).apply { marginEnd = dp(6) })
        info.addView(timeBox.first, LinearLayout.LayoutParams(0, dp(64), 1f).apply { marginEnd = dp(6) })
        info.addView(mistakesBox.first, LinearLayout.LayoutParams(0, dp(64), 1f))
        root.addView(info)

        grid = GridLayout(this).apply { columnCount = 9; rowCount = 9; background = rounded(gold, 5); setPadding(dp(2), dp(2), dp(2), dp(2)) }
        cells = Array(9) { r -> Array(9) { c ->
            TextView(this).apply {
                gravity = Gravity.CENTER
                textSize = 19f
                setTextColor(white)
                setTypeface(null, Typeface.BOLD)
                background = cellBackground(r, c, false)
                setOnClickListener { selectCell(r, c) }
            }
        } }
        for (r in 0..8) for (c in 0..8) {
            val lp = GridLayout.LayoutParams().apply {
                width = 0; height = dp(38); columnSpec = GridLayout.spec(c, 1f); rowSpec = GridLayout.spec(r)
                val right = if (c == 2 || c == 5) dp(3) else dp(1)
                val bottom = if (r == 2 || r == 5) dp(3) else dp(1)
                setMargins(dp(1), dp(1), right, bottom)
            }
            grid.addView(cells[r][c], lp)
        }
        root.addView(grid, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(2) })

        val numbers = GridLayout(this).apply { columnCount = 9; setPadding(0, dp(15), 0, dp(8)) }
        for (n in 1..9) {
            val b = Button(this).apply {
                text = n.toString(); textSize = 18f; setTextColor(gold); background = rounded(panel, 10); setPadding(0, 0, 0, 0)
                setOnClickListener { enterNumber(n) }
            }
            val lp = GridLayout.LayoutParams().apply { width = 0; height = dp(46); columnSpec = GridLayout.spec(n - 1, 1f); setMargins(dp(2), 0, dp(2), 0) }
            numbers.addView(b, lp)
        }
        root.addView(numbers)

        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; setPadding(0, dp(6), 0, 0) }
        val clear = actionButton(t("clear"), false) { clearCell() }
        val check = actionButton(t("check"), true) { checkBoard() }
        actions.addView(clear, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginEnd = dp(6) })
        actions.addView(check, LinearLayout.LayoutParams(0, dp(48), 1f))
        root.addView(actions)

        val newGame = Button(this).apply {
            text = "＋  ${t("new")}"; textSize = 14f; setTextColor(bg); background = rounded(gold, 14); setOnClickListener { chooseDifficulty() }
        }
        root.addView(newGame, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(10) })
        val hint = label(t("choose"), 12f, muted, false).apply { gravity = Gravity.CENTER; setPadding(0, dp(8), 0, 0) }
        root.addView(hint)
        setContentView(root)
        refreshGrid()
    }

    private fun infoBox(title: String, value: String): Pair<View, TextView> {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; background = rounded(panel, 12) }
        box.addView(label(title, 9f, muted, true))
        val v = label(value, 17f, gold, true)
        box.addView(v)
        return box to v
    }

    private fun actionButton(text: String, primary: Boolean, action: () -> Unit) = Button(this).apply {
        this.text = text; textSize = 12f; setTextColor(if (primary) bg else gold); background = rounded(if (primary) gold else panel, 12); setOnClickListener { action() }
    }

    private fun label(text: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        this.text = text; textSize = size; setTextColor(color); if (bold) setTypeface(null, Typeface.BOLD)
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable = GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }

    private fun cellBackground(r: Int, c: Int, selected: Boolean): GradientDrawable {
        val color = when {
            selected -> Color.rgb(91, 70, 34)
            (r / 3 + c / 3) % 2 == 0 -> Color.rgb(32, 33, 39)
            else -> Color.rgb(27, 28, 34)
        }
        return GradientDrawable().apply { setColor(color); cornerRadius = dp(2).toFloat() }
    }

    private fun selectCell(r: Int, c: Int) {
        selectedRow = r; selectedCol = c
        refreshGrid()
    }

    private fun refreshGrid() {
        for (r in 0..8) for (c in 0..8) {
            val v = puzzle[r][c]
            cells[r][c].text = if (v == 0) "" else v.toString()
            cells[r][c].setTextColor(if (fixed[r][c]) gold else white)
            cells[r][c].background = cellBackground(r, c, r == selectedRow && c == selectedCol)
        }
    }

    private fun enterNumber(n: Int) {
        if (finished) return
        if (selectedRow !in 0..8 || selectedCol !in 0..8) { toast(t("choose")); return }
        if (fixed[selectedRow][selectedCol]) { toast(t("fixed")); return }
        val r = selectedRow; val c = selectedCol
        if (solution[r][c] == n) {
            puzzle[r][c] = n
            refreshGrid()
            if (isSolved()) {
                finished = true; handler.removeCallbacks(ticker)
                AlertDialog.Builder(this).setMessage(t("win")).setPositiveButton(t("ok"), null).show()
            }
        } else {
            mistakes++
            statusText.text = "$mistakes/3"
            cells[r][c].setTextColor(red)
            toast(t("wrong"))
            if (mistakes >= 3) {
                finished = true; handler.removeCallbacks(ticker)
                AlertDialog.Builder(this).setMessage(t("wrong")).setPositiveButton(t("ok"), null).show()
            }
        }
    }

    private fun clearCell() {
        if (selectedRow !in 0..8 || selectedCol !in 0..8) { toast(t("choose")); return }
        if (!fixed[selectedRow][selectedCol] && !finished) { puzzle[selectedRow][selectedCol] = 0; refreshGrid() }
    }

    private fun checkBoard() {
        if (puzzle.indices.any { r -> puzzle[r].indices.any { c -> puzzle[r][c] != 0 && puzzle[r][c] != solution[r][c] } }) toast(t("wrong"))
        else toast(t("correct"))
    }

    private fun isSolved() = puzzle.indices.all { r -> puzzle[r].contentEquals(solution[r]) }

    private fun chooseDifficulty() {
        val options = arrayOf(t("easy"), t("medium"), t("hard"))
        AlertDialog.Builder(this).setTitle(t("selectLevel")).setItems(options) { _, which -> difficulty = which; newGame(); buildScreen(); handler.removeCallbacks(ticker); handler.postDelayed(ticker, 1000) }.show()
    }

    private fun chooseLanguage() {
        val options = arrayOf("O‘zbekcha", "Русский", "English")
        AlertDialog.Builder(this).setTitle(t("language")).setItems(options) { _, which -> language = arrayOf("uz", "ru", "en")[which]; buildScreen() }.show()
    }

    private fun newGame() {
        solution = Array(9) { IntArray(9) }
        fillDiagonalBoxes(solution)
        solve(solution)
        puzzle = Array(9) { r -> solution[r].clone() }
        fixed = Array(9) { BooleanArray(9) }
        val removeCount = when (difficulty) { 0 -> 34; 1 -> 44; else -> 52 }
        val positions = (0 until 81).shuffled().take(removeCount)
        for (p in positions) puzzle[p / 9][p % 9] = 0
        for (r in 0..8) for (c in 0..8) fixed[r][c] = puzzle[r][c] != 0
        selectedRow = -1; selectedCol = -1; elapsedSeconds = 0; mistakes = 0; finished = false
    }

    private fun fillDiagonalBoxes(board: Array<IntArray>) {
        for (start in 0..6 step 3) {
            val nums = (1..9).shuffled()
            var k = 0
            for (r in start until start + 3) for (c in start until start + 3) board[r][c] = nums[k++]
        }
    }

    private fun solve(board: Array<IntArray>): Boolean {
        for (r in 0..8) for (c in 0..8) if (board[r][c] == 0) {
            for (n in (1..9).shuffled()) if (isSafe(board, r, c, n)) {
                board[r][c] = n
                if (solve(board)) return true
                board[r][c] = 0
            }
            return false
        }
        return true
    }

    private fun isSafe(board: Array<IntArray>, r: Int, c: Int, n: Int): Boolean {
        for (i in 0..8) if (board[r][i] == n || board[i][c] == n) return false
        val sr = r / 3 * 3; val sc = c / 3 * 3
        for (i in sr until sr + 3) for (j in sc until sc + 3) if (board[i][j] == n) return false
        return true
    }

    private fun difficultyName() = when (difficulty) { 0 -> t("easy"); 1 -> t("medium"); else -> t("hard") }
    private fun formatTime() = String.format(Locale.US, "%02d:%02d", elapsedSeconds / 60, elapsedSeconds % 60)
    private fun toast(message: String) = android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
