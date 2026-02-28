import vision.gears.webglmath.*
import kotlin.math.exp
import kotlin.math.PI
import kotlin.math.floor

open class GameObject(var scene: Scene, vararg val meshes : Mesh) : UniformProvider("gameObject") {

  val position by Vec3(0.0f,0.0f,0.0f)
  var global_position = Vec3(0.0f,0.0f,0.0f)
  var rotation = Vec3(0.0f,0.0f,0.0f)
  var scale = Vec3(1.0f, 1.0f, 1.0f)
  var ahead = Vec3(0.0f, 0.0f, 1.0f)
  var right = Vec3(-1.0f, 0.0f,  0.0f)
  var up    = Vec3(0.0f, 1.0f,  0.0f)
  val children = ArrayList<GameObject>()
  val modelMatrix by Mat4()
  val modelMatrixInverse by Mat4()
  var alive = true;

  init { 
    addComponentsAndGatherUniforms(*meshes)
  }

  open fun update(dt : Float, t : Float, keysPressed : Set<String>, parentM: Mat4 = Mat4().set()) {
    var R = Mat4().rotate(rotation.x,Vec3(1.0f,0.0f,0.0f)).rotate(rotation.y,Vec3(0.0f,1.0f,0.0f)).rotate(rotation.z,Vec3(0.0f,0.0f,1.0f))
    var S = Mat4().scale(scale)
    var T = Mat4().translate(position)
    var M_local = S * R * T
    var M_global = M_local * parentM
    modelMatrix.set(M_global)
    modelMatrixInverse.set(M_global).invert()
    global_position = (position.xyz1 * parentM).xyz
    children.forEach {
      it.update(dt, t, keysPressed, M_global)
      if(!it.alive) { children.remove(it) }
    }
    ahead = (Vec3(0.0f, 0.0f, 1.0f).xyz0 * R).xyz
    right = (Vec3(-1.0f, 0.0f,  0.0f).xyz0 * R).xyz
    up    = (Vec3(0.0f, 1.0f,  0.0f).xyz0 * R).xyz 
  }

  fun addChild(gameObject : GameObject) {
    children += gameObject
  }

  override fun draw(vararg uniformProviders : UniformProvider) {
    super.draw(*uniformProviders)
    children.forEach {
      it.draw(*uniformProviders)
    }
  }
}