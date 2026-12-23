package com.yousef.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.atomic.AtomicLong

/**
 * The listening source decision, and a controlled slow server standing in for the reciter's CDN.
 *
 * What this proves: which source the player is pointed at (the saved file, or the reciter's URL when nothing is saved),
 * that a saved file is never fetched again, and that on a stream whose body is still arriving the first bytes are
 * readable long before the last ones, so a player pointed at that URL can start early. What it cannot prove: that
 * MediaPlayer really starts audible playback at that moment - there is no audio output in this harness.
 */
class ListenSourceTest {

    @Test
    fun aSavedSurahPlaysFromDiskAndIsNotFetchedAgain() {
        val file = File.createTempFile("surah", ".mp3").apply { writeBytes(ByteArray(1024) { 1 }) }
        val source = listenSourceFor(file, "https://example.invalid/001.mp3")
        assertEquals("plays the saved file", file.path, source.source)
        assertEquals("hands the saved file to the player", file, source.savedFile)
        assertNull("nothing to download", source.downloadUrl)
        file.delete()
    }

    @Test
    fun aSurahThatIsNotSavedPlaysFromTheStreamAndIsSavedAlongside() {
        val dir = tempDir()
        val file = File(dir, "002.mp3")
        val url = "https://example.invalid/002.mp3"
        val source = listenSourceFor(file, url)
        assertEquals("plays the reciter's own stream", url, source.source)
        assertNull("no local file yet", source.savedFile)
        assertEquals("and the same url is saved alongside", url, source.downloadUrl)
        dir.deleteRecursively()
    }

    @Test
    fun anEmptyLeftoverFileCountsAsNotSaved() {
        val dir = tempDir()
        val file = File(dir, "003.mp3").apply { createNewFile() }
        val url = "https://example.invalid/003.mp3"
        assertEquals(url, listenSourceFor(file, url).source)
        dir.deleteRecursively()
    }

    @Test
    fun theFirstBytesOfAStreamArriveLongBeforeTheLastOnes() {
        SlowAudioServer(chunks = 6, chunkBytes = 16 * 1024, delayMs = 250).use { server ->
            val started = System.currentTimeMillis()
            val c = java.net.URL(server.url("/slow.mp3")).openConnection() as java.net.HttpURLConnection
            c.connectTimeout = 5_000
            c.readTimeout = 10_000
            assertEquals(200, c.responseCode)
            c.inputStream.use { input ->
                val buf = ByteArray(16 * 1024)
                var read = 0
                while (read < buf.size) {
                    val n = input.read(buf, 0, buf.size - read)
                    if (n < 0) break
                    read += n
                }
                val firstChunkMs = System.currentTimeMillis() - started
                assertEquals("the first chunk arrived", buf.size, read)
                assertTrue("the body was still arriving when the first chunk was in hand", server.sent.get() < server.total)
                var total = read.toLong()
                while (true) {
                    val n = input.read(buf)
                    if (n < 0) break
                    total += n
                }
                val wholeMs = System.currentTimeMillis() - started
                assertEquals("the whole body arrived", server.total, total)
                println("SLOW firstChunkMs=$firstChunkMs wholeBodyMs=$wholeMs sentAtFirstChunk=${server.firstChunkSentAt}")
                assertTrue("the first chunk is far earlier than the whole body", firstChunkMs * 2 < wholeMs)
            }
            c.disconnect()
        }
    }

    @Test
    fun theDownloadSavesTheWholeFileAndOnlyThenRenamesIt() {
        SlowAudioServer(chunks = 4, chunkBytes = 8 * 1024, delayMs = 100).use { server ->
            val dir = tempDir()
            val target = File(dir, "004.mp3")
            val url = server.url("/004.mp3")
            val started = System.currentTimeMillis()
            val ok = fetchAudio(url, target, AudioFetch(File(target.path + ".part")))
            val tookMs = System.currentTimeMillis() - started
            println("DOWNLOAD ok=$ok tookMs=$tookMs size=${target.length()}")
            assertTrue("the download succeeded", ok)
            assertEquals("the whole body is on disk", server.total, target.length())
            assertTrue("the temporary file is gone", !File(target.path + ".part").exists())
            // The saved file is what the next listen plays: no second fetch.
            val source = listenSourceFor(target, url)
            assertEquals(target.path, source.source)
            assertNull(source.downloadUrl)
            dir.deleteRecursively()
        }
    }


    @Test
    fun oneFetchFeedsThePlayerAndLeavesTheFileForOffline() {
        SlowAudioServer(chunks = 6, chunkBytes = 16 * 1024, delayMs = 200).use { server ->
            val dir = tempDir()
            val target = File(dir, "005.mp3")
            val url = server.url("/005.mp3")
            val fetch = AudioFetch(File(target.path + ".part"))
            val source = GrowingFileSource(fetch)
            val started = System.currentTimeMillis()

            // The download runs once; the player reads the same file while it fills.
            val downloader = Thread { fetchAudio(url, target, fetch) }.also { it.isDaemon = true; it.start() }
            val first = ByteArray(16 * 1024)
            var read = 0
            while (read < first.size) {
                val n = source.readAt(read.toLong(), first, read, first.size - read)
                if (n < 0) break
                read += n
            }
            val firstReadMs = System.currentTimeMillis() - started
            assertEquals("the player's first read got its bytes", first.size, read)
            assertTrue("the body was still arriving", server.sent.get() < server.total)

            // Keep reading the way a player does until the end of the file.
            var pos = read.toLong()
            val buf = ByteArray(32 * 1024)
            while (pos < server.total) {
                val n = source.readAt(pos, buf, 0, buf.size)
                if (n < 0) break
                pos += n
            }
            val wholeMs = System.currentTimeMillis() - started
            downloader.join(10_000)
            println("ONE firstReadMs=$firstReadMs wholeMs=$wholeMs bytesRead=$pos total=${server.total} requests=${server.requests.get()}")
            assertEquals("every byte reached the player", server.total, pos)
            assertEquals("exactly one fetch", 1L, server.requests.get())
            assertTrue("the file was saved", target.exists() && target.length() == server.total)
            val replay = listenSourceFor(target, url)
            assertEquals("replay reads the saved file", target.path, replay.source)
            assertNull("replay fetches nothing", replay.downloadUrl)
            dir.deleteRecursively()
        }
    }

    @Test
    fun aStreamThatNeverSaysItsLengthStillPlaysToTheEnd() {
        // A response with no Content-Length (chunked, or close-delimited like this one) leaves the fetch's totalSize at
        // -1. The player must stop waiting for that size once the download has finished, or every read at the end of
        // the file waits out the whole timeout and then fails.
        SlowAudioServer(chunks = 4, chunkBytes = 8 * 1024, delayMs = 50, withLength = false).use { server ->
            val dir = tempDir()
            val target = File(dir, "006.mp3")
            val fetch = AudioFetch(File(target.path + ".part"), finalFile = target)
            val source = GrowingFileSource(fetch, timeoutMs = 5_000)
            val downloader = Thread { fetchAudio(server.url("/006.mp3"), target, fetch) }.also { it.isDaemon = true; it.start() }
            val started = System.currentTimeMillis()
            var pos = 0L
            val buf = ByteArray(64 * 1024)
            while (pos < server.total) {
                val n = source.readAt(pos, buf, 0, buf.size)
                if (n < 0) break
                pos += n
            }
            val tookMs = System.currentTimeMillis() - started
            downloader.join(10_000)
            println("NOLENGTH total=${server.total} read=$pos tookMs=$tookMs finished=${fetch.finished.get()}")
            assertEquals("every byte reached the player", server.total, pos)
            assertTrue("the read did not wait for a size the server never sends", tookMs < 4_000)
            assertTrue("the end of the file is the end", source.readAt(pos, buf, 0, buf.size) < 0)
            assertEquals("the file was saved whole", server.total, target.length())
            source.close()
            dir.deleteRecursively()
        }
    }

    private fun tempDir(): File = File.createTempFile("listen", "").let { it.delete(); it.mkdirs(); it }

    /** A one-request HTTP server that sends its body in chunks with a pause between them, like a CDN filling a buffer. */
    private class SlowAudioServer(private val chunks: Int, private val chunkBytes: Int, private val delayMs: Long,
                                  private val withLength: Boolean = true) : AutoCloseable {
        val total: Long = chunks.toLong() * chunkBytes
        val requests = AtomicLong(0)
        val sent = AtomicLong(0)
        @Volatile var firstChunkSentAt = -1L
        private val socket = ServerSocket(0, 4, InetAddress.getByName("127.0.0.1"))
        private val startedAt = System.currentTimeMillis()
        private val thread = Thread {
            while (!socket.isClosed) {
                try {
                    val client = socket.accept()
                    requests.incrementAndGet()
                    Thread {
                        client.use { sock ->
                            val input = sock.getInputStream()
                            val out = sock.getOutputStream()
                            // Read the request head (up to the blank line), then answer with the whole length up front.
                            var matched = 0
                            while (matched < 4) {
                                val r = input.read()
                                if (r < 0) return@use
                                matched = when {
                                    (matched == 0 || matched == 2) && r == '\r'.code -> matched + 1
                                    (matched == 1 || matched == 3) && r == '\n'.code -> matched + 1
                                    else -> 0
                                }
                            }
                            val length = if (withLength) "Content-Length: $total\r\n" else ""
                            out.write(("HTTP/1.1 200 OK\r\nContent-Type: audio/mpeg\r\n$length" +
                                "Connection: close\r\n\r\n").toByteArray())
                            out.flush()
                            repeat(chunks) {
                                out.write(ByteArray(chunkBytes) { 7 })
                                out.flush()
                                sent.addAndGet(chunkBytes.toLong())
                                if (firstChunkSentAt < 0) firstChunkSentAt = System.currentTimeMillis() - startedAt
                                Thread.sleep(delayMs)
                            }
                        }
                    }.also { it.isDaemon = true }.start()
                } catch (_: Exception) {
                    // the server was closed
                }
            }
        }.also { it.isDaemon = true; it.start() }

        fun url(path: String): String = "http://127.0.0.1:${socket.localPort}$path"

        override fun close() {
            socket.close()
        }
    }
}
