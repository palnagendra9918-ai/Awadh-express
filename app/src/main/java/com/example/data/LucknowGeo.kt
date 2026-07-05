package com.example.data

import kotlin.math.sqrt

data class LucknowNode(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val x: Float, // x coordinate on a 1000x1000 virtual canvas
    val y: Float, // y coordinate on a 1000x1000 virtual canvas
    val landmark: String,
    val info: String
)

object LucknowGeo {
    val locations = listOf(
        LucknowNode(
            id = "hazratganj",
            nameEn = "Hazratganj",
            nameHi = "हज़रतगंज",
            x = 520f,
            y = 480f,
            landmark = "Hazratganj Metro & Ganj Market",
            info = "Lucknow's central business and cultural hub. Popular for Ganjing!"
        ),
        LucknowNode(
            id = "aminabad",
            nameEn = "Aminabad",
            nameHi = "अमीनाबाद",
            x = 360f,
            y = 440f,
            landmark = "Aminabad Market & Tunday Kababi",
            info = "One of the oldest and busiest shopping markets. Famous for Chikan embroidery and food."
        ),
        LucknowNode(
            id = "chowk",
            nameEn = "Chowk",
            nameHi = "चौक",
            x = 180f,
            y = 300f,
            landmark = "Rumi Darwaza & Bara Imambara",
            info = "The historical heart of Awadh. Famous for heritage monuments and traditional crafts."
        ),
        LucknowNode(
            id = "charbagh",
            nameEn = "Charbagh",
            nameHi = "चारबाग",
            x = 400f,
            y = 680f,
            landmark = "Charbagh Railway Station",
            info = "The grand architectural marvel railway station, major transit gateway."
        ),
        LucknowNode(
            id = "gomti_nagar",
            nameEn = "Gomti Nagar",
            nameHi = "गोमती नगर",
            x = 800f,
            y = 460f,
            landmark = "Ambedkar Park & Riverside Mall",
            info = "Lucknow's modern, planned township with broad avenues and beautiful parks."
        ),
        LucknowNode(
            id = "indira_nagar",
            nameEn = "Indira Nagar",
            nameHi = "इन्दिरा नगर",
            x = 730f,
            y = 260f,
            landmark = "Bhootnath Market",
            info = "Large residential cum commercial colony with high density of local restaurants."
        ),
        LucknowNode(
            id = "alambagh",
            nameEn = "Alambagh",
            nameHi = "आलमबाग",
            x = 180f,
            y = 700f,
            landmark = "Alambagh Bus Terminal",
            info = "Major industrial and residential suburb. Main highway connection."
        ),
        LucknowNode(
            id = "munshi_pulia",
            nameEn = "Munshi Pulia",
            nameHi = "मुंशी पुलिया",
            x = 860f,
            y = 180f,
            landmark = "Munshi Pulia Metro Hub",
            info = "High traffic junction and popular residential area in North-East Lucknow."
        )
    )

    private val nodeMap = locations.associateBy { it.id }

    // List of direct physical roads (undirected connections)
    val roads = listOf(
        Pair("chowk", "aminabad"),
        Pair("chowk", "hazratganj"),
        Pair("aminabad", "hazratganj"),
        Pair("aminabad", "charbagh"),
        Pair("charbagh", "hazratganj"),
        Pair("charbagh", "alambagh"),
        Pair("alambagh", "aminabad"),
        Pair("hazratganj", "gomti_nagar"),
        Pair("hazratganj", "indira_nagar"),
        Pair("indira_nagar", "munshi_pulia"),
        Pair("gomti_nagar", "indira_nagar")
    )

    // Find shortest path from source ID to destination ID using BFS since weights (distances) are simple
    fun findPath(startId: String, endId: String): List<LucknowNode> {
        val startNode = nodeMap[startId] ?: return emptyList()
        val endNode = nodeMap[endId] ?: return emptyList()

        if (startId == endId) return listOf(startNode)

        // Adjacency list
        val adj = mutableMapOf<String, MutableList<String>>()
        for (road in roads) {
            adj.getOrPut(road.first) { mutableListOf() }.add(road.second)
            adj.getOrPut(road.second) { mutableListOf() }.add(road.first)
        }

        val queue = mutableListOf<List<String>>()
        queue.add(listOf(startId))
        val visited = mutableSetOf(startId)

        while (queue.isNotEmpty()) {
            val path = queue.removeAt(0)
            val current = path.last()

            if (current == endId) {
                return path.mapNotNull { nodeMap[it] }
            }

            val neighbors = adj[current] ?: emptyList()
            for (neighbor in neighbors) {
                if (neighbor !in visited) {
                    visited.add(neighbor)
                    val newPath = path.toMutableList()
                    newPath.add(neighbor)
                    queue.add(newPath)
                }
            }
        }

        return listOf(startNode, endNode) // Fallback straight line
    }

    // Calculate straight-line distance in km (simulated based on coordinates)
    fun calculateDistanceKm(start: LucknowNode, end: LucknowNode): Double {
        val dx = start.x - end.x
        val dy = start.y - end.y
        val pixelDist = sqrt((dx * dx + dy * dy).toDouble())
        // Let's calibrate: Hazratganj to Gomti Nagar is approx 280 pixels, which should be around 7 km.
        // So 40 pixels = 1 km
        val distance = pixelDist / 40.0
        return Math.round(distance * 10.0) / 10.0 // 1 decimal place
    }
}
