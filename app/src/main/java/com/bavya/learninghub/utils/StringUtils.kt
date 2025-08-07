package com.bavya.learninghub.utils

fun formatUnitString(input: String): String {
    // Split the string by the underscore
    val parts = input.split("_")

    // Check if the split resulted in at least two parts
    if (parts.size >= 2) {
        val prefix = parts[0]
        val number = parts[1] // Get the part after the first underscore

        // Capitalize the first letter of the prefix
        val capitalizedPrefix = prefix.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase() else it.toString()
        }

        // Join the capitalized prefix and the number with a space
        return "$capitalizedPrefix $number"
    } else {
        // If there's no underscore, return the original string or handle as needed
        return input // Or return "$input ?" or throw an error, depending on requirements
    }
}

fun getUnitDayString(input: String): String {
    val parts = input.split("_")
    if (parts.size >= 2) {
        val number = parts[1].toIntOrNull()
        if (number != null) {
            return if (number < 10) {
                "0$number"
            } else {
                number.toString()
            }
        }
    }
    return input
}

fun getSplitTranscribedString(transcribedString: String, previousTranscription: String): Pair<String, String> {
    var newWords = ""
    var previousString = ""
    val currentCleaned = transcribedString.trim()
    if (previousTranscription.isEmpty()) { //new string, so set newWords to currentCleaned
        newWords = currentCleaned
        previousString = ""
    } else if (currentCleaned.startsWith(previousTranscription)) {
        if (currentCleaned.length == previousTranscription.length) {
            newWords = ""
            previousString = previousTranscription
        } else {
            newWords = currentCleaned.substring(previousTranscription.length).trim()
            previousString = previousTranscription
        }
    } else if (transcribedString.isEmpty()) {
        newWords = ""
        previousString = previousTranscription
    } else {
        newWords = currentCleaned
        previousString = ""
    }
    return Pair(newWords, previousString)
}

fun formatUnitIdToUserFriendly(unitId: String): String {
    return unitId.replace("unit", "Unit ").replaceFirstChar { it.titlecase() }
}

