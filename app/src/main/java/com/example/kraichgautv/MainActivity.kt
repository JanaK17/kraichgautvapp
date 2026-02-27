package com.example.kraichgautv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kraichgautv.ui.theme.KraichgauTVTheme

class MainActivity : ComponentActivity() {

    private val viewModel: FeedViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.fetchFeed("https://vimeo.com/showcase/11782916/feed/amazon.xml/55d91765bc")

        setContent {
            KraichgauTVTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val videos by viewModel.videos.collectAsState()
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "KraichgauTV",
                            style = MaterialTheme.typography.headlineLarge
                        )
                        VideoList(videos = videos)
                    }
                }
            }
        }
    }
}