package tuanthanhnguyen.collapsiblecardsample

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import tuanthanhnguyen.collapsiblecard.CollapsibleCard

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val collapsibleCard = findViewById<CollapsibleCard>(R.id.collapsible_card)
        val recyclerView = findViewById<RecyclerView>(R.id.recycle_view)
        recyclerView.layoutManager = LinearLayoutManager(
            this,
            LinearLayoutManager.VERTICAL,
            false
        )
        val exampleAdapter = ExampleAdapter()
        recyclerView.adapter = exampleAdapter

        val items = ArrayList<String>()
        for (i in 0..99) {
            items.add("Value " + (i + 1))
        }
        exampleAdapter.setData(items)

        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy > 0) {
                    collapsibleCard.collapse()
                } else {
                    collapsibleCard.expand()
                }
            }
        })
        collapsibleCard.setOnClickListener {
            val status = if (collapsibleCard.isExpanded()) "expanded" else "collapsed"
            Toast.makeText(
                this,
                "Start Chat Collapsible Card clicked ($status)",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}