package com.emile.DM.list

import kotlinx.serialization.Serializable

@Serializable
data class Task(val id : Int, val title : String = "Default title", val description : String = "Description for " + title ) {

}
