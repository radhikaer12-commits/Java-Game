
package mygame;

import com.jme3.input.InputManager;
import com.jme3.input.RawInputListener;
import com.jme3.input.event.MouseMotionEvent;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Line;
import com.jme3.renderer.Camera;
import com.jme3.app.SimpleApplication;
import mygame.fruit.FruitSpawner;

public class Slicer implements RawInputListener {

    private final Camera camera;
    private final FruitSpawner spawner;
    private final Geometry cursorLine;
    private final Node sceneRoot;
    private boolean dragging;
    private Vector3f previous;

    public Slicer(SimpleApplication app, FruitSpawner spawner) {
        this.camera = app.getCamera();
        this.spawner = spawner;
        this.sceneRoot = app.getRootNode();
        Line initialLine = new Line(Vector3f.ZERO, Vector3f.UNIT_X);
        initialLine.updateBound();
        cursorLine = new Geometry("Slice cursor", initialLine);
        cursorLine.updateModelBound();
        Material lineMaterial = new Material(app.getAssetManager(), "Common/MatDefs/Misc/Unshaded.j3md");
        lineMaterial.setColor("Color", ColorRGBA.Cyan);
        cursorLine.setMaterial(lineMaterial);
        app.getInputManager().addRawInputListener(this);
    }

    @Override
    public void onMouseMotionEvent(MouseMotionEvent event) {

        if (!dragging) return;
        Vector3f current = screenToGamePlane(event.getX(), event.getY());
        if (previous != null && current != null) {
            spawner.sliceSegment(previous, current);
            Vector3f lineStart = previous.clone();
            Vector3f lineEnd = current.clone();
            lineStart.z += 0.02f;
            lineEnd.z += 0.02f;
            Line mesh = new Line(lineStart, lineEnd);
            mesh.updateBound();
            cursorLine.setMesh(mesh);
            cursorLine.updateModelBound();
            if (cursorLine.getParent() == null) sceneRoot.attachChild(cursorLine);
        }
        previous = current;
    }

    private Vector3f screenToGamePlane(float x, float y) {
        Vector3f near = camera.getWorldCoordinates(new Vector2f(x, y), 0f);
        Vector3f far = camera.getWorldCoordinates(new Vector2f(x, y), 1f);
        Vector3f direction = far.subtract(near);
        if (Math.abs(direction.z) < 0.00001f) return null;
        float t = -near.z / direction.z;
        return near.add(direction.mult(t));
    }

    @Override
    public void onMouseButtonEvent(com.jme3.input.event.MouseButtonEvent event) {
        if (event.getButtonIndex() != 0) return;
        dragging = event.isPressed();
        previous = dragging ? screenToGamePlane(event.getX(), event.getY()) : null;
        if (!dragging) cursorLine.removeFromParent();
    }

    @Override
    public void onJoyAxisEvent(com.jme3.input.event.JoyAxisEvent event) {}

    @Override
    public void onJoyButtonEvent(com.jme3.input.event.JoyButtonEvent event) {}

    @Override
    public void onKeyEvent(com.jme3.input.event.KeyInputEvent event) {}

    @Override
    public void endInput() {}

    @Override
    public void beginInput() {}

    @Override
    public void onTouchEvent(com.jme3.input.event.TouchEvent event) {}
}
