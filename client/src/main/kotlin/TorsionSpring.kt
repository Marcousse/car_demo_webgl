import vision.gears.webglmath.*
import kotlin.math.*

// Follows anchor object's rotation as a torsion spring would od.
// No damping. Damping will be achieved by cranking up angular drag.
// Other objects can be added to this as child objects, to attach them to the spring.
// Currently only works if anchor's rotation is global, which is okay because the car has no parent.
open class TorsionSpring(var anchor: GameObject, scene : Scene, vararg meshes : Mesh) : PhysicsObject(scene, *meshes) {

    val torsion_coefficient = 4.0f
    init {
        angular_drag= 1.0f
    }

    override fun physics_update(dt : Float, t : Float) {
        position.set(anchor.global_position)
        var angle_diff = anchor.rotation.y - rotation.y
        internal_torque = torsion_coefficient * angle_diff
        super.physics_update(dt,t)
    }
} 