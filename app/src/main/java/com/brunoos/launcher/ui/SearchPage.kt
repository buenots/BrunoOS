package com.brunoos.launcher.ui

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.TypedValue
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import com.brunoos.launcher.applications.AppInfo
import com.brunoos.launcher.theme.Palette
import com.brunoos.launcher.utils.Ui
import java.text.Normalizer

private val MARKS = Regex("\\p{M}+")

private fun norm(s: String): String =
    Normalizer.normalize(s, Normalizer.Form.NFD).replace(MARKS, "").lowercase()

/** Busca local entre os apps instalados (sem rede). */
class SearchPage(ctx: Context) : LinearLayout(ctx) {
    val field = EditText(ctx)
    val grid = AppGrid(ctx, 5, Ui.px(232f), Ui.px(150f), Ui.px(22f), true)
    private val empty = Ui.text(ctx, 28f, Palette.TEXT_DIM, false)
    private var source: List<AppInfo> = emptyList()

    init {
        id = View.generateViewId()
        orientation = LinearLayout.VERTICAL
        clipChildren = false
        clipToPadding = false

        field.id = View.generateViewId()
        field.hint = "Buscar aplicativos"
        field.setHintTextColor(0xFF7C847C.toInt())
        field.setTextColor(Palette.TEXT)
        field.setTextSize(TypedValue.COMPLEX_UNIT_PX, Ui.f(30f))
        field.setSingleLine(true)
        field.inputType = InputType.TYPE_CLASS_TEXT
        field.imeOptions = EditorInfo.IME_ACTION_SEARCH or EditorInfo.IME_FLAG_NO_EXTRACT_UI
        field.setPadding(Ui.px(26f), Ui.px(14f), Ui.px(26f), Ui.px(14f))
        field.background = fieldBackground()
        field.nextFocusDownId = grid.id
        field.setOnEditorActionListener { v, _, _ ->
            (context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                .hideSoftInputFromWindow(v.windowToken, 0)
            grid.requestFocus()
            true
        }
        field.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) = filter()
        })
        addView(field, LinearLayout.LayoutParams(Ui.px(5 * 232f + 4 * 22f), Ui.WRAP).apply {
            leftMargin = Ui.px(14f)
            topMargin = Ui.px(14f)
        })

        empty.text = "Nenhum aplicativo encontrado"
        empty.visibility = View.GONE
        addView(empty, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP).apply {
            leftMargin = Ui.px(28f)
            topMargin = Ui.px(24f)
        })

        addView(grid, LinearLayout.LayoutParams(Ui.px(5 * 232f + 4 * 22f + 28f), 0, 1f))
    }

    private fun fieldBackground(): StateListDrawable {
        fun shape(fill: Int, stroke: Int) = GradientDrawable().apply {
            cornerRadius = Ui.f(18f)
            setColor(fill)
            setStroke(Ui.px(3f), stroke)
        }
        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_focused), shape(0x26FFFFFF, Palette.accent))
            addState(intArrayOf(), shape(0x1AFFFFFF, 0x2EFFFFFF))
        }
    }

    fun setSource(list: List<AppInfo>) {
        source = list
        filter()
    }

    private fun filter() {
        val q = norm(field.text.toString().trim())
        grid.items = if (q.isEmpty()) source else source.filter { norm(it.label).contains(q) }
        empty.visibility = if (grid.items.isEmpty() && source.isNotEmpty()) View.VISIBLE else View.GONE
    }
}
