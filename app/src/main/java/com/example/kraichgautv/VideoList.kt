package com.example.kraichgautv

import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.kraichgautv.data.Video

@Composable
fun VideoList(videos: List<Video>) {
    LazyVerticalGrid(columns = GridCells.Adaptive(minSize = 200.dp)) {
        items(videos) { video ->
            VideoItem(video = video)
        }
    }
}