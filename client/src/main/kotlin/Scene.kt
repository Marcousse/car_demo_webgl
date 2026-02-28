import org.w3c.dom.HTMLCanvasElement
import org.khronos.webgl.WebGLRenderingContext as GL
import org.khronos.webgl.Float32Array
import vision.gears.webglmath.UniformProvider
import vision.gears.webglmath.Vec3
import vision.gears.webglmath.Mat4
import kotlin.js.Date
import kotlin.math.PI

class Scene (

  val gl : WebGL2RenderingContext) : UniformProvider("scene") {
  val vsTrafo = Shader(gl, GL.VERTEX_SHADER, "trafo-vs.glsl")
  val fsTextured = Shader(gl, GL.FRAGMENT_SHADER, "phong-fs.glsl")
  val texturedProgram = Program(gl, vsTrafo, fsTextured)
  val vsQuad = Shader(gl, GL.VERTEX_SHADER, "quad-vs.glsl")
  val fsBackground = Shader(gl, GL.FRAGMENT_SHADER, "background-fs.glsl")
  val backgroundProgram = Program(gl, vsQuad, fsBackground)
  
  // Textures

  val ballTexture = Texture2D(gl, "media/ball.png")
  val carTexture = Texture2D(gl, "media/car/chevy.png")
  var groundTexture = Texture2D(gl, "media/ground.png")
  val skyCubeTexture = TextureCube(gl,
      "media/winter-skyboxes/PondWinter/posx.jpg", "media/winter-skyboxes/PondWinter/negx.jpg",
      "media/winter-skyboxes/PondWinter/posy.jpg", "media/winter-skyboxes/PondWinter/negy.jpg",
      "media/winter-skyboxes/PondWinter/posz.jpg", "media/winter-skyboxes/PondWinter/negz.jpg"
    )

  // Materials

  val backgroundMaterial = Material(backgroundProgram).apply {
    this["envTexture"]?.set( skyCubeTexture )
  }
  val carMaterial = Material(texturedProgram).apply {
    this["colorTexture"]?.set(carTexture)
    this["ks"]?.set(Vec3(0.2f, 0.2f, 0.2f))
    this["shininess"]?.set(30f)
  }
  val groundMaterial = Material(texturedProgram).apply {
    this["colorTexture"]?.set(groundTexture)
    this["ks"]?.set(Vec3(0.2f, 0.2f, 0.2f))
    this["shininess"]?.set(30f)
  }
  val ballMaterial = Material(texturedProgram).apply {
    this["colorTexture"]?.set(ballTexture)
    this["ks"]?.set(Vec3(0.2f, 0.2f, 0.2f))
    this["shininess"]?.set(30f)
  }

  // Geometries

  val jsonLoader = JsonLoader()
  val quadGeometry = TexturedQuadGeometry(gl)
  val carGeometry = jsonLoader.loadGeometries(gl,"media/car/chassis.json")[0]
  val wheelGeometry = jsonLoader.loadGeometries(gl,"media/car/wheel.json")[0]
  val sphereGeometry = jsonLoader.loadGeometries(gl,"media/sphere.json")[0]

  // Meshes

  val backgroundMesh = Mesh(backgroundMaterial, quadGeometry)
  val carMesh = Mesh(carMaterial, carGeometry)
  val wheelMesh = Mesh(carMaterial, wheelGeometry)
  val groundMesh = Mesh(groundMaterial, quadGeometry)
  val ballMesh = Mesh(ballMaterial, sphereGeometry)

  // GameObjects

  val physicsObjects = ArrayList<PhysicsObject>()
  val gameObjects = ArrayList<GameObject>()
  val car = Car(this, carMesh, wheelMesh)
  val cameraObject = GameObject(this)
  val cameraAnchor = GameObject(this, wheelMesh)
  val torsionSpring = TorsionSpring(car, this)
  val linearSpring = RigidLinearSpring(torsionSpring, this)
  val groundTiler = GroundTiler(this, car, 10, groundMesh)
  init{
    val ball = Ball(this, ballMesh).apply{
      scale.set(5.0f,5.0f,5.0f)
      collision_radius = 5f
      collision_layers += 1
      position.set(Vec3(0.0f,5.0f,30.0f))
    }
    val ball2 = Ball(this, ballMesh).apply{
      scale.set(5.0f,5.0f,5.0f)
      collision_radius = 5f
      collision_layers += 1
      position.set(Vec3(-10f,5.0f,40.0f))
    }
    linearSpring.apply{
      addChild(cameraObject)
    }
    cameraObject.apply{
      position.set(Vec3(0f,15f,-40f))
    }
    car.apply{
      position.set(Vec3(0.0f,5.0f,0.0f))
      rotation = Vec3(0.0f,0.0f,0.0f)
      scale.set(1.0f,1.0f,1.0f)
      gravity.set(Vec3(0.0f,0.0f,0.0f))
      collision_radius = 12f
      collision_layers += 1
    }
    linearSpring.addChild(cameraObject)
    gameObjects += car
    gameObjects += torsionSpring
    gameObjects += linearSpring
    gameObjects += ball
    gameObjects += ball2
    gameObjects += groundTiler
    physicsObjects += car
    physicsObjects += torsionSpring
    physicsObjects += linearSpring
    physicsObjects += ball
    physicsObjects += ball2
  }

  val lights = Array<Light>(1) { Light(it) }
  init{
    lights[0].position.set(-60f, 60f, 30f, 0f).normalize()
    lights[0].powerDensity.set(1.0f, 1.0f, 0.9f)
    lights[0].ambient.set(0.6f, 0.6f, 0.75f)
  }

  // Camera

  val camera = PerspectiveCamera(car, cameraObject, *Program.all)

  val timeAtFirstFrame = Date().getTime()
  var timeAtLastFrame =  timeAtFirstFrame

  init{
    gl.enable(GL.DEPTH_TEST)
    addComponentsAndGatherUniforms(*Program.all)
  }

  fun resize(gl : WebGL2RenderingContext, canvas : HTMLCanvasElement) {
    gl.viewport(0, 0, canvas.width, canvas.height)
    camera.setAspectRatio(canvas.width.toFloat() / canvas.height.toFloat())
  }

  fun update(gl : WebGL2RenderingContext, keysPressed : Set<String>) {

    val timeAtThisFrame = Date().getTime() 
    val dt = (timeAtThisFrame - timeAtLastFrame).toFloat() / 1000.0f
    val t  = (timeAtThisFrame - timeAtFirstFrame).toFloat() / 1000.0f    
    timeAtLastFrame = timeAtThisFrame

    camera.move(dt, keysPressed)

    gl.clearColor(0.3f, 0.0f, 0.3f, 1.0f)
    gl.clearDepth(1.0f)
    gl.clear(GL.COLOR_BUFFER_BIT or GL.DEPTH_BUFFER_BIT) 

    gameObjects.forEach {
      it.update(dt, t, keysPressed)
      if(!it.alive) { gameObjects.remove(it) }
      camera.update()
      it.draw(camera, *lights)
    }
    backgroundMesh.draw(camera)

    physicsObjects.forEach {
      if(!it.alive) { physicsObjects.remove(it) }
    }

    for (i in 0..physicsObjects.size - 1) {
      physicsObjects[i].physics_update(dt, t)
      for (j in i..physicsObjects.size - 1)  {
        if(j != i) {
          physicsObjects[i].collision_check(physicsObjects[j])
        }
      }
    }
  }
}
