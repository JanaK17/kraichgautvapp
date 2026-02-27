package com.example.kraichgautv.data

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URL

/**
 * Integration tests for MrssParser that fetch real data from the Vimeo feed.
 *
 * Note: These tests require network access and will fail if:
 * - The network is unavailable
 * - The Vimeo feed URL changes or becomes unavailable
 * - The feed structure changes
 *
 * Run these tests separately from unit tests if needed.
 */
class MrssParserIntegrationTest {
    companion object {
        private const val VIMEO_FEED_URL = "https://vimeo.com/showcase/11782916/feed/amazon.xml/55d91765bc"
    }

    @Test
    fun `parse real Vimeo feed returns videos`() =
        runTest {
            // Given: The real Vimeo feed URL
            val url = URL(VIMEO_FEED_URL)

            // When: Fetching and parsing the feed
            val inputStream = url.openStream()
            val videos = parse(inputStream)

            // Then: We should get a list of videos
            assertNotNull("Videos list should not be null", videos)
            assertTrue("Should have at least one video", videos.isNotEmpty())

            println("Parsed ${videos.size} videos from Vimeo feed")
        }

    @Test
    fun `parse real Vimeo feed has valid video data`() =
        runTest {
            // Given: The real Vimeo feed URL
            val url = URL(VIMEO_FEED_URL)

            // When: Fetching and parsing the feed
            val inputStream = url.openStream()
            val videos = parse(inputStream)

            // Then: Each video should have valid data
            assertTrue("Should have videos to test", videos.isNotEmpty())

            videos.forEachIndexed { index, video ->
                assertFalse(
                    "Video $index should have a title",
                    video.title.isBlank(),
                )
                assertFalse(
                    "Video $index should have a description",
                    video.description.isBlank(),
                )
                assertFalse(
                    "Video $index should have a video URL",
                    video.videoUrl.isBlank(),
                )
                assertTrue(
                    "Video $index URL should start with https",
                    video.videoUrl.startsWith("https://"),
                )

                // For the KraichgauTV Vimeo feed, thumbnails are always present
                assertFalse(
                    "Video $index should have a thumbnail URL",
                    video.thumbnailUrl.isBlank(),
                )
                assertTrue(
                    "Video $index thumbnail URL should start with https",
                    video.thumbnailUrl.startsWith("https://"),
                )
                assertTrue(
                    "Video $index thumbnail should be from vimeocdn.com",
                    video.thumbnailUrl.contains("vimeocdn.com"),
                )

                println(
                    """
                    Video $index:
                      Title: ${video.title.take(50)}...
                      Description: ${video.description.take(50)}...
                      Video URL: ${video.videoUrl}
                      Thumbnail: ${video.thumbnailUrl}
                    """.trimIndent(),
                )
            }
        }

    @Test
    fun `parse real Vimeo feed first video has expected structure`() =
        runTest {
            // Given: The real Vimeo feed URL
            val url = URL(VIMEO_FEED_URL)

            // When: Fetching and parsing the feed
            val inputStream = url.openStream()
            val videos = parse(inputStream)

            // Then: The first video should have the expected data structure
            assertTrue("Should have at least one video", videos.isNotEmpty())

            val firstVideo = videos[0]

            // Verify it looks like a KraichgauTV video
            assertNotNull("Title should not be null", firstVideo.title)
            assertTrue("Title should not be empty", firstVideo.title.isNotEmpty())

            assertNotNull("Description should not be null", firstVideo.description)
            assertTrue("Description should not be empty", firstVideo.description.isNotEmpty())

            assertNotNull("Video URL should not be null", firstVideo.videoUrl)
            assertTrue(
                "Video URL should contain player.vimeo.com",
                firstVideo.videoUrl.contains("player.vimeo.com") ||
                    firstVideo.videoUrl.contains("vimeo.com"),
            )
            assertTrue("Video URL should end with .mp4", firstVideo.videoUrl.contains(".mp4"))

            assertNotNull("Thumbnail URL should not be null", firstVideo.thumbnailUrl)
            assertFalse("Thumbnail URL should not be empty", firstVideo.thumbnailUrl.isBlank())
            assertTrue(
                "Thumbnail URL should contain vimeocdn.com",
                firstVideo.thumbnailUrl.contains("vimeocdn.com"),
            )

            println(
                """
                First video from feed:
                Title: ${firstVideo.title}
                Description length: ${firstVideo.description.length} chars
                Video URL: ${firstVideo.videoUrl}
                Thumbnail URL: ${firstVideo.thumbnailUrl}
                """.trimIndent(),
            )
        }

    @Test
    fun `parse real Vimeo feed channel title is KraichgauTV`() =
        runTest {
            // Given: The real Vimeo feed URL
            val url = URL(VIMEO_FEED_URL)

            // When: Fetching the raw XML to verify it's the correct feed
            val content = url.readText()

            // Then: The feed should be for KraichgauTV
            assertTrue(
                "Feed should contain KraichgauTV title",
                content.contains("KraichgauTV"),
            )
            assertTrue(
                "Feed should be MRSS format",
                content.contains("xmlns:media=\"http://search.yahoo.com/mrss/\""),
            )
            assertTrue(
                "Feed should have channel",
                content.contains("<channel>"),
            )
            assertTrue(
                "Feed should have items",
                content.contains("<item>"),
            )
            assertTrue(
                "Feed should have media:content",
                content.contains("media:content"),
            )

            println("Verified feed structure contains expected KraichgauTV MRSS elements")
        }
}
