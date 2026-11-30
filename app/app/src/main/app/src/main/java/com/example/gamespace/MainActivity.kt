package com.example.gamespace

import android.app.Activity
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    data class Item(val label: String, val pkg: String, val icon: Drawable)

    private var showAll = false
    private lateinit var grid: GridView
    private lateinit var toggle: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F1115"))
            setPadding(24, 90, 24, 24)
        }
        val title = TextView(this).apply {
            text = "Game Space"
            textSize = 26f
            setTextColor(Color.WHITE)
        }
        toggle = Button(this).apply {
            text = "Show all apps"
            setOnClickListener {
                showAll = !showAll
                text = if (showAll) "Show games only" else "Show all apps"
                load()
            }
        }
        grid = GridView(this).apply {
            numColumns = 4
            verticalSpacing = 32
        }

        root.addView(title)
        root.addView(toggle)
        root.addView(grid, LinearLayout.LayoutParams(-1, -1))
        setContentView(root)
        load()
    }

    private fun load() {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        val items = pm.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .filter {
                showAll || it.activityInfo.applicationInfo.category == ApplicationInfo.CATEGORY_GAME
            }
            .map { Item(it.loadLabel(pm).toString(), it.activityInfo.packageName, it.loadIcon(pm)) }
            .sortedBy { it.label.lowercase() }

        grid.adapter = object : BaseAdapter() {
            override fun getCount() = items.size
            override fun getItem(position: Int) = items[position]
            override fun getItemId(position: Int) = position.toLong()
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val item = items[position]
                val col = LinearLayout(this@MainActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                }
                val img = ImageView(this@MainActivity).apply {
                    setImageDrawable(item.icon)
                    layoutParams = LinearLayout.LayoutParams(140, 140)
                }
                val tv = TextView(this@MainActivity).apply {
                    text = item.label
                    textSize = 12f
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                    gravity = Gravity.CENTER
                    setTextColor(Color.WHITE)
                }
                col.addView(img)
                col.addView(tv)
                return col
            }
        }

        grid.setOnItemClickListener { _, _, pos, _ ->
            packageManager.getLaunchIntentForPackage(items[pos].pkg)?.let { startActivity(it) }
        }
    }
}
