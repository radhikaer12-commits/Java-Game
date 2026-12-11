package mygame;

import com.jme3.app.SimpleApplication;
import com.jme3.font.BitmapFont;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.MouseButtonTrigger;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.font.BitmapText;
import com.jme3.scene.Geometry;
import com.jme3.scene.shape.Sphere;
import java.util.ArrayList;
import java.util.Iterator;

import mygame.fruit.FruitSpawner;

public class Main extends SimpleApplication implements ActionListener {

    private FruitSpawner spawner;
    private BitmapText scoreText;
    private BitmapText gameOverText;
    private BitmapText playAgainText;
    private int highestScore;
    private boolean blastTriggered;
    private final ArrayList<BlastParticle> blastParticles = new ArrayList<>();

    public static void main(String[] args) {
        Main app = new Main();
        app.start();
    }

    @Override
    public void simpleInitApp() {
        flyCam.setEnabled(false);
        inputManager.setCursorVisible(true);
        cam.setLocation(new Vector3f(0, 0, 15));
        cam.lookAt(Vector3f.ZERO, Vector3f.UNIT_Y);
        viewPort.setBackgroundColor(new ColorRGBA(0.36f, 0.19f, 0.08f, 1f));
        rootNode.addLight(new AmbientLight(ColorRGBA.White));

        DirectionalLight sun = new DirectionalLight();
        sun.setDirection(new Vector3f(-1, -1, -2).normalizeLocal());
        sun.setColor(ColorRGBA.White);
        rootNode.addLight(sun);
        spawner = new FruitSpawner(this);
        new Slicer(this, spawner);
        scoreText = new BitmapText(guiFont);
        scoreText.setSize(guiFont.getCharSet().getRenderedSize() * 1.5f);
        scoreText.setLocalTranslation(20, cam.getHeight() - 20, 0);
        guiNode.attachChild(scoreText);
        gameOverText = new BitmapText(guiFont);
        gameOverText.setSize(guiFont.getCharSet().getRenderedSize() * 3f);
        gameOverText.setColor(ColorRGBA.Yellow);
        gameOverText.setText("GAME OVER");
        gameOverText.setLocalTranslation(cam.getWidth() / 2f - 150f, cam.getHeight() / 2f, 0);
        gameOverText.setCullHint(com.jme3.scene.Spatial.CullHint.Always);
        guiNode.attachChild(gameOverText);
        playAgainText = new BitmapText(guiFont);
        playAgainText.setSize(guiFont.getCharSet().getRenderedSize() * 1.8f);
        playAgainText.setAlignment(BitmapFont.Align.Center);
        playAgainText.setColor(ColorRGBA.White);
        playAgainText.setText("PLAY AGAIN");
        playAgainText.setLocalTranslation(cam.getWidth() / 2f, cam.getHeight() / 2f - 65f, 0);
        playAgainText.setCullHint(com.jme3.scene.Spatial.CullHint.Always);
        guiNode.attachChild(playAgainText);
        inputManager.addMapping("PlayAgain", new MouseButtonTrigger(MouseInput.BUTTON_LEFT));
        inputManager.addListener(this, "PlayAgain");
        updateScoreText();
        spawner.spawnBatch();
    }

    @Override
    public void simpleUpdate(float tpf) {
        spawner.updateFruits(tpf);
        if (spawner.isGameOver()) {
            highestScore = Math.max(highestScore, spawner.getScore());
            gameOverText.setCullHint(com.jme3.scene.Spatial.CullHint.Inherit);
            playAgainText.setCullHint(com.jme3.scene.Spatial.CullHint.Inherit);
            if (!blastTriggered) {
                triggerBlast(spawner.getGameOverPosition());
                blastTriggered = true;
            }
        }
        updateBlast(tpf);
        updateScoreText();
    }

    private void updateScoreText() {
        scoreText.setText("Score: " + spawner.getScore() + "    Best: " + highestScore);
    }

    @Override
    public void onAction(String name, boolean isPressed, float tpf) {
        if (!"PlayAgain".equals(name) || !isPressed || !spawner.isGameOver()) return;
        Vector2f mouse = inputManager.getCursorPosition();
        float centerX = cam.getWidth() / 2f;
        float centerY = cam.getHeight() / 2f - 65f;
        if (mouse.x >= centerX - 150f && mouse.x <= centerX + 150f
                && mouse.y >= centerY - 30f && mouse.y <= centerY + 30f) {
            restartGame();
        }
    }

    private void restartGame() {
        highestScore = Math.max(highestScore, spawner.getScore());
        spawner.restart();
        gameOverText.setCullHint(com.jme3.scene.Spatial.CullHint.Always);
        playAgainText.setCullHint(com.jme3.scene.Spatial.CullHint.Always);
        blastTriggered = false;
        for (BlastParticle particle : blastParticles) particle.geometry.removeFromParent();
        blastParticles.clear();
        updateScoreText();
    }

    private void triggerBlast(Vector3f center) {
        Material blastMaterial = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        java.util.Random random = new java.util.Random();
        for (int i = 0; i < 22; i++) {
            Geometry shard = new Geometry("Blast spark", new Sphere(8, 8, 0.09f));
            shard.updateModelBound();
            Material sparkMaterial = blastMaterial.clone();
            sparkMaterial.setColor("Color", i % 2 == 0 ? ColorRGBA.Yellow : new ColorRGBA(1f, 0.35f, 0.04f, 1f));
            shard.setMaterial(sparkMaterial);
            shard.setLocalTranslation(center);
            rootNode.attachChild(shard);
            float angle = random.nextFloat() * com.jme3.math.FastMath.TWO_PI;
            float speed = 4f + random.nextFloat() * 7f;
            blastParticles.add(new BlastParticle(shard,
                    new Vector3f(com.jme3.math.FastMath.cos(angle) * speed,
                            com.jme3.math.FastMath.sin(angle) * speed, 0f)));
        }
    }

    private void updateBlast(float tpf) {
        Iterator<BlastParticle> iterator = blastParticles.iterator();
        while (iterator.hasNext()) {
            BlastParticle particle = iterator.next();
            particle.life -= tpf;
            particle.velocity.y -= 5f * tpf;
            particle.geometry.move(particle.velocity.mult(tpf));
            particle.geometry.setLocalScale(Math.max(0.05f, particle.life / 0.8f));
            if (particle.life <= 0f) {
                particle.geometry.removeFromParent();
                iterator.remove();
            }
        }
    }

    private static class BlastParticle {
        private final Geometry geometry;
        private final Vector3f velocity;
        private float life = 0.8f;

        private BlastParticle(Geometry geometry, Vector3f velocity) {
            this.geometry = geometry;
            this.velocity = velocity;
        }
    }
}
