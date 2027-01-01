package ai.elimu.jumla

import ai.elimu.model.v2.gson.content.NumberGson

/** Returns the number with the lowest value, or `null` if the list is empty. */
internal fun lowestNumber(numberGsons: List<NumberGson>): NumberGson? =
    numberGsons.minByOrNull { it.value }
