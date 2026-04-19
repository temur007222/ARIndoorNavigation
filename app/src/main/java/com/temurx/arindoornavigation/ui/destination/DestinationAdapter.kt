package com.temurx.arindoornavigation.ui.destination

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.temurx.arindoornavigation.data.models.BuildingNode
import com.temurx.arindoornavigation.databinding.ItemDestinationBinding

class DestinationAdapter(
    private val onDestinationClick: (BuildingNode) -> Unit
) : ListAdapter<BuildingNode, DestinationAdapter.DestinationViewHolder>(DestinationDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DestinationViewHolder {
        val binding = ItemDestinationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return DestinationViewHolder(binding, onDestinationClick)
    }

    override fun onBindViewHolder(holder: DestinationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DestinationViewHolder(
        private val binding: ItemDestinationBinding,
        private val onDestinationClick: (BuildingNode) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(destination: BuildingNode) {
            binding.tvRoomName.text = destination.name
            binding.tvRoomType.text = getNodeTypeDisplayName(destination.type)
            binding.tvFloor.text = "F${destination.floor}"
            binding.tvIcon.text = getNodeTypeIcon(destination.type)

            binding.root.setOnClickListener {
                onDestinationClick(destination)
            }
        }

        private fun getNodeTypeIcon(type: BuildingNode.NodeType): String {
            return when (type) {
                BuildingNode.NodeType.ROOM -> "🚪"
                BuildingNode.NodeType.FACILITY -> "🏢"
                BuildingNode.NodeType.RESTROOM -> "🚻"
                BuildingNode.NodeType.ENTRANCE -> "🚪"
                BuildingNode.NodeType.HALLWAY -> "🚶"
                BuildingNode.NodeType.STAIRS -> "🪜"
                BuildingNode.NodeType.ELEVATOR -> "🛗"
            }
        }

        private fun getNodeTypeDisplayName(type: BuildingNode.NodeType): String {
            return when (type) {
                BuildingNode.NodeType.ROOM -> "Room"
                BuildingNode.NodeType.FACILITY -> "Facility"
                BuildingNode.NodeType.RESTROOM -> "Restroom"
                BuildingNode.NodeType.ENTRANCE -> "Entrance"
                BuildingNode.NodeType.HALLWAY -> "Hallway"
                BuildingNode.NodeType.STAIRS -> "Stairs"
                BuildingNode.NodeType.ELEVATOR -> "Elevator"
            }
        }
    }

    class DestinationDiffCallback : DiffUtil.ItemCallback<BuildingNode>() {
        override fun areItemsTheSame(oldItem: BuildingNode, newItem: BuildingNode): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: BuildingNode, newItem: BuildingNode): Boolean {
            return oldItem == newItem
        }
    }
}