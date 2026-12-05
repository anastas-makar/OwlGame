package pro.progr.owlgame.domain.model

data class FurnitureModel (
    val id : String,
    val name : String,
    val price : Int = 0,
    val imageUrl : String,
    val roomId : String? = null,
    val x : Float = 0f,
    val y : Float = 0f,
    val height : Float,
    val width : Float,
    val type : FurnitureType,
    val templateId: String,
    val imageKey: String,
    val deleted: Boolean = false
)