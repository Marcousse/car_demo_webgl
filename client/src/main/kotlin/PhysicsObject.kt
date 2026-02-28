import vision.gears.webglmath.*
import kotlin.math.*

open class PhysicsObject(scene : Scene, vararg meshes : Mesh) : GameObject(scene, *meshes) {

    var mass = 100.0f
    var collision_layers = emptyArray<Int>()
    var collision_radius = 1.0f
    val moment_of_inertia = 10.0f
    var velocity = Vec3(0.0f,0.0f,0.0f)
    var angular_velocity = 0.0f
    var linear_drag = 0.35f
    var angular_drag = 0.1f
    var internal_force = Vec3(0.0f,0.0f,0.0f)
    var internal_torque = 0.0f
    var gravity = Vec3(0.0f,0.0f,0.0f)
    var friction_coefficient = 0.14f
    var force = Vec3(0.0f,0.0f,0.0f)
    var torque = 0.0f
    val velocity_dir: Vec3
    get() {
        var temp = Vec3(1f,0f,0f)
        if(velocity.length() > 0f) {  
            temp.set(velocity)
            temp.normalize()
        }
        return temp
    }

    open fun physics_update(dt : Float, t : Float) {

        var drag_force = linear_drag * -velocity
        var force = internal_force + drag_force + gravity
        var acceleration = force / mass
        velocity = velocity + acceleration
        position.set(position + velocity * dt)

        var angular_drag_force = angular_drag * - angular_velocity
        var torque = internal_torque + angular_drag_force
        var angular_acceleration = torque / moment_of_inertia
        angular_velocity = angular_velocity + angular_acceleration
        rotation = rotation + Vec3(0f, angular_velocity * dt, 0f)
    }

    fun collision_check(other : PhysicsObject) {
        var diff = (other.position - this.position)
        var distance = diff.length()
        if(other.collision_layers.intersect(this.collision_layers.toSet()).isNotEmpty()) {
            if (distance < other.collision_radius + this.collision_radius) {
                collide(other)
            }
        }
    }

    fun collide(other : PhysicsObject) {
        var m1 = mass
        var m2 = other.mass
        var v1 = velocity
        var v2 = other.velocity
        var p1 = position
        var p2 = other.position
        var new_velocity_1 = velocity - ((2*m2)/(m1 + m2)) * (((v1-v2).dot(p1-p2))/(p1 - p2).length().pow(2.0f)) * (p1-p2)
        var new_velocity_2 = velocity - ((2*m1)/(m1 + m2)) * (((v2-v1).dot(p2-p1))/(p2 - p1).length().pow(2.0f)) * (p2-p1)
        this.velocity = new_velocity_1
        other.velocity = new_velocity_2
    }
} 