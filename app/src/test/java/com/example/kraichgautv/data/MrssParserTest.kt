package com.example.kraichgautv.data

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.io.ByteArrayInputStream

class MrssParserTest {
    @Test
    fun `parse returns list of videos from valid MRSS feed`() =
        runTest {
            // Given: A sample MRSS feed similar to the Vimeo showcase format
            val sampleFeed =
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <rss xmlns:atom="http://www.w3.org/2005/Atom" xmlns:media="http://search.yahoo.com/mrss/" version="2.0">
                    <channel>
                        <title>KraichgauTV - Test Feed</title>
                        <link>https://example.com/showcase</link>
                        <item>
                            <title>Test Video 1</title>
                            <description>This is a test video description</description>
                            <link>https://vimeo.com/123456</link>
                            <media:content url="https://player.vimeo.com/video1.mp4" language="en-US" fileSize="95045939" duration="143" medium="video" isDefault="true">
                                <media:title type="plain">Test Video 1</media:title>
                                <media:description type="html">This is a test video description</media:description>
                                <media:thumbnail url="https://example.com/thumbnail1.jpg"></media:thumbnail>
                            </media:content>
                        </item>
                        <item>
                            <title>Test Video 2</title>
                            <description>Another test video</description>
                            <link>https://vimeo.com/789012</link>
                            <media:content url="https://player.vimeo.com/video2.mp4" language="en-US" fileSize="160114492" duration="226" medium="video" isDefault="true">
                                <media:title type="plain">Test Video 2</media:title>
                                <media:description type="html">Another test video</media:description>
                                <media:thumbnail url="https://example.com/thumbnail2.jpg"></media:thumbnail>
                            </media:content>
                        </item>
                    </channel>
                </rss>
                """.trimIndent()

            val inputStream = ByteArrayInputStream(sampleFeed.toByteArray())

            // When: Parsing the feed
            val videos = parse(inputStream)

            // Then: We should get 2 videos with correct data
            assertEquals(2, videos.size)

            // Verify first video
            val video1 = videos[0]
            assertEquals("Test Video 1", video1.title)
            assertEquals("This is a test video description", video1.description)
            assertEquals("https://example.com/thumbnail1.jpg", video1.thumbnailUrl)
            assertEquals("https://player.vimeo.com/video1.mp4", video1.videoUrl)

            // Verify second video
            val video2 = videos[1]
            assertEquals("Test Video 2", video2.title)
            assertEquals("Another test video", video2.description)
            assertEquals("https://example.com/thumbnail2.jpg", video2.thumbnailUrl)
            assertEquals("https://player.vimeo.com/video2.mp4", video2.videoUrl)
        }

    @Test
    fun `parse handles empty feed gracefully`() =
        runTest {
            // Given: An empty feed with no items
            val emptyFeed =
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <rss xmlns:media="http://search.yahoo.com/mrss/" version="2.0">
                    <channel>
                        <title>Empty Feed</title>
                    </channel>
                </rss>
                """.trimIndent()

            val inputStream = ByteArrayInputStream(emptyFeed.toByteArray())

            // When: Parsing the feed
            val videos = parse(inputStream)

            // Then: We should get an empty list
            assertNotNull(videos)
            assertEquals(0, videos.size)
        }

    @Test
    fun `parse handles item without media content`() =
        runTest {
            // Given: A feed with an item missing media:content
            val feedWithoutMedia =
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <rss xmlns:media="http://search.yahoo.com/mrss/" version="2.0">
                    <channel>
                        <title>Test Feed</title>
                        <item>
                            <title>Incomplete Video</title>
                            <description>This video has no media content</description>
                        </item>
                    </channel>
                </rss>
                """.trimIndent()

            val inputStream = ByteArrayInputStream(feedWithoutMedia.toByteArray())

            // When: Parsing the feed
            val videos = parse(inputStream)

            // Then: Items without video URL should be filtered out
            assertEquals(0, videos.size)
        }

    @Test
    fun `parse extracts data from nested media content elements`() =
        runTest {
            // Given: A feed with complex nested media:content structure
            val complexFeed =
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <rss xmlns:media="http://search.yahoo.com/mrss/" version="2.0">
                    <channel>
                        <title>Complex Feed</title>
                        <item>
                            <title>Video with Nested Data</title>
                            <description>Top-level description</description>
                            <media:content url="https://example.com/video.mp4" duration="300">
                                <media:thumbnail url="https://example.com/thumb.jpg"></media:thumbnail>
                                <media:title type="plain">Nested Title</media:title>
                                <media:description type="html">Nested Description</media:description>
                            </media:content>
                        </item>
                    </channel>
                </rss>
                """.trimIndent()

            val inputStream = ByteArrayInputStream(complexFeed.toByteArray())

            // When: Parsing the feed
            val videos = parse(inputStream)

            // Then: Video should have data from top-level and nested elements
            assertEquals(1, videos.size)
            val video = videos[0]
            assertEquals("Video with Nested Data", video.title)
            assertEquals("Top-level description", video.description)
            assertEquals("https://example.com/thumb.jpg", video.thumbnailUrl)
            assertEquals("https://example.com/video.mp4", video.videoUrl)
        }
}
