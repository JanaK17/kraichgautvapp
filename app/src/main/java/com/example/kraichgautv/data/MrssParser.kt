package com.example.kraichgautv.data

import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

suspend fun parse(inputStream: InputStream): List<Video> {
    return suspendCoroutine { continuation ->
        try {
            val parser = Xml.newPullParser()
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            parser.setInput(inputStream, null)
            parser.nextTag()
            continuation.resume(readFeed(parser))
        } catch (e: Exception) {
            continuation.resumeWith(Result.failure(e))
        }
    }
}

private fun readFeed(parser: XmlPullParser): List<Video> {
    val videos = mutableListOf<Video>()

    parser.require(XmlPullParser.START_TAG, null, "rss")
    while (parser.next() != XmlPullParser.END_TAG) {
        if (parser.eventType != XmlPullParser.START_TAG) {
            continue
        }
        if (parser.name == "channel") {
            while (parser.next() != XmlPullParser.END_TAG) {
                if (parser.eventType != XmlPullParser.START_TAG) {
                    continue
                }
                if (parser.name == "item") {
                    videos.add(readItem(parser))
                } else {
                    skip(parser)
                }
            }
        } else {
            skip(parser)
        }
    }
    return videos
}

private fun readItem(parser: XmlPullParser): Video {
    parser.require(XmlPullParser.START_TAG, null, "item")
    var title = ""
    var description = ""
    var thumbnailUrl = ""
    var videoUrl = ""

    while (parser.next() != XmlPullParser.END_TAG) {
        if (parser.eventType != XmlPullParser.START_TAG) {
            continue
        }
        when (parser.name) {
            "title" -> title = readText(parser, "title")
            "description" -> description = readText(parser, "description")
            "media:group" -> {
                while (parser.next() != XmlPullParser.END_TAG) {
                    if (parser.eventType != XmlPullParser.START_TAG) {
                        continue
                    }
                    when (parser.name) {
                        "media:thumbnail" -> {
                            thumbnailUrl = parser.getAttributeValue(null, "url")
                            skip(parser)
                        }
                        "media:content" -> {
                            videoUrl = parser.getAttributeValue(null, "url")
                            skip(parser)
                        }
                        else -> skip(parser)
                    }
                }
            }
            "media:thumbnail" -> {
                thumbnailUrl = parser.getAttributeValue(null, "url")
                skip(parser)
            }
            "media:content" -> {
                videoUrl = parser.getAttributeValue(null, "url")
                skip(parser)
            }
            else -> skip(parser)
        }
    }
    return Video(title, description, thumbnailUrl, videoUrl)
}

private fun readText(parser: XmlPullParser, tagName: String): String {
    parser.require(XmlPullParser.START_TAG, null, tagName)
    val result = if (parser.next() == XmlPullParser.TEXT) {
        parser.text
    } else {
        ""
    }
    parser.nextTag()
    parser.require(XmlPullParser.END_TAG, null, tagName)
    return result
}

private fun skip(parser: XmlPullParser) {
    if (parser.eventType != XmlPullParser.START_TAG) {
        throw IllegalStateException()
    }
    var depth = 1
    while (depth != 0) {
        when (parser.next()) {
            XmlPullParser.END_TAG -> depth--
            XmlPullParser.START_TAG -> depth++
        }
    }
}
