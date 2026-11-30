package com.brunoos.launcher.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.AdapterView
import android.widget.BaseAdapter
import android.widget.GridView
import com.brunoos.launcher.applications.AppInfo
import com.brunoos.launcher.applications.AppLauncher
import com.brunoos.launcher.components.AppCard
import com.brunoos.launcher.utils.norm

/** Grade de apps baseada em GridView (recicla views; D-pad nativo). Lembra o último item focado. */
class AppGrid(
    ctx: Context, cols: Int,
    private val cardW: Int, private val cardH: Int,
    gap: Int, private val compact: Boolean
) : GridView(ctx) {

    private val cards = CardAdapter()
    private var lastPos = 0

    var onLongPress: ((AppInfo) -> Unit)? = null

    var items: List<AppInfo> = emptyList()
        set(v) {
            field = v
            cards.notifyDataSetChanged()
            isFocusable = v.isNotEmpty()
        }

    init {
        id = View.generateViewId()
        setNumColumns(cols)
        setColumnWidth(cardW)
        setHorizontalSpacing(gap)
        setVerticalSpacing(gap)
        setStretchMode(GridView.NO_STRETCH)
        setSelector(ColorDrawable(Color.TRANSPARENT))
        setCacheColorHint(0)
        val pad = (cardW * 0.05f).toInt()
        setPadding(pad, pad, pad, pad)
        clipToPadding = false
        clipChildren = false
        overScrollMode = View.OVER_SCROLL_NEVER
        isVerticalScrollBarEnabled = false
        isFocusable = false
        setAdapter(cards)
        setOnItemClickListener { _, _, pos, _ ->
            items.getOrNull(pos)?.let { AppLauncher.launch(context, it) }
        }
        // OK longo (DPAD_CENTER segurado) ou toque longo
        setOnItemLongClickListener { _, _, pos, _ ->
            items.getOrNull(pos)?.let { onLongPress?.invoke(it) }
            true
        }
        setOnItemSelectedListener(object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                lastPos = pos
            }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        })
    }

    override fun onFocusChanged(gainFocus: Boolean, direction: Int, previouslyFocusedRect: Rect?) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect)
        if (!gainFocus) {
            for (i in 0 until childCount) getChildAt(i).isSelected = false
        } else if (items.isNotEmpty()) {
            setSelection(lastPos.coerceIn(0, items.size - 1))
        }
    }

    /** Em listas longas: digitar uma letra pula para o primeiro app com essa inicial. */
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (compact && keyCode >= KeyEvent.KEYCODE_A && keyCode <= KeyEvent.KEYCODE_Z) {
            val ch = 'a' + (keyCode - KeyEvent.KEYCODE_A)
            val idx = items.indexOfFirst { norm(it.label).startsWith(ch) }
            if (idx >= 0) {
                setSelection(idx)
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    private inner class CardAdapter : BaseAdapter() {
        override fun getCount() = items.size
        override fun getItem(position: Int): Any = items[position]
        override fun getItemId(position: Int) = position.toLong()
        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val card = (convertView as? AppCard) ?: AppCard(context, compact, cardW, cardH).also {
                it.layoutParams = AbsListView.LayoutParams(cardW, cardH)
            }
            card.bind(items[position])
            return card
        }
    }
}
