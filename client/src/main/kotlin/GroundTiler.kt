import vision.gears.webglmath.*
import kotlin.math.*
import kotlin.math.round

class GroundTiler(scene : Scene, val reference : GameObject, val n : Int, vararg meshes : Mesh) : GameObject(scene) {
    var offset = 100.0f
    var tile_scale = Vec3(50f,50f,1f)
    var tile_rotation = Vec3((-PI.toFloat())/2.0f,0.0f,0.0f)
    init {
        for(i in 1..n*n) {
            var tile = GameObject(scene, *arrayOf(meshes[0])).apply{
                scale = tile_scale
                rotation = tile_rotation
            }
            children += tile
        }
        for(i in 0..n-1) {
            for(j in 0..n-1) {
                children[i * n + j].position.set(i * offset,0.0f,j * offset)
            }
        }
    }

    override fun update(dt : Float, t : Float, keysPressed : Set<String>, parentM: Mat4) {
        position.set(Vec3(round(reference.position.x / offset)*offset-(n.toFloat()-1f)*offset/2f,0f,
                        round(reference.position.z / offset)*offset-(n.toFloat()-1f)*offset/2f))
        super.update(dt,t,keysPressed,parentM)
    }
}