package com.example.mpdremote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket

class MpdClient {

    suspend fun readMpdStatus(): String = withContext(Dispatchers.IO) {
        try {
            Socket().use { socket ->
                socket.connect(
                    InetSocketAddress("192.168.1.3", 6600),
                    3000
                )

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
                InetSocketAddress("192.168.1.3", 6600),
                3000
            )

            val input = socket.getInputStream().bufferedReader()
            val output = socket.getOutputStream().bufferedWriter()

            input.readLine()

            output.write("$command\n")
            output.flush()

            while (true) {
                val line = input.readLine() ?: break

                if (line == "OK" || line.startsWith("ACK")) {
                    break
                }
            }
        }
    }
}