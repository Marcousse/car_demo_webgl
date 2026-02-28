import vision.gears.webglmath.*
import kotlin.math.*

class Car(scene : Scene, vararg meshes : Mesh) : PhysicsObject(scene) {

    var engine_force : Float = 250.0f
        set(value) { field = value.coerceIn(20f,250f) }
    var steering : Float = 0.0f
        set(value) { field = value.coerceIn(-1f,1f) }
    var steering_speed = 2.0f
    var min_turning_radius : Float = 120.0f
        set(value) { field = value.coerceIn(60f,200f) }
    var wheel_mesh = arrayOf(meshes[1])
    var front_wheels = ArrayList<GameObject>()
    var rear_wheels = ArrayList<GameObject>()
    val wheel_circumference = 6f
    val axle_length = 12f
    val chassis_visual = GameObject(scene, *arrayOf(meshes[0])).apply{
        position.set(Vec3(0f,2f,0f))
    }
    val steering_angle = 0.7f

    init {
        front_wheels += GameObject(scene, *wheel_mesh).apply{
            position.set(Vec3(6.0f,-2.0f,14.0f))
            scale = Vec3(1.1f,1.1f,1.1f)
            }
        front_wheels += GameObject(scene, *wheel_mesh).apply{
            position.set(Vec3(-6.0f,-2.0f,14.0f))
            scale = Vec3(1.1f,1.1f,1.1f)
            rotation = Vec3(0.0f,3.14f,0.0f)
            }
        rear_wheels += GameObject(scene, *wheel_mesh).apply{
            position.set(Vec3(6.0f,-2.0f,-11.0f))
            scale = Vec3(1.1f,1.1f,1.1f)
            }
        rear_wheels += GameObject(scene, *wheel_mesh).apply{
            position.set(Vec3(-6.0f,-2.0f,-11.0f))
            scale = Vec3(1.1f,1.1f,1.1f)
            rotation = Vec3(0.0f,3.14f,0.0f)
            }
        addChild(front_wheels[0])
        addChild(front_wheels[1])
        addChild(rear_wheels[0])
        addChild(rear_wheels[1])
        addChild(chassis_visual)
    }

    override fun physics_update(dt : Float, t : Float) {
        var linear_drag_foreward = 0.35f
        var linear_drag_side = 0.65f
        linear_drag = linear_drag_foreward * abs(velocity_dir.dot(ahead)) + linear_drag_side * abs(velocity_dir.dot(right))
        super.physics_update(dt,t)
    }

    override fun update(dt : Float, t : Float, keysPressed : Set<String>, parentM: Mat4) {
        internal_force = Vec3(0.0f,0.0f,0.0f)
        if("X" in keysPressed) { 
            engine_force += 250f * dt
        }  
        if("Y" in keysPressed) { 
            engine_force -= 250f * dt
        } 
        if("V" in keysPressed) { 
            min_turning_radius += 200f * dt
        }  
        if("C" in keysPressed) { 
            min_turning_radius -= 200f * dt
        } 
        if("W" in keysPressed) { 
            internal_force = ahead * engine_force
        } 
        if("S" in keysPressed) { 
            if(velocity.dot(ahead) > 0f)
                internal_force = -ahead * 250f
            else
                internal_force = -ahead * engine_force.coerceIn(20f,100f)
        }
        if("D" in keysPressed || "A" in keysPressed)
        {
            if("D" in keysPressed) {
                steering = steering - steering_speed * dt
            }
            if("A" in keysPressed) {
                steering = steering + steering_speed * dt
            }
        } else if(steering > 0f)
            steering = steering - steering_speed * dt
        else
            steering = steering + steering_speed * dt

        var speed = velocity.dot(ahead)
        var turning_radius = (1f/(steering + 0.00001f)) * min_turning_radius
        var turning_angular_velocity = speed / turning_radius

        // Turn car

        rotation = rotation + Vec3(0.0f,1.0f,0.0f) * turning_angular_velocity * dt
        var diff = ahead * speed - velocity
        //velocity = ahead * speed
        velocity = velocity + diff * dt * 4.0f

        // Turn wheels

        front_wheels[0].rotation.y = steering_angle * steering * (1-min_turning_radius/200f)
        front_wheels[1].rotation.y = PI.toFloat() + steering_angle * steering * (1- min_turning_radius/200f)

        // Spin wheels

        var left_wheel_angular_velocity = speed / wheel_circumference
        var right_wheel_angular_velocity = -speed / wheel_circumference

        if(abs(turning_angular_velocity) > 0.1f) {
            var left_turning_radius = turning_radius + steering * (axle_length/2f)
            var right_turning_radius = turning_radius - steering * (axle_length/2f)

            var left_wheel_speed = left_turning_radius.toFloat() * turning_angular_velocity
            var right_wheel_speed = right_turning_radius.toFloat() * turning_angular_velocity

            left_wheel_angular_velocity = left_wheel_speed / wheel_circumference
            right_wheel_angular_velocity = -right_wheel_speed / wheel_circumference
        }
        
        front_wheels[0].rotation = front_wheels[0].rotation + Vec3(1f,0f,0f) * left_wheel_angular_velocity.toFloat() * dt
        rear_wheels[0].rotation = rear_wheels[0].rotation + Vec3(1f,0f,0f) * left_wheel_angular_velocity.toFloat() * dt
        front_wheels[1].rotation = front_wheels[1].rotation + Vec3(1f,0f,0f) * right_wheel_angular_velocity.toFloat() * dt
        rear_wheels[1].rotation = rear_wheels[1].rotation + Vec3(1f,0f,0f) * right_wheel_angular_velocity.toFloat() * dt

        super.update(dt,t,keysPressed,parentM)
    }
} 