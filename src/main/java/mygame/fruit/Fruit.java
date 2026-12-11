package mygame.fruit;

import com.jme3.app.SimpleApplication;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.shape.Sphere;

public class Fruit {

    private Geometry geometry;
    private Vector3f velocity;
    private float gravity = 9.8f;
    private FruitType type;
    private float radius;

    public Fruit(SimpleApplication app, FruitType type,
            Vector3f position, Vector3f velocity) {
        this(app, type, position, velocity, getBaseRadius(type));
    }

    public Fruit(SimpleApplication app, FruitType type,
            Vector3f position, Vector3f velocity, float radius) {
        this.type = type;
        this.velocity = velocity.clone();
        this.radius = radius;

        Sphere sphere = new Sphere(24, 24, radius);

        geometry = new Geometry(type.toString(), sphere);
        geometry.updateModelBound();

        Material material = new Material(
                app.getAssetManager(),
                "Common/MatDefs/Light/Lighting.j3md");

        material.setBoolean("UseMaterialColors", true);
        material.setColor("Diffuse", getColor());
        material.setColor("Specular", ColorRGBA.White);
        material.setFloat("Shininess", 32f);

        geometry.setMaterial(material);
        geometry.setLocalTranslation(position);

        app.getRootNode().attachChild(geometry);
    }

    public boolean isOutOfFrame() {
        return geometry.getLocalTranslation().y < -7f;
    }

    private ColorRGBA getColor() {

        switch (type) {
            case APPLE:
                return ColorRGBA.Red;

            case ORANGE:
                return new ColorRGBA(1f, 0.5f, 0f, 1f);

            case WATERMELON:
                return ColorRGBA.Green;

            case BOMB:
                return ColorRGBA.Yellow;

            default:
                return ColorRGBA.White;
        }
    }

    private static float getBaseRadius(FruitType type) {

        switch (type) {
            case APPLE:
                return 0.65f;

            case ORANGE:
                return 0.55f;

            case WATERMELON:
                return 0.9f;

            case BOMB:
                return 0.7f;

            default:
                return 0.5f;
        }
    }

    public void update(float tpf) {

        velocity.y -= gravity * tpf;

        Vector3f movement = velocity.mult(tpf);

        geometry.move(movement);
    }

    public Geometry getGeometry() {
        return geometry;
    }

    public FruitType getType() {
        return type;
    }

    public float getRadius() {
        return radius;
    }

    public Vector3f getVelocity() {
        return velocity.clone();
    }

    public Vector3f getPosition() {
        return geometry.getLocalTranslation().clone();
    }
}
