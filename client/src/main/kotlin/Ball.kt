import vision.gears.webglmath.*
import kotlin.math.*

open class Ball(scene : Scene, vararg meshes : Mesh) : PhysicsObject(scene) {
    
    val radius = 5f
    var ball_visual = GameObject(scene, *arrayOf(meshes[0]))
    init {
        addChild(ball_visual)
    }

    override fun update(dt : Float, t : Float, keysPressed : Set<String>, parentM: Mat4) {
        var velocity2D = Vec2(velocity.x,velocity.z)
        var speed2D = velocity2D.length()
        var ahead2D = Vec2(ahead.x,ahead.z)
        var angle_diff = 0f
        if(velocity.length() != 0f && ahead2D.length() != 0f)
            angle_diff = acos((velocity2D.dot(ahead2D))/(speed2D * ahead2D.length()))
        rotation.y = rotation.y - angle_diff
        var angular_velocity = speed2D/radius

        ball_visual.rotation = ball_visual.rotation + Vec3(angular_velocity * dt,0f,0f)

        super.update(dt,t,keysPressed,parentM)
    }
}