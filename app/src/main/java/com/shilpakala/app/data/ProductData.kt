package com.shilpakala.app.data

import kotlinx.serialization.Serializable

@Serializable
data class ProductData(
    val id: String? = null,
    val imageSrc: String,
    val name: String,
    val artisanName: String,
    val artisanMobile: String,
    val artisanAddress: String,
    val woodType: String,
    val price: String,
    val description: String,
    val finalImageSrc: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
