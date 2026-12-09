package com.sazzeb.tavelwisemobile.trips.ui

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.view.inputmethod.EditorInfo
import android.widget.ScrollView
import android.widget.FrameLayout
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.CheckedTextView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import com.sazzeb.tavelwisemobile.R
import com.sazzeb.tavelwisemobile.trips.data.CountryDestination
import com.sazzeb.tavelwisemobile.trips.data.CountryDirectory
import com.sazzeb.tavelwisemobile.ui.components.dp
import java.text.Normalizer
import java.util.Locale

/** Searchable country directory with a bounded, ordered selection. */
internal class CountrySearchView(
    context: Context,
    private val directories: Map<Int, CountryDirectory>,
    surface: Int,
    initialQuery: String,
    initialSelectedCountries: List<String>,
    searchStarted: Boolean,
    initialDirectory: Int?
) : LinearLayout(context) {
    private companion object { const val MAX_SELECTION = 6 }

    private val countries = directories.values.flatMap { it.countries }.distinctBy { it.name }
    var directory = initialDirectory?.takeIf(directories::containsKey)
        private set
    private val continentGrid = ScrollView(context)
    private lateinit var updateResults: () -> Unit

    private val selection = initialSelectedCountries.filter { name -> countries.any { it.name == name } }
        .distinct().take(MAX_SELECTION).toCollection(linkedSetOf())
    val selectedCountries get() = selection.toList()
    var showDirectory = searchStarted || initialQuery.isNotBlank() || directory != null
        private set

    private val dark = surface != Color.WHITE
    private val ink = if (dark) Color.WHITE else Color.BLACK
    private val field = EditText(context)
    val query get() = field.text.toString()
    private val accents = Regex("\\p{M}+")
    private fun searchKey(value: String) =
        accents.replace(Normalizer.normalize(value.trim(), Normalizer.Form.NFD), "").lowercase(Locale.ROOT)

    init {
        orientation = VERTICAL
        isFocusableInTouchMode = true
        val countriesByName = countries.associateBy { it.name }
        val entries = countries.map { searchKey(it.name) to it }.sortedBy { it.first }
        field.apply {
            setSingleLine()
            inputType = InputType.TYPE_CLASS_TEXT
            imeOptions = EditorInfo.IME_ACTION_DONE
            hint = context.getString(R.string.country_search_hint)
            textSize = 16f
            setTextColor(ink)
            setHintTextColor(context.getColor(if (dark) R.color.text_secondary_dark else R.color.text_secondary_light))
            setPadding(context.dp(12), 0, context.dp(12), 0)
            background = GradientDrawable().apply {
                setColor(surface)
                cornerRadius = context.dp(14).toFloat()
                setStroke(context.dp(1), if (dark) 0xff584862.toInt() else 0xffddcfea.toInt())
            }
            val icon = context.getDrawable(R.drawable.ic_tab_search)?.mutate()
            icon?.setTint(context.getColor(if (dark) R.color.text_link_dark else R.color.text_link_light))
            setCompoundDrawablesRelativeWithIntrinsicBounds(icon, null, null, null)
            compoundDrawablePadding = context.dp(10)
        }
        val chips = LinearLayout(context)
        val chipStrip = HorizontalScrollView(context).apply {
            addView(chips)
            isHorizontalScrollBarEnabled = true
        }
        addView(chipStrip, LayoutParams(-1, -2).apply { bottomMargin = context.dp(8) })
        addView(field, LayoutParams(-1, context.dp(52)))
        val backToDestinations = destinationBackButton()
        addView(backToDestinations, LayoutParams(-2, context.dp(48)).apply {
            gravity = Gravity.START
            topMargin = context.dp(8)
            bottomMargin = context.dp(4)
        })
        addView(continentGrid, LayoutParams(-1, 0, 1f))
        val results = ListView(context).apply { setBackgroundColor(surface) }
        val empty = TextView(context).apply {
            setText(R.string.country_search_empty)
            setTextColor(ink)
            gravity = Gravity.CENTER
            setBackgroundColor(surface)
        }
        lateinit var toggleCountry: (String) -> Unit
        val adapter = object : ArrayAdapter<String>(context, android.R.layout.simple_list_item_multiple_choice) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View =
                (super.getView(position, convertView, parent) as CheckedTextView).apply {
                    setTextColor(ink)
                    val name = getItem(position).orEmpty()
                    val flag = BitmapDrawable(resources, countriesByName.getValue(name).flag).apply {
                        setBounds(0, 0, context.dp(28), context.dp(21))
                    }
                    setCompoundDrawablesRelative(flag, null, null, null)
                    compoundDrawablePadding = context.dp(12)
                    isChecked = name in selection
                    setOnClickListener { toggleCountry(name) }
                }
        }
        results.adapter = adapter
        addView(results, LayoutParams(-1, 0, 1f))
        addView(empty, LayoutParams(-1, context.dp(54)))
        var matches = emptyList<CountryDestination>()
        fun filter(value: String) {
            val prefix = searchKey(value)
            val region = directories[directory]
            matches = when {
                !showDirectory -> emptyList()
                region != null -> region.countries
                else -> entries.filter { it.first.startsWith(prefix) }.map { it.second }
            }
            backToDestinations.visibility = if (showDirectory) VISIBLE else GONE
            continentGrid.visibility = if (showDirectory) GONE else VISIBLE
            adapter.setNotifyOnChange(false)
            adapter.clear()
            adapter.addAll(matches.map { it.name })
            adapter.notifyDataSetChanged()
            results.setSelection(0)
            results.visibility = if (showDirectory && matches.isNotEmpty()) VISIBLE else GONE
            empty.visibility = if (prefix.isNotEmpty() && matches.isEmpty()) VISIBLE else GONE

        }
        updateResults = { filter(query) }
        fun refreshSelection() {
            chips.removeAllViews()
            selection.forEach { name ->
                val chip = TextView(context).apply {
                    text = context.getString(R.string.country_chip, name)
                    contentDescription = context.getString(R.string.remove_country, name)
                    gravity = Gravity.CENTER
                    setTextColor(ink)
                    setPadding(context.dp(12), 0, context.dp(12), 0)
                    background = GradientDrawable().apply {
                        setColor(if (dark) 0xff43304e.toInt() else 0xfff4ebff.toInt())
                        cornerRadius = context.dp(16).toFloat()
                    }
                    setOnClickListener {
                        selection.remove(name)
                        field.error = null
                        refreshSelection()
                    }
                }
                chips.addView(chip, LayoutParams(-2, context.dp(44)).apply { marginEnd = context.dp(4) })
            }
            chipStrip.visibility = if (selection.isEmpty()) GONE else VISIBLE
            filter(query)
        }
        toggleCountry = { name ->
            if (name !in selection && selection.size >= MAX_SELECTION) {
                field.error = context.getString(R.string.country_selection_limit, MAX_SELECTION)
            } else {
                if (!selection.remove(name)) selection.add(name)
                field.error = null
                refreshSelection()
                chipStrip.post { chipStrip.fullScroll(View.FOCUS_RIGHT) }
            }
        }
        field.setText(initialQuery)
        field.setSelection(initialQuery.length)
        refreshSelection()
        field.doAfterTextChanged { text ->
            if (!text.isNullOrBlank()) {
                directory = null
                showDirectory = true
            }
            filter(text.toString())
        }
    }

    private fun destinationBackButton() = Button(context).apply {
        val accent = context.getColor(if (dark) R.color.text_link_dark else R.color.text_link_light)
        setText(R.string.back_to_destinations)
        setTextColor(accent)
        textSize = 14f
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        isAllCaps = false
        letterSpacing = 0f
        gravity = Gravity.CENTER
        stateListAnimator = null
        backgroundTintList = null
        val shape = GradientDrawable().apply {
            setColor(if (dark) 0xff33273d.toInt() else 0xfff7f2fc.toInt())
            cornerRadius = context.dp(14).toFloat()
        }
        background = RippleDrawable(ColorStateList.valueOf((accent and 0x00ffffff) or 0x24000000), shape, null)
        setPaddingRelative(context.dp(12), 0, context.dp(16), 0)
        val arrow = context.getDrawable(R.drawable.ic_back_destination)?.mutate()
        arrow?.setTint(accent)
        setCompoundDrawablesRelativeWithIntrinsicBounds(arrow, null, null, null)
        compoundDrawablePadding = context.dp(8)
        setOnClickListener { showContinents() }
    }

    fun setContinentGrid(grid: FrameLayout) {
        continentGrid.removeAllViews()
        continentGrid.addView(grid)
    }

    fun openDirectory(id: Int) {
        directory = id
        showDirectory = true
        field.text.clear()
        updateResults()
    }

    fun showContinents(): Boolean {
        if (!showDirectory) return false
        context.getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(field.windowToken, 0)
        requestFocus()
        field.error = null
        directory = null
        showDirectory = false
        field.text.clear()
        updateResults()
        return true
    }

    fun setFieldHeight(height: Int) {
        if (field.layoutParams.height != height) field.layoutParams = LayoutParams(-1, height)
    }
}
