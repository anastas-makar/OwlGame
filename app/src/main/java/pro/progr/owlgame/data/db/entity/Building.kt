package pro.progr.owlgame.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import pro.progr.owlgame.data.db.model.BuildingType

@Entity(
    tableName = "buildings",
    indices = [
        Index(value = ["animalId"], unique = true),
        Index(value = ["mapId"]),
        Index(value = ["streetId"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = Animal::class,
            parentColumns = ["id"],
            childColumns = ["animalId"],
            onDelete = ForeignKey.SET_NULL,
            onUpdate = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MapEntity::class,
            parentColumns = ["id"],
            childColumns = ["mapId"],
            onDelete = ForeignKey.SET_NULL,
            onUpdate = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Street::class,
            parentColumns = ["id"],
            childColumns = ["streetId"],
            onDelete = ForeignKey.SET_NULL,
            onUpdate = ForeignKey.CASCADE
        )
    ]
)
data class Building (
    @PrimaryKey
    val id : String,
    val name : String,
    val imageUrl : String,
    val mapId : String? = null,
    val price : Int = 500,
    var animalId: String? = null,
    val streetId: String? = null,
    val x : Float = 0f,
    val y : Float = 0f,
    val type: BuildingType = BuildingType.HOUSE,
    val templateId: String,
    val imageKey: String,
    val deleted: Boolean = false
)