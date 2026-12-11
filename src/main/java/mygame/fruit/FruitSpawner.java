package mygame.fruit;

import java.util.*;

import com.jme3.app.SimpleApplication;
import com.jme3.math.Vector3f;
import com.jme3.math.FastMath;

public class FruitSpawner {
    private SimpleApplication app;
    private ArrayList<Fruit> fruits = new ArrayList<>();
    private Random random = new Random();
    private float spawn_timer = 0f;
    private float next_spawn_time = 1f;
    private int score = 0;
    private boolean gameOver = false;
    private Vector3f gameOverPosition;

    public FruitSpawner(SimpleApplication app) {
        this.app = app;
    }

    public void spawnBatch() {

        int fruits_in_frame = random.nextInt(4) + 1;

        for (int i = 0; i < fruits_in_frame; i++) {

            float random_velocity = 7f + random.nextFloat() * 5f;
            float x = random.nextFloat() * 12f - 6f;
            float horizontal_velocity = random.nextFloat() * 3f - 1.5f;

            Vector3f position = new Vector3f(x, -5f, 0f);

            Vector3f velocity = new Vector3f(
                    horizontal_velocity,
                    random_velocity,
                    0f);

            Fruit fruit = new Fruit(app, FruitType.APPLE, position, velocity);

            fruits.add(fruit);
        }
        if (random.nextFloat() < 0.25f) spawnBomb();
    }

    public void updateFruits(float tpf) {
        if (gameOver) return;
        Iterator<Fruit> iterator = fruits.iterator();

        while (iterator.hasNext()) {

            Fruit fruit = iterator.next();

            fruit.update(tpf);

            if (fruit.isOutOfFrame()) {
                fruit.getGeometry().removeFromParent();
                iterator.remove();
            }
        }
        spawn_timer += tpf;

        if (spawn_timer >= next_spawn_time) {

            spawnBatch();

            spawn_timer = 0f;

            next_spawn_time = 0.8f + random.nextFloat() * 0.7f;
        }
    }

    private void spawnBomb() {
        float x = random.nextFloat() * 12f - 6f;
        Vector3f position = new Vector3f(x, -5f, 0f);
        Vector3f velocity = new Vector3f(random.nextFloat() * 3f - 1.5f,
                8f + random.nextFloat() * 3f, 0f);
        fruits.add(new Fruit(app, FruitType.BOMB, position, velocity));
    }

    /** Slices every fruit crossed by the mouse segment and returns points earned. */
    public int sliceSegment(Vector3f start, Vector3f end) {
        if (gameOver) return 0;
        // Check bombs first so a game-over hit cannot partially slice fruit on the same swipe.
        for (Fruit fruit : fruits) {
            if (fruit.getType() == FruitType.BOMB && segmentHitsFruit(start, end, fruit)) {
                gameOver = true;
                gameOverPosition = fruit.getPosition();
                return 0;
            }
        }

        int sliced = 0;
        ArrayList<Fruit> halves = new ArrayList<>();
        Iterator<Fruit> iterator = fruits.iterator();
        while (iterator.hasNext()) {
            Fruit fruit = iterator.next();
            Vector3f center = fruit.getPosition();
            if (segmentHitsFruit(start, end, fruit)) {
                iterator.remove();
                Vector3f velocity = fruit.getVelocity();
                float halfRadius = fruit.getRadius() * 0.68f;
                Vector3f position = center.clone();
                fruit.getGeometry().removeFromParent();
                halves.add(new Fruit(app, fruit.getType(), position.add(-halfRadius * 0.35f, 0, 0),
                        new Vector3f(velocity.x - 1.4f, velocity.y + 1.2f, 0), halfRadius));
                halves.add(new Fruit(app, fruit.getType(), center.add(halfRadius * 0.35f, 0, 0),
                        new Vector3f(velocity.x + 1.4f, velocity.y + 1.2f, 0), halfRadius));
                sliced++;
            }
        }
        fruits.addAll(halves);
        score += sliced;
        return sliced;
    }

    private boolean segmentHitsFruit(Vector3f start, Vector3f end, Fruit fruit) {
        Vector3f center = fruit.getPosition();
        float dx = end.x - start.x;
        float dy = end.y - start.y;
        float lengthSquared = dx * dx + dy * dy;
        float t = lengthSquared == 0f ? 0f : FastMath.clamp(
                ((center.x - start.x) * dx + (center.y - start.y) * dy) / lengthSquared, 0f, 1f);
        float closestX = start.x + t * dx;
        float closestY = start.y + t * dy;
        float hitRadius = fruit.getRadius() + 0.08f;
        return FastMath.sqr(center.x - closestX) + FastMath.sqr(center.y - closestY)
                <= hitRadius * hitRadius;
    }

    public int getScore() {
        return score;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public Vector3f getGameOverPosition() {
        return gameOverPosition == null ? Vector3f.ZERO.clone() : gameOverPosition.clone();
    }

    public void restart() {
        for (Fruit fruit : fruits) {
            fruit.getGeometry().removeFromParent();
        }
        fruits.clear();
        score = 0;
        gameOver = false;
        gameOverPosition = null;
        spawn_timer = 0f;
        next_spawn_time = 1f;
        spawnBatch();
    }
}
