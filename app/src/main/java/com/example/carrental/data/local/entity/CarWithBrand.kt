package com.example.carrental.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class CarWithBrand(
    @Embedded
    val car: CarEntity,

    @Relation(
        parentColumn = "brandId",
        entityColumn = "id"
    )
    val brand: BrandEntity
)


