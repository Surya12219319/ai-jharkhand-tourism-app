package com.example.travelapp.domain

data class Location(
    var id: Int = 0,
    var loc: String = ""
) {
    override fun toString(): String {
        return loc
    }
}
