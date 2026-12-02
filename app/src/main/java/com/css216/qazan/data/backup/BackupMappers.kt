package com.css216.qazan.data.backup

import com.css216.qazan.data.model.MealSummary
import com.css216.qazan.data.model.ShoppingItem

fun MealSummary.toBackup() = BackupMeal(id, name, thumbUrl, category, area)

fun BackupMeal.toDomain() = MealSummary(id, name, thumbUrl, category, area)

fun ShoppingItem.toBackup() = BackupShoppingItem(name, measure, source, isBought)

/** The id is 0 because the database assigns a new one on insert. */
fun BackupShoppingItem.toDomain() = ShoppingItem(0, name, measure, source, isBought)
