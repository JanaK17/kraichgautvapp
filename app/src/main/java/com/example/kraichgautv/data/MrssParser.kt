package com.example.kraichgautv.data

import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream

/**
 * Parses MRSS (Media RSS) feed from Vimeo showcase.
 *
 * Structure:
 * - rss > channel > item
 * - Each item contains: title, description, media:content
 * - media:content has url attribute and nested media:thumbnail
 */
suspend fun parse(inputStream: InputStream): List<Video> =
    inputStream.use { stream ->
        val parser =
            Xml.newPullParser().apply {
                setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                setInput(stream, null)
                nextTag()
            }
        parseFeed(parser)
    }

private fun parseFeed(parser: XmlPullParser): List<Video> {
    val videos = mutableListOf<Video>()

    parser.require(XmlPullParser.START_TAG, null, "rss")

    // Navigate to channel
    while (parser.next() != XmlPullParser.END_DOCUMENT) {
        if (parser.eventType != XmlPullParser.START_TAG) continue

        if (parser.name == "channel") {
            // Process all items in channel
            while (parser.next() != XmlPullParser.END_DOCUMENT) {
                if (parser.eventType != XmlPullParser.START_TAG) continue

                if (parser.name == "item") {
                    parseItem(parser)?.let { videos.add(it) }
                }
            }
            break
        }
    }

    return videos
}

private fun parseItem(parser: XmlPullParser): Video? {
    var title = ""
    var description = ""
    var thumbnailUrl = ""
    var videoUrl = ""

    val depth = parser.depth

    // Read all tags within this item
    while (parser.next() != XmlPullParser.END_DOCUMENT) {
        // Exit when we've closed the item tag
        if (parser.eventType == XmlPullParser.END_TAG && parser.depth == depth) {
            break
        }

        if (parser.eventType != XmlPullParser.START_TAG) continue

        when (parser.name) {
            "title" -> title = parser.nextText()
            "description" -> description = parser.nextText()
            "media:content" -> {
                // Get video URL from attribute
                videoUrl = parser.getAttributeValue(null, "url") ?: ""

                // Parse nested elements inside media:content
                val contentDepth = parser.depth
                while (parser.next() != XmlPullParser.END_DOCUMENT) {
                    if (parser.eventType == XmlPullParser.END_TAG && parser.depth == contentDepth) {
                        break
                    }

                    if (parser.eventType == XmlPullParser.START_TAG && parser.name == "media:thumbnail") {
                        thumbnailUrl = parser.getAttributeValue(null, "url") ?: ""
                    }
                }
            }
        }
    }

    return if (videoUrl.isNotEmpty()) {
        Video(title, description, thumbnailUrl, videoUrl)
    } else {
        null
    }
}
