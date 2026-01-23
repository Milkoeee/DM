package com.emile.DM.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

data class Page(
    @SerialName("image/title")
    val title: String
)
