package com.example.kraichgautv

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kraichgautv.data.Video
import com.example.kraichgautv.data.parse
import com.example.kraichgautv.data.toInputStream
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsChannel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FeedViewModel : ViewModel() {

    private val _videos = MutableStateFlow<List<Video>>(emptyList())
    val videos: StateFlow<List<Video>> = _videos

    private val client = HttpClient(CIO)

    fun fetchFeed(url: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val channel = client.get(url).bodyAsChannel()
                _videos.value = parse(channel.toInputStream())
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}