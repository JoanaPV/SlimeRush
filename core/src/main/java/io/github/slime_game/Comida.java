package io.github.slime_game;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class Comida {
    public float x, y;
    private float width, height;
    public Rectangle hitbox;
    private Texture texture;
    private int puntos = 10;
    private final float REDUCCION = 0.7f;

    // ACEPTA LA TEXTURA DESDE FUERA (Para no cargarla mil veces)
    public Comida(float x, float y, float width, float height, Texture texture) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.texture = texture;

        float hbW = width * REDUCCION;
        float hbH = height * REDUCCION;
        this.hitbox = new Rectangle(x + (width - hbW) / 2, y + (height - hbH) / 2, hbW, hbH);
    }

    public void draw(SpriteBatch batch) {
        if (texture != null) batch.draw(texture, x, y, width, height);
    }

    public void update(float velocidad) {
        x -= velocidad;
        float hbW = width * REDUCCION;
        float hbH = height * REDUCCION;
        hitbox.setPosition(x + (width - hbW) / 2, y + (height - hbH) / 2);
    }

    public int getPuntos() { return puntos; }

    public void dispose() {
        // NO HACEMOS DISPOSE AQUÍ porque la textura es compartida
    }
}
