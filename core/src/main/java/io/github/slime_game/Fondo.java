package io.github.slime_game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Fondo {
    private Texture texture;
    private float x1, x2;
    private float speed = 125f; // Velocidad del scroll

    public Fondo(String path) {
        this.texture = new Texture(Gdx.files.internal(path));
        this.x1 = 0;
        this.x2 = Gdx.graphics.getWidth();
    }

    // Solo se mueve si el slime va hacia la derecha (direction == 1)
    public void update(float delta, boolean isMoving, int direction) {
        // SOLO MOVER FONDO SI VA HACIA LA DERECHA
        if (isMoving && direction == 1) {
            float moveAmount = speed * delta;

            x1 -= moveAmount;
            x2 -= moveAmount;

            float width = Gdx.graphics.getWidth();

            // Scroll infinito hacia la IZQUIERDA (Slime va a la derecha)
            if (x1 + width <= 0) x1 = x2 + width;
            if (x2 + width <= 0) x2 = x1 + width;
        }
    }

    public void draw(SpriteBatch batch) {
        float width = Gdx.graphics.getWidth();
        float height = Gdx.graphics.getHeight();
        batch.draw(texture, x1, 0, width, height);
        batch.draw(texture, x2, 0, width, height);
    }

    public void dispose() {
        if (texture != null) texture.dispose();
    }
}
