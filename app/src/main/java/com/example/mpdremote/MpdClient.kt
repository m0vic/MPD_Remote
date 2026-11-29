package com.example.mpdremote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket

class MpdClient {

    @Volatile
    private var idleSocket: Socket? = null

    @Volatile
    private var watchingStopped = false

    @Synchronized
    fun stopWatching() {
        watchingStopped = true
        idleSocket?.close()
        idleSocket = null
    }
    suspend fun watchPlayerEvents(
        onEvent: (String) -> Unit
    ) = withContext(Dispatchers.IO) {

        Socket().use { socket ->
            synchronized(this@MpdClient) {
                if (watchingStopped) {
                    return@withContext
                }

                idleSocket = socket
            }

            socket.connect(
                InetSocketAddress("tvbox", 6600),
                3000
            )

            socket.soTimeout = 0
            socket.keepAlive = true

            val input = socket.getInputStream().bufferedReader()
            val output = socket.getOutputStream().bufferedWriter()

            input.readLine()
                ?: throw java.io.IOException("MPD connection closed")
            onEvent("initial")

            while (true) {
                output.write("idle player\n")
                output.flush()

                while (true) {
                    val line = input.readLine()
                        ?: throw java.io.IOException("MPD connection closed")

                    if (line == "OK") break

                    if (line.startsWith("ACK")) {
                        throw java.io.IOException(line)
                    }

                    if (line.startsWith("changed: ")) {
                        onEvent(line)
                    }
                }
            }
        }
    }

    suspend fun readMpdStatus(): String = withContext(Dispatchers.IO) {
        try {
            Socket().use { socket ->
                socket.connect(
                    InetSocketAddress("tvbox", 6600),
                    3000
                )
                socket.soTimeout = 3000
                val input = socket.getInputStream().bufferedReader()
                val output = socket.getOutputStream().bufferedWriter()

                input.readLine()

                output.write("status\n")
                output.flush()

                var state = "unknown"

                while (true) {
                    val line = input.readLine() ?: break

                    if (line == "OK") break

                    if (line.startsWith("state: ")) {
                        state = line.removePrefix("state: ")
                    }
                }

                "MPD state: $state"
            }
        } catch (e: Exception) {
            "ERROR\n${e.javaClass.simpleName}: ${e.message}"
        }
    }


    suspend fun sendMpdCommand(command: String) = withContext(Dispatchers.IO) {

        Socket().use { socket ->

            socket.connect(
                InetSocketAddress("tvbox", 6600),
                3000
            )
            socket.soTimeout = 3000
            val input = socket.getInputStream().bufferedReader()
            val output = socket.getOutputStream().bufferedWriter()

            input.readLine()

            output.write("$command\n")
            output.flush()

            while (true) {
                val line = input.readLine()
                    ?: throw java.io.IOException("MPD connection closed")

                if (line == "OK") {
                    break
                }

                if (line.startsWith("ACK")) {
                    throw java.io.IOException(line)
                }
            }
        }
    }
}