package io.github.slime_game;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.Timer;
import java.util.ArrayList;
import java.util.Random;

public class Main extends ApplicationAdapter {
    private SpriteBatch batch;
    private Slime blueSlime;
    private Fondo currentBackground;
    private BitmapFont font;
    private Music musicaNivel;
    private Sound sonidoExplosion;
    private GlyphLayout layout;

    private Texture textureComida;
    private Texture textureBombaNormal;
    private Texture textureBombaMega;

    private ArrayList<Comida> listaComida;
    private ArrayList<Bombas> listaBombas;
    private Random random;

    private MenuInicio menuInicio;
    public boolean enMenu = true;

    private int nivelActual = 1;
    private final int PUNTOS_NIVEL_UNO = 50;
    private final int PUNTOS_NIVEL_DOS = 90;
    private final int PUNTOS_NIVEL_TRES = 120;

    // Post-game variables
    private boolean haSuperadoJuego = false;
    private float timerMensajeSuperado = 0;

    private boolean esMovil;
    private float multiplicadorTamanyo;

    @Override
    public void create() {
        batch = new SpriteBatch();
        random = new Random();
        font = new BitmapFont();
        layout = new GlyphLayout();

        esMovil = (Gdx.app.getType() == Application.ApplicationType.Android);
        multiplicadorTamanyo = esMovil ? 2.5f : 1.0f;

        font.getData().setScale(esMovil ? 3 : 2);
        font.setColor(Color.WHITE);

        textureComida = new Texture(Gdx.files.internal("objects/21.png"));
        textureBombaNormal = new Texture(Gdx.files.internal("objects/bomba_normal.png"));
        textureBombaMega = new Texture(Gdx.files.internal("objects/bomba_mega.png"));

        sonidoExplosion = Gdx.audio.newSound(Gdx.files.internal("explosion.mp3"));

        blueSlime = new Slime(100, esMovil ? 100 : 50, multiplicadorTamanyo);
        listaComida = new ArrayList<>();
        listaBombas = new ArrayList<>();

        menuInicio = new MenuInicio(this);

        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                if (!enMenu && blueSlime.vidas > 0) {
                    generarObjetoAleatorio();
                }
            }
        }, 1, 2);
    }

    private void generarObjetoAleatorio() {
        float posX = Gdx.graphics.getWidth() + 100;
        int probabilidad = random.nextInt(100);
        float groundY = blueSlime.getGroundY();

        if (probabilidad < 60) {
            float posYFood = groundY + (esMovil ? 150 : 80) + random.nextInt(100);
            float size = 32 * multiplicadorTamanyo;
            listaComida.add(new Comida(posX, posYFood, size, size, textureComida));
        } else {
            float posYBomb = groundY;
            if (probabilidad < 90) {
                float size = 48 * multiplicadorTamanyo;
                listaBombas.add(new Bombas(posX, posYBomb, size, size, Bombas.TIPO_NORMAL, textureBombaNormal));
            } else {
                float size = 64 * multiplicadorTamanyo;
                listaBombas.add(new Bombas(posX, posYBomb, size, size, Bombas.TIPO_MEGA, textureBombaMega));
            }
        }
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();

        if (enMenu) {
            menuInicio.render(delta);
        } else {
            float velocidadBase = esMovil ? 250 : 100;
            float velocidadExtra = (blueSlime.isMoving() && blueSlime.getDirection() == 1) ? (esMovil ? 300 : 150) : 0;
            float velocidadObjetos = (velocidadBase + velocidadExtra) * delta;

            blueSlime.update(delta);
            if (currentBackground != null) {
                currentBackground.update(delta, blueSlime.isMoving(), blueSlime.getDirection());
            }

            actualizarObjetos(velocidadObjetos);
            verificarColisiones();

            ScreenUtils.clear(0, 0, 0, 1f);
            batch.begin();

            if (currentBackground != null) {
                currentBackground.draw(batch);
            }

            for (Comida c : listaComida) c.draw(batch);
            for (Bombas b : listaBombas) b.draw(batch);

            blueSlime.draw(batch);

            float hudY = Gdx.graphics.getHeight();
            font.setColor(Color.WHITE);
            font.draw(batch, "Nivel: " + nivelActual + (haSuperadoJuego ? " (Post-Game)" : ""), 20, hudY - 20);
            font.draw(batch, "Puntos: " + blueSlime.puntuacion, 20, hudY - (esMovil ? 80 : 60));
            font.draw(batch, "Vidas: " + blueSlime.vidas, 20, hudY - (esMovil ? 140 : 100));

            // Mensaje de Juego Superado
            if (timerMensajeSuperado > 0) {
                timerMensajeSuperado -= delta;
                font.setColor(Color.GOLD);
                String msgSuperado = "¡JUEGO SUPERADO!";
                layout.setText(font, msgSuperado);
                font.draw(batch, msgSuperado, (Gdx.graphics.getWidth() - layout.width) / 2f, Gdx.graphics.getHeight() - 100);

                font.setColor(Color.YELLOW);
                String msgPostGame = "Modo Post-Game activado: ¡Sigue jugando!";
                layout.setText(font, msgPostGame);
                font.draw(batch, msgPostGame, (Gdx.graphics.getWidth() - layout.width) / 2f, Gdx.graphics.getHeight() - 150);
            }

            if (blueSlime.vidas <= 0) {
                if (musicaNivel != null && musicaNivel.isPlaying()) {
                    musicaNivel.stop();
                }

                float screenWidth = Gdx.graphics.getWidth();
                float screenHeight = Gdx.graphics.getHeight();

                font.setColor(Color.RED);
                String msg1 = "¡GAME OVER!";
                layout.setText(font, msg1);
                font.draw(batch, msg1, (screenWidth - layout.width) / 2f, screenHeight / 2f + 100);

                font.setColor(Color.WHITE);
                String msg2 = "Puntuación: " + blueSlime.puntuacion;
                layout.setText(font, msg2);
                font.draw(batch, msg2, (screenWidth - layout.width) / 2f, screenHeight / 2f + 20);

                String msg3 = "Toca para menú";
                layout.setText(font, msg3);
                font.draw(batch, msg3, (screenWidth - layout.width) / 2f, screenHeight / 2f - 60);

                if (Gdx.input.justTouched()) {
                    regresarAlMenu();
                }
            }

            batch.end();
        }
    }

    private void regresarAlMenu() {
        enMenu = true;
        Gdx.input.setInputProcessor(menuInicio.getStage());
        blueSlime.vidas = 3;
    }

    private void actualizarObjetos(float velocidad) {
        for (int i = listaComida.size() - 1; i >= 0; i--) {
            Comida c = listaComida.get(i);
            c.update(velocidad);
            if (c.x < -200) {
                listaComida.remove(i);
            }
        }
        for (int i = listaBombas.size() - 1; i >= 0; i--) {
            Bombas b = listaBombas.get(i);
            b.update(velocidad);
            if (b.x < -200) {
                listaBombas.remove(i);
            }
        }
    }

    public void verificarColisiones() {
        for (int i = listaComida.size() - 1; i >= 0; i--) {
            Comida c = listaComida.get(i);
            if (blueSlime.hitbox.overlaps(c.hitbox)) {
                blueSlime.puntuacion += c.getPuntos();

                if (nivelActual == 1 && blueSlime.puntuacion >= PUNTOS_NIVEL_UNO) {
                    cambiarNivel(2);
                } else if (nivelActual == 2 && blueSlime.puntuacion >= PUNTOS_NIVEL_DOS) {
                    cambiarNivel(3);
                } else if (nivelActual == 3 && blueSlime.puntuacion >= PUNTOS_NIVEL_TRES && !haSuperadoJuego) {
                    haSuperadoJuego = true;
                    timerMensajeSuperado = 5f; // El mensaje se verá por 5 segundos
                }

                listaComida.remove(i);
            }
        }
        for (int i = listaBombas.size() - 1; i >= 0; i--) {
            Bombas b = listaBombas.get(i);
            if (blueSlime.hitbox.overlaps(b.hitbox)) {
                if (blueSlime.vidas > 0) {
                    blueSlime.vidas -= b.getDaño();
                    if (blueSlime.vidas < 0) blueSlime.vidas = 0;

                    if (sonidoExplosion != null) {
                        sonidoExplosion.play(1.0f);
                    }

                    blueSlime.recibirDaño();
                }
                listaBombas.remove(i);
            }
        }
    }

    private void cambiarNivel(int nuevoNivel) {
        nivelActual = nuevoNivel;
        if (blueSlime != null) {
            blueSlime.vidas = 3;
        }
        if (currentBackground != null) currentBackground.dispose();
        currentBackground = new Fondo("fondos/nivel" + nivelActual + ".png");

        if (musicaNivel != null) {
            musicaNivel.stop();
            musicaNivel.dispose();
        }
        try {
            musicaNivel = Gdx.audio.newMusic(Gdx.files.internal("musica/nivel" + nivelActual + ".mp3"));
            musicaNivel.setLooping(true);
            musicaNivel.setVolume(0.5f);
            musicaNivel.play();
        } catch (Exception e) {
            Gdx.app.log("Error", "No se pudo cargar la música");
        }
    }

    public void iniciarJuego() {
        blueSlime.vidas = 3;
        blueSlime.puntuacion = 0;
        blueSlime.setX(100);
        blueSlime.setY(esMovil ? 100 : 50);
        nivelActual = 1;
        haSuperadoJuego = false;
        timerMensajeSuperado = 0;
        cambiarNivel(1);
        listaComida.clear();
        listaBombas.clear();
        enMenu = false;
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        batch.dispose();
        blueSlime.dispose();
        if (currentBackground != null) currentBackground.dispose();
        font.dispose();
        if (musicaNivel != null) musicaNivel.dispose();
        if (sonidoExplosion != null) sonidoExplosion.dispose();
        if (menuInicio != null) menuInicio.dispose();
        if (textureComida != null) textureComida.dispose();
        if (textureBombaNormal != null) textureBombaNormal.dispose();
        if (textureBombaMega != null) textureBombaMega.dispose();
    }
}
