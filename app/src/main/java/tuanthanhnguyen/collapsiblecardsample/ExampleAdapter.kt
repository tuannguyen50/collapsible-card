package tuanthanhnguyen.collapsiblecardsample

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatTextView
import androidx.recyclerview.widget.RecyclerView

class ExampleAdapter: RecyclerView.Adapter<ExampleAdapter.ViewHolder>() {

    private val data = ArrayList<String>()

    fun setData(items: List<String>) {
        data.clear()
        data.addAll(items)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, type: Int): ViewHolder {
        return ViewHolder(
            LayoutInflater.from(parent.context).inflate(
                R.layout.item,
                parent,
                false
            )
        )
    }

    override fun getItemCount() = data.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bindData(data[position])
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val appCompatTextViewValue = view.findViewById<AppCompatTextView>(R.id.text)

        fun bindData(value: String) {
            appCompatTextViewValue.text = value
        }
    }
}