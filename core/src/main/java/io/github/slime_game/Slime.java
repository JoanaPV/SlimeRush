package io.github.slime_game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

public class Slime {
    private Texture walkSheet, jumpSheet, hurtSheet, deadSheet;
    private Animation<TextureRegion> walkAnimation, jumpAnimation, hurtAnimation, deadAnimation;

    private float stateTime;
    private float deadStateTime;
    private float x, y;
    private float groundY;
    private float speed = 200f;
    private int direction = 1;

    private float width, height;
    private float velocityY = 0;
    private final float GRAVITY = -1500f;
    private final float JUMP_IMPULSE = 600f;

    private float targetX;
    private boolean isMoving = false;
    private boolean isJumping = false;

    private float hurtTimer = 0;
    private final float HURT_DURATION = 0.5f;

    public Rectangle hitbox;
    public int vidas = 3;
    public int puntuacion = 0;

    private final float HITBOX_REDUCCION = 0.7f;

    public Slime(float startX, float startY, float escala) {
        this.x = startX;
        this.y = startY;
        this.groundY = startY;
        this.targetX = startX;

        // Caminata
        walkSheet = new Texture("blue_slime/walk.png");
        TextureRegion[][] tmpWalk = TextureRegion.split(walkSheet, walkSheet.getWidth() / 8, walkSheet.getHeight());
        this.width = tmpWalk[0][0].getRegionWidth() * escala;
        this.height = tmpWalk[0][0].getRegionHeight() * escala;
        walkAnimation = new Animation<>(0.1f, toArray(tmpWalk[0]));

        // Salto
        jumpSheet = new Texture("blue_slime/Jump.png");
        TextureRegion[][] tmpJump = TextureRegion.split(jumpSheet, jumpSheet.getWidth() / 13, jumpSheet.getHeight());
        jumpAnimation = new Animation<>(0.07f, toArray(tmpJump[0]));

        // Daño (Hurt)
        hurtSheet = new Texture("blue_slime/Hurt.png");
        TextureRegion[][] tmpHurt = TextureRegion.split(hurtSheet, hurtSheet.getWidth() / 6, hurtSheet.getHeight());
        hurtAnimation = new Animation<>(0.1f, toArray(tmpHurt[0]));

        // Muerte (Dead)
        deadSheet = new Texture("blue_slime/Dead.png");
        TextureRegion[][] tmpDead = TextureRegion.split(deadSheet, deadSheet.getWidth() / 3, deadSheet.getHeight());
        deadAnimation = new Animation<>(0.15f, toArray(tmpDead[0]));

        float hbW = width * HITBOX_REDUCCION;
        float hbH = height * HITBOX_REDUCCION;
        this.hitbox = new Rectangle(x + (width - hbW) / 2, y, hbW, hbH);

        stateTime = 0f;
        deadStateTime = 0f;
    }

    private TextureRegion[] toArray(TextureRegion[] row) {
        TextureRegion[] frames = new TextureRegion[row.length];
        System.arraycopy(row, 0, frames, 0, row.length);
        return frames;
    }

    public void recibirDaño() {
        if (vidas > 0) {
            hurtTimer = HURT_DURATION;
        }
    }

    public void update(float delta) {
        if (vidas <= 0) {
            isMoving = false;
            deadStateTime += delta;
            if (isJumping) {
                y += velocityY * delta;
                velocityY += GRAVITY * delta;
                if (y <= groundY) {
                    y = groundY;
                    isJumping = false;
                    velocityY = 0;
                }
            }
            return;
        }

        if (hurtTimer > 0) hurtTimer -= delta;

        if (Gdx.input.justTouched()) {
            float clickedX = Gdx.input.getX();
            float clickedY = Gdx.graphics.getHeight() - Gdx.input.getY();
            targetX = clickedX - (width / 2);
            isMoving = true;

            if (clickedY > groundY + 50 && !isJumping) {
                isJumping = true;
                velocityY = JUMP_IMPULSE;
                stateTime = 0;
            }
        }

        if (isMoving) {
            float epsilon = 5f;
            if (Math.abs(targetX - x) > epsilon) {
                if (targetX > x) {
                    x += speed * delta;
                    direction = 1;
                } else {
                    x -= speed * delta;
                    direction = -1;
                }
            } else {
                isMoving = false;
            }
            if (!isJumping) stateTime += delta;
        } else if (!isJumping) {
            stateTime = 0;
        }

        if (isJumping) {
            stateTime += delta;
            y += velocityY * delta;
            velocityY += GRAVITY * delta;
            if (y <= groundY) {
                y = groundY;
                isJumping = false;
                velocityY = 0;
            }
        }

        if (x < 0) x = 0;
        float maxX = Gdx.graphics.getWidth() - width;
        if (x > maxX) x = maxX;

        float hbW = width * HITBOX_REDUCCION;
        hitbox.setPosition(x + (width - hbW) / 2, y);
    }

    public void draw(SpriteBatch batch) {
        TextureRegion currentFrame;

        if (vidas <= 0) {
            currentFrame = deadAnimation.getKeyFrame(deadStateTime, false);
        } else if (hurtTimer > 0) {
            currentFrame = hurtAnimation.getKeyFrame(stateTime, true);
        } else if (isJumping) {
            currentFrame = jumpAnimation.getKeyFrame(stateTime, false);
        } else {
            currentFrame = walkAnimation.getKeyFrame(stateTime, isMoving);
        }

        if (direction == 1) {
            batch.draw(currentFrame, x, y, width, height);
        } else {
            batch.draw(currentFrame, x + width, y, -width, height);
        }
    }

    public boolean isMoving() { return isMoving; }
    public int getDirection() { return direction; }
    public float getGroundY() { return groundY; }
    public void setX(float x) { this.x = x; }
    public void setY(float y) { this.y = y; this.groundY = y; }
    public void dispose() {
        walkSheet.dispose();
        jumpSheet.dispose();
        hurtSheet.dispose();
        deadSheet.dispose();
    }
}
