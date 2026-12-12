package com.sazzeb.tavelwisemobile.trips.ui

import android.content.Context
import android.content.res.ColorStateList
import android.util.TypedValue
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.*
import com.sazzeb.tavelwisemobile.R
import com.sazzeb.tavelwisemobile.trips.data.*
import com.sazzeb.tavelwisemobile.ui.components.actionButton
import com.sazzeb.tavelwisemobile.ui.components.dp
import com.sazzeb.tavelwisemobile.ui.motion.motionEnabled
import kotlin.math.roundToInt

/** Fits the exported phone frame between Android system bars and the native trip tabs. */
internal class TripViewport(
    context: Context,
    private val screen: TripDesign,
    private val isSearchLanding: Boolean,
    initialScroll: Map<String, Int>,
    initialCountryQuery: String,
    initialSelectedCountries: List<String>,
    initialSearchStarted: Boolean,
    initialDirectory: Int?,
    private val searchEditor: View?,
    private val addedFunds: java.math.BigDecimal,
    onSearchInterest: () -> Unit,
    private val act: (TripAction) -> Unit
) : FrameLayout(context) {
    private val countrySearch = if (screen.countryDirectories.isEmpty()) null else CountrySearchView(
        context, screen.countryDirectories, screen.background, initialCountryQuery, initialSelectedCountries, initialSearchStarted,
        initialDirectory
    )
    private val interestButton = countrySearch?.let {
        context.actionButton(context.getString(R.string.search_your_interest), R.color.accent, android.R.color.white) {
            context.getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(windowToken, 0)
            onSearchInterest()
        }
    }
    val countrySearchStarted get() = countrySearch?.showDirectory == true
    val countryDirectory get() = countrySearch?.directory
    fun showContinentGrid() = countrySearch?.showContinents() == true
    val countryQuery: String get() = countrySearch?.query.orEmpty()

    val selectedCountries get() = countrySearch?.selectedCountries.orEmpty()

    private val scrollers = mutableMapOf<String, ScrollView>()
    private val anchors = mutableMapOf<String, View>()
    private var positions = initialScroll
    private var scale = 1f
    private var lastWidth = -1
    private var lastHeight = -1
    private val hasSourceTabs = screen.layers.any { it.label == "Plans tab" || it.label == "Wallet tab" }
    private val footerTop = screen.height - if (hasSourceTabs) 108f else 24f

    private val shadowHeight = context.dp(6)
    private val shadowColors = if (screen.background == Color.WHITE) {
        intArrayOf(0x36000000, 0x12000000, Color.TRANSPARENT)
    } else {
        intArrayOf(0xc0000000.toInt(), 0x55000000, Color.TRANSPARENT)
    }
    private val toolbarShadow = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, shadowColors)
    private val tabShadow = GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, shadowColors)
    private var toolbarEdge = 0

    init { setBackgroundColor(screen.background) }

    override fun dispatchDraw(canvas: Canvas) {
        super.dispatchDraw(canvas)
        toolbarShadow.setBounds(0, toolbarEdge, width, toolbarEdge + shadowHeight)
        toolbarShadow.draw(canvas)
        tabShadow.setBounds(0, height - shadowHeight, width, height)
        tabShadow.draw(canvas)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val height = MeasureSpec.getSize(heightMeasureSpec)
        if (width > 0 && height > 0 && (lastWidth != width || lastHeight != height)) {
            if (scrollers.isNotEmpty()) positions = scrollPositions()
            lastWidth = width
            lastHeight = height
            rebuild(width, height)
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }

    private fun rebuild(width: Int, height: Int) {
        // Keep the editable overlay attached when the keyboard resizes the viewport.
        if (childCount > 0) removeViewAt(0)
        scrollers.clear()
        anchors.clear()
        // The first 36 source units contain the exported iOS status bar.
        val topInset = 36f
        val usableHeight = footerTop - topInset
        val contentHeight = if (interestButton == null) height else (height - context.dp(64)).coerceAtLeast(1)
        scale = minOf(width / screen.width, contentHeight / usableHeight)
        val phoneTop = (contentHeight - px(usableHeight)) / 2
        val phone = FrameLayout(context)
        addView(phone, 0, LayoutParams(px(screen.width), px(usableHeight), Gravity.TOP or Gravity.CENTER_HORIZONTAL).apply { topMargin = phoneTop })
        // In the catalog the toolbar occupies y=44..88. Keep its original actions
        // beside the shared search shortcut, including Save trip and the theme switch.
        val toolbarBottom = 88f
        toolbarEdge = phoneTop + px(toolbarBottom - topInset + 2f)
        val layers = screen.layers.filter { it.bounds.y < footerTop }
        val toolbar = layers.filter { it.bounds.y < toolbarBottom }
        val searchSlot = 52f
        if (!isSearchLanding) {
            val positioned = toolbar.map { layer ->
                if (layer.bounds.x < screen.width / 2) layer
                else layer.copy(bounds = layer.bounds.copy(x = layer.bounds.x - searchSlot))
            }
            addLayers(phone, positioned, -topInset)
        }
        val body = layers.filter { it.bounds.y >= toolbarBottom }
        if (searchEditor != null) {
            val layout = LayoutParams(-1, (height - toolbarEdge).coerceAtLeast(1), Gravity.TOP)
            layout.topMargin = toolbarEdge
            if (searchEditor.parent == null) addView(searchEditor, layout) else searchEditor.layoutParams = layout
        } else if (countrySearch == null) {
            addLayers(phone, body, -topInset)
        } else {
            // The picker export places its field at y=246 and the continent grid at y=307.
            addLayers(phone, body.filter { it.bounds.y < 246f }, -topInset)
            val tiles = FrameLayout(context)
            val cards = body.filter { it.bounds.y >= 307f }
            // Make each entire tile tappable, including the space around its labels.
            for (background in cards.filter { it.content is LayerContent.Group && it.bounds.height == 99f }) {
                val bounds = background.bounds
                val tile = cards.filter { it.bounds.x >= bounds.x && it.bounds.x < bounds.x + bounds.width &&
                    it.bounds.y >= bounds.y && it.bounds.y < bounds.y + bounds.height }
                val target = tile.mapNotNull { it.action as? TripAction.Open }.firstOrNull() ?: continue
                val positioned = tile.map { it.copy(bounds = it.bounds.copy(x = it.bounds.x - 24f)) }
                addLayers(tiles, positioned, -298f) { countrySearch.openDirectory(target.screen) }
                val base = tiles.getChildAt(tiles.childCount - tile.size)
                base.contentDescription = screen.countryDirectories[target.screen]?.name
                base.importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
                base.setOnClickListener { countrySearch.openDirectory(target.screen) }
            }
            countrySearch.setContinentGrid(tiles)
            val fieldTop = phoneTop + px(246f - topInset)
            val layout = LayoutParams(px(354f), contentHeight - fieldTop, Gravity.TOP or Gravity.CENTER_HORIZONTAL)
            layout.topMargin = fieldTop
            interestButton?.let { button ->
                val footer = LayoutParams(px(354f), context.dp(48), Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL)
                footer.bottomMargin = context.dp(8)
                if (button.parent == null) addView(button, footer) else button.layoutParams = footer
            }
            countrySearch.setFieldHeight(maxOf(context.dp(44), px(52f)))
            if (countrySearch.parent == null) addView(countrySearch, layout) else countrySearch.layoutParams = layout
        }
        if (hasSourceTabs) {
            val firstActionX = toolbar.filter { it.bounds.x >= screen.width / 2 }
                .minOfOrNull { it.bounds.x } ?: screen.width - 24f
            addOverflowMenu(phone, screen.width - firstActionX + searchSlot + 4f)
        }
        addSearchButton(phone)
    }

    private fun addSearchButton(parent: FrameLayout) {
        val button = ImageButton(context).apply {
            setImageResource(R.drawable.ic_tab_search)
            imageTintList = ColorStateList.valueOf(context.getColor(
                if (screen.background == Color.WHITE) R.color.text_link_light else R.color.text_link_dark
            ))
            val ripple = TypedValue()
            context.theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, ripple, true)
            setBackgroundResource(ripple.resourceId)
            setPadding(px(12f), px(12f), px(12f), px(12f))
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = context.getString(R.string.trip_search_action)
            setOnClickListener { act(TripAction.Open(SEARCH_SUGGESTIONS_SCREEN, null)) }
        }
        parent.addView(button, LayoutParams(px(48f), px(48f), Gravity.TOP or Gravity.RIGHT).apply {
            rightMargin = px(20f)
            topMargin = px(5f)
        })
    }

    private companion object {
        const val SEARCH_SUGGESTIONS_SCREEN = 2
    }

    private fun px(units: Float) = (units * scale).roundToInt()

    private fun addLayers(parent: FrameLayout, layers: List<DesignLayer>, offset: Float = 0f, onAction: (TripAction) -> Unit = act) {
        for (layer in layers) {
            val view = createLayer(layer)
            val bounds = layer.bounds
            // Source coordinates are absolute, including on devices with RTL layout direction.
            val layout = LayoutParams(maxOf(1, px(bounds.width)), maxOf(1, px(bounds.height)), Gravity.TOP or Gravity.LEFT)
            layout.leftMargin = px(bounds.x)
            layout.topMargin = px(bounds.y + offset)
            parent.addView(view, layout)
            layer.anchor?.let { anchors[it] = view }
            if (layer.action != null) {
                view.isFocusable = true
                if (layer.content !is LayerContent.Text) view.contentDescription = layer.label
                view.setOnClickListener { onAction(layer.action) }
            } else if (layer.content !is LayerContent.Text && layer.content !is LayerContent.Group) {
                view.importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
            }
        }
    }

    private fun createLayer(layer: DesignLayer): View {
        val view = when (val content = layer.content) {
            is LayerContent.Text -> if (layer.anchor == "wallet_balance" && addedFunds.signum() > 0) {
                return TextView(context).apply {
                    val balance = content.value.removePrefix("$").toBigDecimal() + addedFunds
                    text = "$" + balance.toPlainString()
                    setTextColor(layer.style.fill)
                    setTextSize(TypedValue.COMPLEX_UNIT_PX, content.fontSize * scale)
                    includeFontPadding = false
                    setSingleLine()
                    androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                        this, 1, (content.fontSize * scale).toInt().coerceAtLeast(2), 1, TypedValue.COMPLEX_UNIT_PX)
                }
            } else return DesignLabel(context, content, layer.style.fill, scale)
            is LayerContent.Image -> ImageView(context).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                setImageBitmap(content.bitmap)
                clipToOutline = layer.style.radius > 0f
            }
            is LayerContent.Group -> {
                val group = FrameLayout(context)
                addLayers(group, content.children)
                if (content.scrollable) scrollContainer(group) else group
            }
            LayerContent.Shape -> View(context)
        }
        view.background = GradientDrawable().apply {
            setColor(layer.style.fill)
            cornerRadius = px(layer.style.radius).toFloat()
            if (layer.style.oval) shape = GradientDrawable.OVAL
            layer.style.stroke?.let { setStroke(maxOf(1, px(it.width)), it.color) }
        }
        return view
    }

    private fun scrollContainer(group: FrameLayout) = ScrollView(context).apply {
        isVerticalScrollBarEnabled = false
        addView(group)
        val key = scrollers.size.toString()
        scrollers[key] = this
        positions[key]?.let { y -> if (y > 0) post { scrollTo(0, px(y.toFloat())) } }
    }

    fun scrollPositions() = scrollers.mapValues { (_, scroller) -> (scroller.scrollY / scale).roundToInt() }

    fun scrollToAnchor(id: String) {
        var child = anchors[id] ?: return
        var top = 0
        while (child.parent is View) {
            top += child.top
            val parent = child.parent as View
            if (parent is ScrollView) {
                if (context.motionEnabled()) parent.smoothScrollTo(0, top) else parent.scrollTo(0, top)
                return
            }
            child = parent
        }
    }

    private fun addOverflowMenu(parent: FrameLayout, endInset: Float) {
        val more = TextView(context).apply {
            text = "⋮"
            textSize = 22f
            setTextColor(if (screen.background == Color.WHITE) Color.BLACK else Color.WHITE)
            gravity = Gravity.CENTER
            contentDescription = context.getString(R.string.more_trip_links)
            isFocusable = true
        }
        val menu = PopupMenu(context, more)
        for (layer in screen.layers) {
            if (layer.bounds.y < footerTop || layer.action == null) continue
            val title = (layer.content as? LayerContent.Text)?.value ?: continue
            if (title.isEmpty() || title == "Wallet" || title == "Profile") continue
            menu.menu.add(title).setOnMenuItemClickListener {
                act(layer.action)
                true
            }
        }
        more.setOnClickListener { menu.show() }
        parent.addView(more, LayoutParams(px(48f), px(48f), Gravity.TOP or Gravity.RIGHT).apply {
            rightMargin = px(endInset)
            topMargin = px(5f)
        })
    }
}
