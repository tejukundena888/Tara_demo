package com.example.tara

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.tara.R

/**
 * SliderAdapter
 * -------------
 * RecyclerView Adapter to display a horizontal or vertical list of images in a slider format.
 * Commonly used for onboarding screens, image galleries, or promotional banners.
 *
 * @param images A list of drawable resource IDs representing the images to display.
 */
class SliderAdapter(private val images: List<Int>) : RecyclerView.Adapter<SliderAdapter.ImageViewHolder>() {

    /**
     * ViewHolder class to hold the reference to the image view for each slider item.
     *
     * @param view The layout view for a single item in the slider.
     */
    inner class ImageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        // The ImageView inside the slider item layout where the image will be displayed.
        val imageView: ImageView = view.findViewById(R.id.sliderImage)
    }

    /**
     * Called when RecyclerView needs a new ViewHolder of the given type.
     * This inflates the XML layout for each slider item.
     *
     * @param parent The ViewGroup (usually RecyclerView) into which the new View will be added.
     * @param viewType View type (not used here since all items are the same type).
     * @return A new ImageViewHolder instance with the inflated layout.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_slider_image, parent, false)
        return ImageViewHolder(view)
    }

    /**
     * Called by RecyclerView to display data at the specified position.
     * Sets the appropriate image in the ImageView for the current slider position.
     *
     * @param holder The ImageViewHolder that should be updated.
     * @param position The position of the item within the data list.
     */
    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        holder.imageView.setImageResource(images[position])
    }

    /**
     * Returns the total number of items in the data list.
     */
    override fun getItemCount() = images.size
}
