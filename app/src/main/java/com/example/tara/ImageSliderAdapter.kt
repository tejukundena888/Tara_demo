package com.example.tara.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.tara.R

/**
 * ImageSliderAdapter
 * ------------------
 * A RecyclerView adapter for displaying a set of images inside a ViewPager2
 * or horizontal RecyclerView, creating an image slider effect.
 *
 * @param imageList A list of drawable resource IDs to display.
 */
class ImageSliderAdapter(private val imageList: List<Int>) :
    RecyclerView.Adapter<ImageSliderAdapter.ImageViewHolder>() {

    /**
     * ViewHolder class that holds the ImageView reference for each slider item.
     * This improves performance by avoiding repeated calls to findViewById.
     */
    class ImageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        // ImageView that will display the slide image
        val image: ImageView = view.findViewById(R.id.sliderImage)
    }

    /**
     * Called when RecyclerView needs a new ViewHolder for an item.
     * This inflates the layout for a single slider image.
     *
     * @param parent The parent ViewGroup.
     * @param viewType The type of the view (only one type here).
     * @return An ImageViewHolder containing the inflated view.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        // Inflate the slider item layout from XML
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_slider_image, parent, false)
        return ImageViewHolder(view)
    }

    /**
     * Called to bind data to a ViewHolder at a given position.
     * Sets the image resource for the ImageView.
     *
     * @param holder The ImageViewHolder to bind data to.
     * @param position The position of the item in the list.
     */
    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        // Set the image resource based on the drawable ID from imageList
        holder.image.setImageResource(imageList[position])
    }

    /**
     * Returns the total number of items (images) in the slider.
     */
    override fun getItemCount(): Int = imageList.size
}
