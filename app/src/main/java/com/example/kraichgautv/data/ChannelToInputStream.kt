package com.example.kraichgautv.data

import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.runBlocking
import java.io.InputStream

fun ByteReadChannel.toInputStream(): InputStream {
    return object : InputStream() {
        override fun read(): Int = runBlocking {
            try {
                readByte().toInt() and 0xFF
            } catch (e: Exception) {
                -1
            }
        }
    }
}