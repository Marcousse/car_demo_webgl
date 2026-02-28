import vision.gears.webglmath.*
import kotlin.math.*

// Assumes positions and rotations are global.
open class RigidLinearSpring(var anchor: GameObject, scene : Scene, vararg meshes : Mesh) : PhysicsObject(scene, *meshes) {

    val spring_constant = 100.0f
    
    init {
        linear_drag = 10.0f
    }

    override fun physics_update(dt : Float, t : Float) {
        var position_diff = anchor.global_position - position
        var dir = -anchor.ahead
        var length_diff = position_diff.dot(dir)
        position.set(anchor.global_position - dir * length_diff)
        rotation.set(anchor.rotation)
        internal_force = dir * spring_constant * length_diff
        super.physics_update(dt,t)
    }
}