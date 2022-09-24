package com.ratings.exception

class MovieNotFoundException(id: String) : Exception("Movie by $id not found")